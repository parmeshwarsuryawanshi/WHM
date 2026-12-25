package com.warehouseos.integration.application;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Hexagonal port for ERP/Accounting sync (Tally, BIZY, MARG, BIZ-Books) — ADR-014.
 */
public interface AccountingConnectorPort {

    record VoucherPayload(
            String voucherNumber,
            LocalDate voucherDate,
            String partyName,
            String ledgerName,
            BigDecimal amount,
            String narration
    ) {}

    String exportVoucher(VoucherPayload voucher);
}
