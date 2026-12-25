package com.warehouseos.lowcode.api;

import com.warehouseos.lowcode.application.MetadataValidator;
import com.warehouseos.lowcode.domain.EntityDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/studio")
@Tag(name = "Low-Code Studio", description = "Metadata validation and runtime schema endpoints (WOS-STU-001)")
public class LowCodeController {

    private final MetadataValidator metadataValidator;

    public LowCodeController(MetadataValidator metadataValidator) {
        this.metadataValidator = metadataValidator;
    }

    public record ValidateRecordRequest(
            @NotNull EntityDefinition schema,
            @NotNull Map<String, Object> payload
    ) {}

    public record ValidateRecordResponse(boolean valid, String entityApiName, int version) {}

    @PostMapping("/validate")
    @Operation(summary = "Validate a dynamic record payload against entity field metadata")
    public ValidateRecordResponse validate(@Valid @RequestBody ValidateRecordRequest req) {
        metadataValidator.validate(req.schema(), req.payload());
        return new ValidateRecordResponse(true, req.schema().apiName(), req.schema().version());
    }
}
