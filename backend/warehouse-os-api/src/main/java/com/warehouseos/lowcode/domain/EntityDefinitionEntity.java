package com.warehouseos.lowcode.domain;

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
@Table(name = "entity_definitions")
public class EntityDefinitionEntity extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "app_id")
    private UUID appId;

    @Column(name = "api_name", nullable = false, length = 80)
    private String apiName;

    @Column(nullable = false, length = 120)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(name = "storage_kind", nullable = false, length = 24)
    private EntityDefinition.StorageKind storageKind;

    @Column(nullable = false)
    private int version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EntityDefinition.ConfigStatus status;

    @Column(name = "audit_enabled", nullable = false)
    private boolean auditEnabled;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected EntityDefinitionEntity() {}

    public EntityDefinitionEntity(UUID id, UUID tenantId, UUID appId, String apiName, String label,
                                  EntityDefinition.StorageKind storageKind, int version,
                                  EntityDefinition.ConfigStatus status, boolean auditEnabled) {
        super(tenantId);
        this.id = id;
        this.appId = appId;
        this.apiName = apiName;
        this.label = label;
        this.storageKind = storageKind;
        this.version = version;
        this.status = status;
        this.auditEnabled = auditEnabled;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getAppId() { return appId; }
    public String getApiName() { return apiName; }
    public String getLabel() { return label; }
    public EntityDefinition.StorageKind getStorageKind() { return storageKind; }
    public int getVersion() { return version; }
    public EntityDefinition.ConfigStatus getStatus() { return status; }
    public boolean isAuditEnabled() { return auditEnabled; }
    public Instant getCreatedAt() { return createdAt; }
}
