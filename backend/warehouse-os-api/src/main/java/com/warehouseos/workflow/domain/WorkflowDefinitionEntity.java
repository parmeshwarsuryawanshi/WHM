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
@Table(name = "workflow_definitions")
public class WorkflowDefinitionEntity extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "api_name", nullable = false, length = 80)
    private String apiName;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "trigger_evt", nullable = false, length = 120)
    private String triggerEvent;

    @Column(nullable = false)
    private int version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private WorkflowDefinition.Status status;

    @Column(name = "dag_json", nullable = false, columnDefinition = "jsonb")
    private String dagJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected WorkflowDefinitionEntity() {}

    public WorkflowDefinitionEntity(UUID id, UUID tenantId, String apiName, String name,
                                    String triggerEvent, int version,
                                    WorkflowDefinition.Status status, String dagJson) {
        super(tenantId);
        this.id = id;
        this.apiName = apiName;
        this.name = name;
        this.triggerEvent = triggerEvent;
        this.version = version;
        this.status = status;
        this.dagJson = dagJson;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getApiName() { return apiName; }
    public String getName() { return name; }
    public String getTriggerEvent() { return triggerEvent; }
    public int getVersion() { return version; }
    public WorkflowDefinition.Status getStatus() { return status; }
    public String getDagJson() { return dagJson; }
    public Instant getCreatedAt() { return createdAt; }
}
