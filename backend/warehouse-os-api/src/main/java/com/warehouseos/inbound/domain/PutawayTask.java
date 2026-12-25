package com.warehouseos.inbound.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Directed Putaway task aggregate (WOS-INB-002).
 */
public record PutawayTask(
        UUID id,
        UUID tenantId,
        UUID orgId,
        UUID warehouseId,
        UUID ownerAccountId,
        UUID receiptId,
        UUID skuId,
        UUID lotId,
        UUID sourceLocationId,
        UUID targetLocationId,
        BigDecimal qty,
        Status status,
        Instant createdAt
) {
    public enum Status { OPEN, IN_PROGRESS, COMPLETED, CANCELLED }
}
