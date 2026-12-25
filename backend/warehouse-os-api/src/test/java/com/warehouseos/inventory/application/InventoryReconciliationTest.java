package com.warehouseos.inventory.application;

import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.InventoryKey;
import com.warehouseos.inventory.domain.StockMovement;
import com.warehouseos.inventory.infrastructure.InventoryBalanceRepository;
import com.warehouseos.inventory.infrastructure.StockMovementRepository;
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
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryReconciliationTest {

    @Mock
    private InventoryBalanceRepository balanceRepo;

    @Mock
    private StockMovementRepository movementRepo;

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void reconcilesBalancedAndDetectsLedgerDrift() {
        UUID t = UUID.randomUUID(), o = UUID.randomUUID(), w = UUID.randomUUID(),
                owner = UUID.randomUUID(), loc = UUID.randomUUID(), sku = UUID.randomUUID(), actor = UUID.randomUUID();
        InventoryKey key = new InventoryKey(t, o, w, owner, loc, sku, null, InventoryBalance.StockStatus.AVAILABLE);
        InventoryBalance bal = new InventoryBalance(UUID.randomUUID(), key);
        bal.applyDelta(new BigDecimal("80"));

        StockMovement m1 = new StockMovement(UUID.randomUUID(), UUID.randomUUID(), key, StockMovement.MovementType.RECEIPT,
                new BigDecimal("100"), null, "GRN", UUID.randomUUID(), UUID.randomUUID(), actor);
        StockMovement m2 = new StockMovement(UUID.randomUUID(), UUID.randomUUID(), key, StockMovement.MovementType.PICK,
                new BigDecimal("-20"), null, "SO", UUID.randomUUID(), UUID.randomUUID(), actor);

        InventoryReconciliationService recon = new InventoryReconciliationService();
        var ok = recon.reconcile(bal, List.of(m1, m2));
        assertTrue(ok.balanced());
        assertEquals(new BigDecimal("0.000000"), ok.drift());

        bal.applyDelta(new BigDecimal("5"));
        var drift = recon.reconcile(bal, List.of(m1, m2));
        assertFalse(drift.balanced());
        assertEquals(new BigDecimal("5.000000"), drift.drift());
    }

    @Test
    void reservesAndReleasesStockViaFacade() {
        UUID t = UUID.randomUUID(), o = UUID.randomUUID(), w = UUID.randomUUID(),
                owner = UUID.randomUUID(), loc = UUID.randomUUID(), sku = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(t), UUID.randomUUID(),
                Set.of(new OrgId(o)), Set.of(new WarehouseId(w)), Set.of(new OwnerAccountId(owner)),
                Set.of("inventory:reserve"), "c-res", "WEB"));

        InventoryKey key = new InventoryKey(t, o, w, owner, loc, sku, null, InventoryBalance.StockStatus.AVAILABLE);
        InventoryBalance bal = new InventoryBalance(UUID.randomUUID(), key);
        bal.applyDelta(new BigDecimal("50"));

        when(balanceRepo.findByTenantIdAndWarehouseIdAndOwnerAccountIdAndLocationIdAndSkuIdAndLotIdAndStockStatus(
                t, w, owner, loc, sku, null, InventoryBalance.StockStatus.AVAILABLE)).thenReturn(Optional.of(bal));
        when(balanceRepo.save(any(InventoryBalance.class))).thenAnswer(i -> i.getArgument(0));

        InventoryService svc = new InventoryService(balanceRepo, movementRepo, new TenantScopeGuard());
        var reserved = svc.reserveStock(key, new BigDecimal("20"));
        assertEquals(new BigDecimal("30.000000"), reserved.getQtyAvailable());

        WosException tooMuch = assertThrows(WosException.class, () -> svc.reserveStock(key, new BigDecimal("40")));
        assertEquals(WosErrorCode.INSUFFICIENT_STOCK, tooMuch.getErrorCode());

        var released = svc.releaseReservation(key, new BigDecimal("10"));
        assertEquals(new BigDecimal("40.000000"), released.getQtyAvailable());
    }
}
