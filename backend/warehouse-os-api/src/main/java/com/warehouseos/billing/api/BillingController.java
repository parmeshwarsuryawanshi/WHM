package com.warehouseos.billing.api;

import com.warehouseos.billing.domain.GstCalculator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/billing")
@Tag(name = "Billing & GST", description = "GST calculation and delivery challan support (Bizonet parity)")
public class BillingController {

    public record GstQuoteRequest(
            @NotNull @DecimalMin("0.00") BigDecimal taxableAmount,
            @NotNull @DecimalMin("0.00") BigDecimal gstRatePercent,
            boolean intraState
    ) {}

    @PostMapping("/gst-quote")
    @Operation(summary = "Compute exact CGST/SGST (intra-state) or IGST (inter-state) breakdown")
    public GstCalculator.GstBreakdown quote(@Valid @RequestBody GstQuoteRequest req) {
        return GstCalculator.calculate(req.taxableAmount(), req.gstRatePercent(), req.intraState());
    }
}
