package com.warehouseos.identity.infrastructure;

import com.warehouseos.identity.domain.Role;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    boolean existsByTenantIdAndName(UUID tenantId, String name);
    List<Role> findAllByTenantId(UUID tenantId);
}
