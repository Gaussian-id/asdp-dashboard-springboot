package com.asdp.dashboard.filter;

import com.asdp.dashboard.config.AifProperties;
import com.asdp.dashboard.dto.ApiError;
import com.asdp.dashboard.dto.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;

/**
 * Enforces the ASDP "Internal Consumption App" scheme from the architecture
 * standard: every /v1/** request must carry AIF-Client-ID + AIF-Authentication
 * (Bearer token), validated against the config-based client registry in
 * {@link AifProperties}. AIF-Request-Timestamp is checked as a lightweight
 * replay guard even though internal apps don't need the full HMAC signature
 * scheme reserved for External Consumption Apps.
 *
 * Runs as a plain Servlet filter (before the DispatcherServlet), so on
 * rejection it writes the standard ApiResponse envelope directly instead of
 * relying on GlobalExceptionHandler.
 */
public class AifAuthFilter extends OncePerRequestFilter {

    public static final String CLIENT_ID_ATTRIBUTE = "aif.clientId";

    private static final Logger log = LoggerFactory.getLogger(AifAuthFilter.class);

    private final AifProperties aifProperties;
    private final ObjectMapper objectMapper;

    public AifAuthFilter(AifProperties aifProperties, ObjectMapper objectMapper) {
        this.aifProperties = aifProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String clientId = request.getHeader("AIF-Client-ID");
        String authHeader = request.getHeader("AIF-Authentication");
        String timestampHeader = request.getHeader("AIF-Request-Timestamp");

        if (clientId == null || clientId.isBlank()) {
            reject(response, "AIF_MISSING_CLIENT_ID", "AIF-Client-ID header is required");
            return;
        }

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            reject(response, "AIF_MISSING_TOKEN", "AIF-Authentication header must be 'Bearer <token>'");
            return;
        }

        AifProperties.Client client = aifProperties.findClient(clientId);
        String providedToken = authHeader.substring("Bearer ".length()).trim();
        if (client == null || !constantTimeEquals(client.getToken(), providedToken)) {
            reject(response, "AIF_INVALID_CREDENTIALS", "Unknown client or invalid token");
            return;
        }

        if (timestampHeader != null && !isWithinTolerance(timestampHeader)) {
            reject(response, "AIF_STALE_TIMESTAMP", "AIF-Request-Timestamp is outside the accepted window");
            return;
        }

        request.setAttribute(CLIENT_ID_ATTRIBUTE, clientId);
        chain.doFilter(request, response);
    }

    private boolean isWithinTolerance(String timestampHeader) {
        try {
            long requestEpochSeconds = Long.parseLong(timestampHeader.trim());
            long nowEpochSeconds = Instant.now().getEpochSecond();
            long toleranceSeconds = aifProperties.getAuth().getTimestampToleranceSeconds();
            return Math.abs(nowEpochSeconds - requestEpochSeconds) <= toleranceSeconds;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Avoids leaking token validity through response-time side channels. */
    private boolean constantTimeEquals(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    private void reject(HttpServletResponse response, String code, String message) throws IOException {
        log.warn("AIF auth rejected [{}]: {}", code, message);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ApiResponse<Void> body = ApiResponse.error(new ApiError(code, message));
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
