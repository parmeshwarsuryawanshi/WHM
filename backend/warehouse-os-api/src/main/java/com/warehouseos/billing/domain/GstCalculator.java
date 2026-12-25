package com.warehouseos.billing.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Exact BigDecimal GST tax breakdown & statutory document records (Bizonet parity).
 * Intra-state splits tax 50/50 into CGST + SGST; inter-state charges IGST.
 */
public final class GstCalculator {

    public record GstBreakdown(
            BigDecimal taxableAmount,
            BigDecimal gstRatePercent,
            boolean intraState,
            BigDecimal cgst,
            BigDecimal sgst,
            BigDecimal igst,
            BigDecimal totalTax,
            BigDecimal grandTotal
    ) {}

    public record DeliveryChallan(
            UUID id,
            UUID tenantId,
            UUID ownerAccountId,
            String challanNumber,
            LocalDate challanDate,
            UUID shipmentId,
            String hsnCode,
            BigDecimal qty
    ) {}

    public static GstBreakdown calculate(BigDecimal taxableAmount, BigDecimal gstRatePercent, boolean intraState) {
        if (taxableAmount == null || taxableAmount.signum() < 0) {
            throw new IllegalArgumentException("Taxable amount must be non-negative.");
        }
        if (gstRatePercent == null || gstRatePercent.signum() < 0) {
            throw new IllegalArgumentException("GST rate must be non-negative.");
        }
        BigDecimal base = scale2(taxableAmount);
        BigDecimal totalTax = scale2(base.multiply(gstRatePercent).divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP));
        BigDecimal cgst = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal sgst = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal igst = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (intraState) {
            cgst = scale2(totalTax.divide(new BigDecimal("2"), 6, RoundingMode.HALF_UP));
            sgst = scale2(totalTax.subtract(cgst));
        } else {
            igst = totalTax;
        }
        BigDecimal grand = scale2(base.add(totalTax));
        return new GstBreakdown(base, gstRatePercent, intraState, cgst, sgst, igst, totalTax, grand);
    }

    private static BigDecimal scale2(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    private GstCalculator() {}
}
