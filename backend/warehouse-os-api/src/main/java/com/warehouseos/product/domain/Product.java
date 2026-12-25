package com.warehouseos.product.domain;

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
@Table(name = "products")
public class Product extends TenantScopedEntity {

    public enum TrackingMode { NONE, LOT, SERIAL, LOT_EXPIRY }

    @Id
    private UUID id;

    @Column(nullable = false, length = 64)
    private String code;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 80)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(name = "tracking_mode", nullable = false, length = 24)
    private TrackingMode trackingMode;

    @Column(name = "base_uom_id")
    private UUID baseUomId;

    @Version
    private int version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Product() {}

    public Product(UUID id, UUID tenantId, String code, String name, String category, TrackingMode trackingMode, UUID baseUomId) {
        super(tenantId);
        this.id = id;
        this.code = code;
        this.name = name;
        this.category = category;
        this.trackingMode = trackingMode == null ? TrackingMode.NONE : trackingMode;
        this.baseUomId = baseUomId;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public TrackingMode getTrackingMode() { return trackingMode; }
    public UUID getBaseUomId() { return baseUomId; }
    public Instant getCreatedAt() { return createdAt; }
}
