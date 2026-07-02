package com.asdp.dashboard.filter;

import com.asdp.dashboard.config.AifProperties;
import com.asdp.dashboard.dto.ApiError;
import com.asdp.dashboard.dto.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Per-client token-bucket rate limiting (Bucket4j), keyed on the client id
 * resolved by {@link AifAuthFilter}. Reads and writes get separate buckets so
 * a burst of dashboard page-loads can't starve out the (rarer, more
 * expensive) write path, and vice versa.
 *
 * In-memory only: fine for a single-instance POC. A multi-instance
 * production deployment would back this with a shared store (e.g. Redis via
 * bucket4j-redis) so limits are enforced cluster-wide.
 */
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    private final AifProperties aifProperties;
    private final ObjectMapper objectMapper;
    private final ConcurrentHashMap<String, Bucket> readBuckets = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Bucket> writeBuckets = new ConcurrentHashMap<>();

    public RateLimitFilter(AifProperties aifProperties, ObjectMapper objectMapper) {
        this.aifProperties = aifProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String clientId = (String) request.getAttribute(AifAuthFilter.CLIENT_ID_ATTRIBUTE);
        if (clientId == null) {
            // AifAuthFilter runs first in the chain and rejects unauthenticated
            // requests before they reach here; if we ever see a null client id
            // it means the chain order changed. Fail closed, not open.
            reject(response, "AIF_MISSING_CLIENT_ID", "Request was not authenticated before rate limiting");
            return;
        }

        boolean isWrite = !HttpMethod.GET.matches(request.getMethod()) && !HttpMethod.HEAD.matches(request.getMethod());
        Bucket bucket = isWrite ? writeBucketFor(clientId) : readBucketFor(clientId);

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        response.setHeader("X-RateLimit-Remaining", String.valueOf(probe.getRemainingTokens()));

        if (!probe.isConsumed()) {
            long retryAfterSeconds = Math.max(1, TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()));
            log.info("Rate limit exceeded for client={} write={} retryAfter={}s", clientId, isWrite, retryAfterSeconds);
            response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
            reject(response, "RATE_LIMIT_EXCEEDED",
                    "Rate limit exceeded for client '" + clientId + "'. Retry after " + retryAfterSeconds + "s");
            return;
        }

        chain.doFilter(request, response);
    }

    private Bucket readBucketFor(String clientId) {
        return readBuckets.computeIfAbsent(clientId, id -> newBucket(
                aifProperties.getRateLimit().getReadCapacity(),
                aifProperties.getRateLimit().getReadRefillPeriodSeconds()));
    }

    private Bucket writeBucketFor(String clientId) {
        return writeBuckets.computeIfAbsent(clientId, id -> newBucket(
                aifProperties.getRateLimit().getWriteCapacity(),
                aifProperties.getRateLimit().getWriteRefillPeriodSeconds()));
    }

    private Bucket newBucket(int capacity, int refillPeriodSeconds) {
        return Bucket.builder()
                .addLimit(limit -> limit.capacity(capacity).refillGreedy(capacity, Duration.ofSeconds(refillPeriodSeconds)))
                .build();
    }

    private void reject(HttpServletResponse response, String code, String message) throws IOException {
        response.setStatus(429);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ApiResponse<Void> body = ApiResponse.error(new ApiError(code, message));
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
