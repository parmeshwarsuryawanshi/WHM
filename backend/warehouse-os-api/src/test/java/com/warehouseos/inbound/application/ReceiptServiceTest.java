package com.warehouseos.inbound.application;

import com.warehouseos.inbound.domain.Receipt;
import com.warehouseos.inventory.application.InventoryFacade;
import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OrgId;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReceiptServiceTest {

    @Mock
    private InventoryFacade inventoryFacade;

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void splitsAcceptedAndDamagedQtyAndMarksPartialReceipt() {
        UUID t = UUID.randomUUID(), o = UUID.randomUUID(), w = UUID.randomUUID(),
                owner = UUID.randomUUID(), dock = UUID.randomUUID(), sku = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(t), UUID.randomUUID(), Set.of(new OrgId(o)), Set.of(new WarehouseId(w)),
                Set.of(new OwnerAccountId(owner)), Set.of("inbound:receive"), "c-grn", "WEB"));
        when(inventoryFacade.postMovements(any())).thenReturn(List.of());

        ReceiptService svc = new ReceiptService(inventoryFacade, new TenantScopeGuard());
        Receipt r = svc.receiveGoods(new ReceiptService.ReceiveGoodsCommand(
                UUID.randomUUID(), o, w, owner, UUID.randomUUID(), "GRN-0001",
                List.of(new Receipt.ReceiptLine(sku, dock, null,
                        new BigDecimal("100"), new BigDecimal("80"), new BigDecimal("5")))));

        assertEquals(Receipt.Status.PARTIALLY_RECEIVED, r.status());
        assertTrue(r.hasDiscrepancy());

        ArgumentCaptor<InventoryFacade.PostMovementsCommand> cap = ArgumentCaptor.forClass(InventoryFacade.PostMovementsCommand.class);
        verify(inventoryFacade).postMovements(cap.capture());
        assertEquals(2, cap.getValue().legs().size());
        assertEquals(InventoryBalance.StockStatus.AVAILABLE, cap.getValue().legs().get(0).key().stockStatus());
        assertEquals(new BigDecimal("75"), cap.getValue().legs().get(0).qtyDelta());
        assertEquals(InventoryBalance.StockStatus.DAMAGED, cap.getValue().legs().get(1).key().stockStatus());
        assertEquals(new BigDecimal("5"), cap.getValue().legs().get(1).qtyDelta());
    }

    @Test
    void rejectsDamagedExceedingReceived() {
        UUID t = UUID.randomUUID(), o = UUID.randomUUID(), w = UUID.randomUUID(), owner = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(t), UUID.randomUUID(), Set.of(new OrgId(o)), Set.of(new WarehouseId(w)),
                Set.of(new OwnerAccountId(owner)), Set.of(), "c-bad", "WEB"));

        ReceiptService svc = new ReceiptService(inventoryFacade, new TenantScopeGuard());
        WosException ex = assertThrows(WosException.class, () -> svc.receiveGoods(new ReceiptService.ReceiveGoodsCommand(
                UUID.randomUUID(), o, w, owner, null, "GRN-BAD",
                List.of(new Receipt.ReceiptLine(UUID.randomUUID(), UUID.randomUUID(), null,
                        new BigDecimal("10"), new BigDecimal("5"), new BigDecimal("6"))))));
        assertEquals(WosErrorCode.VALIDATION_FAILED, ex.getErrorCode());
    }
}
