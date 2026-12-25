package com.warehouseos.shipping.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Outbound shipment lifecycle aggregate (WOS-SHIP-001).
 */
public record Shipment(
        UUID id,
        UUID tenantId,
        UUID orgId,
        UUID warehouseId,
        UUID ownerAccountId,
        UUID salesOrderId,
        String shipmentNumber,
        String carrierCode,
        String trackingNumber,
        Status status,
        Instant dispatchedAt,
        String podReference
) {
    public enum Status { READY, DISPATCHED, DELIVERED, RETURNED }
}
