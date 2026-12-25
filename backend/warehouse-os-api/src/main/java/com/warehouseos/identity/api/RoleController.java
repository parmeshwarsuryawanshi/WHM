package com.warehouseos.identity.api;

import com.warehouseos.identity.application.RoleService;
import com.warehouseos.identity.domain.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/iam/roles")
@Tag(name = "IAM", description = "RBAC role management (WOS-IAM-003)")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    public record CreateRoleRequest(
            @NotBlank @Size(max = 80) String name,
            @Size(max = 255) String description
    ) {}

    public record RoleResponse(UUID id, UUID tenantId, String name, String description, boolean systemRole) {
        static RoleResponse from(Role r) {
            return new RoleResponse(r.getId(), r.getTenantId(), r.getName(), r.getDescription(), r.isSystemRole());
        }
    }

    @PostMapping
    @Operation(summary = "Create a custom RBAC role in the verified tenant")
    public ResponseEntity<RoleResponse> create(@Valid @RequestBody CreateRoleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RoleResponse.from(roleService.createRole(req.name(), req.description())));
    }

    @GetMapping
    @Operation(summary = "List roles in the verified tenant")
    public List<RoleResponse> list() {
        return roleService.listRoles().stream().map(RoleResponse::from).toList();
    }
}
