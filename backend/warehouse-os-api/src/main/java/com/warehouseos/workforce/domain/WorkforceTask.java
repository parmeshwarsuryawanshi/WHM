package com.warehouseos.workforce.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Warehouse workforce task assignment aggregate (WOS-WRK-001).
 */
public record WorkforceTask(
        UUID id,
        UUID tenantId,
        UUID warehouseId,
        String taskType,
        UUID referenceId,
        UUID assignedUserId,
        BigDecimal units,
        Status status,
        Instant assignedAt,
        Instant completedAt
) {
    public enum Status { QUEUED, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED }
}
