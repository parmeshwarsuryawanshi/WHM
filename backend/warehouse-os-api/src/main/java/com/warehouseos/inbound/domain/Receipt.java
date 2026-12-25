package com.warehouseos.inbound.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Goods Receipt Note (GRN) domain aggregate (WOS-INB-001).
 */
public record Receipt(
        UUID id,
        UUID tenantId,
        UUID orgId,
        UUID warehouseId,
        UUID ownerAccountId,
        UUID purchaseOrderId,
        String receiptNumber,
        Status status,
        boolean hasDiscrepancy,
        List<ReceiptLine> lines,
        Instant createdAt
) {
    public enum Status { DRAFT, PARTIALLY_RECEIVED, POSTED, CANCELLED }

    public record ReceiptLine(
            UUID skuId,
            UUID dockLocationId,
            UUID lotId,
            BigDecimal qtyExpected,
            BigDecimal qtyReceived,
            BigDecimal qtyDamaged
    ) {
        public BigDecimal qtyAccepted() {
            return qtyReceived.subtract(qtyDamaged);
        }

        public boolean hasDiscrepancy() {
            return qtyDamaged.signum() > 0 || qtyReceived.compareTo(qtyExpected) != 0;
        }
    }
}
