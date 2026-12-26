package com.warehouseos.workflow.infrastructure;

import com.warehouseos.workflow.domain.WorkflowDefinition;
import com.warehouseos.workflow.domain.WorkflowDefinitionEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowDefinitionJpaRepository extends JpaRepository<WorkflowDefinitionEntity, UUID> {
    List<WorkflowDefinitionEntity> findAllByTenantId(UUID tenantId);
    Optional<WorkflowDefinitionEntity> findTopByTenantIdAndApiNameAndStatusOrderByVersionDesc(
            UUID tenantId, String apiName, WorkflowDefinition.Status status);
}
