package com.warehouseos.product.application;

import com.warehouseos.product.domain.Product;
import com.warehouseos.product.domain.Sku;
import com.warehouseos.product.infrastructure.ProductRepository;
import com.warehouseos.product.infrastructure.SkuRepository;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SkuRepository skuRepository;
    private final TenantScopeGuard scopeGuard;

    public ProductService(
            ProductRepository productRepository,
            SkuRepository skuRepository,
            TenantScopeGuard scopeGuard) {
        this.productRepository = productRepository;
        this.skuRepository = skuRepository;
        this.scopeGuard = scopeGuard;
    }

    public record ProductWithSku(Product product, Sku defaultSku) {}

    @Transactional
    public ProductWithSku createProductWithDefaultSku(
            String code,
            String name,
            String category,
            Product.TrackingMode trackingMode,
            UUID baseUomId,
            BigDecimal weightKg,
            BigDecimal volumeM3) {
        UUID tenantId = scopeGuard.requireTenant().value();
        String normalizedCode = code.trim().toUpperCase();
        if (productRepository.existsByTenantIdAndCode(tenantId, normalizedCode)) {
            throw new WosException(WosErrorCode.IDEMPOTENCY_CONFLICT, "Product code already exists: " + normalizedCode);
        }
        if (skuRepository.existsByTenantIdAndSkuCode(tenantId, normalizedCode)) {
            throw new WosException(WosErrorCode.IDEMPOTENCY_CONFLICT, "SKU code already exists: " + normalizedCode);
        }
        Product product = productRepository.save(
                new Product(UUID.randomUUID(), tenantId, normalizedCode, name.trim(), category, trackingMode, baseUomId));
        Sku sku = skuRepository.save(
                new Sku(UUID.randomUUID(), tenantId, product.getId(), normalizedCode, name.trim(), weightKg, volumeM3));
        return new ProductWithSku(product, sku);
    }

    @Transactional(readOnly = true)
    public List<Product> listProducts() {
        return productRepository.findAllByTenantId(scopeGuard.requireTenant().value());
    }
}
