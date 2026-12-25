package com.warehouseos.inbound.application;

import com.warehouseos.inbound.domain.PutawayTask;
import com.warehouseos.inventory.application.InventoryFacade;
import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.StockMovement;
import com.warehouseos.quality.application.QualityInspectionService;
import com.warehouseos.shared.domain.DomainPrimitives.OrgId;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QualityAndPutawayTest {

    @Mock
    private InventoryFacade inventoryFacade;

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void confirmsDirectedPutawayWithBalancedLegsAndQcPass() {
        UUID t = UUID.randomUUID(), o = UUID.randomUUID(), w = UUID.randomUUID(),
                owner = UUID.randomUUID(), dock = UUID.randomUUID(), bin = UUID.randomUUID(), sku = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(t), UUID.randomUUID(), Set.of(new OrgId(o)), Set.of(new WarehouseId(w)),
                Set.of(new OwnerAccountId(owner)), Set.of("inbound:putaway", "quality:inspect"), "c-qp", "WEB"));
        when(inventoryFacade.postMovements(any())).thenReturn(List.of());

        PutawayService putawayService = new PutawayService(inventoryFacade, new TenantScopeGuard());
        PutawayTask task = new PutawayTask(UUID.randomUUID(), t, o, w, owner, UUID.randomUUID(),
                sku, null, dock, bin, new BigDecimal("50"), PutawayTask.Status.OPEN, Instant.now());
        PutawayTask done = putawayService.confirmPutaway(UUID.randomUUID(), task, new BigDecimal("50"));
        assertEquals(PutawayTask.Status.COMPLETED, done.status());

        ArgumentCaptor<InventoryFacade.PostMovementsCommand> cap = ArgumentCaptor.forClass(InventoryFacade.PostMovementsCommand.class);
        verify(inventoryFacade).postMovements(cap.capture());
        assertEquals(StockMovement.MovementType.PUTAWAY, cap.getValue().movementType());
        assertEquals(new BigDecimal("-50"), cap.getValue().legs().get(0).qtyDelta());
        assertEquals(new BigDecimal("50"), cap.getValue().legs().get(1).qtyDelta());

        QualityInspectionService qc = new QualityInspectionService(inventoryFacade, new TenantScopeGuard());
        var status = qc.recordDisposition(new QualityInspectionService.InspectionCommand(
                UUID.randomUUID(), o, w, owner, dock, sku, null, new BigDecimal("10"),
                QualityInspectionService.Disposition.PASS, "Looks good"));
        assertEquals(InventoryBalance.StockStatus.AVAILABLE, status);
    }
}
