package com.warehouseos.organization.domain;

import com.warehouseos.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * First-class 3PL Inventory Ownership dimension (ADR-013 / WOS-TEN-004).
 */
@Entity
@Table(name = "owner_accounts")
public class OwnerAccount extends TenantScopedEntity {

    public enum OwnerType { INTERNAL, THREE_PL_CLIENT }
    public enum Status { ACTIVE, INACTIVE }

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(nullable = false, length = 64)
    private String code;

    @Column(nullable = false, length = 160)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "owner_type", nullable = false, length = 24)
    private OwnerType ownerType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private Status status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected OwnerAccount() {}

    public OwnerAccount(UUID id, UUID tenantId, UUID orgId, String code, String name, OwnerType ownerType) {
        super(tenantId);
        this.id = id;
        this.orgId = orgId;
        this.code = code;
        this.name = name;
        this.ownerType = ownerType == null ? OwnerType.INTERNAL : ownerType;
        this.status = Status.ACTIVE;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrgId() { return orgId; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public OwnerType getOwnerType() { return ownerType; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
