package com.asdp.dashboard.config;

import com.asdp.dashboard.filter.AifAuthFilter;
import com.asdp.dashboard.filter.RateLimitFilter;
import com.asdp.dashboard.filter.RequestBodyCachingFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires AifAuthFilter and RateLimitFilter explicitly (rather than relying on
 * @Component auto-registration order) so the chain order is unambiguous: cache
 * the body first (so it can be read twice), authenticate, then rate-limit the
 * now-known client. All are scoped to /v1/* only - Swagger UI, the generated
 * OpenAPI doc, and the health endpoint stay reachable without credentials.
 */
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<RequestBodyCachingFilter> requestBodyCachingFilterRegistration() {
        FilterRegistrationBean<RequestBodyCachingFilter> registration =
                new FilterRegistrationBean<>(new RequestBodyCachingFilter());
        registration.addUrlPatterns("/v1/*");
        registration.setOrder(0);
        registration.setName("requestBodyCachingFilter");
        return registration;
    }

    @Bean
    public FilterRegistrationBean<AifAuthFilter> aifAuthFilterRegistration(
            AifProperties aifProperties, ObjectMapper objectMapper) {
        FilterRegistrationBean<AifAuthFilter> registration =
                new FilterRegistrationBean<>(new AifAuthFilter(aifProperties, objectMapper));
        registration.addUrlPatterns("/v1/*");
        registration.setOrder(1);
        registration.setName("aifAuthFilter");
        return registration;
    }

    @Bean
    public FilterRegistrationBean<RateLimitFilter> rateLimitFilterRegistration(
            AifProperties aifProperties, ObjectMapper objectMapper) {
        FilterRegistrationBean<RateLimitFilter> registration =
                new FilterRegistrationBean<>(new RateLimitFilter(aifProperties, objectMapper));
        registration.addUrlPatterns("/v1/*");
        registration.setOrder(2);
        registration.setName("rateLimitFilter");
        return registration;
    }
}
