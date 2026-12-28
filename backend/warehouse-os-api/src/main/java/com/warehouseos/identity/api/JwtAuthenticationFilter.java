package com.warehouseos.identity.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warehouseos.identity.application.JwtTokenService;
import com.warehouseos.shared.api.CorrelationIdFilter;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Verifies Authorization Bearer JWT tokens and enforces fail-closed auth on protected /api/v1/* routes (GATE-02).
 * SECURITY NOTE: Flagged for human security review before production. Never trusts client X-Tenant-Id headers.
 * Always clears ThreadLocal context in a finally block to prevent cross-request tenant leakage.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/v1/auth/login",
            "/api/v1/auth/refresh",
            "/api/v1/system/info"
    );

    private final JwtTokenService jwtTokenService;
    private final boolean requireAuth;

    public JwtAuthenticationFilter(JwtTokenService jwtTokenService) {
        this(jwtTokenService, true);
    }

    public JwtAuthenticationFilter(JwtTokenService jwtTokenService, boolean requireAuth) {
        this.jwtTokenService = jwtTokenService;
        this.requireAuth = requireAuth;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        String authHeader = request.getHeader("Authorization");
        try {
            if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
                String token = authHeader.substring(BEARER_PREFIX.length()).trim();
                JwtTokenService.TokenClaims claims = jwtTokenService.verify(token);
                ExecutionContext ctx = new ExecutionContext(
                        new TenantId(claims.tenantId()),
                        claims.userId(),
                        Set.of(),
                        Set.of(),
                        Set.of(),
                        claims.permissions(),
                        MDC.get(CorrelationIdFilter.MDC_KEY),
                        "JWT_BEARER"
                );
                ExecutionContextHolder.set(ctx);
            } else if (requireAuth && !isPublicPath(path)) {
                throw new WosException(WosErrorCode.UNAUTHORIZED, "Missing Authorization Bearer token.");
            }
            filterChain.doFilter(request, response);
        } catch (WosException ex) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            Map<String, Object> problem = new LinkedHashMap<>();
            problem.put("type", "https://docs.warehouseos.dev/errors/UNAUTHORIZED");
            problem.put("title", "Unauthorized");
            problem.put("status", 401);
            problem.put("detail", ex.getMessage());
            problem.put("code", "UNAUTHORIZED");
            String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
            if (correlationId != null) {
                problem.put("correlationId", correlationId);
            }
            MAPPER.writeValue(response.getWriter(), problem);
        } finally {
            ExecutionContextHolder.clear();
        }
    }

    private boolean isPublicPath(String path) {
        return path != null && PUBLIC_PATHS.contains(path);
    }
}
