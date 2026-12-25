package com.warehouseos.organization.application;

import com.warehouseos.organization.domain.Organization;
import com.warehouseos.organization.domain.OwnerAccount;
import com.warehouseos.organization.infrastructure.OrganizationRepository;
import com.warehouseos.organization.infrastructure.OwnerAccountRepository;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OrgId;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OwnerAccountRepository ownerAccountRepository;
    private final TenantScopeGuard scopeGuard;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            OwnerAccountRepository ownerAccountRepository,
            TenantScopeGuard scopeGuard) {
        this.organizationRepository = organizationRepository;
        this.ownerAccountRepository = ownerAccountRepository;
        this.scopeGuard = scopeGuard;
    }

    @Transactional
    public Organization createOrganization(String code, String name) {
        UUID tenantId = scopeGuard.requireTenant().value();
        String normalizedCode = code.trim().toUpperCase();
        if (organizationRepository.existsByTenantIdAndCode(tenantId, normalizedCode)) {
            throw new WosException(WosErrorCode.IDEMPOTENCY_CONFLICT, "Organization code already exists: " + normalizedCode);
        }
        return organizationRepository.save(new Organization(UUID.randomUUID(), tenantId, normalizedCode, name.trim()));
    }

    @Transactional(readOnly = true)
    public List<Organization> listOrganizations() {
        return organizationRepository.findAllByTenantId(scopeGuard.requireTenant().value());
    }

    @Transactional
    public OwnerAccount createOwnerAccount(UUID orgId, String code, String name, OwnerAccount.OwnerType ownerType) {
        UUID tenantId = scopeGuard.requireTenant().value();
        scopeGuard.assertOrgAccess(new OrgId(orgId));
        String normalizedCode = code.trim().toUpperCase();
        if (ownerAccountRepository.existsByTenantIdAndOrgIdAndCode(tenantId, orgId, normalizedCode)) {
            throw new WosException(WosErrorCode.IDEMPOTENCY_CONFLICT, "Owner account code already exists: " + normalizedCode);
        }
        return ownerAccountRepository.save(
                new OwnerAccount(UUID.randomUUID(), tenantId, orgId, normalizedCode, name.trim(), ownerType));
    }

    @Transactional(readOnly = true)
    public List<OwnerAccount> listOwnerAccounts(UUID orgId) {
        UUID tenantId = scopeGuard.requireTenant().value();
        scopeGuard.assertOrgAccess(new OrgId(orgId));
        return ownerAccountRepository.findAllByTenantIdAndOrgId(tenantId, orgId);
    }
}
