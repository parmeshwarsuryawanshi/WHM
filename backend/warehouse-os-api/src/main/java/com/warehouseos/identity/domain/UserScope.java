package com.warehouseos.identity.domain;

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
 * ABAC access scope assignment linking a user to an ORG, WAREHOUSE, or 3PL OWNER_ACCOUNT (WOS-IAM-004).
 */
@Entity
@Table(name = "user_scopes")
public class UserScope extends TenantScopedEntity {

    public enum ScopeType { ORG, WAREHOUSE, OWNER_ACCOUNT }

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "scope_type", nullable = false, length = 24)
    private ScopeType scopeType;

    @Column(name = "scope_target_id", nullable = false)
    private UUID scopeTargetId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected UserScope() {}

    public UserScope(UUID id, UUID tenantId, UUID userId, ScopeType scopeType, UUID scopeTargetId) {
        super(tenantId);
        this.id = id;
        this.userId = userId;
        this.scopeType = scopeType;
        this.scopeTargetId = scopeTargetId;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public ScopeType getScopeType() { return scopeType; }
    public UUID getScopeTargetId() { return scopeTargetId; }
    public Instant getCreatedAt() { return createdAt; }
}
