package com.warehouseos.shared.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.UUID;

/**
 * Strongly-typed domain primitives shared across WarehouseOS modules (WOS-ARC-002).
 * Prevents parameter transposition and enforces exact BigDecimal precision for quantities.
 */
public final class DomainPrimitives {

    private DomainPrimitives() {}

    public record TenantId(UUID value) {
        public TenantId { Objects.requireNonNull(value, "TenantId cannot be null"); }
    }

    public record OrgId(UUID value) {
        public OrgId { Objects.requireNonNull(value, "OrgId cannot be null"); }
    }

    public record WarehouseId(UUID value) {
        public WarehouseId { Objects.requireNonNull(value, "WarehouseId cannot be null"); }
    }

    public record OwnerAccountId(UUID value) {
        public OwnerAccountId { Objects.requireNonNull(value, "OwnerAccountId cannot be null"); }
    }

    public record LocationId(UUID value) {
        public LocationId { Objects.requireNonNull(value, "LocationId cannot be null"); }
    }

    public record SkuId(UUID value) {
        public SkuId { Objects.requireNonNull(value, "SkuId cannot be null"); }
    }

    public record Quantity(BigDecimal value) {
        public static final Quantity ZERO = new Quantity(BigDecimal.ZERO);

        public Quantity {
            Objects.requireNonNull(value, "Quantity cannot be null");
            value = value.setScale(6, RoundingMode.HALF_UP);
        }

        public Quantity add(Quantity other) {
            return new Quantity(this.value.add(other.value));
        }

        public Quantity subtract(Quantity other) {
            return new Quantity(this.value.subtract(other.value));
        }

        public boolean isNegative() {
            return this.value.signum() < 0;
        }

        public boolean isPositive() {
            return this.value.signum() > 0;
        }
    }
}
