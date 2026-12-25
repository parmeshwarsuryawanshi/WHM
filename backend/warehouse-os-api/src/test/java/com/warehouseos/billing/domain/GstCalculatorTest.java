package com.warehouseos.billing.domain;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GstCalculatorTest {

    @Test
    void computesIntraStateCgstSgstAndInterStateIgst() {
        var intra = GstCalculator.calculate(new BigDecimal("1000"), new BigDecimal("18"), true);
        assertEquals(new BigDecimal("90.00"), intra.cgst());
        assertEquals(new BigDecimal("90.00"), intra.sgst());
        assertEquals(new BigDecimal("0.00"), intra.igst());
        assertEquals(new BigDecimal("1180.00"), intra.grandTotal());

        var inter = GstCalculator.calculate(new BigDecimal("1000"), new BigDecimal("18"), false);
        assertEquals(new BigDecimal("0.00"), inter.cgst());
        assertEquals(new BigDecimal("0.00"), inter.sgst());
        assertEquals(new BigDecimal("180.00"), inter.igst());
        assertEquals(new BigDecimal("1180.00"), inter.grandTotal());
    }

    @Test
    void rejectsNegativeAmounts() {
        assertThrows(IllegalArgumentException.class,
                () -> GstCalculator.calculate(new BigDecimal("-1"), new BigDecimal("18"), true));
    }
}
