package com.warehouseos.picking.infrastructure;

import com.warehouseos.picking.domain.PickTaskEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PickTaskJpaRepository extends JpaRepository<PickTaskEntity, UUID> {
    List<PickTaskEntity> findAllByTenantIdAndWarehouseId(UUID tenantId, UUID warehouseId);
}
