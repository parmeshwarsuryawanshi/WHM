package com.warehouseos.audit.infrastructure;

import com.warehouseos.audit.domain.AuditLogEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogJpaRepository extends JpaRepository<AuditLogEntity, UUID> {
    List<AuditLogEntity> findAllByTenantIdAndEntityTypeAndEntityId(UUID tenantId, String entityType, UUID entityId);
}
