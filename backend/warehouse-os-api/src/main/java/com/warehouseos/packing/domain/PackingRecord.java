package com.warehouseos.packing.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Packed carton record with shipping label reference (WOS-PACK-001).
 */
public record PackingRecord(
        UUID id,
        UUID tenantId,
        UUID warehouseId,
        UUID ownerAccountId,
        UUID salesOrderId,
        String cartonCode,
        BigDecimal weightKg,
        String labelReference,
        Instant packedAt
) {}
