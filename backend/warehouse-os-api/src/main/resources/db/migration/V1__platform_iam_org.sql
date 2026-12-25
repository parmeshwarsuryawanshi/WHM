-- WarehouseOS V1: Platform, Multi-Tenancy, RLS Helper, Organizations, 3PL Owner Accounts & IAM
-- Follows WOS-DB-001 & ADR-005 / ADR-008 / ADR-013.

CREATE OR REPLACE FUNCTION app_current_tenant_id() RETURNS uuid
LANGUAGE sql STABLE AS $$
  SELECT NULLIF(current_setting('app.current_tenant', true), '')::uuid;
$$;

-- TENANTS (Isolation Boundary)
CREATE TABLE tenants (
    id          UUID PRIMARY KEY,
    code        VARCHAR(64) NOT NULL UNIQUE,
    name        VARCHAR(160) NOT NULL,
    plan_tier   VARCHAR(24) NOT NULL DEFAULT 'STARTER'
                CHECK (plan_tier IN ('STARTER','GROWTH','ENTERPRISE','3PL')),
    status      VARCHAR(24) NOT NULL DEFAULT 'ACTIVE'
                CHECK (status IN ('ACTIVE','SUSPENDED','DEACTIVATED')),
    version     INTEGER NOT NULL DEFAULT 1,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ORGANIZATIONS (Multi-company / Branch hierarchy inside a Tenant)
CREATE TABLE organizations (
    id          UUID PRIMARY KEY,
    tenant_id   UUID NOT NULL REFERENCES tenants(id),
    code        VARCHAR(64) NOT NULL,
    name        VARCHAR(160) NOT NULL,
    status      VARCHAR(24) NOT NULL DEFAULT 'ACTIVE'
                CHECK (status IN ('ACTIVE','INACTIVE')),
    version     INTEGER NOT NULL DEFAULT 1,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, code)
);

-- OWNER ACCOUNTS (First-class 3PL Inventory Ownership Dimension — ADR-013)
CREATE TABLE owner_accounts (
    id          UUID PRIMARY KEY,
    tenant_id   UUID NOT NULL REFERENCES tenants(id),
    org_id      UUID NOT NULL REFERENCES organizations(id),
    code        VARCHAR(64) NOT NULL,
    name        VARCHAR(160) NOT NULL,
    owner_type  VARCHAR(24) NOT NULL DEFAULT 'INTERNAL'
                CHECK (owner_type IN ('INTERNAL','3PL_CLIENT')),
    status      VARCHAR(24) NOT NULL DEFAULT 'ACTIVE'
                CHECK (status IN ('ACTIVE','INACTIVE')),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, org_id, code)
);

-- USERS
CREATE TABLE app_users (
    id              UUID PRIMARY KEY,
    tenant_id       UUID NOT NULL REFERENCES tenants(id),
    email           VARCHAR(255) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(160) NOT NULL,
    status          VARCHAR(24) NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('INVITED','ACTIVE','LOCKED','DISABLED')),
    mfa_enabled     BOOLEAN NOT NULL DEFAULT FALSE,
    version         INTEGER NOT NULL DEFAULT 1,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, email)
);

-- ROLES & PERMISSIONS (RBAC + ABAC Scopes)
CREATE TABLE roles (
    id          UUID PRIMARY KEY,
    tenant_id   UUID NOT NULL REFERENCES tenants(id),
    name        VARCHAR(80) NOT NULL,
    description VARCHAR(255),
    is_system   BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, name)
);

CREATE TABLE permissions (
    code        VARCHAR(96) PRIMARY KEY,
    module      VARCHAR(48) NOT NULL,
    description VARCHAR(255) NOT NULL
);

CREATE TABLE role_permissions (
    tenant_id       UUID NOT NULL REFERENCES tenants(id),
    role_id         UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_code VARCHAR(96) NOT NULL REFERENCES permissions(code) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_code)
);

CREATE TABLE user_roles (
    tenant_id   UUID NOT NULL REFERENCES tenants(id),
    user_id     UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    role_id     UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE user_scopes (
    id                UUID PRIMARY KEY,
    tenant_id         UUID NOT NULL REFERENCES tenants(id),
    user_id           UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    scope_type        VARCHAR(24) NOT NULL CHECK (scope_type IN ('ORG','WAREHOUSE','OWNER_ACCOUNT')),
    scope_target_id   UUID NOT NULL,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, user_id, scope_type, scope_target_id)
);

-- Enforce PostgreSQL RLS on all tenant-scoped tables (defense-in-depth — ADR-005)
ALTER TABLE organizations    ENABLE ROW LEVEL SECURITY;
ALTER TABLE organizations    FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_orgs ON organizations
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

ALTER TABLE owner_accounts   ENABLE ROW LEVEL SECURITY;
ALTER TABLE owner_accounts   FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_owners ON owner_accounts
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

ALTER TABLE app_users        ENABLE ROW LEVEL SECURITY;
ALTER TABLE app_users        FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_users ON app_users
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

ALTER TABLE roles            ENABLE ROW LEVEL SECURITY;
ALTER TABLE roles            FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_roles ON roles
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

ALTER TABLE role_permissions ENABLE ROW LEVEL SECURITY;
ALTER TABLE role_permissions FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_role_perms ON role_permissions
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

ALTER TABLE user_roles       ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_roles       FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_user_roles ON user_roles
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

ALTER TABLE user_scopes      ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_scopes      FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_user_scopes ON user_scopes
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

-- Indexes leading with tenant_id
CREATE INDEX idx_orgs_tenant ON organizations (tenant_id);
CREATE INDEX idx_owners_tenant_org ON owner_accounts (tenant_id, org_id);
CREATE INDEX idx_users_tenant_email ON app_users (tenant_id, email);
CREATE INDEX idx_user_scopes_lookup ON user_scopes (tenant_id, user_id, scope_type);
