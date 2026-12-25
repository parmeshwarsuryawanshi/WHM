package com.warehouseos.packing.application;

import com.warehouseos.packing.domain.PackingRecord;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PackingService {

    private final TenantScopeGuard scopeGuard;

    public PackingService(TenantScopeGuard scopeGuard) {
        this.scopeGuard = scopeGuard;
    }

    public PackingRecord packCarton(
            UUID warehouseId,
            UUID ownerAccountId,
            UUID salesOrderId,
            String cartonCode,
            BigDecimal weightKg) {
        UUID tenantId = scopeGuard.requireTenant().value();
        scopeGuard.assertWarehouseAccess(new WarehouseId(warehouseId));
        scopeGuard.assertOwnerAccess(new OwnerAccountId(ownerAccountId));

        if (cartonCode == null || cartonCode.isBlank()) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "Carton code is required.");
        }
        if (weightKg == null || weightKg.signum() <= 0) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "Carton weight must be positive.");
        }
        String normalized = cartonCode.trim().toUpperCase();
        String labelRef = "LBL-" + normalized;
        return new PackingRecord(
                UUID.randomUUID(), tenantId, warehouseId, ownerAccountId,
                salesOrderId, normalized, weightKg, labelRef, Instant.now());
    }
}
