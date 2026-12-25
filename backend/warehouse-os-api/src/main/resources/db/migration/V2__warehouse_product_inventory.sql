-- WarehouseOS V2: Warehouses, Location Topology, Products/SKUs, 3PL Inventory Balances & Immutable Ledger
-- Follows WOS-DB-001, ADR-006 (strongly-typed relational WMS core), ADR-008 (Flyway), ADR-013 (3PL owner_account_id).

CREATE TABLE warehouses (
    id              UUID PRIMARY KEY,
    tenant_id       UUID NOT NULL REFERENCES tenants(id),
    org_id          UUID NOT NULL REFERENCES organizations(id),
    code            VARCHAR(32) NOT NULL,
    name            VARCHAR(160) NOT NULL,
    warehouse_type  VARCHAR(24) NOT NULL DEFAULT 'GENERAL'
                    CHECK (warehouse_type IN ('GENERAL','RM','FG','QUARANTINE','RETURNS','3PL')),
    status          VARCHAR(24) NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE','INACTIVE')),
    version         INTEGER NOT NULL DEFAULT 1,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, code)
);

CREATE TABLE warehouse_zones (
    id              UUID PRIMARY KEY,
    tenant_id       UUID NOT NULL REFERENCES tenants(id),
    warehouse_id    UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    code            VARCHAR(32) NOT NULL,
    name            VARCHAR(120) NOT NULL,
    zone_type       VARCHAR(24) NOT NULL DEFAULT 'STORAGE'
                    CHECK (zone_type IN ('RECEIVING','STORAGE','PICKING','PACKING','STAGING','QC','QUARANTINE')),
    UNIQUE (tenant_id, warehouse_id, code)
);

CREATE TABLE warehouse_bins (
    id              UUID PRIMARY KEY,
    tenant_id       UUID NOT NULL REFERENCES tenants(id),
    warehouse_id    UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    zone_id         UUID NOT NULL REFERENCES warehouse_zones(id) ON DELETE CASCADE,
    code            VARCHAR(64) NOT NULL,
    barcode         VARCHAR(64) NOT NULL,
    aisle           VARCHAR(16),
    rack            VARCHAR(16),
    shelf           VARCHAR(16),
    location_type   VARCHAR(24) NOT NULL DEFAULT 'BULK'
                    CHECK (location_type IN ('BULK','PICK_FACE','DOCK','STAGING','QC','QUARANTINE')),
    max_weight_kg   NUMERIC(18,6) CHECK (max_weight_kg IS NULL OR max_weight_kg > 0),
    max_volume_m3   NUMERIC(18,6) CHECK (max_volume_m3 IS NULL OR max_volume_m3 > 0),
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (tenant_id, barcode),
    UNIQUE (tenant_id, warehouse_id, code)
);

CREATE TABLE units_of_measure (
    id          UUID PRIMARY KEY,
    tenant_id   UUID NOT NULL REFERENCES tenants(id),
    code        VARCHAR(16) NOT NULL,
    name        VARCHAR(64) NOT NULL,
    UNIQUE (tenant_id, code)
);

CREATE TABLE products (
    id              UUID PRIMARY KEY,
    tenant_id       UUID NOT NULL REFERENCES tenants(id),
    code            VARCHAR(64) NOT NULL,
    name            VARCHAR(160) NOT NULL,
    category        VARCHAR(80),
    tracking_mode   VARCHAR(24) NOT NULL DEFAULT 'NONE'
                    CHECK (tracking_mode IN ('NONE','LOT','SERIAL','LOT_EXPIRY')),
    base_uom_id     UUID REFERENCES units_of_measure(id),
    custom_fields   JSONB NOT NULL DEFAULT '{}'::jsonb,
    version         INTEGER NOT NULL DEFAULT 1,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, code)
);

CREATE TABLE skus (
    id              UUID PRIMARY KEY,
    tenant_id       UUID NOT NULL REFERENCES tenants(id),
    product_id      UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    sku_code        VARCHAR(64) NOT NULL,
    name            VARCHAR(160) NOT NULL,
    weight_kg       NUMERIC(18,6),
    volume_m3       NUMERIC(18,6),
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (tenant_id, sku_code)
);

CREATE TABLE sku_barcodes (
    id          UUID PRIMARY KEY,
    tenant_id   UUID NOT NULL REFERENCES tenants(id),
    sku_id      UUID NOT NULL REFERENCES skus(id) ON DELETE CASCADE,
    barcode     VARCHAR(64) NOT NULL,
    UNIQUE (tenant_id, barcode)
);

CREATE TABLE inventory_lots (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID NOT NULL REFERENCES tenants(id),
    owner_account_id    UUID NOT NULL REFERENCES owner_accounts(id),
    sku_id              UUID NOT NULL REFERENCES skus(id),
    lot_number          VARCHAR(80) NOT NULL,
    manufactured_date   DATE,
    expiry_date         DATE,
    UNIQUE (tenant_id, owner_account_id, sku_id, lot_number)
);

CREATE TABLE inventory_balances (
    id                UUID PRIMARY KEY,
    tenant_id         UUID NOT NULL REFERENCES tenants(id),
    org_id            UUID NOT NULL REFERENCES organizations(id),
    warehouse_id      UUID NOT NULL REFERENCES warehouses(id),
    owner_account_id  UUID NOT NULL REFERENCES owner_accounts(id),
    location_id       UUID NOT NULL REFERENCES warehouse_bins(id),
    sku_id            UUID NOT NULL REFERENCES skus(id),
    lot_id            UUID REFERENCES inventory_lots(id),
    stock_status      VARCHAR(24) NOT NULL DEFAULT 'AVAILABLE'
                      CHECK (stock_status IN ('AVAILABLE','QUARANTINE','DAMAGED','BLOCKED','IN_TRANSIT')),
    qty_on_hand       NUMERIC(18,6) NOT NULL DEFAULT 0 CHECK (qty_on_hand >= 0),
    qty_reserved      NUMERIC(18,6) NOT NULL DEFAULT 0 CHECK (qty_reserved >= 0),
    qty_blocked       NUMERIC(18,6) NOT NULL DEFAULT 0 CHECK (qty_blocked >= 0),
    qty_available     NUMERIC(18,6) GENERATED ALWAYS AS (qty_on_hand - qty_reserved - qty_blocked) STORED,
    version           INTEGER NOT NULL DEFAULT 1,
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (qty_reserved + qty_blocked <= qty_on_hand)
);

CREATE UNIQUE INDEX uq_inv_balance_dim ON inventory_balances (
    tenant_id, warehouse_id, owner_account_id, location_id, sku_id, lot_id, stock_status
) NULLS NOT DISTINCT;

CREATE TABLE stock_movements (
    id                  UUID NOT NULL,
    tenant_id           UUID NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    transaction_ref_id  UUID NOT NULL,
    org_id              UUID NOT NULL,
    warehouse_id        UUID NOT NULL,
    owner_account_id    UUID NOT NULL,
    location_id         UUID NOT NULL,
    sku_id              UUID NOT NULL,
    lot_id              UUID,
    stock_status        VARCHAR(24) NOT NULL,
    movement_type       VARCHAR(32) NOT NULL,
    qty_delta           NUMERIC(18,6) NOT NULL CHECK (qty_delta <> 0),
    reason_code         VARCHAR(64),
    reference_type      VARCHAR(48),
    reference_id        UUID,
    idempotency_key     UUID NOT NULL,
    actor_id            UUID NOT NULL,
    PRIMARY KEY (id, created_at)
) PARTITION BY RANGE (created_at);

CREATE INDEX idx_inv_bal_lookup ON inventory_balances (tenant_id, warehouse_id, owner_account_id, sku_id, stock_status);
CREATE INDEX idx_mov_sku_ledger ON stock_movements (tenant_id, warehouse_id, owner_account_id, sku_id, created_at DESC);
CREATE INDEX idx_mov_idem ON stock_movements (tenant_id, idempotency_key);

-- Enforce RLS across all V2 tenant-scoped tables
DO $$
DECLARE tbl text;
BEGIN
  FOREACH tbl IN ARRAY ARRAY[
    'warehouses','warehouse_zones','warehouse_bins','units_of_measure',
    'products','skus','sku_barcodes','inventory_lots','inventory_balances','stock_movements'
  ] LOOP
    EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tbl);
    EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tbl);
    EXECUTE format('CREATE POLICY tenant_isolation_%I ON %I USING (tenant_id = app_current_tenant_id()) WITH CHECK (tenant_id = app_current_tenant_id())', tbl, tbl);
  END LOOP;
END $$;
