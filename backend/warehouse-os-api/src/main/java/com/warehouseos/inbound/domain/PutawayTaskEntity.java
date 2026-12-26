package com.warehouseos.inbound.domain;

import com.warehouseos.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "putaway_tasks")
public class PutawayTaskEntity extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @Column(name = "receipt_id")
    private UUID receiptId;

    @Column(name = "sku_id", nullable = false)
    private UUID skuId;

    @Column(name = "source_location_id", nullable = false)
    private UUID sourceLocationId;

    @Column(name = "target_location_id", nullable = false)
    private UUID targetLocationId;

    @Column(nullable = false, precision = 18, scale = 6)
    private BigDecimal qty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private PutawayTask.Status status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PutawayTaskEntity() {}

    public PutawayTaskEntity(UUID id, UUID tenantId, UUID warehouseId, UUID ownerAccountId,
                             UUID receiptId, UUID skuId, UUID sourceLocationId, UUID targetLocationId,
                             BigDecimal qty, PutawayTask.Status status) {
        super(tenantId);
        this.id = id;
        this.warehouseId = warehouseId;
        this.ownerAccountId = ownerAccountId;
        this.receiptId = receiptId;
        this.skuId = skuId;
        this.sourceLocationId = sourceLocationId;
        this.targetLocationId = targetLocationId;
        this.qty = qty;
        this.status = status;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getWarehouseId() { return warehouseId; }
    public UUID getOwnerAccountId() { return ownerAccountId; }
    public UUID getReceiptId() { return receiptId; }
    public UUID getSkuId() { return skuId; }
    public UUID getSourceLocationId() { return sourceLocationId; }
    public UUID getTargetLocationId() { return targetLocationId; }
    public BigDecimal getQty() { return qty; }
    public PutawayTask.Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
