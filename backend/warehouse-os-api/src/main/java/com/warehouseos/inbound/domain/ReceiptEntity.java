package com.warehouseos.inbound.domain;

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
@Table(name = "receipts")
public class ReceiptEntity extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @Column(name = "purchase_order_id")
    private UUID purchaseOrderId;

    @Column(name = "receipt_number", nullable = false, length = 64)
    private String receiptNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Receipt.Status status;

    @Column(name = "has_discrepancy", nullable = false)
    private boolean hasDiscrepancy;

    @Column(name = "idempotency_key", nullable = false)
    private UUID idempotencyKey;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ReceiptEntity() {}

    public ReceiptEntity(UUID id, UUID tenantId, UUID orgId, UUID warehouseId, UUID ownerAccountId,
                         UUID purchaseOrderId, String receiptNumber, Receipt.Status status,
                         boolean hasDiscrepancy, UUID idempotencyKey) {
        super(tenantId);
        this.id = id;
        this.orgId = orgId;
        this.warehouseId = warehouseId;
        this.ownerAccountId = ownerAccountId;
        this.purchaseOrderId = purchaseOrderId;
        this.receiptNumber = receiptNumber;
        this.status = status;
        this.hasDiscrepancy = hasDiscrepancy;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getWarehouseId() { return warehouseId; }
    public UUID getOwnerAccountId() { return ownerAccountId; }
    public String getReceiptNumber() { return receiptNumber; }
    public Receipt.Status getStatus() { return status; }
    public boolean isHasDiscrepancy() { return hasDiscrepancy; }
    public Instant getCreatedAt() { return createdAt; }
}
