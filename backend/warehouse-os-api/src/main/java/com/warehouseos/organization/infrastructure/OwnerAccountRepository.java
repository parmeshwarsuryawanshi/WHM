package com.warehouseos.organization.infrastructure;

import com.warehouseos.organization.domain.OwnerAccount;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnerAccountRepository extends JpaRepository<OwnerAccount, UUID> {
    boolean existsByTenantIdAndOrgIdAndCode(UUID tenantId, UUID orgId, String code);
    List<OwnerAccount> findAllByTenantIdAndOrgId(UUID tenantId, UUID orgId);
}
