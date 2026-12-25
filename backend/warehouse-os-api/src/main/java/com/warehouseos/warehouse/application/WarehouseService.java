package com.warehouseos.warehouse.application;

import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OrgId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.TenantScopeGuard;
import com.warehouseos.warehouse.domain.Warehouse;
import com.warehouseos.warehouse.domain.WarehouseBin;
import com.warehouseos.warehouse.infrastructure.WarehouseBinRepository;
import com.warehouseos.warehouse.infrastructure.WarehouseRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseBinRepository binRepository;
    private final TenantScopeGuard scopeGuard;

    public WarehouseService(
            WarehouseRepository warehouseRepository,
            WarehouseBinRepository binRepository,
            TenantScopeGuard scopeGuard) {
        this.warehouseRepository = warehouseRepository;
        this.binRepository = binRepository;
        this.scopeGuard = scopeGuard;
    }

    @Transactional
    public Warehouse createWarehouse(UUID orgId, String code, String name, Warehouse.WarehouseType type) {
        UUID tenantId = scopeGuard.requireTenant().value();
        scopeGuard.assertOrgAccess(new OrgId(orgId));
        String normalizedCode = code.trim().toUpperCase();
        if (warehouseRepository.existsByTenantIdAndCode(tenantId, normalizedCode)) {
            throw new WosException(WosErrorCode.IDEMPOTENCY_CONFLICT, "Warehouse code already exists: " + normalizedCode);
        }
        return warehouseRepository.save(
                new Warehouse(UUID.randomUUID(), tenantId, orgId, normalizedCode, name.trim(), type));
    }

    @Transactional(readOnly = true)
    public List<Warehouse> listWarehouses() {
        return warehouseRepository.findAllByTenantId(scopeGuard.requireTenant().value());
    }

    @Transactional
    public WarehouseBin createBin(
            UUID warehouseId,
            UUID zoneId,
            String code,
            String barcode,
            String aisle,
            String rack,
            String shelf,
            WarehouseBin.LocationType locationType,
            BigDecimal maxWeightKg,
            BigDecimal maxVolumeM3) {
        UUID tenantId = scopeGuard.requireTenant().value();
        scopeGuard.assertWarehouseAccess(new WarehouseId(warehouseId));
        if (maxWeightKg != null && maxWeightKg.signum() <= 0) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "maxWeightKg must be positive.");
        }
        if (maxVolumeM3 != null && maxVolumeM3.signum() <= 0) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "maxVolumeM3 must be positive.");
        }
        String normalizedBarcode = barcode.trim().toUpperCase();
        if (binRepository.existsByTenantIdAndBarcode(tenantId, normalizedBarcode)) {
            throw new WosException(WosErrorCode.IDEMPOTENCY_CONFLICT, "Location barcode already exists: " + normalizedBarcode);
        }
        WarehouseBin bin = new WarehouseBin(
                UUID.randomUUID(),
                tenantId,
                warehouseId,
                zoneId,
                code.trim().toUpperCase(),
                normalizedBarcode,
                aisle,
                rack,
                shelf,
                locationType,
                maxWeightKg,
                maxVolumeM3);
        return binRepository.save(bin);
    }

    @Transactional(readOnly = true)
    public List<WarehouseBin> listBins(UUID warehouseId) {
        UUID tenantId = scopeGuard.requireTenant().value();
        scopeGuard.assertWarehouseAccess(new WarehouseId(warehouseId));
        return binRepository.findAllByTenantIdAndWarehouseId(tenantId, warehouseId);
    }
}
