package com.warehouseos.identity.application;

import com.warehouseos.identity.domain.PasswordHasher;
import com.warehouseos.identity.domain.RefreshTokenPolicy;
import com.warehouseos.identity.domain.Role;
import com.warehouseos.identity.domain.UserScope;
import com.warehouseos.identity.infrastructure.RoleRepository;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleAndSessionTest {

    @Mock
    private RoleRepository roleRepository;

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void createsRoleScopedToTenant() {
        UUID tenantId = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(tenantId), UUID.randomUUID(), Set.of(), Set.of(), Set.of(), Set.of("iam:admin"), "c1", "WEB"));

        when(roleRepository.existsByTenantIdAndName(tenantId, "Warehouse Manager")).thenReturn(false);
        when(roleRepository.save(any(Role.class))).thenAnswer(i -> i.getArgument(0));

        RoleService service = new RoleService(roleRepository, new TenantScopeGuard());
        Role role = service.createRole("  Warehouse Manager ", "Manages waves & counts");

        assertEquals(tenantId, role.getTenantId());
        assertEquals("Warehouse Manager", role.getName());
        assertFalse(role.isSystemRole());
    }

    @Test
    void userScopeTracks3plOwnerAssignmentAndRefreshTokenHashes() {
        UUID tenantId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UserScope scope = new UserScope(UUID.randomUUID(), tenantId, userId, UserScope.ScopeType.OWNER_ACCOUNT, ownerId);
        assertEquals(UserScope.ScopeType.OWNER_ACCOUNT, scope.getScopeType());
        assertEquals(ownerId, scope.getScopeTargetId());

        PasswordHasher hasher = new PasswordHasher();
        RefreshTokenPolicy.IssuedRefreshToken rt = RefreshTokenPolicy.issue(Duration.ofDays(7), hasher);
        assertNotEquals(rt.rawToken(), rt.tokenHash());
        assertEquals(hasher.sha256Hex(rt.rawToken()), rt.tokenHash());
        assertFalse(RefreshTokenPolicy.isExpired(rt.expiresAt(), Instant.now()));
        assertTrue(RefreshTokenPolicy.isExpired(rt.expiresAt(), Instant.now().plus(Duration.ofDays(8))));
    }
}
