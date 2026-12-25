package com.warehouseos.identity.application;

import com.warehouseos.identity.domain.AppUser;
import com.warehouseos.identity.domain.PasswordHasher;
import com.warehouseos.identity.infrastructure.AppUserRepository;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.util.Optional;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private AppUserRepository userRepository;

    private final PasswordHasher hasher = new PasswordHasher();

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void registersUserWithSaltedHashAndAuthenticates() {
        UUID tenantId = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(tenantId), UUID.randomUUID(), Set.of(), Set.of(), Set.of(), Set.of("iam:write"), "c1", "WEB"));

        when(userRepository.existsByTenantIdAndEmail(tenantId, "ops@warehouse.io")).thenReturn(false);
        when(userRepository.save(any(AppUser.class))).thenAnswer(i -> i.getArgument(0));

        UserService service = new UserService(userRepository, hasher, new TenantScopeGuard());
        AppUser saved = service.registerUser("  OPS@Warehouse.IO ", "StrongPass!2026", "Ops Lead", AppUser.Status.ACTIVE);

        assertEquals("ops@warehouse.io", saved.getEmail());
        assertNotEquals("StrongPass!2026", saved.getPasswordHash());
        assertTrue(hasher.verify("StrongPass!2026", saved.getPasswordHash()));
        assertFalse(hasher.verify("wrong-pass", saved.getPasswordHash()));

        when(userRepository.findByTenantIdAndEmail(tenantId, "ops@warehouse.io")).thenReturn(Optional.of(saved));
        AppUser authed = service.authenticate(tenantId, "ops@warehouse.io", "StrongPass!2026");
        assertEquals(saved.getId(), authed.getId());

        WosException badPass = assertThrows(WosException.class,
                () -> service.authenticate(tenantId, "ops@warehouse.io", "bad"));
        assertEquals(WosErrorCode.UNAUTHORIZED, badPass.getErrorCode());
    }

    @Test
    void blocksInactiveUserAuthentication() {
        UUID tenantId = UUID.randomUUID();
        AppUser invited = new AppUser(UUID.randomUUID(), tenantId, "new@wos.io", hasher.hash("StrongPass!2026"), "New User", AppUser.Status.INVITED);
        when(userRepository.findByTenantIdAndEmail(tenantId, "new@wos.io")).thenReturn(Optional.of(invited));

        UserService service = new UserService(userRepository, hasher, new TenantScopeGuard());
        WosException ex = assertThrows(WosException.class,
                () -> service.authenticate(tenantId, "new@wos.io", "StrongPass!2026"));
        assertEquals(WosErrorCode.FORBIDDEN, ex.getErrorCode());
    }
}
