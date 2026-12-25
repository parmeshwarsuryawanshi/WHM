package com.warehouseos.outbound.infrastructure;

import com.warehouseos.outbound.domain.SalesOrderEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesOrderJpaRepository extends JpaRepository<SalesOrderEntity, UUID> {
    List<SalesOrderEntity> findAllByTenantIdAndWarehouseId(UUID tenantId, UUID warehouseId);
}
