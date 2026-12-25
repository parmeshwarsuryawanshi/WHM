package com.warehouseos.workflow.application;

import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.security.TenantScopeGuard;
import com.warehouseos.workflow.domain.ApprovalInstance;
import com.warehouseos.workflow.domain.WorkflowDefinition;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Deterministic workflow evaluation & multi-level approval engine (WOS-WFL-001 & WOS-WFL-002).
 */
@Service
public class WorkflowEngineService {

    public enum InstanceStatus { RUNNING, WAITING_APPROVAL, COMPLETED, REJECTED, FAILED }

    public record ExecutionOutcome(
            UUID workflowInstanceId,
            UUID workflowVersionId,
            InstanceStatus status,
            ApprovalInstance approval,
            Instant evaluatedAt
    ) {}

    private final TenantScopeGuard scopeGuard;

    public WorkflowEngineService(TenantScopeGuard scopeGuard) {
        this.scopeGuard = scopeGuard;
    }

    public ExecutionOutcome evaluate(WorkflowDefinition def, String eventType, BigDecimal quantity) {
        UUID tenantId = scopeGuard.requireTenant().value();
        if (!tenantId.equals(def.tenantId())) {
            throw new WosException(WosErrorCode.TENANT_FORBIDDEN, "Cross-tenant workflow execution blocked.");
        }
        if (def.status() != WorkflowDefinition.Status.PUBLISHED) {
            throw new WosException(WosErrorCode.WORKFLOW_CONFLICT, "Only PUBLISHED workflows may execute.");
        }
        if (!def.triggerEvent().equals(eventType)) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "Event does not match workflow trigger.");
        }

        UUID instanceId = UUID.randomUUID();
        boolean needsApproval = def.approvalThresholdQty() != null
                && quantity != null
                && quantity.abs().compareTo(def.approvalThresholdQty()) > 0;

        if (needsApproval) {
            ApprovalInstance approval = new ApprovalInstance(
                    UUID.randomUUID(), tenantId, instanceId, def.id(),
                    def.approverRole(), ApprovalInstance.Status.PENDING, null, null, null);
            return new ExecutionOutcome(instanceId, def.id(), InstanceStatus.WAITING_APPROVAL, approval, Instant.now());
        }
        return new ExecutionOutcome(instanceId, def.id(), InstanceStatus.COMPLETED, null, Instant.now());
    }

    public ApprovalInstance decide(ApprovalInstance approval, boolean approve, String comment) {
        UUID tenantId = scopeGuard.requireTenant().value();
        if (!tenantId.equals(approval.tenantId())) {
            throw new WosException(WosErrorCode.TENANT_FORBIDDEN, "Cross-tenant approval blocked.");
        }
        if (approval.status() != ApprovalInstance.Status.PENDING) {
            throw new WosException(WosErrorCode.WORKFLOW_CONFLICT, "Approval already decided.");
        }
        UUID actor = com.warehouseos.shared.security.ExecutionContextHolder.require().userId();
        return new ApprovalInstance(
                approval.id(), approval.tenantId(), approval.workflowInstanceId(), approval.workflowVersionId(),
                approval.approverRole(),
                approve ? ApprovalInstance.Status.APPROVED : ApprovalInstance.Status.REJECTED,
                actor, comment, Instant.now());
    }
}
