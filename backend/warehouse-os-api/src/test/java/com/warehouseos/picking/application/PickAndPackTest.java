package com.warehouseos.picking.application;

import com.warehouseos.inventory.application.InventoryFacade;
import com.warehouseos.packing.application.PackingService;
import com.warehouseos.picking.domain.PickTask;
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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PickAndPackTest {

    @Mock
    private InventoryFacade inventoryFacade;

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void validatesBarcodesHandlesShortPickAndPacksCarton() {
        UUID t = UUID.randomUUID(), o = UUID.randomUUID(), w = UUID.randomUUID(),
                owner = UUID.randomUUID(), so = UUID.randomUUID(), loc = UUID.randomUUID(), sku = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(t), UUID.randomUUID(), Set.of(new OrgId(o)), Set.of(new WarehouseId(w)),
                Set.of(new OwnerAccountId(owner)), Set.of("wms:pick", "wms:pack"), "c-pp", "MOBILE"));
        when(inventoryFacade.postMovements(any())).thenReturn(List.of());

        PickingService pickSvc = new PickingService(inventoryFacade, new TenantScopeGuard());
        PickTask task = new PickTask(UUID.randomUUID(), t, o, w, owner, so, loc, "BIN-A1", sku, "SKU-1",
                null, PickTask.PickMode.WAVE, new BigDecimal("10"), BigDecimal.ZERO, PickTask.Status.OPEN, null);

        WosException wrongBin = assertThrows(WosException.class, () ->
                pickSvc.confirmPick(UUID.randomUUID(), task, "BIN-WRONG", "SKU-1", new BigDecimal("10"), null));
        assertEquals(WosErrorCode.VALIDATION_FAILED, wrongBin.getErrorCode());

        WosException noReason = assertThrows(WosException.class, () ->
                pickSvc.confirmPick(UUID.randomUUID(), task, "BIN-A1", "SKU-1", new BigDecimal("7"), " "));
        assertEquals(WosErrorCode.VALIDATION_FAILED, noReason.getErrorCode());

        PickTask shortPicked = pickSvc.confirmPick(
                UUID.randomUUID(), task, "BIN-A1", "SKU-1", new BigDecimal("7"), "BIN_DEPLETED");
        assertEquals(PickTask.Status.SHORT_PICK, shortPicked.status());
        verify(inventoryFacade).releaseReservation(any(), any());
        verify(inventoryFacade).postMovements(any());

        PackingService packSvc = new PackingService(new TenantScopeGuard());
        var carton = packSvc.packCarton(w, owner, so, "ctn-001", new BigDecimal("4.25"));
        assertEquals("CTN-001", carton.cartonCode());
        assertEquals("LBL-CTN-001", carton.labelReference());
    }
}
