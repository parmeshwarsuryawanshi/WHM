package com.warehouseos.packing.domain;

import com.warehouseos.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "packing_records")
public class PackingRecordEntity extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @Column(name = "sales_order_id", nullable = false)
    private UUID salesOrderId;

    @Column(name = "carton_code", nullable = false, length = 64)
    private String cartonCode;

    @Column(name = "weight_kg", precision = 18, scale = 6)
    private BigDecimal weightKg;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PackingRecordEntity() {}

    public PackingRecordEntity(UUID id, UUID tenantId, UUID warehouseId, UUID ownerAccountId,
                               UUID salesOrderId, String cartonCode, BigDecimal weightKg) {
        super(tenantId);
        this.id = id;
        this.warehouseId = warehouseId;
        this.ownerAccountId = ownerAccountId;
        this.salesOrderId = salesOrderId;
        this.cartonCode = cartonCode;
        this.weightKg = weightKg;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getWarehouseId() { return warehouseId; }
    public UUID getOwnerAccountId() { return ownerAccountId; }
    public UUID getSalesOrderId() { return salesOrderId; }
    public String getCartonCode() { return cartonCode; }
    public BigDecimal getWeightKg() { return weightKg; }
    public Instant getCreatedAt() { return createdAt; }
}
