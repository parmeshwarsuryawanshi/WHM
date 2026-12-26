package com.warehouseos.packing.infrastructure;

import com.warehouseos.packing.domain.PackingRecordEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PackingRecordJpaRepository extends JpaRepository<PackingRecordEntity, UUID> {
    List<PackingRecordEntity> findAllByTenantIdAndSalesOrderId(UUID tenantId, UUID salesOrderId);
}
