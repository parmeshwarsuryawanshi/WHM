package com.warehouseos.picking.domain;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Picking task aggregate supporting SINGLE, BATCH, and WAVE modes (WOS-PICK-001).
 */
public record PickTask(
        UUID id,
        UUID tenantId,
        UUID orgId,
        UUID warehouseId,
        UUID ownerAccountId,
        UUID salesOrderId,
        UUID locationId,
        String locationBarcode,
        UUID skuId,
        String skuBarcode,
        UUID lotId,
        PickMode mode,
        BigDecimal qtyToPick,
        BigDecimal qtyPicked,
        Status status,
        String shortPickReason
) {
    public enum PickMode { SINGLE, BATCH, WAVE }
    public enum Status { OPEN, IN_PROGRESS, SHORT_PICK, COMPLETED, CANCELLED }
}
