package com.asdp.dashboard.interceptor;

import com.asdp.dashboard.entity.IdempotencyRecord;
import com.asdp.dashboard.exception.ApiException;
import com.asdp.dashboard.exception.IdempotencyConflictException;
import com.asdp.dashboard.filter.AifAuthFilter;
import com.asdp.dashboard.filter.CachedBodyHttpServletRequest;
import com.asdp.dashboard.service.IdempotencyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Set;

/**
 * Runs for every POST/PUT/PATCH under /v1/**. Behavior:
 *
 * <ul>
 *   <li>No AIF-Idempotency-Key header -&gt; 400 (the client must always send one for writes)</li>
 *   <li>Key never seen before -&gt; let the request through; the controller records the
 *       response afterwards via {@link IdempotencyService#record}</li>
 *   <li>Key seen before, same request body -&gt; replay the cached response verbatim,
 *       short-circuit before the handler runs (no duplicate write)</li>
 *   <li>Key seen before, different request body -&gt; 409 (key reuse mismatch)</li>
 * </ul>
 */
@Component
public class IdempotencyInterceptor implements HandlerInterceptor {

    public static final String IDEMPOTENCY_KEY_ATTRIBUTE = "aif.idempotencyKey";
    public static final String REQUEST_HASH_ATTRIBUTE = "aif.requestHash";

    private static final Logger log = LoggerFactory.getLogger(IdempotencyInterceptor.class);
    private static final Set<String> METHODS_REQUIRING_IDEMPOTENCY = Set.of("POST", "PUT", "PATCH");

    private final IdempotencyService idempotencyService;

    public IdempotencyInterceptor(IdempotencyService idempotencyService) {
        this.idempotencyService = idempotencyService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if (!METHODS_REQUIRING_IDEMPOTENCY.contains(request.getMethod())) {
            return true;
        }

        String clientId = (String) request.getAttribute(AifAuthFilter.CLIENT_ID_ATTRIBUTE);
        String idempotencyKey = request.getHeader("AIF-Idempotency-Key");
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "IDEMPOTENCY_KEY_REQUIRED",
                    "AIF-Idempotency-Key header is required for " + request.getMethod() + " requests");
        }

        String requestBody = readCachedBody(request);
        String requestHash = idempotencyService.hash(requestBody);

        Optional<IdempotencyRecord> existing = idempotencyService.find(clientId, idempotencyKey);
        if (existing.isPresent()) {
            IdempotencyRecord record = existing.get();
            if (!record.getRequestHash().equals(requestHash)) {
                throw new IdempotencyConflictException(idempotencyKey);
            }
            log.info("Replaying cached response for client={} idempotencyKey={}", clientId, idempotencyKey);
            replay(response, record);
            return false;
        }

        request.setAttribute(IDEMPOTENCY_KEY_ATTRIBUTE, idempotencyKey);
        request.setAttribute(REQUEST_HASH_ATTRIBUTE, requestHash);
        return true;
    }

    private String readCachedBody(HttpServletRequest request) throws IOException {
        if (request instanceof CachedBodyHttpServletRequest cached) {
            return cached.getCachedBodyAsString();
        }
        // Should not happen in practice - RequestBodyCachingFilter wraps every
        // POST/PUT/PATCH under /v1/* before this interceptor ever runs.
        return StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
    }

    private void replay(HttpServletResponse response, IdempotencyRecord record) throws IOException {
        response.setStatus(record.getResponseStatus());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("AIF-Idempotency-Replayed", "true");
        response.getWriter().write(record.getResponseBody());
    }
}
