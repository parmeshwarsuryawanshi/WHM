package com.warehouseos.warehouse.application;

import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OrgId;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
import com.warehouseos.warehouse.domain.Warehouse;
import com.warehouseos.warehouse.domain.WarehouseBin;
import com.warehouseos.warehouse.infrastructure.WarehouseBinRepository;
import com.warehouseos.warehouse.infrastructure.WarehouseRepository;
import java.math.BigDecimal;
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
class WarehouseServiceTest {

    @Mock
    private WarehouseRepository warehouseRepo;

    @Mock
    private WarehouseBinRepository binRepo;

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void createsWarehouseAndBinWithCapacityAndBarcodeChecks() {
        UUID tenantId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();
        UUID whId = UUID.randomUUID();
        UUID zoneId = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(tenantId), UUID.randomUUID(), Set.of(new OrgId(orgId)), Set.of(new WarehouseId(whId)),
                Set.of(), Set.of("warehouse:admin"), "c1", "WEB"));

        when(warehouseRepo.existsByTenantIdAndCode(tenantId, "WH-PUN-01")).thenReturn(false);
        when(warehouseRepo.save(any(Warehouse.class))).thenAnswer(i -> i.getArgument(0));
        when(binRepo.existsByTenantIdAndBarcode(tenantId, "BIN-A01-R01")).thenReturn(false);
        when(binRepo.save(any(WarehouseBin.class))).thenAnswer(i -> i.getArgument(0));

        WarehouseService service = new WarehouseService(warehouseRepo, binRepo, new TenantScopeGuard());
        Warehouse wh = service.createWarehouse(orgId, "wh-pun-01", "Pune Hub", Warehouse.WarehouseType.THREE_PL);
        WarehouseBin bin = service.createBin(
                whId, zoneId, "a01-r01-s01", "bin-a01-r01", "A01", "R01", "S01",
                WarehouseBin.LocationType.PICK_FACE, new BigDecimal("500.00"), new BigDecimal("2.50"));

        assertEquals("WH-PUN-01", wh.getCode());
        assertEquals(Warehouse.WarehouseType.THREE_PL, wh.getWarehouseType());
        assertEquals("BIN-A01-R01", bin.getBarcode());
        assertEquals(WarehouseBin.LocationType.PICK_FACE, bin.getLocationType());
    }

    @Test
    void rejectsNegativeBinCapacityAndUnauthorizedWarehouse() {
        UUID tenantId = UUID.randomUUID();
        UUID allowedWh = UUID.randomUUID();
        UUID otherWh = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(tenantId), UUID.randomUUID(), Set.of(), Set.of(new WarehouseId(allowedWh)),
                Set.of(), Set.of(), "c2", "WEB"));

        WarehouseService service = new WarehouseService(warehouseRepo, binRepo, new TenantScopeGuard());

        WosException capEx = assertThrows(WosException.class, () -> service.createBin(
                allowedWh, UUID.randomUUID(), "B1", "BC1", "A", "R", "S",
                WarehouseBin.LocationType.BULK, new BigDecimal("-10"), null));
        assertEquals(WosErrorCode.VALIDATION_FAILED, capEx.getErrorCode());

        WosException authEx = assertThrows(WosException.class, () -> service.listBins(otherWh));
        assertEquals(WosErrorCode.FORBIDDEN, authEx.getErrorCode());
    }
}
