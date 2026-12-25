package com.warehouseos.outbound.api;

import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.InventoryKey;
import com.warehouseos.outbound.application.AllocationService;
import com.warehouseos.outbound.domain.AllocationPolicy;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/allocations")
@Tag(name = "Outbound", description = "FIFO/FEFO/LIFO stock allocation and reservations (WOS-OUT-001)")
public class OutboundController {

    private final AllocationService allocationService;

    public OutboundController(AllocationService allocationService) {
        this.allocationService = allocationService;
    }

    public record CandidateRequest(
            @NotNull UUID tenantId,
            @NotNull UUID orgId,
            @NotNull UUID warehouseId,
            @NotNull UUID ownerAccountId,
            @NotNull UUID locationId,
            @NotNull UUID skuId,
            UUID lotId,
            @NotNull InventoryBalance.StockStatus status,
            @NotNull BigDecimal qtyAvailable,
            LocalDate expiryDate,
            long receiptSequence
    ) {}

    public record AllocateRequest(
            @NotNull UUID warehouseId,
            @NotNull UUID ownerAccountId,
            @NotNull BigDecimal demandedQty,
            @NotNull AllocationPolicy policy,
            @NotEmpty List<@Valid CandidateRequest> candidates
    ) {}

    @PostMapping
    @Operation(summary = "Allocate AVAILABLE stock according to FIFO/FEFO/LIFO policy via InventoryFacade")
    public ResponseEntity<AllocationService.AllocationResult> allocate(@Valid @RequestBody AllocateRequest req) {
        List<AllocationPolicy.Candidate> candidates = req.candidates().stream()
                .map(c -> new AllocationPolicy.Candidate(
                        new InventoryKey(c.tenantId(), c.orgId(), c.warehouseId(), c.ownerAccountId(),
                                c.locationId(), c.skuId(), c.lotId(), c.status()),
                        c.qtyAvailable(),
                        c.expiryDate(),
                        c.receiptSequence()))
                .toList();
        return ResponseEntity.ok(allocationService.allocate(
                req.warehouseId(), req.ownerAccountId(), req.demandedQty(), req.policy(), candidates));
    }
}
