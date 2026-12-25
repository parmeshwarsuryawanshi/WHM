package com.warehouseos.inventory.application;

import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.InventoryKey;
import com.warehouseos.inventory.domain.StockMovement;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Public facade for inventory queries and atomic ledger posting (WOS-ARC-002).
 * Other modules MUST call this interface — never inject inventory repositories directly.
 */
public interface InventoryFacade {

    record MovementLeg(InventoryKey key, BigDecimal qtyDelta) {}

    record PostMovementsCommand(
            UUID idempotencyKey,
            UUID transactionRefId,
            StockMovement.MovementType movementType,
            String reasonCode,
            String referenceType,
            UUID referenceId,
            List<MovementLeg> legs
    ) {}

    List<InventoryBalance> getBalances(UUID warehouseId, UUID ownerAccountId);

    List<StockMovement> postMovements(PostMovementsCommand command);

    InventoryBalance reserveStock(InventoryKey key, BigDecimal qty);

    InventoryBalance releaseReservation(InventoryKey key, BigDecimal qty);
}
