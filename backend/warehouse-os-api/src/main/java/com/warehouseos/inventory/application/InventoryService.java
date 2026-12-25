package com.warehouseos.inventory.application;

import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.InventoryKey;
import com.warehouseos.inventory.domain.StockMovement;
import com.warehouseos.inventory.infrastructure.InventoryBalanceRepository;
import com.warehouseos.inventory.infrastructure.StockMovementRepository;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService implements InventoryFacade {

    private final InventoryBalanceRepository balanceRepository;
    private final StockMovementRepository movementRepository;
    private final TenantScopeGuard scopeGuard;

    public InventoryService(
            InventoryBalanceRepository balanceRepository,
            StockMovementRepository movementRepository,
            TenantScopeGuard scopeGuard) {
        this.balanceRepository = balanceRepository;
        this.movementRepository = movementRepository;
        this.scopeGuard = scopeGuard;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryBalance> getBalances(UUID warehouseId, UUID ownerAccountId) {
        UUID tenantId = scopeGuard.requireTenant().value();
        scopeGuard.assertWarehouseAccess(new WarehouseId(warehouseId));
        if (ownerAccountId != null) {
            scopeGuard.assertOwnerAccess(new OwnerAccountId(ownerAccountId));
            return balanceRepository.findAllByTenantIdAndWarehouseIdAndOwnerAccountId(
                    tenantId, warehouseId, ownerAccountId);
        }
        return balanceRepository.findAllByTenantIdAndWarehouseId(tenantId, warehouseId);
    }

    @Override
    @Transactional
    public List<StockMovement> postMovements(PostMovementsCommand cmd) {
        ExecutionContext ctx = ExecutionContextHolder.require();
        UUID tenantId = ctx.tenantId().value();

        if (cmd.idempotencyKey() == null) {
            throw new WosException(WosErrorCode.INVENTORY_VALIDATION, "Idempotency-Key is required.");
        }
        if (movementRepository.existsByTenantIdAndIdempotencyKey(tenantId, cmd.idempotencyKey())) {
            return movementRepository.findAllByTenantIdAndIdempotencyKey(tenantId, cmd.idempotencyKey());
        }
        if (cmd.legs() == null || cmd.legs().isEmpty()) {
            throw new WosException(WosErrorCode.INVENTORY_VALIDATION, "At least one movement leg is required.");
        }
        if ((cmd.movementType() == StockMovement.MovementType.ADJUST
                || cmd.movementType() == StockMovement.MovementType.SCRAP)
                && (cmd.reasonCode() == null || cmd.reasonCode().isBlank())) {
            throw new WosException(WosErrorCode.INVENTORY_VALIDATION, "Reason code is mandatory for ADJUST/SCRAP.");
        }
        if (cmd.movementType() == StockMovement.MovementType.TRANSFER
                || cmd.movementType() == StockMovement.MovementType.PUTAWAY) {
            BigDecimal net = cmd.legs().stream()
                    .map(MovementLeg::qtyDelta)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (net.signum() != 0) {
                throw new WosException(WosErrorCode.INVENTORY_VALIDATION,
                        "TRANSFER/PUTAWAY movements must sum to zero across legs.");
            }
        }

        // Deterministic sort order prevents deadlocks under concurrent updates (WOS-ARC-002)
        List<MovementLeg> sortedLegs = cmd.legs().stream()
                .sorted(Comparator.comparing(MovementLeg::key))
                .toList();

        List<StockMovement> recorded = new ArrayList<>(sortedLegs.size());
        for (MovementLeg leg : sortedLegs) {
            InventoryKey key = leg.key();
            if (!tenantId.equals(key.tenantId())) {
                throw new WosException(WosErrorCode.TENANT_FORBIDDEN, "Cross-tenant movement rejected.");
            }
            scopeGuard.assertWarehouseAccess(new WarehouseId(key.warehouseId()));
            scopeGuard.assertOwnerAccess(new OwnerAccountId(key.ownerAccountId()));
            if (leg.qtyDelta() == null || leg.qtyDelta().signum() == 0) {
                throw new WosException(WosErrorCode.INVENTORY_VALIDATION, "Movement delta cannot be zero.");
            }

            InventoryBalance balance = balanceRepository
                    .findByTenantIdAndWarehouseIdAndOwnerAccountIdAndLocationIdAndSkuIdAndLotIdAndStockStatus(
                            tenantId, key.warehouseId(), key.ownerAccountId(),
                            key.locationId(), key.skuId(), key.lotId(), key.stockStatus())
                    .orElseGet(() -> new InventoryBalance(UUID.randomUUID(), key));

            try {
                balance.applyDelta(leg.qtyDelta());
            } catch (IllegalStateException ex) {
                throw new WosException(WosErrorCode.INSUFFICIENT_STOCK, ex.getMessage());
            }
            balanceRepository.save(balance);

            StockMovement movement = new StockMovement(
                    UUID.randomUUID(),
                    cmd.transactionRefId(),
                    key,
                    cmd.movementType(),
                    leg.qtyDelta(),
                    cmd.reasonCode(),
                    cmd.referenceType(),
                    cmd.referenceId(),
                    cmd.idempotencyKey(),
                    ctx.userId());
            recorded.add(movementRepository.save(movement));
        }
        return recorded;
    }

    @Override
    @Transactional
    public InventoryBalance reserveStock(InventoryKey key, BigDecimal qty) {
        UUID tenantId = scopeGuard.requireTenant().value();
        if (!tenantId.equals(key.tenantId())) {
            throw new WosException(WosErrorCode.TENANT_FORBIDDEN, "Cross-tenant reservation rejected.");
        }
        scopeGuard.assertWarehouseAccess(new WarehouseId(key.warehouseId()));
        scopeGuard.assertOwnerAccess(new OwnerAccountId(key.ownerAccountId()));
        InventoryBalance balance = balanceRepository
                .findByTenantIdAndWarehouseIdAndOwnerAccountIdAndLocationIdAndSkuIdAndLotIdAndStockStatus(
                        tenantId, key.warehouseId(), key.ownerAccountId(),
                        key.locationId(), key.skuId(), key.lotId(), key.stockStatus())
                .orElseThrow(() -> new WosException(WosErrorCode.INSUFFICIENT_STOCK, "No stock balance found to reserve."));
        try {
            balance.reserve(qty);
        } catch (IllegalStateException ex) {
            throw new WosException(WosErrorCode.INSUFFICIENT_STOCK, ex.getMessage());
        }
        return balanceRepository.save(balance);
    }

    @Override
    @Transactional
    public InventoryBalance releaseReservation(InventoryKey key, BigDecimal qty) {
        UUID tenantId = scopeGuard.requireTenant().value();
        if (!tenantId.equals(key.tenantId())) {
            throw new WosException(WosErrorCode.TENANT_FORBIDDEN, "Cross-tenant release rejected.");
        }
        scopeGuard.assertWarehouseAccess(new WarehouseId(key.warehouseId()));
        scopeGuard.assertOwnerAccess(new OwnerAccountId(key.ownerAccountId()));
        InventoryBalance balance = balanceRepository
                .findByTenantIdAndWarehouseIdAndOwnerAccountIdAndLocationIdAndSkuIdAndLotIdAndStockStatus(
                        tenantId, key.warehouseId(), key.ownerAccountId(),
                        key.locationId(), key.skuId(), key.lotId(), key.stockStatus())
                .orElseThrow(() -> new WosException(WosErrorCode.NOT_FOUND, "No stock balance found to release."));
        try {
            balance.releaseReservation(qty);
        } catch (IllegalStateException ex) {
            throw new WosException(WosErrorCode.INVENTORY_VALIDATION, ex.getMessage());
        }
        return balanceRepository.save(balance);
    }
}
