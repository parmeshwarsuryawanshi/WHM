package com.warehouseos.inventory.infrastructure;

import com.warehouseos.inventory.domain.InventoryBalance;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryBalanceRepository extends JpaRepository<InventoryBalance, UUID> {
    List<InventoryBalance> findAllByTenantIdAndWarehouseId(UUID tenantId, UUID warehouseId);
    List<InventoryBalance> findAllByTenantIdAndWarehouseIdAndOwnerAccountId(
            UUID tenantId, UUID warehouseId, UUID ownerAccountId);
    Optional<InventoryBalance> findByTenantIdAndWarehouseIdAndOwnerAccountIdAndLocationIdAndSkuIdAndLotIdAndStockStatus(
            UUID tenantId, UUID warehouseId, UUID ownerAccountId, UUID locationId,
            UUID skuId, UUID lotId, InventoryBalance.StockStatus stockStatus);
}
