package com.warehouseos.lowcode.domain;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Metadata-driven Low-Code entity definition with immutable published lifecycle (ADR-007 / WOS-STU-001).
 * Lifecycle: DRAFT -> VALIDATING -> TESTING -> PUBLISHED -> SUPERSEDED | ROLLED_BACK
 */
public record EntityDefinition(
        UUID id,
        UUID tenantId,
        String apiName,
        String label,
        StorageKind storageKind,
        int version,
        ConfigStatus status,
        List<FieldDefinition> fields
) {
    public enum StorageKind { CORE_EXTENDED, CUSTOM_DYNAMIC }
    public enum ConfigStatus { DRAFT, VALIDATING, TESTING, PUBLISHED, SUPERSEDED, ROLLED_BACK }

    public record FieldDefinition(
            String apiName,
            String label,
            DataType dataType,
            boolean required,
            Set<String> allowedValues
    ) {
        public enum DataType { TEXT, NUMBER, DECIMAL, BOOLEAN, DATE, PICKLIST, LOOKUP, FORMULA }
    }

    public boolean isEditable() {
        return status == ConfigStatus.DRAFT;
    }

    public EntityDefinition publish() {
        if (status != ConfigStatus.TESTING) {
            throw new IllegalStateException("Only TESTING metadata versions can be published.");
        }
        return new EntityDefinition(id, tenantId, apiName, label, storageKind, version, ConfigStatus.PUBLISHED, fields);
    }

    public EntityDefinition nextDraft() {
        return new EntityDefinition(UUID.randomUUID(), tenantId, apiName, label, storageKind, version + 1, ConfigStatus.DRAFT, fields);
    }
}
