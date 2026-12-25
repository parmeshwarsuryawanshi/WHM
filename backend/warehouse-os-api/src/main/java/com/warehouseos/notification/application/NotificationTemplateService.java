package com.warehouseos.notification.application;

import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Event-driven omnichannel notification template renderer (EMAIL / SMS / WHATSAPP).
 * Mirrors verified Bizonet/BizWMS pick, pack, and dispatch customer updates (ADR-014).
 */
@Service
public class NotificationTemplateService {

    public enum Channel { EMAIL, SMS, WHATSAPP, IN_APP }

    public record RenderedNotification(Channel channel, String recipient, String subject, String body) {}

    public RenderedNotification render(
            Channel channel,
            String recipient,
            String subjectTemplate,
            String bodyTemplate,
            Map<String, String> variables) {
        String subject = substitute(subjectTemplate, variables);
        String body = substitute(bodyTemplate, variables);
        return new RenderedNotification(channel, recipient, subject, body);
    }

    private String substitute(String template, Map<String, String> vars) {
        if (template == null || vars == null) {
            return template == null ? "" : template;
        }
        String out = template;
        for (Map.Entry<String, String> entry : vars.entrySet()) {
            String safeVal = entry.getValue() == null ? "" : entry.getValue();
            out = out.replace("{{" + entry.getKey() + "}}", safeVal);
        }
        return out;
    }
}
