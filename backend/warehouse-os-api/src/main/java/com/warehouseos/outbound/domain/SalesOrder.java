package com.warehouseos.outbound.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Outbound sales/dispatch order domain aggregate (WOS-OUT-001).
 */
public record SalesOrder(
        UUID id,
        UUID tenantId,
        UUID orgId,
        UUID warehouseId,
        UUID ownerAccountId,
        String orderNumber,
        Status status,
        List<Line> lines,
        Instant createdAt
) {
    public enum Status {
        DRAFT, CONFIRMED, PARTIALLY_ALLOCATED, ALLOCATED,
        PICKING, PICKED, PACKED, DISPATCHED, DELIVERED, CANCELLED
    }

    public record Line(UUID skuId, BigDecimal qtyOrdered, BigDecimal qtyAllocated) {}
}
