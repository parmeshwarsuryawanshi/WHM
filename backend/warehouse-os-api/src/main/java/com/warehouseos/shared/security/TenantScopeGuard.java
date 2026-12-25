package com.warehouseos.shared.security;

import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OrgId;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import org.springframework.stereotype.Component;

/**
 * Centralized defense-in-depth scope verifier for tenant, org, warehouse, and 3PL owner isolation (WOS-TEN-003).
 */
@Component
public class TenantScopeGuard {

    public TenantId requireTenant() {
        return ExecutionContextHolder.requireTenantId();
    }

    public void assertTenantAccess(TenantId targetTenantId) {
        TenantId current = requireTenant();
        if (!current.equals(targetTenantId)) {
            throw new WosException(WosErrorCode.TENANT_FORBIDDEN, "Cross-tenant access denied.");
        }
    }

    public void assertOrgAccess(OrgId orgId) {
        ExecutionContext ctx = ExecutionContextHolder.require();
        if (!ctx.canAccessOrg(orgId)) {
            throw new WosException(WosErrorCode.FORBIDDEN, "Organization access denied: " + orgId.value());
        }
    }

    public void assertWarehouseAccess(WarehouseId warehouseId) {
        ExecutionContext ctx = ExecutionContextHolder.require();
        if (!ctx.canAccessWarehouse(warehouseId)) {
            throw new WosException(WosErrorCode.FORBIDDEN, "Warehouse access denied: " + warehouseId.value());
        }
    }

    public void assertOwnerAccess(OwnerAccountId ownerAccountId) {
        ExecutionContext ctx = ExecutionContextHolder.require();
        if (!ctx.canAccessOwner(ownerAccountId)) {
            throw new WosException(WosErrorCode.FORBIDDEN, "3PL inventory owner access denied: " + ownerAccountId.value());
        }
    }
}
