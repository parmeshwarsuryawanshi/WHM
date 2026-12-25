package com.warehouseos.outbound.application;

import com.warehouseos.inventory.application.InventoryFacade;
import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.InventoryKey;
import com.warehouseos.outbound.domain.AllocationPolicy;
import com.warehouseos.outbound.domain.SalesOrder;
import com.warehouseos.shared.domain.DomainPrimitives.OrgId;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AllocationServiceTest {

    @Mock
    private InventoryFacade inventoryFacade;

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void fefoPicksEarliestExpirySkipsQuarantineAndReportsShortfall() {
        UUID t = UUID.randomUUID(), o = UUID.randomUUID(), w = UUID.randomUUID(),
                owner = UUID.randomUUID(), b1 = UUID.randomUUID(), b2 = UUID.randomUUID(), sku = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(t), UUID.randomUUID(), Set.of(new OrgId(o)), Set.of(new WarehouseId(w)),
                Set.of(new OwnerAccountId(owner)), Set.of("outbound:allocate"), "c-alc", "WEB"));

        InventoryKey lotLater = new InventoryKey(t, o, w, owner, b1, sku, UUID.randomUUID(), InventoryBalance.StockStatus.AVAILABLE);
        InventoryKey lotSoon = new InventoryKey(t, o, w, owner, b2, sku, UUID.randomUUID(), InventoryBalance.StockStatus.AVAILABLE);
        InventoryKey lotQuarantine = new InventoryKey(t, o, w, owner, b2, sku, UUID.randomUUID(), InventoryBalance.StockStatus.QUARANTINE);

        AllocationService svc = new AllocationService(inventoryFacade, new TenantScopeGuard());
        var res = svc.allocate(w, owner, new BigDecimal("50"), AllocationPolicy.FEFO, List.of(
                new AllocationPolicy.Candidate(lotLater, new BigDecimal("20"), LocalDate.of(2028, 1, 1), 1),
                new AllocationPolicy.Candidate(lotQuarantine, new BigDecimal("100"), LocalDate.of(2026, 1, 1), 0),
                new AllocationPolicy.Candidate(lotSoon, new BigDecimal("25"), LocalDate.of(2027, 2, 1), 2)
        ));

        assertEquals(SalesOrder.Status.PARTIALLY_ALLOCATED, res.orderStatus());
        assertEquals(2, res.allocations().size());
        assertEquals(lotSoon, res.allocations().get(0).key());
        assertEquals(new BigDecimal("25"), res.allocations().get(0).qtyAllocated());
        assertEquals(lotLater, res.allocations().get(1).key());
        assertEquals(new BigDecimal("20"), res.allocations().get(1).qtyAllocated());
        assertEquals(new BigDecimal("5"), res.shortfall());

        verify(inventoryFacade).reserveStock(lotSoon, new BigDecimal("25"));
        verify(inventoryFacade).reserveStock(lotLater, new BigDecimal("20"));
    }
}
