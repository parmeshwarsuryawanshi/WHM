package com.warehouseos.identity.infrastructure;

import com.warehouseos.identity.domain.AppUser;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
    boolean existsByTenantIdAndEmail(UUID tenantId, String email);
    Optional<AppUser> findByTenantIdAndEmail(UUID tenantId, String email);
    List<AppUser> findAllByTenantId(UUID tenantId);
}
