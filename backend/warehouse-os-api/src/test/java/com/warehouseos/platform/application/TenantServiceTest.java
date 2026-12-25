package com.warehouseos.platform.application;

import com.warehouseos.platform.domain.Tenant;
import com.warehouseos.platform.infrastructure.TenantRepository;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantServiceTest {

    @Mock
    private TenantRepository tenantRepository;

    @InjectMocks
    private TenantService tenantService;

    @Test
    void createsNormalizedActiveTenant() {
        when(tenantRepository.existsByCode("acme-3pl")).thenReturn(false);
        when(tenantRepository.save(any(Tenant.class))).thenAnswer(inv -> inv.getArgument(0));

        Tenant t = tenantService.createTenant("  ACME-3PL ", "Acme Logistics", Tenant.PlanTier.ENTERPRISE);

        assertEquals("acme-3pl", t.getCode());
        assertEquals("Acme Logistics", t.getName());
        assertEquals(Tenant.Status.ACTIVE, t.getStatus());
        assertEquals(Tenant.PlanTier.ENTERPRISE, t.getPlanTier());
    }

    @Test
    void rejectsDuplicateTenantCode() {
        when(tenantRepository.existsByCode("dup")).thenReturn(true);

        WosException ex = assertThrows(
                WosException.class,
                () -> tenantService.createTenant("dup", "Dup Co", Tenant.PlanTier.STARTER));
        assertEquals(WosErrorCode.IDEMPOTENCY_CONFLICT, ex.getErrorCode());
    }

    @Test
    void suspendsExistingTenant() {
        UUID id = UUID.randomUUID();
        Tenant tenant = new Tenant(id, "demo", "Demo", Tenant.PlanTier.GROWTH);
        when(tenantRepository.findById(id)).thenReturn(Optional.of(tenant));
        when(tenantRepository.save(any(Tenant.class))).thenAnswer(inv -> inv.getArgument(0));

        Tenant suspended = tenantService.suspendTenant(id);
        assertEquals(Tenant.Status.SUSPENDED, suspended.getStatus());
    }
}
