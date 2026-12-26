package com.warehouseos.inbound.infrastructure;

import com.warehouseos.inbound.domain.PutawayTaskEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PutawayTaskJpaRepository extends JpaRepository<PutawayTaskEntity, UUID> {
    List<PutawayTaskEntity> findAllByTenantIdAndWarehouseId(UUID tenantId, UUID warehouseId);
}
