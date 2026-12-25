package com.warehouseos.identity.application;

import com.warehouseos.identity.domain.Role;
import com.warehouseos.identity.infrastructure.RoleRepository;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final TenantScopeGuard scopeGuard;

    public RoleService(RoleRepository roleRepository, TenantScopeGuard scopeGuard) {
        this.roleRepository = roleRepository;
        this.scopeGuard = scopeGuard;
    }

    @Transactional
    public Role createRole(String name, String description) {
        UUID tenantId = scopeGuard.requireTenant().value();
        String trimmed = name.trim();
        if (roleRepository.existsByTenantIdAndName(tenantId, trimmed)) {
            throw new WosException(WosErrorCode.IDEMPOTENCY_CONFLICT, "Role already exists: " + trimmed);
        }
        return roleRepository.save(new Role(UUID.randomUUID(), tenantId, trimmed, description, false));
    }

    @Transactional(readOnly = true)
    public List<Role> listRoles() {
        return roleRepository.findAllByTenantId(scopeGuard.requireTenant().value());
    }
}
