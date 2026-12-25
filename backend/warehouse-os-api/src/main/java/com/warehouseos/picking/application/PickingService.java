package com.warehouseos.picking.application;

import com.warehouseos.inventory.application.InventoryFacade;
import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.InventoryKey;
import com.warehouseos.inventory.domain.StockMovement;
import com.warehouseos.picking.domain.PickTask;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PickingService {

    private final InventoryFacade inventoryFacade;
    private final TenantScopeGuard scopeGuard;

    public PickingService(InventoryFacade inventoryFacade, TenantScopeGuard scopeGuard) {
        this.inventoryFacade = inventoryFacade;
        this.scopeGuard = scopeGuard;
    }

    @Transactional
    public PickTask confirmPick(
            UUID idempotencyKey,
            PickTask task,
            String scannedLocationBarcode,
            String scannedSkuBarcode,
            BigDecimal qtyPicked,
            String shortPickReason) {
        UUID tenantId = scopeGuard.requireTenant().value();
        if (!tenantId.equals(task.tenantId())) {
            throw new WosException(WosErrorCode.TENANT_FORBIDDEN, "Cross-tenant pick rejected.");
        }
        scopeGuard.assertWarehouseAccess(new WarehouseId(task.warehouseId()));
        scopeGuard.assertOwnerAccess(new OwnerAccountId(task.ownerAccountId()));

        if (!task.locationBarcode().equalsIgnoreCase(scannedLocationBarcode)) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "Scanned location barcode does not match task bin.");
        }
        if (!task.skuBarcode().equalsIgnoreCase(scannedSkuBarcode)) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "Scanned SKU barcode does not match task SKU.");
        }
        if (qtyPicked == null || qtyPicked.signum() < 0 || qtyPicked.compareTo(task.qtyToPick()) > 0) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "Invalid picked quantity.");
        }

        boolean isShort = qtyPicked.compareTo(task.qtyToPick()) < 0;
        if (isShort && (shortPickReason == null || shortPickReason.isBlank())) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "Short-pick reason is required when picked < expected.");
        }

        InventoryKey key = new InventoryKey(
                tenantId, task.orgId(), task.warehouseId(), task.ownerAccountId(),
                task.locationId(), task.skuId(), task.lotId(), InventoryBalance.StockStatus.AVAILABLE);

        // Release reserved qty for picked amount, then post immutable -qty PICK movement
        if (qtyPicked.signum() > 0) {
            inventoryFacade.releaseReservation(key, qtyPicked);
            inventoryFacade.postMovements(new InventoryFacade.PostMovementsCommand(
                    idempotencyKey,
                    UUID.randomUUID(),
                    StockMovement.MovementType.PICK,
                    isShort ? shortPickReason : null,
                    "PICK_TASK",
                    task.id(),
                    List.of(new InventoryFacade.MovementLeg(key, qtyPicked.negate()))));
        }

        return new PickTask(
                task.id(), task.tenantId(), task.orgId(), task.warehouseId(), task.ownerAccountId(),
                task.salesOrderId(), task.locationId(), task.locationBarcode(), task.skuId(), task.skuBarcode(),
                task.lotId(), task.mode(), task.qtyToPick(), qtyPicked,
                isShort ? PickTask.Status.SHORT_PICK : PickTask.Status.COMPLETED,
                isShort ? shortPickReason : null);
    }
}
