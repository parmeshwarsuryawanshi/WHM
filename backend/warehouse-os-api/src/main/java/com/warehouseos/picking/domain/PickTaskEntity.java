package com.warehouseos.picking.domain;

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
@Table(name = "pick_tasks")
public class PickTaskEntity extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @Column(name = "sales_order_id", nullable = false)
    private UUID salesOrderId;

    @Column(name = "location_id", nullable = false)
    private UUID locationId;

    @Column(name = "sku_id", nullable = false)
    private UUID skuId;

    @Column(name = "qty_to_pick", nullable = false, precision = 18, scale = 6)
    private BigDecimal qtyToPick;

    @Column(name = "qty_picked", nullable = false, precision = 18, scale = 6)
    private BigDecimal qtyPicked;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private PickTask.Status status;

    @Column(name = "short_pick_reason", length = 120)
    private String shortPickReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PickTaskEntity() {}

    public PickTaskEntity(UUID id, UUID tenantId, UUID warehouseId, UUID ownerAccountId,
                          UUID salesOrderId, UUID locationId, UUID skuId,
                          BigDecimal qtyToPick, BigDecimal qtyPicked,
                          PickTask.Status status, String shortPickReason) {
        super(tenantId);
        this.id = id;
        this.warehouseId = warehouseId;
        this.ownerAccountId = ownerAccountId;
        this.salesOrderId = salesOrderId;
        this.locationId = locationId;
        this.skuId = skuId;
        this.qtyToPick = qtyToPick;
        this.qtyPicked = qtyPicked;
        this.status = status;
        this.shortPickReason = shortPickReason;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getWarehouseId() { return warehouseId; }
    public UUID getOwnerAccountId() { return ownerAccountId; }
    public UUID getSalesOrderId() { return salesOrderId; }
    public UUID getLocationId() { return locationId; }
    public UUID getSkuId() { return skuId; }
    public BigDecimal getQtyToPick() { return qtyToPick; }
    public BigDecimal getQtyPicked() { return qtyPicked; }
    public PickTask.Status getStatus() { return status; }
    public String getShortPickReason() { return shortPickReason; }
    public Instant getCreatedAt() { return createdAt; }
}
