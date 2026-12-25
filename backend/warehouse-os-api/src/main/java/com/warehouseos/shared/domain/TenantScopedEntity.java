package com.warehouseos.shared.domain;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.util.UUID;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

/**
 * Base mapped superclass for all tenant-scoped relational entities (WOS-TEN-003 / ADR-005).
 * Pairs application-level Hibernate tenantFilter with PostgreSQL FORCE ROW LEVEL SECURITY.
 */
@MappedSuperclass
@FilterDef(name = TenantScopedEntity.TENANT_FILTER, parameters = @ParamDef(name = "tenantId", type = UUID.class))
@Filter(name = TenantScopedEntity.TENANT_FILTER, condition = "tenant_id = :tenantId")
public abstract class TenantScopedEntity {

    public static final String TENANT_FILTER = "tenantFilter";

    @Column(name = "tenant_id", nullable = false, updatable = false)
    protected UUID tenantId;

    protected TenantScopedEntity() {}

    protected TenantScopedEntity(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public UUID getTenantId() {
        return tenantId;
    }
}
