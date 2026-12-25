package com.warehouseos.organization.application;

import com.warehouseos.organization.domain.Organization;
import com.warehouseos.organization.domain.OwnerAccount;
import com.warehouseos.organization.infrastructure.OrganizationRepository;
import com.warehouseos.organization.infrastructure.OwnerAccountRepository;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OrgId;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganizationServiceTest {

    @Mock
    private OrganizationRepository orgRepo;

    @Mock
    private OwnerAccountRepository ownerRepo;

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void createsOrgAnd3plOwnerScopedToTenant() {
        UUID tenantId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(tenantId), UUID.randomUUID(), Set.of(new OrgId(orgId)), Set.of(), Set.of(), Set.of(), "c2", "WEB"));

        when(orgRepo.existsByTenantIdAndCode(tenantId, "HQ")).thenReturn(false);
        when(orgRepo.save(any(Organization.class))).thenAnswer(i -> i.getArgument(0));
        when(ownerRepo.existsByTenantIdAndOrgIdAndCode(tenantId, orgId, "CLIENT-A")).thenReturn(false);
        when(ownerRepo.save(any(OwnerAccount.class))).thenAnswer(i -> i.getArgument(0));

        OrganizationService service = new OrganizationService(orgRepo, ownerRepo, new TenantScopeGuard());
        Organization org = service.createOrganization("hq", "Headquarters");
        OwnerAccount oa = service.createOwnerAccount(orgId, "client-a", "Client A", OwnerAccount.OwnerType.THREE_PL_CLIENT);

        assertEquals(tenantId, org.getTenantId());
        assertEquals("HQ", org.getCode());
        assertEquals(OwnerAccount.OwnerType.THREE_PL_CLIENT, oa.getOwnerType());
    }

    @Test
    void blocksOwnerCreationForUnauthorizedOrg() {
        UUID tenantId = UUID.randomUUID();
        UUID allowedOrg = UUID.randomUUID();
        UUID otherOrg = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(tenantId), UUID.randomUUID(), Set.of(new OrgId(allowedOrg)), Set.of(), Set.of(), Set.of(), "c3", "WEB"));

        OrganizationService service = new OrganizationService(orgRepo, ownerRepo, new TenantScopeGuard());
        WosException ex = assertThrows(WosException.class,
                () -> service.createOwnerAccount(otherOrg, "x", "X", OwnerAccount.OwnerType.INTERNAL));
        assertEquals(WosErrorCode.FORBIDDEN, ex.getErrorCode());
    }
}
