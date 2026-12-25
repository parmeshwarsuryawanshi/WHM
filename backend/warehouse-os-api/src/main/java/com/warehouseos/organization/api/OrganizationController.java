package com.warehouseos.organization.api;

import com.warehouseos.organization.application.OrganizationService;
import com.warehouseos.organization.domain.Organization;
import com.warehouseos.organization.domain.OwnerAccount;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/organizations")
@Tag(name = "Organizations & 3PL Owners", description = "Organization hierarchy and 3PL inventory owners (WOS-TEN-004)")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    public record CreateOrgRequest(@NotBlank @Size(max = 64) String code, @NotBlank @Size(max = 160) String name) {}
    public record OrgResponse(UUID id, UUID tenantId, String code, String name, String status) {
        static OrgResponse from(Organization o) {
            return new OrgResponse(o.getId(), o.getTenantId(), o.getCode(), o.getName(), o.getStatus().name());
        }
    }

    public record CreateOwnerRequest(
            @NotBlank @Size(max = 64) String code,
            @NotBlank @Size(max = 160) String name,
            OwnerAccount.OwnerType ownerType
    ) {}
    public record OwnerResponse(UUID id, UUID tenantId, UUID orgId, String code, String name, String ownerType, String status) {
        static OwnerResponse from(OwnerAccount oa) {
            return new OwnerResponse(
                    oa.getId(), oa.getTenantId(), oa.getOrgId(), oa.getCode(), oa.getName(), oa.getOwnerType().name(), oa.getStatus().name());
        }
    }

    @PostMapping
    @Operation(summary = "Create organization inside current verified tenant")
    public ResponseEntity<OrgResponse> createOrg(@Valid @RequestBody CreateOrgRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(OrgResponse.from(organizationService.createOrganization(req.code(), req.name())));
    }

    @GetMapping
    @Operation(summary = "List organizations in current verified tenant")
    public List<OrgResponse> listOrgs() {
        return organizationService.listOrganizations().stream().map(OrgResponse::from).toList();
    }

    @PostMapping("/{orgId}/owner-accounts")
    @Operation(summary = "Create internal or 3PL client inventory owner account")
    public ResponseEntity<OwnerResponse> createOwner(
            @PathVariable UUID orgId,
            @Valid @RequestBody CreateOwnerRequest req) {
        OwnerAccount created = organizationService.createOwnerAccount(orgId, req.code(), req.name(), req.ownerType());
        return ResponseEntity.status(HttpStatus.CREATED).body(OwnerResponse.from(created));
    }

    @GetMapping("/{orgId}/owner-accounts")
    @Operation(summary = "List inventory owner accounts for an organization")
    public List<OwnerResponse> listOwners(@PathVariable UUID orgId) {
        return organizationService.listOwnerAccounts(orgId).stream().map(OwnerResponse::from).toList();
    }
}
