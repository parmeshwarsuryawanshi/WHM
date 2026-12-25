package com.warehouseos.shipping.application;

import com.warehouseos.inventory.application.InventoryFacade;
import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.InventoryKey;
import com.warehouseos.inventory.domain.StockMovement;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.OwnerAccountId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.TenantScopeGuard;
import com.warehouseos.shipping.domain.Shipment;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShippingService {

    private final InventoryFacade inventoryFacade;
    private final TenantScopeGuard scopeGuard;

    public ShippingService(InventoryFacade inventoryFacade, TenantScopeGuard scopeGuard) {
        this.inventoryFacade = inventoryFacade;
        this.scopeGuard = scopeGuard;
    }

    public Shipment confirmDispatch(Shipment shipment, String carrierCode, String trackingNumber) {
        UUID tenantId = scopeGuard.requireTenant().value();
        if (!tenantId.equals(shipment.tenantId())) {
            throw new WosException(WosErrorCode.TENANT_FORBIDDEN, "Cross-tenant dispatch rejected.");
        }
        scopeGuard.assertWarehouseAccess(new WarehouseId(shipment.warehouseId()));
        scopeGuard.assertOwnerAccess(new OwnerAccountId(shipment.ownerAccountId()));
        if (shipment.status() != Shipment.Status.READY) {
            throw new WosException(WosErrorCode.WORKFLOW_CONFLICT, "Only READY shipments can be dispatched.");
        }
        return new Shipment(
                shipment.id(), shipment.tenantId(), shipment.orgId(), shipment.warehouseId(), shipment.ownerAccountId(),
                shipment.salesOrderId(), shipment.shipmentNumber(), carrierCode, trackingNumber,
                Shipment.Status.DISPATCHED, Instant.now(), null);
    }

    public Shipment recordPod(Shipment shipment, String podReference) {
        scopeGuard.requireTenant();
        if (shipment.status() != Shipment.Status.DISPATCHED) {
            throw new WosException(WosErrorCode.WORKFLOW_CONFLICT, "POD requires DISPATCHED shipment.");
        }
        if (podReference == null || podReference.isBlank()) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "POD reference is required.");
        }
        return new Shipment(
                shipment.id(), shipment.tenantId(), shipment.orgId(), shipment.warehouseId(), shipment.ownerAccountId(),
                shipment.salesOrderId(), shipment.shipmentNumber(), shipment.carrierCode(), shipment.trackingNumber(),
                Shipment.Status.DELIVERED, shipment.dispatchedAt(), podReference.trim());
    }

    @Transactional
    public Shipment processCustomerReturn(
            UUID idempotencyKey,
            Shipment shipment,
            UUID returnLocationId,
            UUID skuId,
            UUID lotId,
            BigDecimal qtyReturned,
            String reasonCode) {
        UUID tenantId = scopeGuard.requireTenant().value();
        scopeGuard.assertWarehouseAccess(new WarehouseId(shipment.warehouseId()));
        scopeGuard.assertOwnerAccess(new OwnerAccountId(shipment.ownerAccountId()));
        if (qtyReturned == null || qtyReturned.signum() <= 0) {
            throw new WosException(WosErrorCode.VALIDATION_FAILED, "Returned quantity must be positive.");
        }
        InventoryKey key = new InventoryKey(
                tenantId, shipment.orgId(), shipment.warehouseId(), shipment.ownerAccountId(),
                returnLocationId, skuId, lotId, InventoryBalance.StockStatus.QUARANTINE);
        inventoryFacade.postMovements(new InventoryFacade.PostMovementsCommand(
                idempotencyKey,
                UUID.randomUUID(),
                StockMovement.MovementType.RETURN,
                reasonCode == null ? "CUSTOMER_RETURN" : reasonCode,
                "SHIPMENT",
                shipment.id(),
                List.of(new InventoryFacade.MovementLeg(key, qtyReturned))));
        return new Shipment(
                shipment.id(), shipment.tenantId(), shipment.orgId(), shipment.warehouseId(), shipment.ownerAccountId(),
                shipment.salesOrderId(), shipment.shipmentNumber(), shipment.carrierCode(), shipment.trackingNumber(),
                Shipment.Status.RETURNED, shipment.dispatchedAt(), shipment.podReference());
    }
}
