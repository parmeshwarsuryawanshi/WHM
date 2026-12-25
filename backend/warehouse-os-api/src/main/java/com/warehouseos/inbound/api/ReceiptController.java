package com.warehouseos.inbound.api;

import com.warehouseos.inbound.application.ReceiptService;
import com.warehouseos.inbound.domain.Receipt;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/receipts")
@Tag(name = "Inbound", description = "PO receiving and Goods Receipt Notes (WOS-INB-001)")
public class ReceiptController {

    private final ReceiptService receiptService;

    public ReceiptController(ReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    public record LineRequest(
            @NotNull UUID skuId,
            @NotNull UUID dockLocationId,
            UUID lotId,
            @NotNull BigDecimal qtyExpected,
            @NotNull BigDecimal qtyReceived,
            @NotNull BigDecimal qtyDamaged
    ) {}

    public record CreateReceiptRequest(
            @NotNull UUID orgId,
            @NotNull UUID warehouseId,
            @NotNull UUID ownerAccountId,
            UUID purchaseOrderId,
            @NotBlank String receiptNumber,
            @NotEmpty List<@Valid LineRequest> lines
    ) {}

    public record ReceiptResponse(UUID id, String receiptNumber, String status, boolean hasDiscrepancy) {}

    @PostMapping
    @Operation(summary = "Post GRN against PO/ASN atomically via InventoryFacade (requires Idempotency-Key)")
    public ResponseEntity<ReceiptResponse> receive(
            @RequestHeader("Idempotency-Key") UUID idempotencyKey,
            @Valid @RequestBody CreateReceiptRequest req) {
        var lines = req.lines().stream()
                .map(l -> new Receipt.ReceiptLine(l.skuId(), l.dockLocationId(), l.lotId(),
                        l.qtyExpected(), l.qtyReceived(), l.qtyDamaged()))
                .toList();
        Receipt receipt = receiptService.receiveGoods(new ReceiptService.ReceiveGoodsCommand(
                idempotencyKey, req.orgId(), req.warehouseId(), req.ownerAccountId(),
                req.purchaseOrderId(), req.receiptNumber(), lines));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ReceiptResponse(receipt.id(), receipt.receiptNumber(), receipt.status().name(), receipt.hasDiscrepancy()));
    }
}
