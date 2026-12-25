package com.warehouseos.platform.application;

import com.warehouseos.platform.domain.Tenant;
import com.warehouseos.platform.infrastructure.TenantRepository;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Transactional
    public Tenant createTenant(String code, String name, Tenant.PlanTier planTier) {
        String normalizedCode = code.trim().toLowerCase();
        if (tenantRepository.existsByCode(normalizedCode)) {
            throw new WosException(WosErrorCode.IDEMPOTENCY_CONFLICT, "Tenant code already exists: " + normalizedCode);
        }
        Tenant tenant = new Tenant(UUID.randomUUID(), normalizedCode, name.trim(), planTier);
        return tenantRepository.save(tenant);
    }

    @Transactional(readOnly = true)
    public Tenant getTenant(UUID id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new WosException(WosErrorCode.NOT_FOUND, "Tenant not found: " + id));
    }

    @Transactional
    public Tenant suspendTenant(UUID id) {
        Tenant tenant = getTenant(id);
        tenant.suspend();
        return tenantRepository.save(tenant);
    }
}
