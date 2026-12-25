package com.warehouseos.inbound.application;

import com.warehouseos.inbound.domain.Receipt;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Posts Goods Receipt Notes (GRN) atomically through InventoryFacade (never touches inventory repos directly).
 */
@Service
public class ReceiptService {

    private final InventoryFacade inventoryFacade;
    private final TenantScopeGuard scopeGuard;

    public ReceiptService(InventoryFacade inventoryFacade, TenantScopeGuard scopeGuard) {
        this.inventoryFacade = inventoryFacade;
        this.scopeGuard = scopeGuard;
    }

    public record ReceiveGoodsCommand(
            UUID idempotencyKey,
            UUID orgId,
            UUID warehouseId,
            UUID ownerAccountId,
            UUID purchaseOrderId,
            String receiptNumber,
            List<Receipt.ReceiptLine> lines
    ) {}

    @Transactional
    public Receipt receiveGoods(ReceiveGoodsCommand cmd) {
        UUID tenantId = scopeGuard.requireTenant().value();
        scopeGuard.assertWarehouseAccess(new WarehouseId(cmd.warehouseId()));
        scopeGuard.assertOwnerAccess(new OwnerAccountId(cmd.ownerAccountId()));

        if (cmd.lines() == null || cmd.lines().isEmpty()) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "GRN must contain at least one line.");
        }

        UUID receiptId = UUID.randomUUID();
        boolean anyDiscrepancy = false;
        boolean allExpectedReceived = true;
        List<InventoryFacade.MovementLeg> legs = new ArrayList<>();

        for (Receipt.ReceiptLine line : cmd.lines()) {
            if (line.qtyReceived().signum() < 0 || line.qtyDamaged().signum() < 0
                    || line.qtyDamaged().compareTo(line.qtyReceived()) > 0) {
                throw new WosException(WosErrorCode.VALIDATION_FAILED, "Invalid received/damaged quantities.");
            }
            if (line.hasDiscrepancy()) {
                anyDiscrepancy = true;
            }
            if (line.qtyReceived().compareTo(line.qtyExpected()) < 0) {
                allExpectedReceived = false;
            }
            BigDecimal accepted = line.qtyAccepted();
            if (accepted.signum() > 0) {
                legs.add(new InventoryFacade.MovementLeg(
                        new InventoryKey(tenantId, cmd.orgId(), cmd.warehouseId(), cmd.ownerAccountId(),
                                line.dockLocationId(), line.skuId(), line.lotId(), InventoryBalance.StockStatus.AVAILABLE),
                        accepted));
            }
            if (line.qtyDamaged().signum() > 0) {
                legs.add(new InventoryFacade.MovementLeg(
                        new InventoryKey(tenantId, cmd.orgId(), cmd.warehouseId(), cmd.ownerAccountId(),
                                line.dockLocationId(), line.skuId(), line.lotId(), InventoryBalance.StockStatus.DAMAGED),
                        line.qtyDamaged()));
            }
        }

        if (!legs.isEmpty()) {
            inventoryFacade.postMovements(new InventoryFacade.PostMovementsCommand(
                    cmd.idempotencyKey(),
                    UUID.randomUUID(),
                    StockMovement.MovementType.RECEIPT,
                    anyDiscrepancy ? "GRN_DISCREPANCY" : null,
                    "RECEIPT",
                    receiptId,
                    legs));
        }

        Receipt.Status status = allExpectedReceived ? Receipt.Status.POSTED : Receipt.Status.PARTIALLY_RECEIVED;
        return new Receipt(
                receiptId, tenantId, cmd.orgId(), cmd.warehouseId(), cmd.ownerAccountId(),
                cmd.purchaseOrderId(), cmd.receiptNumber(), status, anyDiscrepancy, cmd.lines(), Instant.now());
    }
}
