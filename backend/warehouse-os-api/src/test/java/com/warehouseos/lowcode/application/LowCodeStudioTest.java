package com.warehouseos.lowcode.application;

import com.warehouseos.lowcode.domain.EntityDefinition;
import com.warehouseos.lowcode.domain.EntityDefinition.FieldDefinition;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LowCodeStudioTest {

    @Test
    void validatesDynamicRecordAndEnforcesImmutablePublishedLifecycle() {
        EntityDefinition testing = new EntityDefinition(
                UUID.randomUUID(), UUID.randomUUID(), "c_pallet_inspection", "Pallet Inspection",
                EntityDefinition.StorageKind.CUSTOM_DYNAMIC, 1, EntityDefinition.ConfigStatus.TESTING,
                List.of(
                        new FieldDefinition("grade", "Grade", FieldDefinition.DataType.PICKLIST, true, Set.of("A", "B", "REJECT")),
                        new FieldDefinition("tempC", "Temp (C)", FieldDefinition.DataType.DECIMAL, true, Set.of()),
                        new FieldDefinition("passed", "Passed", FieldDefinition.DataType.BOOLEAN, false, Set.of())
                ));

        EntityDefinition published = testing.publish();
        assertEquals(EntityDefinition.ConfigStatus.PUBLISHED, published.status());
        assertFalse(published.isEditable());

        EntityDefinition v2Draft = published.nextDraft();
        assertEquals(2, v2Draft.version());
        assertTrue(v2Draft.isEditable());

        MetadataValidator validator = new MetadataValidator();
        validator.validate(published, Map.of("grade", "A", "tempC", "4.5", "passed", true));

        WosException badPick = assertThrows(WosException.class, () ->
                validator.validate(published, Map.of("grade", "INVALID", "tempC", "4.5")));
        assertEquals(WosErrorCode.METADATA_INVALID, badPick.getErrorCode());

        WosException missing = assertThrows(WosException.class, () ->
                validator.validate(published, Map.of("tempC", "not-a-number")));
        assertEquals(WosErrorCode.METADATA_INVALID, missing.getErrorCode());
    }
}
