-- WarehouseOS V4: Low-Code Metadata Studio, Workflows, Approvals, Outbox, Idempotency & Audit
-- Follows WOS-DB-001, ADR-007 (metadata-driven low-code), ADR-011 (Transactional Outbox).

CREATE TABLE app_definitions (
    id          UUID PRIMARY KEY,
    tenant_id   UUID NOT NULL REFERENCES tenants(id),
    api_name    VARCHAR(80) NOT NULL,
    name        VARCHAR(160) NOT NULL,
    version     INTEGER NOT NULL DEFAULT 1,
    status      VARCHAR(24) NOT NULL DEFAULT 'DRAFT'
                CHECK (status IN ('DRAFT','VALIDATING','TESTING','PUBLISHED','SUPERSEDED','ROLLED_BACK')),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, api_name, version)
);

CREATE TABLE entity_definitions (
    id            UUID PRIMARY KEY,
    tenant_id     UUID NOT NULL REFERENCES tenants(id),
    app_id        UUID REFERENCES app_definitions(id),
    api_name      VARCHAR(80) NOT NULL,
    label         VARCHAR(120) NOT NULL,
    storage_kind  VARCHAR(24) NOT NULL CHECK (storage_kind IN ('CORE_EXTENDED','CUSTOM_DYNAMIC')),
    version       INTEGER NOT NULL DEFAULT 1,
    status        VARCHAR(24) NOT NULL DEFAULT 'DRAFT'
                  CHECK (status IN ('DRAFT','VALIDATING','TESTING','PUBLISHED','SUPERSEDED','ROLLED_BACK')),
    audit_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, api_name, version)
);

CREATE TABLE field_definitions (
    id          UUID PRIMARY KEY,
    tenant_id   UUID NOT NULL REFERENCES tenants(id),
    entity_id   UUID NOT NULL REFERENCES entity_definitions(id) ON DELETE CASCADE,
    api_name    VARCHAR(80) NOT NULL,
    label       VARCHAR(120) NOT NULL,
    data_type   VARCHAR(24) NOT NULL
                CHECK (data_type IN ('TEXT','NUMBER','DECIMAL','BOOLEAN','DATE','PICKLIST','LOOKUP','FORMULA')),
    required    BOOLEAN NOT NULL DEFAULT FALSE,
    config      JSONB NOT NULL DEFAULT '{}'::jsonb,
    UNIQUE (entity_id, api_name)
);

CREATE TABLE custom_records (
    id            UUID PRIMARY KEY,
    tenant_id     UUID NOT NULL REFERENCES tenants(id),
    entity_id     UUID NOT NULL REFERENCES entity_definitions(id),
    record_number VARCHAR(64),
    status        VARCHAR(48),
    data          JSONB NOT NULL DEFAULT '{}'::jsonb,
    version       INTEGER NOT NULL DEFAULT 1,
    created_by    UUID NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_custom_records_gin ON custom_records USING GIN (data jsonb_path_ops);

CREATE TABLE workflow_definitions (
    id          UUID PRIMARY KEY,
    tenant_id   UUID NOT NULL REFERENCES tenants(id),
    api_name    VARCHAR(80) NOT NULL,
    name        VARCHAR(160) NOT NULL,
    trigger_evt VARCHAR(120) NOT NULL,
    version     INTEGER NOT NULL DEFAULT 1,
    status      VARCHAR(24) NOT NULL DEFAULT 'DRAFT'
                CHECK (status IN ('DRAFT','VALIDATING','TESTING','PUBLISHED','SUPERSEDED','ROLLED_BACK')),
    dag_json    JSONB NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, api_name, version)
);

CREATE TABLE workflow_instances (
    id                   UUID PRIMARY KEY,
    tenant_id            UUID NOT NULL REFERENCES tenants(id),
    workflow_version_id  UUID NOT NULL REFERENCES workflow_definitions(id),
    reference_type       VARCHAR(64) NOT NULL,
    reference_id         UUID NOT NULL,
    status               VARCHAR(24) NOT NULL DEFAULT 'RUNNING'
                         CHECK (status IN ('RUNNING','WAITING_APPROVAL','COMPLETED','FAILED','CANCELLED')),
    context_json         JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE approval_instances (
    id                   UUID PRIMARY KEY,
    tenant_id            UUID NOT NULL REFERENCES tenants(id),
    workflow_instance_id UUID NOT NULL REFERENCES workflow_instances(id) ON DELETE CASCADE,
    approver_role        VARCHAR(80) NOT NULL,
    status               VARCHAR(24) NOT NULL DEFAULT 'PENDING'
                         CHECK (status IN ('PENDING','APPROVED','REJECTED')),
    decided_by           UUID,
    comment              VARCHAR(500),
    decided_at           TIMESTAMPTZ,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE outbox_events (
    id              UUID PRIMARY KEY,
    tenant_id       UUID NOT NULL,
    event_type      VARCHAR(120) NOT NULL,
    aggregate_type  VARCHAR(80) NOT NULL,
    aggregate_id    UUID NOT NULL,
    payload         JSONB NOT NULL,
    correlation_id  VARCHAR(64) NOT NULL,
    status          VARCHAR(24) NOT NULL DEFAULT 'PENDING'
                    CHECK (status IN ('PENDING','PROCESSING','PUBLISHED','DEAD_LETTER')),
    attempts        INTEGER NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_outbox_poll ON outbox_events (next_attempt_at, created_at) WHERE status = 'PENDING';

CREATE TABLE idempotency_keys (
    tenant_id        UUID NOT NULL,
    idempotency_key  UUID NOT NULL,
    request_hash     VARCHAR(64) NOT NULL,
    response_status  INTEGER NOT NULL,
    response_body    JSONB NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (tenant_id, idempotency_key)
);

CREATE TABLE audit_logs (
    id             UUID PRIMARY KEY,
    tenant_id      UUID NOT NULL,
    actor_id       UUID NOT NULL,
    action         VARCHAR(64) NOT NULL,
    entity_type    VARCHAR(80) NOT NULL,
    entity_id      UUID NOT NULL,
    before_json    JSONB,
    after_json     JSONB,
    correlation_id VARCHAR(64),
    occurred_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DO $$
DECLARE tbl text;
BEGIN
  FOREACH tbl IN ARRAY ARRAY[
    'app_definitions','entity_definitions','field_definitions','custom_records',
    'workflow_definitions','workflow_instances','approval_instances','idempotency_keys','audit_logs'
  ] LOOP
    EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tbl);
    EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tbl);
    EXECUTE format('CREATE POLICY tenant_isolation_%I ON %I USING (tenant_id = app_current_tenant_id()) WITH CHECK (tenant_id = app_current_tenant_id())', tbl, tbl);
  END LOOP;
END $$;
