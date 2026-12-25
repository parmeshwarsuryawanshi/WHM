package com.warehouseos.outbound.domain;

import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.InventoryKey;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.UUID;

/**
 * Allocation strategy definitions (FIFO, FEFO, LIFO) — WOS-OUT-001.
 */
public enum AllocationPolicy {
    FIFO, FEFO, LIFO;

    public record Candidate(
            InventoryKey key,
            BigDecimal qtyAvailable,
            LocalDate expiryDate,
            long receiptSequence
    ) {}

    public record AllocationLine(InventoryKey key, BigDecimal qtyAllocated) {}

    public Comparator<Candidate> comparator() {
        return switch (this) {
            case FEFO -> Comparator
                    .comparing(Candidate::expiryDate, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparingLong(Candidate::receiptSequence);
            case FIFO -> Comparator.comparingLong(Candidate::receiptSequence);
            case LIFO -> Comparator.comparingLong(Candidate::receiptSequence).reversed();
        };
    }

    public static boolean isEligible(Candidate c) {
        return c.key().stockStatus() == InventoryBalance.StockStatus.AVAILABLE
                && c.qtyAvailable() != null
                && c.qtyAvailable().signum() > 0;
    }

    public static UUID ownerOf(Candidate c) {
        return c.key().ownerAccountId();
    }
}
