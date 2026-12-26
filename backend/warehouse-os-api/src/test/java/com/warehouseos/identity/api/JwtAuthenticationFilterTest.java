package com.warehouseos.identity.api;

import com.warehouseos.identity.application.JwtTokenService;
import com.warehouseos.shared.security.ExecutionContextHolder;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAuthenticationFilterTest {

    private static final String TEST_SECRET = "test-only-jwt-secret-key-at-least-32-bytes-long";

    @Test
    void validBearerTokenPopulatesAndClearsExecutionContext() throws Exception {
        JwtTokenService jwtService = new JwtTokenService(TEST_SECRET, 900);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService);

        UUID userId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        String token = jwtService.issueAccessToken(userId, tenantId, "ops@wos.local", Set.of("INV_READ"));

        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/v1/inventory/balances");
        req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse res = new MockHttpServletResponse();

        AtomicReference<UUID> seenTenant = new AtomicReference<>();
        filter.doFilter(req, res, (request, response) ->
                seenTenant.set(ExecutionContextHolder.requireTenantId().value()));

        assertEquals(200, res.getStatus());
        assertEquals(tenantId, seenTenant.get());
        assertTrue(ExecutionContextHolder.getOptional().isEmpty(), "Context must be cleared after request");
    }

    @Test
    void invalidBearerTokenReturns401AndClearsContext() throws Exception {
        JwtTokenService jwtService = new JwtTokenService(TEST_SECRET, 900);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService);

        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/v1/inventory/balances");
        req.addHeader("Authorization", "Bearer invalid.token.value");
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilter(req, res, new MockFilterChain());

        assertEquals(401, res.getStatus());
        assertTrue(ExecutionContextHolder.getOptional().isEmpty());
    }
}
