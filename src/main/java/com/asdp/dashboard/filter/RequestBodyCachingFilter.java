package com.asdp.dashboard.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/** Wraps POST/PUT/PATCH requests in {@link CachedBodyHttpServletRequest} so the body can be re-read. */
public class RequestBodyCachingFilter extends OncePerRequestFilter {

    private static final Set<String> METHODS_WITH_BODY = Set.of("POST", "PUT", "PATCH");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (METHODS_WITH_BODY.contains(request.getMethod())) {
            chain.doFilter(new CachedBodyHttpServletRequest(request), response);
        } else {
            chain.doFilter(request, response);
        }
    }
}
