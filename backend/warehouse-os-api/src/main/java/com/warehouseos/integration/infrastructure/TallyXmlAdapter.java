package com.warehouseos.integration.infrastructure;

import com.warehouseos.integration.application.AccountingConnectorPort;
import org.springframework.stereotype.Component;

/**
 * Deterministic Tally XML voucher exporter with XML entity escaping (ADR-014).
 */
@Component
public class TallyXmlAdapter implements AccountingConnectorPort {

    @Override
    public String exportVoucher(VoucherPayload v) {
        return """
                <ENVELOPE>
                  <HEADER><TALLYREQUEST>Import Data</TALLYREQUEST></HEADER>
                  <BODY><IMPORTDATA><REQUESTDATA><TALLYMESSAGE>
                    <VOUCHER VCHTYPE="Sales" ACTION="Create">
                      <DATE>%s</DATE>
                      <VOUCHERNUMBER>%s</VOUCHERNUMBER>
                      <PARTYLEDGERNAME>%s</PARTYLEDGERNAME>
                      <NARRATION>%s</NARRATION>
                      <ALLLEDGERENTRIES.LIST>
                        <LEDGERNAME>%s</LEDGERNAME>
                        <AMOUNT>%s</AMOUNT>
                      </ALLLEDGERENTRIES.LIST>
                    </VOUCHER>
                  </TALLYMESSAGE></REQUESTDATA></IMPORTDATA></BODY>
                </ENVELOPE>
                """.formatted(
                v.voucherDate(),
                esc(v.voucherNumber()),
                esc(v.partyName()),
                esc(v.narration()),
                esc(v.ledgerName()),
                v.amount().toPlainString()
        ).strip();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
