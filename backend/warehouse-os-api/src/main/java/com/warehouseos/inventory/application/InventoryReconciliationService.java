package com.warehouseos.inventory.application;

import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.StockMovement;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Reconciles balance snapshots against the immutable stock movement ledger (WOS-INV-003 / BR-006).
 */
@Service
public class InventoryReconciliationService {

    public record ReconciliationResult(
            UUID balanceId,
            BigDecimal balanceOnHand,
            BigDecimal ledgerSum,
            BigDecimal drift,
            boolean balanced
    ) {}

    public ReconciliationResult reconcile(InventoryBalance balance, List<StockMovement> movements) {
        BigDecimal ledgerSum = movements.stream()
                .map(StockMovement::getQtyDelta)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(6, RoundingMode.HALF_UP);
        BigDecimal onHand = balance.getQtyOnHand().setScale(6, RoundingMode.HALF_UP);
        BigDecimal drift = onHand.subtract(ledgerSum).setScale(6, RoundingMode.HALF_UP);
        return new ReconciliationResult(balance.getId(), onHand, ledgerSum, drift, drift.signum() == 0);
    }
}
