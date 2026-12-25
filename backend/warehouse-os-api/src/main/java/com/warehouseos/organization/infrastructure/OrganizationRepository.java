package com.warehouseos.organization.infrastructure;

import com.warehouseos.organization.domain.Organization;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
    boolean existsByTenantIdAndCode(UUID tenantId, String code);
    List<Organization> findAllByTenantId(UUID tenantId);
}
