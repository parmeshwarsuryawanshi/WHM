package com.warehouseos.workflow.infrastructure;

import com.warehouseos.workflow.domain.ApprovalInstance;
import com.warehouseos.workflow.domain.ApprovalInstanceEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalInstanceJpaRepository extends JpaRepository<ApprovalInstanceEntity, UUID> {
    List<ApprovalInstanceEntity> findAllByTenantIdAndStatus(UUID tenantId, ApprovalInstance.Status status);
}
