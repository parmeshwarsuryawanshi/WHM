package com.warehouseos.quality.application;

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
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Quality Inspection disposition service moving QUARANTINE stock to AVAILABLE, DAMAGED, or QUARANTINE (WOS-INB-002).
 */
@Service
public class QualityInspectionService {

    public enum Disposition { PASS, FAIL, REWORK }

    public record InspectionCommand(
            UUID idempotencyKey,
            UUID orgId,
            UUID warehouseId,
            UUID ownerAccountId,
            UUID locationId,
            UUID skuId,
            UUID lotId,
            BigDecimal qty,
            Disposition disposition,
            String notes
    ) {}

    private final InventoryFacade inventoryFacade;
    private final TenantScopeGuard scopeGuard;

    public QualityInspectionService(InventoryFacade inventoryFacade, TenantScopeGuard scopeGuard) {
        this.inventoryFacade = inventoryFacade;
        this.scopeGuard = scopeGuard;
    }

    @Transactional
    public InventoryBalance.StockStatus recordDisposition(InspectionCommand cmd) {
        UUID tenantId = scopeGuard.requireTenant().value();
        scopeGuard.assertWarehouseAccess(new WarehouseId(cmd.warehouseId()));
        scopeGuard.assertOwnerAccess(new OwnerAccountId(cmd.ownerAccountId()));
        if (cmd.qty() == null || cmd.qty().signum() <= 0) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "Inspection quantity must be positive.");
        }

        InventoryBalance.StockStatus targetStatus = switch (cmd.disposition()) {
            case PASS -> InventoryBalance.StockStatus.AVAILABLE;
            case FAIL -> InventoryBalance.StockStatus.DAMAGED;
            case REWORK -> InventoryBalance.StockStatus.QUARANTINE;
        };

        if (targetStatus != InventoryBalance.StockStatus.QUARANTINE) {
            InventoryKey fromQ = new InventoryKey(tenantId, cmd.orgId(), cmd.warehouseId(), cmd.ownerAccountId(),
                    cmd.locationId(), cmd.skuId(), cmd.lotId(), InventoryBalance.StockStatus.QUARANTINE);
            InventoryKey toTarget = new InventoryKey(tenantId, cmd.orgId(), cmd.warehouseId(), cmd.ownerAccountId(),
                    cmd.locationId(), cmd.skuId(), cmd.lotId(), targetStatus);
            inventoryFacade.postMovements(new InventoryFacade.PostMovementsCommand(
                    cmd.idempotencyKey(),
                    UUID.randomUUID(),
                    StockMovement.MovementType.TRANSFER,
                    "QC_" + cmd.disposition().name(),
                    "QC_INSPECTION",
                    UUID.randomUUID(),
                    List.of(
                            new InventoryFacade.MovementLeg(fromQ, cmd.qty().negate()),
                            new InventoryFacade.MovementLeg(toTarget, cmd.qty()))));
        }
        return targetStatus;
    }
}
