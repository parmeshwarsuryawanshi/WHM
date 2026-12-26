package com.warehouseos.shipping.infrastructure;

import com.warehouseos.shipping.domain.ShipmentEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShipmentJpaRepository extends JpaRepository<ShipmentEntity, UUID> {
    List<ShipmentEntity> findAllByTenantIdAndWarehouseId(UUID tenantId, UUID warehouseId);
}
