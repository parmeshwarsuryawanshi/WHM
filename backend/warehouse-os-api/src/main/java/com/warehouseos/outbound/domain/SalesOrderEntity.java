package com.warehouseos.outbound.domain;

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
@Table(name = "sales_orders")
public class SalesOrderEntity extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @Column(name = "order_number", nullable = false, length = 64)
    private String orderNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SalesOrder.Status status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected SalesOrderEntity() {}

    public SalesOrderEntity(UUID id, UUID tenantId, UUID orgId, UUID warehouseId, UUID ownerAccountId,
                            String orderNumber, SalesOrder.Status status) {
        super(tenantId);
        this.id = id;
        this.orgId = orgId;
        this.warehouseId = warehouseId;
        this.ownerAccountId = ownerAccountId;
        this.orderNumber = orderNumber;
        this.status = status == null ? SalesOrder.Status.DRAFT : status;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getWarehouseId() { return warehouseId; }
    public UUID getOwnerAccountId() { return ownerAccountId; }
    public String getOrderNumber() { return orderNumber; }
    public SalesOrder.Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
