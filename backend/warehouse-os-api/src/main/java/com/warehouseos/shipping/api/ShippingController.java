package com.warehouseos.shipping.api;

import com.warehouseos.shipping.application.ShippingService;
import com.warehouseos.shipping.domain.Shipment;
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
@RequestMapping("/api/v1/shipments")
@Tag(name = "Shipping", description = "Dispatch confirmation, POD capture, and customer returns (WOS-SHIP-001)")
public class ShippingController {

    private final ShippingService shippingService;

    public ShippingController(ShippingService shippingService) {
        this.shippingService = shippingService;
    }

    public record DispatchRequest(
            @NotNull Shipment shipment,
            @NotBlank String carrierCode,
            @NotBlank String trackingNumber
    ) {}

    public record PodRequest(
            @NotNull Shipment shipment,
            @NotBlank String podReference
    ) {}

    public record CustomerReturnRequest(
            @NotNull Shipment shipment,
            @NotNull UUID returnLocationId,
            @NotNull UUID skuId,
            UUID lotId,
            @NotNull BigDecimal qtyReturned,
            String reasonCode
    ) {}

    @PostMapping("/dispatch")
    @Operation(summary = "Confirm dispatch for a READY shipment")
    public ResponseEntity<Shipment> dispatch(@Valid @RequestBody DispatchRequest req) {
        return ResponseEntity.ok(shippingService.confirmDispatch(
                req.shipment(), req.carrierCode(), req.trackingNumber()));
    }

    @PostMapping("/pod")
    @Operation(summary = "Record Proof of Delivery for a DISPATCHED shipment")
    public ResponseEntity<Shipment> pod(@Valid @RequestBody PodRequest req) {
        return ResponseEntity.ok(shippingService.recordPod(req.shipment(), req.podReference()));
    }

    @PostMapping("/returns")
    @Operation(summary = "Post customer return into QUARANTINE via InventoryFacade (requires Idempotency-Key)")
    public ResponseEntity<Shipment> customerReturn(
            @RequestHeader("Idempotency-Key") UUID idempotencyKey,
            @Valid @RequestBody CustomerReturnRequest req) {
        return ResponseEntity.ok(shippingService.processCustomerReturn(
                idempotencyKey, req.shipment(), req.returnLocationId(),
                req.skuId(), req.lotId(), req.qtyReturned(), req.reasonCode()));
    }
}
