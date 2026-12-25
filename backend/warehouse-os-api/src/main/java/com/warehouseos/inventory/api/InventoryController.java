package com.warehouseos.inventory.api;

import com.warehouseos.inventory.application.InventoryFacade;
import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.InventoryKey;
import com.warehouseos.inventory.domain.StockMovement;
import com.warehouseos.shared.security.ExecutionContextHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventory")
@Tag(name = "Inventory", description = "Stock balances and immutable double-entry ledger (WOS-INV-001/002)")
public class InventoryController {

    private final InventoryFacade inventoryFacade;

    public InventoryController(InventoryFacade inventoryFacade) {
        this.inventoryFacade = inventoryFacade;
    }

    public record BalanceResponse(
            UUID warehouseId,
            UUID ownerAccountId,
            UUID locationId,
            UUID skuId,
            UUID lotId,
            String stockStatus,
            String qtyOnHand,
            String qtyReserved,
            String qtyBlocked,
            String qtyAvailable
    ) {
        static BalanceResponse from(InventoryBalance b) {
            return new BalanceResponse(
                    b.getWarehouseId(), b.getOwnerAccountId(), b.getLocationId(), b.getSkuId(), b.getLotId(),
                    b.getStockStatus().name(),
                    b.getQtyOnHand().toPlainString(),
                    b.getQtyReserved().toPlainString(),
                    b.getQtyBlocked().toPlainString(),
                    b.getQtyAvailable().toPlainString());
        }
    }

    public record LegRequest(
            @NotNull UUID orgId,
            @NotNull UUID warehouseId,
            @NotNull UUID ownerAccountId,
            @NotNull UUID locationId,
            @NotNull UUID skuId,
            UUID lotId,
            @NotNull InventoryBalance.StockStatus stockStatus,
            @NotNull BigDecimal qtyDelta
    ) {}

    public record PostMovementsRequest(
            @NotNull UUID transactionRefId,
            @NotNull StockMovement.MovementType movementType,
            String reasonCode,
            String referenceType,
            UUID referenceId,
            @NotEmpty List<@Valid LegRequest> legs
    ) {}

    public record MovementResponse(UUID id, UUID transactionRefId, String movementType, String qtyDelta, String reasonCode) {
        static MovementResponse from(StockMovement m) {
            return new MovementResponse(m.getId(), m.getTransactionRefId(), m.getMovementType().name(),
                    m.getQtyDelta().toPlainString(), m.getReasonCode());
        }
    }

    @GetMapping("/balances")
    @Operation(summary = "View stock balances by warehouse & optional 3PL owner account")
    public List<BalanceResponse> balances(
            @RequestParam UUID warehouseId,
            @RequestParam(required = false) UUID ownerAccountId) {
        return inventoryFacade.getBalances(warehouseId, ownerAccountId).stream()
                .map(BalanceResponse::from).toList();
    }

    @PostMapping("/movements")
    @Operation(summary = "Post atomic double-entry stock movements (requires Idempotency-Key)")
    public ResponseEntity<List<MovementResponse>> postMovements(
            @RequestHeader("Idempotency-Key") UUID idempotencyKey,
            @Valid @RequestBody PostMovementsRequest req) {
        UUID tenantId = ExecutionContextHolder.requireTenantId().value();
        var legs = req.legs().stream()
                .map(l -> new InventoryFacade.MovementLeg(
                        new InventoryKey(tenantId, l.orgId(), l.warehouseId(), l.ownerAccountId(),
                                l.locationId(), l.skuId(), l.lotId(), l.stockStatus()),
                        l.qtyDelta()))
                .toList();
        var result = inventoryFacade.postMovements(new InventoryFacade.PostMovementsCommand(
                idempotencyKey, req.transactionRefId(), req.movementType(), req.reasonCode(),
                req.referenceType(), req.referenceId(), legs));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(result.stream().map(MovementResponse::from).toList());
    }
}
