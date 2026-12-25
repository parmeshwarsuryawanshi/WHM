package com.warehouseos.identity.domain;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Field-Level Security (FLS) policy evaluator for both core WMS and Low-Code Studio records (WOS-IAM-003).
 */
public final class FieldLevelPolicy {

    public enum Access { READ_WRITE, READ_ONLY, HIDDEN }

    private final Map<String, Access> policies;

    public FieldLevelPolicy(Map<String, Access> policies) {
        this.policies = policies == null ? Map.of() : Map.copyOf(policies);
    }

    public Access accessFor(String fieldName) {
        return policies.getOrDefault(fieldName, Access.READ_WRITE);
    }

    public boolean canWrite(String fieldName) {
        return accessFor(fieldName) == Access.READ_WRITE;
    }

    public Map<String, Object> maskForRead(Map<String, Object> record) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : record.entrySet()) {
            if (accessFor(entry.getKey()) != Access.HIDDEN) {
                out.put(entry.getKey(), entry.getValue());
            }
        }
        return out;
    }
}
