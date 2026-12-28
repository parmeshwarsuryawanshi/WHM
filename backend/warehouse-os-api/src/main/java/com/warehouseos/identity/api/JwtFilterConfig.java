package com.warehouseos.identity.api;

import com.warehouseos.identity.application.JwtTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers JwtAuthenticationFilter for /api/v1/* endpoints (GATE-02 — requires human security review).
 */
@Configuration
public class JwtFilterConfig {

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(
            JwtTokenService jwtTokenService,
            @Value("${warehouseos.security.require-auth:true}") boolean requireAuth) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new JwtAuthenticationFilter(jwtTokenService, requireAuth));
        registration.addUrlPatterns("/api/v1/*");
        registration.setOrder(2);
        return registration;
    }
}
