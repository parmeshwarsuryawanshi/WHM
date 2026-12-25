package com.warehouseos.product.application;

import com.warehouseos.product.domain.Product;
import com.warehouseos.product.domain.Sku;
import com.warehouseos.product.domain.UomConversion;
import com.warehouseos.product.infrastructure.ProductRepository;
import com.warehouseos.product.infrastructure.SkuRepository;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.Quantity;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepo;

    @Mock
    private SkuRepository skuRepo;

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void createsProductAndDefaultSkuAndConvertsUomExactly() {
        UUID tenantId = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(tenantId), UUID.randomUUID(), Set.of(), Set.of(), Set.of(), Set.of("product:write"), "c1", "WEB"));

        when(productRepo.existsByTenantIdAndCode(tenantId, "PHARMA-01")).thenReturn(false);
        when(skuRepo.existsByTenantIdAndSkuCode(tenantId, "PHARMA-01")).thenReturn(false);
        when(productRepo.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));
        when(skuRepo.save(any(Sku.class))).thenAnswer(i -> i.getArgument(0));

        ProductService service = new ProductService(productRepo, skuRepo, new TenantScopeGuard());
        var res = service.createProductWithDefaultSku(
                "pharma-01", "Vitamin D3", "Pharma", Product.TrackingMode.LOT_EXPIRY,
                null, new BigDecimal("0.150"), new BigDecimal("0.001"));

        assertEquals("PHARMA-01", res.product().getCode());
        assertEquals(Product.TrackingMode.LOT_EXPIRY, res.product().getTrackingMode());
        assertEquals("PHARMA-01", res.defaultSku().getSkuCode());

        UomConversion cartonToEach = new UomConversion("CARTON", "EACH", new BigDecimal("12"));
        Quantity baseQty = cartonToEach.convertToBase(new Quantity(new BigDecimal("2.5")));
        assertEquals(new BigDecimal("30.000000"), baseQty.value());
    }

    @Test
    void rejectsDuplicateProductCode() {
        UUID tenantId = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(tenantId), UUID.randomUUID(), Set.of(), Set.of(), Set.of(), Set.of(), "c2", "WEB"));
        when(productRepo.existsByTenantIdAndCode(tenantId, "DUP")).thenReturn(true);

        ProductService service = new ProductService(productRepo, skuRepo, new TenantScopeGuard());
        WosException ex = assertThrows(WosException.class, () ->
                service.createProductWithDefaultSku("dup", "Dup", "Gen", Product.TrackingMode.NONE, null, null, null));
        assertEquals(WosErrorCode.IDEMPOTENCY_CONFLICT, ex.getErrorCode());
    }
}
