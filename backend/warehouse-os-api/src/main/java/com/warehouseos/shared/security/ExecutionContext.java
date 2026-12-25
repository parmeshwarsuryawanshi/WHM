package com.warehouseos.shared.security;

import com.warehouseos.shared.domain.DomainPrimitives.OrgId;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import java.util.Set;
import java.util.UUID;

/**
 * Verified execution context propagated across HTTP requests, async jobs, and exports (WOS-TEN-002).
 */
public record ExecutionContext(
        TenantId tenantId,
        UUID userId,
        Set<OrgId> allowedOrgs,
        Set<WarehouseId> allowedWarehouses,
        Set<OwnerAccountId> allowedOwners,
        Set<String> permissions,
        String correlationId,
        String source
) {
    public boolean hasPermission(String permissionCode) {
        return permissions != null && permissions.contains(permissionCode);
    }

    public boolean canAccessOrg(OrgId orgId) {
        return allowedOrgs != null && allowedOrgs.contains(orgId);
    }

    public boolean canAccessWarehouse(WarehouseId warehouseId) {
        return allowedWarehouses != null && allowedWarehouses.contains(warehouseId);
    }

    public boolean canAccessOwner(OwnerAccountId ownerAccountId) {
        return allowedOwners != null && allowedOwners.contains(ownerAccountId);
    }
}
