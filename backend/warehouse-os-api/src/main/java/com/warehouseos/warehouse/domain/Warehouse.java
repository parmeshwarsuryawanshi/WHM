package com.warehouseos.warehouse.domain;

import com.warehouseos.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "warehouses")
public class Warehouse extends TenantScopedEntity {

    public enum WarehouseType { GENERAL, RM, FG, QUARANTINE, RETURNS, THREE_PL }
    public enum Status { ACTIVE, INACTIVE }

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(nullable = false, length = 32)
    private String code;

    @Column(nullable = false, length = 160)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "warehouse_type", nullable = false, length = 24)
    private WarehouseType warehouseType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private Status status;

    @Version
    private int version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Warehouse() {}

    public Warehouse(UUID id, UUID tenantId, UUID orgId, String code, String name, WarehouseType warehouseType) {
        super(tenantId);
        this.id = id;
        this.orgId = orgId;
        this.code = code;
        this.name = name;
        this.warehouseType = warehouseType == null ? WarehouseType.GENERAL : warehouseType;
        this.status = Status.ACTIVE;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public UUID getId() { return id; }
    public UUID getOrgId() { return orgId; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public WarehouseType getWarehouseType() { return warehouseType; }
    public Status getStatus() { return status; }
    public int getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
