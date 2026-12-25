package com.warehouseos.inventory.domain;

import com.warehouseos.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

/**
 * Strongly-typed inventory balance carrying first-class 3PL owner_account_id (ADR-006 / ADR-013).
 * Invariant: Available = OnHand - Reserved - Blocked >= 0.
 */
@Entity
@Table(name = "inventory_balances")
public class InventoryBalance extends TenantScopedEntity {

    public enum StockStatus { AVAILABLE, QUARANTINE, DAMAGED, BLOCKED, IN_TRANSIT }

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @Column(name = "location_id", nullable = false)
    private UUID locationId;

    @Column(name = "sku_id", nullable = false)
    private UUID skuId;

    @Column(name = "lot_id")
    private UUID lotId;

    @Enumerated(EnumType.STRING)
    @Column(name = "stock_status", nullable = false, length = 24)
    private StockStatus stockStatus;

    @Column(name = "qty_on_hand", nullable = false, precision = 18, scale = 6)
    private BigDecimal qtyOnHand;

    @Column(name = "qty_reserved", nullable = false, precision = 18, scale = 6)
    private BigDecimal qtyReserved;

    @Column(name = "qty_blocked", nullable = false, precision = 18, scale = 6)
    private BigDecimal qtyBlocked;

    @Version
    private int version;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected InventoryBalance() {}

    public InventoryBalance(UUID id, InventoryKey key) {
        super(key.tenantId());
        this.id = id;
        this.orgId = key.orgId();
        this.warehouseId = key.warehouseId();
        this.ownerAccountId = key.ownerAccountId();
        this.locationId = key.locationId();
        this.skuId = key.skuId();
        this.lotId = key.lotId();
        this.stockStatus = key.stockStatus();
        this.qtyOnHand = scale(BigDecimal.ZERO);
        this.qtyReserved = scale(BigDecimal.ZERO);
        this.qtyBlocked = scale(BigDecimal.ZERO);
        this.updatedAt = Instant.now();
    }

    public BigDecimal getQtyAvailable() {
        return scale(qtyOnHand.subtract(qtyReserved).subtract(qtyBlocked));
    }

    public void applyDelta(BigDecimal delta) {
        BigDecimal nextOnHand = scale(this.qtyOnHand.add(delta));
        if (nextOnHand.signum() < 0) {
            throw new IllegalStateException("Negative on-hand stock is not permitted.");
        }
        if (this.qtyReserved.add(this.qtyBlocked).compareTo(nextOnHand) > 0) {
            throw new IllegalStateException("Cannot reduce on-hand below reserved + blocked stock.");
        }
        this.qtyOnHand = nextOnHand;
        this.updatedAt = Instant.now();
    }

    public void reserve(BigDecimal qty) {
        BigDecimal q = scale(qty);
        if (q.signum() <= 0 || q.compareTo(getQtyAvailable()) > 0) {
            throw new IllegalStateException("Insufficient available stock to reserve.");
        }
        this.qtyReserved = scale(this.qtyReserved.add(q));
        this.updatedAt = Instant.now();
    }

    public void releaseReservation(BigDecimal qty) {
        BigDecimal q = scale(qty);
        if (q.signum() <= 0 || q.compareTo(this.qtyReserved) > 0) {
            throw new IllegalStateException("Cannot release more than reserved stock.");
        }
        this.qtyReserved = scale(this.qtyReserved.subtract(q));
        this.updatedAt = Instant.now();
    }

    private static BigDecimal scale(BigDecimal value) {
        return value.setScale(6, RoundingMode.HALF_UP);
    }

    public UUID getId() { return id; }
    public UUID getOrgId() { return orgId; }
    public UUID getWarehouseId() { return warehouseId; }
    public UUID getOwnerAccountId() { return ownerAccountId; }
    public UUID getLocationId() { return locationId; }
    public UUID getSkuId() { return skuId; }
    public UUID getLotId() { return lotId; }
    public StockStatus getStockStatus() { return stockStatus; }
    public BigDecimal getQtyOnHand() { return qtyOnHand; }
    public BigDecimal getQtyReserved() { return qtyReserved; }
    public BigDecimal getQtyBlocked() { return qtyBlocked; }
    public int getVersion() { return version; }
    public Instant getUpdatedAt() { return updatedAt; }
}
