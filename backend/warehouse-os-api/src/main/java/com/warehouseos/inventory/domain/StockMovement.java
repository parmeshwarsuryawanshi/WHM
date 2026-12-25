package com.warehouseos.inventory.domain;

import com.warehouseos.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

/**
 * Immutable append-only double-entry stock movement ledger row (WOS-INV-002 / ADR-006).
 */
@Entity
@Table(name = "stock_movements")
public class StockMovement extends TenantScopedEntity {

    public enum MovementType {
        OPENING, RECEIPT, PUTAWAY, TRANSFER, ADJUST, PICK, PACK, SHIP, RETURN, SCRAP
    }

    @Id
    private UUID id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "transaction_ref_id", nullable = false, updatable = false)
    private UUID transactionRefId;

    @Column(name = "org_id", nullable = false, updatable = false)
    private UUID orgId;

    @Column(name = "warehouse_id", nullable = false, updatable = false)
    private UUID warehouseId;

    @Column(name = "owner_account_id", nullable = false, updatable = false)
    private UUID ownerAccountId;

    @Column(name = "location_id", nullable = false, updatable = false)
    private UUID locationId;

    @Column(name = "sku_id", nullable = false, updatable = false)
    private UUID skuId;

    @Column(name = "lot_id", updatable = false)
    private UUID lotId;

    @Enumerated(EnumType.STRING)
    @Column(name = "stock_status", nullable = false, updatable = false, length = 24)
    private InventoryBalance.StockStatus stockStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false, updatable = false, length = 32)
    private MovementType movementType;

    @Column(name = "qty_delta", nullable = false, updatable = false, precision = 18, scale = 6)
    private BigDecimal qtyDelta;

    @Column(name = "reason_code", updatable = false, length = 64)
    private String reasonCode;

    @Column(name = "reference_type", updatable = false, length = 48)
    private String referenceType;

    @Column(name = "reference_id", updatable = false)
    private UUID referenceId;

    @Column(name = "idempotency_key", nullable = false, updatable = false)
    private UUID idempotencyKey;

    @Column(name = "actor_id", nullable = false, updatable = false)
    private UUID actorId;

    protected StockMovement() {}

    public StockMovement(
            UUID id,
            UUID transactionRefId,
            InventoryKey key,
            MovementType movementType,
            BigDecimal qtyDelta,
            String reasonCode,
            String referenceType,
            UUID referenceId,
            UUID idempotencyKey,
            UUID actorId) {
        super(key.tenantId());
        if (qtyDelta == null || qtyDelta.signum() == 0) {
            throw new IllegalArgumentException("qtyDelta cannot be zero.");
        }
        this.id = id;
        this.createdAt = Instant.now();
        this.transactionRefId = transactionRefId;
        this.orgId = key.orgId();
        this.warehouseId = key.warehouseId();
        this.ownerAccountId = key.ownerAccountId();
        this.locationId = key.locationId();
        this.skuId = key.skuId();
        this.lotId = key.lotId();
        this.stockStatus = key.stockStatus();
        this.movementType = movementType;
        this.qtyDelta = qtyDelta.setScale(6, RoundingMode.HALF_UP);
        this.reasonCode = reasonCode;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.idempotencyKey = idempotencyKey;
        this.actorId = actorId;
    }

    public UUID getId() { return id; }
    public Instant getCreatedAt() { return createdAt; }
    public UUID getTransactionRefId() { return transactionRefId; }
    public UUID getWarehouseId() { return warehouseId; }
    public UUID getOwnerAccountId() { return ownerAccountId; }
    public UUID getLocationId() { return locationId; }
    public UUID getSkuId() { return skuId; }
    public UUID getLotId() { return lotId; }
    public MovementType getMovementType() { return movementType; }
    public BigDecimal getQtyDelta() { return qtyDelta; }
    public String getReasonCode() { return reasonCode; }
    public UUID getIdempotencyKey() { return idempotencyKey; }
    public UUID getActorId() { return actorId; }
}
