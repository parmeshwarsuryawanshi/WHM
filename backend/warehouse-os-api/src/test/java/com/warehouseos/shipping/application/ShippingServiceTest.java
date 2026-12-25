package com.warehouseos.shipping.application;

import com.warehouseos.inventory.application.InventoryFacade;
import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.StockMovement;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OrgId;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
import com.warehouseos.shipping.domain.Shipment;
import java.math.BigDecimal;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShippingServiceTest {

    @Mock
    private InventoryFacade inventoryFacade;

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void dispatchesRecordsPodAndRoutesCustomerReturnToQuarantine() {
        UUID t = UUID.randomUUID(), o = UUID.randomUUID(), w = UUID.randomUUID(), owner = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(t), UUID.randomUUID(), Set.of(new OrgId(o)), Set.of(new WarehouseId(w)),
                Set.of(new OwnerAccountId(owner)), Set.of("wms:ship"), "c-ship", "WEB"));
        when(inventoryFacade.postMovements(any())).thenReturn(List.of());

        ShippingService svc = new ShippingService(inventoryFacade, new TenantScopeGuard());
        Shipment ready = new Shipment(UUID.randomUUID(), t, o, w, owner, UUID.randomUUID(),
                "SHP-0001", null, null, Shipment.Status.READY, null, null);

        Shipment dispatched = svc.confirmDispatch(ready, "BLUEDART", "TRK-991");
        assertEquals(Shipment.Status.DISPATCHED, dispatched.status());
        assertNotNull(dispatched.dispatchedAt());

        WosException doubleDispatch = assertThrows(WosException.class, () -> svc.confirmDispatch(dispatched, "X", "Y"));
        assertEquals(WosErrorCode.WORKFLOW_CONFLICT, doubleDispatch.getErrorCode());

        Shipment delivered = svc.recordPod(dispatched, "POD-SIG-442");
        assertEquals(Shipment.Status.DELIVERED, delivered.status());

        Shipment returned = svc.processCustomerReturn(
                UUID.randomUUID(), delivered, UUID.randomUUID(), UUID.randomUUID(), null, new BigDecimal("3"), "DAMAGED_BOX");
        assertEquals(Shipment.Status.RETURNED, returned.status());

        ArgumentCaptor<InventoryFacade.PostMovementsCommand> cap = ArgumentCaptor.forClass(InventoryFacade.PostMovementsCommand.class);
        verify(inventoryFacade).postMovements(cap.capture());
        assertEquals(StockMovement.MovementType.RETURN, cap.getValue().movementType());
        assertEquals(InventoryBalance.StockStatus.QUARANTINE, cap.getValue().legs().get(0).key().stockStatus());
    }
}
