package com.warehouseos.platform.api;

import com.warehouseos.platform.application.TenantService;
import com.warehouseos.platform.domain.Tenant;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tenants")
@Tag(name = "Tenants", description = "Multi-tenant SaaS provisioning and lifecycle (WOS-TEN-001)")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    public record CreateTenantRequest(
            @NotBlank @Pattern(regexp = "^[a-z0-9-]+$") @Size(max = 64) String code,
            @NotBlank @Size(max = 160) String name,
            Tenant.PlanTier planTier
    ) {}

    public record TenantResponse(UUID id, String code, String name, String planTier, String status) {
        static TenantResponse from(Tenant t) {
            return new TenantResponse(t.getId(), t.getCode(), t.getName(), t.getPlanTier().name(), t.getStatus().name());
        }
    }

    @PostMapping
    @Operation(summary = "Provision a new isolated tenant")
    public ResponseEntity<TenantResponse> create(@Valid @RequestBody CreateTenantRequest request) {
        Tenant created = tenantService.createTenant(request.code(), request.name(), request.planTier());
        return ResponseEntity.status(HttpStatus.CREATED).body(TenantResponse.from(created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fetch tenant by ID")
    public TenantResponse get(@PathVariable UUID id) {
        return TenantResponse.from(tenantService.getTenant(id));
    }

    @PostMapping("/{id}/suspend")
    @Operation(summary = "Suspend a tenant")
    public TenantResponse suspend(@PathVariable UUID id) {
        return TenantResponse.from(tenantService.suspendTenant(id));
    }
}
