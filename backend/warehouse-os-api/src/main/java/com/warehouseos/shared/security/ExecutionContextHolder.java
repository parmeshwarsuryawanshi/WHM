package com.warehouseos.shared.security;

import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import java.util.Optional;

/**
 * Thread-scoped holder for ExecutionContext. Always clear in a finally block (WOS-TEN-002).
 */
public final class ExecutionContextHolder {

    private static final ThreadLocal<ExecutionContext> CONTEXT = new ThreadLocal<>();

    private ExecutionContextHolder() {}

    public static void set(ExecutionContext context) {
        CONTEXT.set(context);
    }

    public static Optional<ExecutionContext> getOptional() {
        return Optional.ofNullable(CONTEXT.get());
    }

    public static ExecutionContext require() {
        return getOptional().orElseThrow(() ->
                new WosException(WosErrorCode.TENANT_FORBIDDEN, "Missing verified tenant execution context."));
    }

    public static TenantId requireTenantId() {
        return require().tenantId();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
