package com.warehouseos.warehouse.infrastructure;

import com.warehouseos.warehouse.domain.WarehouseBin;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseBinRepository extends JpaRepository<WarehouseBin, UUID> {
    boolean existsByTenantIdAndBarcode(UUID tenantId, String barcode);
    List<WarehouseBin> findAllByTenantIdAndWarehouseId(UUID tenantId, UUID warehouseId);
}
