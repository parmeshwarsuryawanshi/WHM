package com.warehouseos.analytics.application;

import com.warehouseos.audit.application.AuditService;
import com.warehouseos.inventory.domain.InventoryBalance;
import com.warehouseos.inventory.domain.InventoryKey;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalyticsAndAuditTest {

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void aggregatesKpisExportsCsvAndCapturesAuditEvent() {
        UUID t = UUID.randomUUID(), o = UUID.randomUUID(), w = UUID.randomUUID(),
                owner = UUID.randomUUID(), l1 = UUID.randomUUID(), l2 = UUID.randomUUID(), s1 = UUID.randomUUID();
        InventoryBalance b1 = new InventoryBalance(UUID.randomUUID(),
                new InventoryKey(t, o, w, owner, l1, s1, null, InventoryBalance.StockStatus.AVAILABLE));
        b1.applyDelta(new BigDecimal("100"));
        b1.reserve(new BigDecimal("25"));

        InventoryBalance b2 = new InventoryBalance(UUID.randomUUID(),
                new InventoryKey(t, o, w, owner, l2, s1, null, InventoryBalance.StockStatus.AVAILABLE));
        b2.applyDelta(new BigDecimal("50"));

        AnalyticsService analytics = new AnalyticsService();
        var kpi = analytics.summarize(List.of(b1, b2));
        assertEquals(new BigDecimal("150.000000"), kpi.totalOnHand());
        assertEquals(new BigDecimal("25.000000"), kpi.totalReserved());
        assertEquals(new BigDecimal("125.000000"), kpi.totalAvailable());
        assertEquals(1, kpi.distinctSkus());
        assertEquals(2, kpi.distinctLocations());

        String csv = analytics.exportBalancesCsv(List.of(b1));
        assertTrue(csv.startsWith("warehouseId,ownerAccountId,locationId,skuId"));
        assertTrue(csv.contains("75.000000"));

        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(t), UUID.randomUUID(), Set.of(), Set.of(), Set.of(), Set.of(), "corr-aud", "WEB"));
        var ev = new AuditService().capture("ADJUST", "INVENTORY_BALANCE", b1.getId(), "{}", "{\"qty\":\"100\"}");
        assertEquals(t, ev.tenantId());
        assertEquals("corr-aud", ev.correlationId());
    }
}
