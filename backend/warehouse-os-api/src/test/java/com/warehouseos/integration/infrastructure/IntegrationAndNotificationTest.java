package com.warehouseos.integration.infrastructure;

import com.warehouseos.integration.application.AccountingConnectorPort;
import com.warehouseos.notification.application.NotificationTemplateService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntegrationAndNotificationTest {

    @Test
    void rendersWhatsAppDispatchTemplateAndEscapesTallyXml() {
        NotificationTemplateService notif = new NotificationTemplateService();
        var rendered = notif.render(
                NotificationTemplateService.Channel.WHATSAPP,
                "+919999900000",
                "Order {{orderNo}} Dispatched",
                "Hi {{customer}}, order {{orderNo}} shipped via {{carrier}}.",
                Map.of("customer", "Acme", "orderNo", "SO-1042", "carrier", "BlueDart"));
        assertEquals("Order SO-1042 Dispatched", rendered.subject());
        assertEquals("Hi Acme, order SO-1042 shipped via BlueDart.", rendered.body());

        TallyXmlAdapter tally = new TallyXmlAdapter();
        String xml = tally.exportVoucher(new AccountingConnectorPort.VoucherPayload(
                "INV-001", LocalDate.of(2026, 12, 25), "A & B Traders", "Sales GST",
                new BigDecimal("1180.00"), "Dispatch <SO-1042>"));
        assertTrue(xml.contains("A &amp; B Traders"));
        assertTrue(xml.contains("&lt;SO-1042&gt;"));
        assertFalse(xml.contains("A & B Traders"));
    }
}
