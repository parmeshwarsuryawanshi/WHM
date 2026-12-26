package com.warehouseos.lowcode.infrastructure;

import com.warehouseos.lowcode.domain.EntityDefinition;
import com.warehouseos.lowcode.domain.EntityDefinitionEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntityDefinitionJpaRepository extends JpaRepository<EntityDefinitionEntity, UUID> {
    List<EntityDefinitionEntity> findAllByTenantId(UUID tenantId);
    Optional<EntityDefinitionEntity> findTopByTenantIdAndApiNameAndStatusOrderByVersionDesc(
            UUID tenantId, String apiName, EntityDefinition.ConfigStatus status);
}
