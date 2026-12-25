package com.warehouseos.product.infrastructure;

import com.warehouseos.product.domain.Product;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    boolean existsByTenantIdAndCode(UUID tenantId, String code);
    List<Product> findAllByTenantId(UUID tenantId);
}
