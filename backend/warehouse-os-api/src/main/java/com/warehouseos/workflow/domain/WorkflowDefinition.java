package com.warehouseos.workflow.domain;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Immutable published workflow DAG definition (WOS-WFL-001 / BR-014).
 */
public record WorkflowDefinition(
        UUID id,
        UUID tenantId,
        String apiName,
        String triggerEvent,
        int version,
        Status status,
        BigDecimal approvalThresholdQty,
        String approverRole
) {
    public enum Status { DRAFT, VALIDATING, TESTING, PUBLISHED, SUPERSEDED, ROLLED_BACK }

    public WorkflowDefinition publish() {
        if (status != Status.TESTING) {
            throw new IllegalStateException("Only TESTING workflow versions can be published.");
        }
        return new WorkflowDefinition(id, tenantId, apiName, triggerEvent, version, Status.PUBLISHED, approvalThresholdQty, approverRole);
    }
}
