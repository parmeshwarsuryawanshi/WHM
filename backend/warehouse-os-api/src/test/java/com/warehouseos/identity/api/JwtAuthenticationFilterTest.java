package com.warehouseos.identity.api;

import com.warehouseos.identity.application.JwtTokenService;
import com.warehouseos.identity.application.LoginRateLimiter;
import com.warehouseos.identity.domain.PasswordHasher;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.security.ExecutionContextHolder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
        assertTrue(res.getContentAsString().contains("\"code\":\"UNAUTHORIZED\""));
    }

    @Test
    void prodProfileRejectsDevFallbackSecret() {
        assertThrows(IllegalStateException.class, () ->
                new JwtTokenService("dev-only-insecure-secret-change-in-prod-32bytes-min", 900, true));
    }

    @Test
    void verifyRejectsWrongIssuerOrAlgorithm() throws Exception {
        JwtTokenService jwtService = new JwtTokenService(TEST_SECRET, 900);
        Base64.Encoder enc = Base64.getUrlEncoder().withoutPadding();
        String header = enc.encodeToString("{\"alg\":\"HS512\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = enc.encodeToString("{\"iss\":\"other\",\"aud\":\"other\",\"exp\":9999999999}".getBytes(StandardCharsets.UTF_8));
        String input = header + "." + payload;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(TEST_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String forged = input + "." + enc.encodeToString(mac.doFinal(input.getBytes(StandardCharsets.UTF_8)));

        assertThrows(WosException.class, () -> jwtService.verify(forged));
    }

    @Test
    void passwordHasherRejectsMalformedAndOutOfRangeIterations() {
        PasswordHasher hasher = new PasswordHasher();
        assertFalse(hasher.verify("pass", "pbkdf2$notanumber$aa$bb"));
        assertFalse(hasher.verify("pass", "pbkdf2$999999999$AAAA$BBBB"));
        assertFalse(hasher.verify("pass", "pbkdf2$100$AAAA$BBBB"));
        assertFalse(hasher.verify("pass", "pbkdf2$600000$%%%invalid%%%$BBBB"));
    }

    @Test
    void protectedPathWithoutTokenReturns401AndPublicPathPasses() throws Exception {
        JwtTokenService jwtService = new JwtTokenService(TEST_SECRET, 900);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, true);

        MockHttpServletResponse blocked = new MockHttpServletResponse();
        filter.doFilter(new MockHttpServletRequest("GET", "/api/v1/inventory/balances"), blocked, new MockFilterChain());
        assertEquals(401, blocked.getStatus());

        MockHttpServletResponse allowed = new MockHttpServletResponse();
        filter.doFilter(new MockHttpServletRequest("POST", "/api/v1/auth/login"), allowed, new MockFilterChain());
        assertEquals(200, allowed.getStatus());
    }

    @Test
    void loginRateLimiterBlocksSixthAttemptWith429() {
        LoginRateLimiter limiter = new LoginRateLimiter();
        for (int i = 0; i < 5; i++) {
            limiter.checkAllowed("tenant:user@example.com");
        }
        assertThrows(WosException.class, () -> limiter.checkAllowed("tenant:user@example.com"));
        limiter.reset("tenant:user@example.com");
        limiter.checkAllowed("tenant:user@example.com");
    }
}
