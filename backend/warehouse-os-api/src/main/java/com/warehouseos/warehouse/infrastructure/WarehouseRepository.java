package com.warehouseos.warehouse.infrastructure;

import com.warehouseos.warehouse.domain.Warehouse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse, UUID> {
    boolean existsByTenantIdAndCode(UUID tenantId, String code);
    List<Warehouse> findAllByTenantId(UUID tenantId);
}
