package com.warehouseos.audit.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable append-only audit trail event (WOS-ANA-001 / BR-001).
 */
public record AuditEvent(
        UUID id,
        UUID tenantId,
        UUID actorId,
        String action,
        String entityType,
        UUID entityId,
        String beforeJson,
        String afterJson,
        String correlationId,
        Instant occurredAt
) {}
