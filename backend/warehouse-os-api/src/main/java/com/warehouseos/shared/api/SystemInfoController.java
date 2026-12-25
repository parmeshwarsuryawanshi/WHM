package com.warehouseos.shared.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/system")
@Tag(name = "System", description = "Platform health and metadata endpoints")
public class SystemInfoController {

    @Value("${spring.application.name:warehouse-os-api}")
    private String appName;

    @Value("${warehouseos.version:0.1.0-SNAPSHOT}")
    private String version;

    @GetMapping("/info")
    @Operation(summary = "Return WarehouseOS platform service metadata")
    public Map<String, Object> info() {
        return Map.of(
                "service", appName,
                "version", version,
                "architecture", "modular-monolith",
                "status", "UP",
                "timestamp", Instant.now().toString()
        );
    }
}
