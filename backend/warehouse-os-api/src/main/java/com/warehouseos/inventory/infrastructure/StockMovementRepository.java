package com.warehouseos.inventory.infrastructure;

import com.warehouseos.inventory.domain.StockMovement;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {
    boolean existsByTenantIdAndIdempotencyKey(UUID tenantId, UUID idempotencyKey);
    List<StockMovement> findAllByTenantIdAndIdempotencyKey(UUID tenantId, UUID idempotencyKey);
    List<StockMovement> findAllByTenantIdAndWarehouseIdAndSkuIdOrderByCreatedAtDesc(
            UUID tenantId, UUID warehouseId, UUID skuId);
}
