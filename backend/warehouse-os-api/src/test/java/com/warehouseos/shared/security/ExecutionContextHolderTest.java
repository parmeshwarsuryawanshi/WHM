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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExecutionContextHolderTest {

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void requireThrowsWhenContextMissing() {
        WosException ex = assertThrows(WosException.class, ExecutionContextHolder::require);
        assertEquals(WosErrorCode.TENANT_FORBIDDEN, ex.getErrorCode());
    }

    @Test
    void enforcesTenantOrgWarehouseAnd3plOwnerScopes() {
        TenantId tenantId = new TenantId(UUID.randomUUID());
        OrgId orgId = new OrgId(UUID.randomUUID());
        WarehouseId whId = new WarehouseId(UUID.randomUUID());
        OwnerAccountId ownerA = new OwnerAccountId(UUID.randomUUID());
        OwnerAccountId ownerB = new OwnerAccountId(UUID.randomUUID());

        ExecutionContext ctx = new ExecutionContext(
                tenantId,
                UUID.randomUUID(),
                Set.of(orgId),
                Set.of(whId),
                Set.of(ownerA),
                Set.of("inventory:read"),
                "corr-1",
                "WEB"
        );
        ExecutionContextHolder.set(ctx);

        assertEquals(tenantId, ExecutionContextHolder.requireTenantId());
        assertTrue(ctx.canAccessOwner(ownerA));
        assertFalse(ctx.canAccessOwner(ownerB), "3PL owner isolation must block unauthorized client owner");
        assertTrue(ctx.hasPermission("inventory:read"));
        assertFalse(ctx.hasPermission("inventory:adjust"));

        ExecutionContextHolder.clear();
        assertTrue(ExecutionContextHolder.getOptional().isEmpty());
    }
}
