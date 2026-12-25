package com.warehouseos.shared.security;

import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OrgId;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TenantScopeGuardTest {

    private final TenantScopeGuard guard = new TenantScopeGuard();

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void blocksCrossTenantAndUnauthorized3plOwner() {
        TenantId tA = new TenantId(UUID.randomUUID());
        TenantId tB = new TenantId(UUID.randomUUID());
        OrgId orgA = new OrgId(UUID.randomUUID());
        WarehouseId whA = new WarehouseId(UUID.randomUUID());
        OwnerAccountId ownerA = new OwnerAccountId(UUID.randomUUID());
        OwnerAccountId ownerB = new OwnerAccountId(UUID.randomUUID());

        ExecutionContextHolder.set(new ExecutionContext(
                tA, UUID.randomUUID(), Set.of(orgA), Set.of(whA), Set.of(ownerA), Set.of(), "c1", "WEB"));

        assertDoesNotThrow(() -> guard.assertTenantAccess(tA));
        assertDoesNotThrow(() -> guard.assertOwnerAccess(ownerA));

        WosException crossTenant = assertThrows(WosException.class, () -> guard.assertTenantAccess(tB));
        assertEquals(WosErrorCode.TENANT_FORBIDDEN, crossTenant.getErrorCode());

        WosException crossOwner = assertThrows(WosException.class, () -> guard.assertOwnerAccess(ownerB));
        assertEquals(WosErrorCode.FORBIDDEN, crossOwner.getErrorCode());
    }
}
