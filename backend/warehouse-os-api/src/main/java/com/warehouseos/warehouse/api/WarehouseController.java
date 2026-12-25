package com.warehouseos.warehouse.api;

import com.warehouseos.warehouse.application.WarehouseService;
import com.warehouseos.warehouse.domain.Warehouse;
import com.warehouseos.warehouse.domain.WarehouseBin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/warehouses")
@Tag(name = "Warehouses", description = "Warehouse and location topology (WOS-WHS-001)")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    public record CreateWarehouseRequest(
            @NotNull UUID orgId,
            @NotBlank @Size(max = 32) String code,
            @NotBlank @Size(max = 160) String name,
            Warehouse.WarehouseType warehouseType
    ) {}

    public record WarehouseResponse(UUID id, UUID tenantId, UUID orgId, String code, String name, String warehouseType, String status) {
        static WarehouseResponse from(Warehouse w) {
            return new WarehouseResponse(
                    w.getId(), w.getTenantId(), w.getOrgId(), w.getCode(), w.getName(), w.getWarehouseType().name(), w.getStatus().name());
        }
    }

    public record CreateBinRequest(
            @NotNull UUID zoneId,
            @NotBlank @Size(max = 64) String code,
            @NotBlank @Size(max = 64) String barcode,
            String aisle,
            String rack,
            String shelf,
            WarehouseBin.LocationType locationType,
            BigDecimal maxWeightKg,
            BigDecimal maxVolumeM3
    ) {}

    public record BinResponse(UUID id, UUID warehouseId, UUID zoneId, String code, String barcode, String locationType, BigDecimal maxWeightKg) {
        static BinResponse from(WarehouseBin b) {
            return new BinResponse(b.getId(), b.getWarehouseId(), b.getZoneId(), b.getCode(), b.getBarcode(), b.getLocationType().name(), b.getMaxWeightKg());
        }
    }

    @PostMapping
    @Operation(summary = "Create warehouse inside authorized org")
    public ResponseEntity<WarehouseResponse> create(@Valid @RequestBody CreateWarehouseRequest req) {
        Warehouse created = warehouseService.createWarehouse(req.orgId(), req.code(), req.name(), req.warehouseType());
        return ResponseEntity.status(HttpStatus.CREATED).body(WarehouseResponse.from(created));
    }

    @GetMapping
    @Operation(summary = "List warehouses in verified tenant")
    public List<WarehouseResponse> list() {
        return warehouseService.listWarehouses().stream().map(WarehouseResponse::from).toList();
    }

    @PostMapping("/{warehouseId}/locations")
    @Operation(summary = "Create storage bin location inside authorized warehouse")
    public ResponseEntity<BinResponse> createBin(
            @PathVariable UUID warehouseId,
            @Valid @RequestBody CreateBinRequest req) {
        WarehouseBin bin = warehouseService.createBin(
                warehouseId, req.zoneId(), req.code(), req.barcode(), req.aisle(), req.rack(), req.shelf(),
                req.locationType(), req.maxWeightKg(), req.maxVolumeM3());
        return ResponseEntity.status(HttpStatus.CREATED).body(BinResponse.from(bin));
    }

    @GetMapping("/{warehouseId}/locations")
    @Operation(summary = "List locations in authorized warehouse")
    public List<BinResponse> listBins(@PathVariable UUID warehouseId) {
        return warehouseService.listBins(warehouseId).stream().map(BinResponse::from).toList();
    }
}
