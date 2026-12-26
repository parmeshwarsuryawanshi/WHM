package com.warehouseos.shipping.domain;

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
@Table(name = "shipments")
public class ShipmentEntity extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @Column(name = "sales_order_id", nullable = false)
    private UUID salesOrderId;

    @Column(name = "shipment_number", nullable = false, length = 64)
    private String shipmentNumber;

    @Column(name = "carrier_code", length = 48)
    private String carrierCode;

    @Column(name = "tracking_number", length = 96)
    private String trackingNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private Shipment.Status status;

    @Column(name = "dispatched_at")
    private Instant dispatchedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ShipmentEntity() {}

    public ShipmentEntity(UUID id, UUID tenantId, UUID warehouseId, UUID ownerAccountId,
                          UUID salesOrderId, String shipmentNumber, String carrierCode,
                          String trackingNumber, Shipment.Status status, Instant dispatchedAt) {
        super(tenantId);
        this.id = id;
        this.warehouseId = warehouseId;
        this.ownerAccountId = ownerAccountId;
        this.salesOrderId = salesOrderId;
        this.shipmentNumber = shipmentNumber;
        this.carrierCode = carrierCode;
        this.trackingNumber = trackingNumber;
        this.status = status;
        this.dispatchedAt = dispatchedAt;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getWarehouseId() { return warehouseId; }
    public UUID getOwnerAccountId() { return ownerAccountId; }
    public UUID getSalesOrderId() { return salesOrderId; }
    public String getShipmentNumber() { return shipmentNumber; }
    public String getCarrierCode() { return carrierCode; }
    public String getTrackingNumber() { return trackingNumber; }
    public Shipment.Status getStatus() { return status; }
    public Instant getDispatchedAt() { return dispatchedAt; }
    public Instant getCreatedAt() { return createdAt; }
}
