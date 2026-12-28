package com.warehouseos.shared.api;

import org.springframework.http.HttpStatus;

/**
 * Standardized WarehouseOS error codes mapped to HTTP statuses (WOS-ARC-002 / WOS-PLT-007).
 */
public enum WosErrorCode {
    VALIDATION_FAILED("WOS-GEN-422", HttpStatus.UNPROCESSABLE_ENTITY, "Validation Failed"),
    UNAUTHORIZED("WOS-AUTH-401", HttpStatus.UNAUTHORIZED, "Unauthorized"),
    FORBIDDEN("WOS-AUTH-403", HttpStatus.FORBIDDEN, "Forbidden"),
    TOO_MANY_REQUESTS("WOS-AUTH-429", HttpStatus.TOO_MANY_REQUESTS, "Too Many Requests"),
    TENANT_FORBIDDEN("WOS-TEN-403", HttpStatus.FORBIDDEN, "Tenant Access Denied"),
    NOT_FOUND("WOS-GEN-404", HttpStatus.NOT_FOUND, "Resource Not Found"),
    IDEMPOTENCY_CONFLICT("WOS-IDEM-409", HttpStatus.CONFLICT, "Idempotency Conflict"),
    INSUFFICIENT_STOCK("WOS-INV-409", HttpStatus.CONFLICT, "Insufficient Available Stock"),
    INVENTORY_VALIDATION("WOS-INV-422", HttpStatus.UNPROCESSABLE_ENTITY, "Inventory Rule Violation"),
    OPTIMISTIC_LOCK("WOS-OPT-409", HttpStatus.CONFLICT, "Concurrent Modification Conflict"),
    METADATA_INVALID("WOS-META-422", HttpStatus.UNPROCESSABLE_ENTITY, "Metadata Validation Failed"),
    WORKFLOW_CONFLICT("WOS-WFL-409", HttpStatus.CONFLICT, "Invalid Workflow State Transition"),
    INTERNAL_ERROR("WOS-SYS-500", HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error");

    private final String code;
    private final HttpStatus status;
    private final String title;

    WosErrorCode(String code, HttpStatus status, String title) {
        this.code = code;
        this.status = status;
        this.title = title;
    }

    public String code() { return code; }
    public HttpStatus status() { return status; }
    public String title() { return title; }
}
