package com.warehouseos.product.domain;

import com.warehouseos.shared.domain.DomainPrimitives.Quantity;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Exact BigDecimal UOM conversion policy (e.g. 1 CARTON = 12 EACH) — never float/double (WOS-PRD-001).
 */
public record UomConversion(String fromUom, String toUom, BigDecimal factor) {

    public UomConversion {
        Objects.requireNonNull(fromUom, "fromUom required");
        Objects.requireNonNull(toUom, "toUom required");
        Objects.requireNonNull(factor, "factor required");
        if (factor.signum() <= 0) {
            throw new IllegalArgumentException("Conversion factor must be positive.");
        }
    }

    public Quantity convertToBase(Quantity fromQty) {
        return new Quantity(fromQty.value().multiply(factor));
    }
}
