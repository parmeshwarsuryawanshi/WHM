package com.warehouseos.packing.api;

import com.warehouseos.packing.application.PackingService;
import com.warehouseos.packing.domain.PackingRecord;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/packing")
@Tag(name = "Packing", description = "Cartonization and shipping label references (WOS-PACK-001)")
public class PackingController {

    private final PackingService packingService;

    public PackingController(PackingService packingService) {
        this.packingService = packingService;
    }

    public record PackCartonRequest(
            @NotNull UUID warehouseId,
            @NotNull UUID ownerAccountId,
            @NotNull UUID salesOrderId,
            @NotBlank String cartonCode,
            @NotNull BigDecimal weightKg
    ) {}

    @PostMapping("/cartons")
    @Operation(summary = "Record a packed carton and generate its label reference")
    public ResponseEntity<PackingRecord> packCarton(@Valid @RequestBody PackCartonRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(packingService.packCarton(
                        req.warehouseId(), req.ownerAccountId(), req.salesOrderId(),
                        req.cartonCode(), req.weightKg()));
    }
}
