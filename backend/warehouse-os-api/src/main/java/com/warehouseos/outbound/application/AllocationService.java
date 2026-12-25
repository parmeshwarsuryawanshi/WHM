package com.warehouseos.outbound.application;

import com.warehouseos.inventory.application.InventoryFacade;
import com.warehouseos.outbound.domain.AllocationPolicy;
import com.warehouseos.outbound.domain.SalesOrder;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Allocates AVAILABLE stock by policy (FIFO/FEFO/LIFO) and reserves via InventoryFacade (WOS-OUT-001).
 */
@Service
public class AllocationService {

    private final InventoryFacade inventoryFacade;
    private final TenantScopeGuard scopeGuard;

    public AllocationService(InventoryFacade inventoryFacade, TenantScopeGuard scopeGuard) {
        this.inventoryFacade = inventoryFacade;
        this.scopeGuard = scopeGuard;
    }

    public record AllocationResult(
            SalesOrder.Status orderStatus,
            List<AllocationPolicy.AllocationLine> allocations,
            BigDecimal shortfall
    ) {}

    @Transactional
    public AllocationResult allocate(
            UUID warehouseId,
            UUID ownerAccountId,
            BigDecimal demandedQty,
            AllocationPolicy policy,
            List<AllocationPolicy.Candidate> candidates) {
        scopeGuard.requireTenant();
        scopeGuard.assertWarehouseAccess(new WarehouseId(warehouseId));
        scopeGuard.assertOwnerAccess(new OwnerAccountId(ownerAccountId));

        List<AllocationPolicy.Candidate> eligible = candidates.stream()
                .filter(c -> c.key().warehouseId().equals(warehouseId) && c.key().ownerAccountId().equals(ownerAccountId))
                .filter(AllocationPolicy::isEligible)
                .sorted(policy.comparator())
                .toList();

        BigDecimal remaining = demandedQty;
        List<AllocationPolicy.AllocationLine> lines = new ArrayList<>();
        for (AllocationPolicy.Candidate c : eligible) {
            if (remaining.signum() <= 0) {
                break;
            }
            BigDecimal take = remaining.min(c.qtyAvailable());
            inventoryFacade.reserveStock(c.key(), take);
            lines.add(new AllocationPolicy.AllocationLine(c.key(), take));
            remaining = remaining.subtract(take);
        }

        SalesOrder.Status status = remaining.signum() == 0
                ? SalesOrder.Status.ALLOCATED
                : SalesOrder.Status.PARTIALLY_ALLOCATED;
        return new AllocationResult(status, lines, remaining);
    }
}
