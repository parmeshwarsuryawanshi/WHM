package com.warehouseos.inbound.infrastructure;

import com.warehouseos.inbound.domain.ReceiptEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceiptJpaRepository extends JpaRepository<ReceiptEntity, UUID> {
    boolean existsByTenantIdAndIdempotencyKey(UUID tenantId, UUID idempotencyKey);
    List<ReceiptEntity> findAllByTenantIdAndWarehouseId(UUID tenantId, UUID warehouseId);
}
