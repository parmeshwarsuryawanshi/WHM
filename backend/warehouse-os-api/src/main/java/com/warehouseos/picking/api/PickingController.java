package com.warehouseos.picking.api;

import com.warehouseos.picking.application.PickingService;
import com.warehouseos.picking.domain.PickTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pick-tasks")
@Tag(name = "Picking", description = "Barcode-verified pick confirmation and short-pick handling (WOS-PICK-001)")
public class PickingController {

    private final PickingService pickingService;

    public PickingController(PickingService pickingService) {
        this.pickingService = pickingService;
    }

    public record ConfirmPickRequest(
            @NotNull PickTask task,
            @NotBlank String scannedLocationBarcode,
            @NotBlank String scannedSkuBarcode,
            @NotNull BigDecimal qtyPicked,
            String shortPickReason
    ) {}

    @PostMapping("/confirm")
    @Operation(summary = "Confirm pick with barcode checks, releasing reservation and posting PICK ledger movement")
    public ResponseEntity<PickTask> confirm(
            @RequestHeader("Idempotency-Key") UUID idempotencyKey,
            @Valid @RequestBody ConfirmPickRequest req) {
        return ResponseEntity.ok(pickingService.confirmPick(
                idempotencyKey, req.task(), req.scannedLocationBarcode(),
                req.scannedSkuBarcode(), req.qtyPicked(), req.shortPickReason()));
    }
}
