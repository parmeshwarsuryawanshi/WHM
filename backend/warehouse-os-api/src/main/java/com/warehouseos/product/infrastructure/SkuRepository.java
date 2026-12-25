package com.warehouseos.product.infrastructure;

import com.warehouseos.product.domain.Sku;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkuRepository extends JpaRepository<Sku, UUID> {
    boolean existsByTenantIdAndSkuCode(UUID tenantId, String skuCode);
    List<Sku> findAllByTenantIdAndProductId(UUID tenantId, UUID productId);
}
