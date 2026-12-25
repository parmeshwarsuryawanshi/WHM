package com.warehouseos.lowcode.application;

import com.warehouseos.lowcode.domain.EntityDefinition;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Runtime validator enforcing published Low-Code field metadata on dynamic records (WOS-STU-001).
 */
@Service
public class MetadataValidator {

    public void validate(EntityDefinition schema, Map<String, Object> payload) {
        List<String> errors = new ArrayList<>();
        for (EntityDefinition.FieldDefinition field : schema.fields()) {
            Object val = payload.get(field.apiName());
            if (field.required() && (val == null || val.toString().isBlank())) {
                errors.add(field.apiName() + ": required");
                continue;
            }
            if (val == null) {
                continue;
            }
            switch (field.dataType()) {
                case PICKLIST -> {
                    if (field.allowedValues() != null && !field.allowedValues().isEmpty()
                            && !field.allowedValues().contains(val.toString())) {
                        errors.add(field.apiName() + ": invalid picklist value '" + val + "'");
                    }
                }
                case DECIMAL, NUMBER -> {
                    try {
                        new BigDecimal(val.toString());
                    } catch (NumberFormatException e) {
                        errors.add(field.apiName() + ": must be numeric");
                    }
                }
                case BOOLEAN -> {
                    if (!(val instanceof Boolean)) {
                        errors.add(field.apiName() + ": must be boolean");
                    }
                }
                default -> { /* TEXT, DATE, LOOKUP, FORMULA */ }
            }
        }
        if (!errors.isEmpty()) {
            throw new WosException(WosErrorCode.METADATA_INVALID, String.join("; ", errors));
        }
    }
}
