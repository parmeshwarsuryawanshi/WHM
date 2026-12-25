package com.warehouseos.audit.application;

import com.warehouseos.audit.domain.AuditEvent;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    public AuditEvent capture(String action, String entityType, UUID entityId, String beforeJson, String afterJson) {
        ExecutionContext ctx = ExecutionContextHolder.require();
        return new AuditEvent(
                UUID.randomUUID(),
                ctx.tenantId().value(),
                ctx.userId(),
                action,
                entityType,
                entityId,
                beforeJson,
                afterJson,
                ctx.correlationId(),
                Instant.now());
    }
}
