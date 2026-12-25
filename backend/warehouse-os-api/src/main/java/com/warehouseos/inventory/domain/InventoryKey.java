package com.warehouseos.inventory.domain;

import java.util.Comparator;
import java.util.Objects;
import java.util.UUID;

/**
 * Composite inventory dimension key with deterministic lexicographical ordering
 * for deadlock-free SELECT ... FOR UPDATE locking (WOS-ARC-002 / WOS-INV-002).
 */
public record InventoryKey(
        UUID tenantId,
        UUID orgId,
        UUID warehouseId,
        UUID ownerAccountId,
        UUID locationId,
        UUID skuId,
        UUID lotId,
        InventoryBalance.StockStatus stockStatus
) implements Comparable<InventoryKey> {

    private static final Comparator<InventoryKey> COMPARATOR = Comparator
            .comparing(InventoryKey::tenantId)
            .thenComparing(InventoryKey::warehouseId)
            .thenComparing(InventoryKey::ownerAccountId)
            .thenComparing(InventoryKey::locationId)
            .thenComparing(InventoryKey::skuId)
            .thenComparing(InventoryKey::lotId, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(InventoryKey::stockStatus);

    public InventoryKey {
        Objects.requireNonNull(tenantId, "tenantId required");
        Objects.requireNonNull(orgId, "orgId required");
        Objects.requireNonNull(warehouseId, "warehouseId required");
        Objects.requireNonNull(ownerAccountId, "ownerAccountId required");
        Objects.requireNonNull(locationId, "locationId required");
        Objects.requireNonNull(skuId, "skuId required");
        Objects.requireNonNull(stockStatus, "stockStatus required");
    }

    @Override
    public int compareTo(InventoryKey other) {
        return COMPARATOR.compare(this, other);
    }
}
