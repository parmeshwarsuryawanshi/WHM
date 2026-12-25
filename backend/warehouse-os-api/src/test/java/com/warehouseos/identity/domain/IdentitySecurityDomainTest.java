package com.warehouseos.identity.domain;

import com.warehouseos.identity.application.JwtTokenService;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IdentitySecurityDomainTest {

    @Test
    void issuesAndVerifiesHs256JwtToken() {
        JwtTokenService jwt = new JwtTokenService("test-secret-key-at-least-32-bytes-long!!", 600);
        UUID userId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        String token = jwt.issueAccessToken(userId, tenantId, "mgr@wos.io", Set.of("inventory:read", "wms:pick"));

        JwtTokenService.TokenClaims claims = jwt.verify(token);
        assertEquals(userId, claims.userId());
        assertEquals(tenantId, claims.tenantId());
        assertEquals("mgr@wos.io", claims.email());
        assertTrue(claims.permissions().contains("inventory:read"));
    }

    @Test
    void rejectsTamperedAndExpiredJwtTokens() {
        JwtTokenService jwt = new JwtTokenService("test-secret-key-at-least-32-bytes-long!!", 600);
        String token = jwt.issueAccessToken(UUID.randomUUID(), UUID.randomUUID(), "u@wos.io", Set.of());
        String tampered = token.substring(0, token.length() - 2) + "xx";

        WosException ex = assertThrows(WosException.class, () -> jwt.verify(tampered));
        assertEquals(WosErrorCode.UNAUTHORIZED, ex.getErrorCode());

        JwtTokenService expiredJwt = new JwtTokenService("test-secret-key-at-least-32-bytes-long!!", -1);
        String expiredToken = expiredJwt.issueAccessToken(UUID.randomUUID(), UUID.randomUUID(), "u@wos.io", Set.of());
        WosException expEx = assertThrows(WosException.class, () -> expiredJwt.verify(expiredToken));
        assertEquals(WosErrorCode.UNAUTHORIZED, expEx.getErrorCode());
    }

    @Test
    void masksHiddenFieldsAndBlocksReadOnlyWrites() {
        FieldLevelPolicy fls = new FieldLevelPolicy(Map.of(
                "costPrice", FieldLevelPolicy.Access.HIDDEN,
                "approvedBy", FieldLevelPolicy.Access.READ_ONLY
        ));
        Map<String, Object> masked = fls.maskForRead(Map.of(
                "sku", "SKU-1",
                "costPrice", "99.50",
                "approvedBy", "manager@wos.io"
        ));
        assertFalse(masked.containsKey("costPrice"));
        assertTrue(masked.containsKey("sku"));
        assertTrue(masked.containsKey("approvedBy"));
        assertFalse(fls.canWrite("approvedBy"));
        assertFalse(fls.canWrite("costPrice"));
        assertTrue(fls.canWrite("sku"));
    }
}
