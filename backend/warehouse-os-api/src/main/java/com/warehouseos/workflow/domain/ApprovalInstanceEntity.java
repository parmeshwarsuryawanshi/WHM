package com.warehouseos.workflow.domain;

import com.warehouseos.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "approval_instances")
public class ApprovalInstanceEntity extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workflow_instance_id", nullable = false)
    private UUID workflowInstanceId;

    @Column(name = "approver_role", nullable = false, length = 80)
    private String approverRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private ApprovalInstance.Status status;

    @Column(name = "decided_by")
    private UUID decidedBy;

    @Column(length = 500)
    private String comment;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ApprovalInstanceEntity() {}

    public ApprovalInstanceEntity(UUID id, UUID tenantId, UUID workflowInstanceId,
                                  String approverRole, ApprovalInstance.Status status) {
        super(tenantId);
        this.id = id;
        this.workflowInstanceId = workflowInstanceId;
        this.approverRole = approverRole;
        this.status = status;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getWorkflowInstanceId() { return workflowInstanceId; }
    public String getApproverRole() { return approverRole; }
    public ApprovalInstance.Status getStatus() { return status; }
    public UUID getDecidedBy() { return decidedBy; }
    public String getComment() { return comment; }
    public Instant getDecidedAt() { return decidedAt; }
    public Instant getCreatedAt() { return createdAt; }
}
