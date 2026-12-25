package com.warehouseos.analytics.application;

import com.warehouseos.inventory.domain.InventoryBalance;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Operational KPI aggregation and CSV export service (WOS-ANA-001).
 */
@Service
public class AnalyticsService {

    public record InventoryKpiSummary(
            BigDecimal totalOnHand,
            BigDecimal totalReserved,
            BigDecimal totalBlocked,
            BigDecimal totalAvailable,
            long distinctSkus,
            long distinctLocations
    ) {}

    public InventoryKpiSummary summarize(List<InventoryBalance> balances) {
        BigDecimal onHand = BigDecimal.ZERO;
        BigDecimal reserved = BigDecimal.ZERO;
        BigDecimal blocked = BigDecimal.ZERO;
        BigDecimal available = BigDecimal.ZERO;
        for (InventoryBalance b : balances) {
            onHand = onHand.add(b.getQtyOnHand());
            reserved = reserved.add(b.getQtyReserved());
            blocked = blocked.add(b.getQtyBlocked());
            available = available.add(b.getQtyAvailable());
        }
        long distinctSkus = balances.stream().map(InventoryBalance::getSkuId).distinct().count();
        long distinctLocs = balances.stream().map(InventoryBalance::getLocationId).distinct().count();
        return new InventoryKpiSummary(
                scale(onHand), scale(reserved), scale(blocked), scale(available), distinctSkus, distinctLocs);
    }

    public String exportBalancesCsv(List<InventoryBalance> balances) {
        String header = "warehouseId,ownerAccountId,locationId,skuId,stockStatus,onHand,reserved,blocked,available";
        String rows = balances.stream()
                .map(b -> String.join(",",
                        b.getWarehouseId().toString(),
                        b.getOwnerAccountId().toString(),
                        b.getLocationId().toString(),
                        b.getSkuId().toString(),
                        b.getStockStatus().name(),
                        b.getQtyOnHand().toPlainString(),
                        b.getQtyReserved().toPlainString(),
                        b.getQtyBlocked().toPlainString(),
                        b.getQtyAvailable().toPlainString()))
                .collect(Collectors.joining("\n"));
        return rows.isEmpty() ? header : header + "\n" + rows;
    }

    private static BigDecimal scale(BigDecimal v) {
        return v.setScale(6, RoundingMode.HALF_UP);
    }
}
