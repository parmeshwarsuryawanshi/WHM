package com.warehouseos.inbound.application;

import com.warehouseos.inbound.domain.PutawayTask;
import com.warehouseos.inventory.application.InventoryFacade;
import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.InventoryKey;
import com.warehouseos.inventory.domain.StockMovement;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PutawayService {

    private final InventoryFacade inventoryFacade;
    private final TenantScopeGuard scopeGuard;

    public PutawayService(InventoryFacade inventoryFacade, TenantScopeGuard scopeGuard) {
        this.inventoryFacade = inventoryFacade;
        this.scopeGuard = scopeGuard;
    }

    @Transactional
    public PutawayTask confirmPutaway(UUID idempotencyKey, PutawayTask task, BigDecimal confirmedQty) {
        UUID tenantId = scopeGuard.requireTenant().value();
        if (!tenantId.equals(task.tenantId())) {
            throw new WosException(WosErrorCode.TENANT_FORBIDDEN, "Cross-tenant putaway rejected.");
        }
        scopeGuard.assertWarehouseAccess(new WarehouseId(task.warehouseId()));
        scopeGuard.assertOwnerAccess(new OwnerAccountId(task.ownerAccountId()));
        if (confirmedQty == null || confirmedQty.signum() <= 0 || confirmedQty.compareTo(task.qty()) > 0) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "Invalid putaway confirmation quantity.");
        }

        InventoryKey sourceKey = new InventoryKey(
                tenantId, task.orgId(), task.warehouseId(), task.ownerAccountId(),
                task.sourceLocationId(), task.skuId(), task.lotId(), InventoryBalance.StockStatus.AVAILABLE);
        InventoryKey targetKey = new InventoryKey(
                tenantId, task.orgId(), task.warehouseId(), task.ownerAccountId(),
                task.targetLocationId(), task.skuId(), task.lotId(), InventoryBalance.StockStatus.AVAILABLE);

        // Paired balanced double-entry PUTAWAY movement (-source / +target)
        inventoryFacade.postMovements(new InventoryFacade.PostMovementsCommand(
                idempotencyKey,
                UUID.randomUUID(),
                StockMovement.MovementType.PUTAWAY,
                null,
                "PUTAWAY_TASK",
                task.id(),
                List.of(
                        new InventoryFacade.MovementLeg(sourceKey, confirmedQty.negate()),
                        new InventoryFacade.MovementLeg(targetKey, confirmedQty))));

        return new PutawayTask(
                task.id(), task.tenantId(), task.orgId(), task.warehouseId(), task.ownerAccountId(),
                task.receiptId(), task.skuId(), task.lotId(), task.sourceLocationId(), task.targetLocationId(),
                task.qty(), PutawayTask.Status.COMPLETED, task.createdAt() != null ? task.createdAt() : Instant.now());
    }
}
