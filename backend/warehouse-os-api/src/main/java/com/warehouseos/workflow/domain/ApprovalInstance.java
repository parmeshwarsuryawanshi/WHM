package com.warehouseos.workflow.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Approval instance linked to a specific immutable workflow_version_id (WOS-WFL-002).
 */
public record ApprovalInstance(
        UUID id,
        UUID tenantId,
        UUID workflowInstanceId,
        UUID workflowVersionId,
        String approverRole,
        Status status,
        UUID decidedBy,
        String comment,
        Instant decidedAt
) {
    public enum Status { PENDING, APPROVED, REJECTED }
}
