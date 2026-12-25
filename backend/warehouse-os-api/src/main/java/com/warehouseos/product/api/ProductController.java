package com.warehouseos.product.api;

import com.warehouseos.product.application.ProductService;
import com.warehouseos.product.domain.Product;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Product master, SKUs, tracking modes and UOMs (WOS-PRD-001)")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    public record CreateProductRequest(
            @NotBlank @Size(max = 64) String code,
            @NotBlank @Size(max = 160) String name,
            @Size(max = 80) String category,
            Product.TrackingMode trackingMode,
            UUID baseUomId,
            BigDecimal weightKg,
            BigDecimal volumeM3
    ) {}

    public record ProductResponse(UUID id, UUID tenantId, String code, String name, String category, String trackingMode, UUID defaultSkuId) {
        static ProductResponse from(Product p, UUID skuId) {
            return new ProductResponse(p.getId(), p.getTenantId(), p.getCode(), p.getName(), p.getCategory(), p.getTrackingMode().name(), skuId);
        }
    }

    @PostMapping
    @Operation(summary = "Create product and default SKU")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest req) {
        var result = productService.createProductWithDefaultSku(
                req.code(), req.name(), req.category(), req.trackingMode(), req.baseUomId(), req.weightKg(), req.volumeM3());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ProductResponse.from(result.product(), result.defaultSku().getId()));
    }

    @GetMapping
    @Operation(summary = "List products in verified tenant")
    public List<ProductResponse> list() {
        return productService.listProducts().stream().map(p -> ProductResponse.from(p, null)).toList();
    }
}
