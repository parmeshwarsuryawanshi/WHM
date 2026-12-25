package com.warehouseos.product.domain;

import com.warehouseos.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "skus")
public class Sku extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "sku_code", nullable = false, length = 64)
    private String skuCode;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "weight_kg", precision = 18, scale = 6)
    private BigDecimal weightKg;

    @Column(name = "volume_m3", precision = 18, scale = 6)
    private BigDecimal volumeM3;

    @Column(nullable = false)
    private boolean active;

    protected Sku() {}

    public Sku(UUID id, UUID tenantId, UUID productId, String skuCode, String name, BigDecimal weightKg, BigDecimal volumeM3) {
        super(tenantId);
        this.id = id;
        this.productId = productId;
        this.skuCode = skuCode;
        this.name = name;
        this.weightKg = weightKg;
        this.volumeM3 = volumeM3;
        this.active = true;
    }

    public UUID getId() { return id; }
    public UUID getProductId() { return productId; }
    public String getSkuCode() { return skuCode; }
    public String getName() { return name; }
    public BigDecimal getWeightKg() { return weightKg; }
    public BigDecimal getVolumeM3() { return volumeM3; }
    public boolean isActive() { return active; }
}
