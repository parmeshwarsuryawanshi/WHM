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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryBalanceRepository balanceRepo;

    @Mock
    private StockMovementRepository movementRepo;

    private UUID tenantId, orgId, whId, ownerA, ownerB, binA, binB, skuId;
    private InventoryService service;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
        orgId = UUID.randomUUID();
        whId = UUID.randomUUID();
        ownerA = UUID.randomUUID();
        ownerB = UUID.randomUUID();
        binA = UUID.randomUUID();
        binB = UUID.randomUUID();
        skuId = UUID.randomUUID();

        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(tenantId), UUID.randomUUID(),
                Set.of(new OrgId(orgId)), Set.of(new WarehouseId(whId)), Set.of(new OwnerAccountId(ownerA)),
                Set.of("inventory:write", "inventory:read"), "corr-inv", "WEB"));
        service = new InventoryService(balanceRepo, movementRepo, new TenantScopeGuard());
    }

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void postsReceiptAndMaintainsAvailableEquation() {
        InventoryKey key = new InventoryKey(tenantId, orgId, whId, ownerA, binA, skuId, null, InventoryBalance.StockStatus.AVAILABLE);
        UUID idem = UUID.randomUUID();

        when(movementRepo.existsByTenantIdAndIdempotencyKey(tenantId, idem)).thenReturn(false);
        when(balanceRepo.findByTenantIdAndWarehouseIdAndOwnerAccountIdAndLocationIdAndSkuIdAndLotIdAndStockStatus(
                tenantId, whId, ownerA, binA, skuId, null, InventoryBalance.StockStatus.AVAILABLE))
                .thenReturn(Optional.empty());
        when(balanceRepo.save(any(InventoryBalance.class))).thenAnswer(i -> i.getArgument(0));
        when(movementRepo.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));

        var result = service.postMovements(new InventoryFacade.PostMovementsCommand(
                idem, UUID.randomUUID(), StockMovement.MovementType.RECEIPT, null, "GRN", UUID.randomUUID(),
                List.of(new InventoryFacade.MovementLeg(key, new BigDecimal("100")))));

        assertEquals(1, result.size());
        assertEquals(new BigDecimal("100.000000"), result.get(0).getQtyDelta());

        InventoryBalance b = new InventoryBalance(UUID.randomUUID(), key);
        b.applyDelta(new BigDecimal("100"));
        b.reserve(new BigDecimal("35"));
        assertEquals(new BigDecimal("65.000000"), b.getQtyAvailable());
        b.releaseReservation(new BigDecimal("10"));
        assertEquals(new BigDecimal("75.000000"), b.getQtyAvailable());
    }

    @Test
    void rejectsUnbalancedTransferMissingReasonAndNegativeStock() {
        InventoryKey keyA = new InventoryKey(tenantId, orgId, whId, ownerA, binA, skuId, null, InventoryBalance.StockStatus.AVAILABLE);
        InventoryKey keyB = new InventoryKey(tenantId, orgId, whId, ownerA, binB, skuId, null, InventoryBalance.StockStatus.AVAILABLE);

        WosException unbalanced = assertThrows(WosException.class, () -> service.postMovements(
                new InventoryFacade.PostMovementsCommand(
                        UUID.randomUUID(), UUID.randomUUID(), StockMovement.MovementType.TRANSFER, null, null, null,
                        List.of(
                                new InventoryFacade.MovementLeg(keyA, new BigDecimal("-20")),
                                new InventoryFacade.MovementLeg(keyB, new BigDecimal("15"))))));
        assertEquals(WosErrorCode.INVENTORY_VALIDATION, unbalanced.getErrorCode());

        WosException noReason = assertThrows(WosException.class, () -> service.postMovements(
                new InventoryFacade.PostMovementsCommand(
                        UUID.randomUUID(), UUID.randomUUID(), StockMovement.MovementType.ADJUST, " ", null, null,
                        List.of(new InventoryFacade.MovementLeg(keyA, new BigDecimal("-5"))))));
        assertEquals(WosErrorCode.INVENTORY_VALIDATION, noReason.getErrorCode());

        UUID idem = UUID.randomUUID();
        when(movementRepo.existsByTenantIdAndIdempotencyKey(tenantId, idem)).thenReturn(false);
        when(balanceRepo.findByTenantIdAndWarehouseIdAndOwnerAccountIdAndLocationIdAndSkuIdAndLotIdAndStockStatus(
                tenantId, whId, ownerA, binA, skuId, null, InventoryBalance.StockStatus.AVAILABLE))
                .thenReturn(Optional.empty());
        WosException neg = assertThrows(WosException.class, () -> service.postMovements(
                new InventoryFacade.PostMovementsCommand(
                        idem, UUID.randomUUID(), StockMovement.MovementType.ADJUST, "COUNT", null, null,
                        List.of(new InventoryFacade.MovementLeg(keyA, new BigDecimal("-1"))))));
        assertEquals(WosErrorCode.INSUFFICIENT_STOCK, neg.getErrorCode());
    }

    @Test
    void blocksUnauthorized3plOwnerAndReplaysIdempotentRequest() {
        InventoryKey otherOwnerKey = new InventoryKey(tenantId, orgId, whId, ownerB, binA, skuId, null, InventoryBalance.StockStatus.AVAILABLE);
        UUID idem = UUID.randomUUID();
        when(movementRepo.existsByTenantIdAndIdempotencyKey(tenantId, idem)).thenReturn(false);

        WosException ownerEx = assertThrows(WosException.class, () -> service.postMovements(
                new InventoryFacade.PostMovementsCommand(
                        idem, UUID.randomUUID(), StockMovement.MovementType.RECEIPT, null, null, null,
                        List.of(new InventoryFacade.MovementLeg(otherOwnerKey, new BigDecimal("10"))))));
        assertEquals(WosErrorCode.FORBIDDEN, ownerEx.getErrorCode());

        UUID replayKey = UUID.randomUUID();
        StockMovement cached = new StockMovement(
                UUID.randomUUID(), UUID.randomUUID(),
                new InventoryKey(tenantId, orgId, whId, ownerA, binA, skuId, null, InventoryBalance.StockStatus.AVAILABLE),
                StockMovement.MovementType.RECEIPT, new BigDecimal("5"), null, null, null, replayKey, UUID.randomUUID());
        when(movementRepo.existsByTenantIdAndIdempotencyKey(tenantId, replayKey)).thenReturn(true);
        when(movementRepo.findAllByTenantIdAndIdempotencyKey(tenantId, replayKey)).thenReturn(List.of(cached));

        var replayed = service.postMovements(new InventoryFacade.PostMovementsCommand(
                replayKey, UUID.randomUUID(), StockMovement.MovementType.RECEIPT, null, null, null, List.of()));
        assertEquals(1, replayed.size());
        assertEquals(cached.getId(), replayed.get(0).getId());
    }
}
