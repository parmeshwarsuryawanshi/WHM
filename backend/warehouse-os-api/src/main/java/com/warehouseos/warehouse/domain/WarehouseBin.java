package com.warehouseos.warehouse.domain;

import com.warehouseos.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "warehouse_bins")
public class WarehouseBin extends TenantScopedEntity {

    public enum LocationType { BULK, PICK_FACE, DOCK, STAGING, QC, QUARANTINE }

    @Id
    private UUID id;

    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;

    @Column(name = "zone_id", nullable = false)
    private UUID zoneId;

    @Column(nullable = false, length = 64)
    private String code;

    @Column(nullable = false, length = 64)
    private String barcode;

    @Column(length = 16)
    private String aisle;

    @Column(length = 16)
    private String rack;

    @Column(length = 16)
    private String shelf;

    @Enumerated(EnumType.STRING)
    @Column(name = "location_type", nullable = false, length = 24)
    private LocationType locationType;

    @Column(name = "max_weight_kg", precision = 18, scale = 6)
    private BigDecimal maxWeightKg;

    @Column(name = "max_volume_m3", precision = 18, scale = 6)
    private BigDecimal maxVolumeM3;

    @Column(nullable = false)
    private boolean active;

    protected WarehouseBin() {}

    public WarehouseBin(
            UUID id,
            UUID tenantId,
            UUID warehouseId,
            UUID zoneId,
            String code,
            String barcode,
            String aisle,
            String rack,
            String shelf,
            LocationType locationType,
            BigDecimal maxWeightKg,
            BigDecimal maxVolumeM3) {
        super(tenantId);
        this.id = id;
        this.warehouseId = warehouseId;
        this.zoneId = zoneId;
        this.code = code;
        this.barcode = barcode;
        this.aisle = aisle;
        this.rack = rack;
        this.shelf = shelf;
        this.locationType = locationType == null ? LocationType.BULK : locationType;
        this.maxWeightKg = maxWeightKg;
        this.maxVolumeM3 = maxVolumeM3;
        this.active = true;
    }

    public UUID getId() { return id; }
    public UUID getWarehouseId() { return warehouseId; }
    public UUID getZoneId() { return zoneId; }
    public String getCode() { return code; }
    public String getBarcode() { return barcode; }
    public String getAisle() { return aisle; }
    public String getRack() { return rack; }
    public String getShelf() { return shelf; }
    public LocationType getLocationType() { return locationType; }
    public BigDecimal getMaxWeightKg() { return maxWeightKg; }
    public BigDecimal getMaxVolumeM3() { return maxVolumeM3; }
    public boolean isActive() { return active; }
}
