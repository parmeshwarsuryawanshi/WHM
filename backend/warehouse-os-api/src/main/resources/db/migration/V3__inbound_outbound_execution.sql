-- WarehouseOS V3: Inbound (GRN/Putaway) & Outbound (Orders/Pick/Pack/Shipment)
-- Follows WOS-DB-001, ADR-006 (relational WMS core), ADR-013 (3PL owner_account_id).

CREATE TABLE receipts (
    id                UUID PRIMARY KEY,
    tenant_id         UUID NOT NULL REFERENCES tenants(id),
    org_id            UUID NOT NULL REFERENCES organizations(id),
    warehouse_id      UUID NOT NULL REFERENCES warehouses(id),
    owner_account_id  UUID NOT NULL REFERENCES owner_accounts(id),
    purchase_order_id UUID,
    receipt_number    VARCHAR(64) NOT NULL,
    status            VARCHAR(32) NOT NULL DEFAULT 'DRAFT'
                      CHECK (status IN ('DRAFT','PARTIALLY_RECEIVED','POSTED','CANCELLED')),
    has_discrepancy   BOOLEAN NOT NULL DEFAULT FALSE,
    idempotency_key   UUID NOT NULL,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, receipt_number),
    UNIQUE (tenant_id, idempotency_key)
);

CREATE TABLE receipt_lines (
    id                UUID PRIMARY KEY,
    tenant_id         UUID NOT NULL REFERENCES tenants(id),
    receipt_id        UUID NOT NULL REFERENCES receipts(id) ON DELETE CASCADE,
    sku_id            UUID NOT NULL REFERENCES skus(id),
    dock_location_id  UUID NOT NULL REFERENCES warehouse_bins(id),
    lot_id            UUID REFERENCES inventory_lots(id),
    qty_expected      NUMERIC(18,6) NOT NULL DEFAULT 0 CHECK (qty_expected >= 0),
    qty_received      NUMERIC(18,6) NOT NULL DEFAULT 0 CHECK (qty_received >= 0),
    qty_damaged       NUMERIC(18,6) NOT NULL DEFAULT 0 CHECK (qty_damaged >= 0)
);

CREATE TABLE putaway_tasks (
    id                   UUID PRIMARY KEY,
    tenant_id            UUID NOT NULL REFERENCES tenants(id),
    warehouse_id         UUID NOT NULL REFERENCES warehouses(id),
    owner_account_id     UUID NOT NULL REFERENCES owner_accounts(id),
    receipt_id           UUID REFERENCES receipts(id),
    sku_id               UUID NOT NULL REFERENCES skus(id),
    source_location_id   UUID NOT NULL REFERENCES warehouse_bins(id),
    target_location_id   UUID NOT NULL REFERENCES warehouse_bins(id),
    qty                  NUMERIC(18,6) NOT NULL CHECK (qty > 0),
    status               VARCHAR(24) NOT NULL DEFAULT 'OPEN'
                         CHECK (status IN ('OPEN','IN_PROGRESS','COMPLETED','CANCELLED')),
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE sales_orders (
    id                UUID PRIMARY KEY,
    tenant_id         UUID NOT NULL REFERENCES tenants(id),
    org_id            UUID NOT NULL REFERENCES organizations(id),
    warehouse_id      UUID NOT NULL REFERENCES warehouses(id),
    owner_account_id  UUID NOT NULL REFERENCES owner_accounts(id),
    order_number      VARCHAR(64) NOT NULL,
    status            VARCHAR(32) NOT NULL DEFAULT 'DRAFT'
                      CHECK (status IN ('DRAFT','CONFIRMED','PARTIALLY_ALLOCATED','ALLOCATED','PICKING','PICKED','PACKED','DISPATCHED','DELIVERED','CANCELLED')),
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, order_number)
);

CREATE TABLE sales_order_lines (
    id              UUID PRIMARY KEY,
    tenant_id       UUID NOT NULL REFERENCES tenants(id),
    sales_order_id  UUID NOT NULL REFERENCES sales_orders(id) ON DELETE CASCADE,
    sku_id          UUID NOT NULL REFERENCES skus(id),
    qty_ordered     NUMERIC(18,6) NOT NULL CHECK (qty_ordered > 0),
    qty_allocated   NUMERIC(18,6) NOT NULL DEFAULT 0 CHECK (qty_allocated >= 0),
    qty_picked      NUMERIC(18,6) NOT NULL DEFAULT 0 CHECK (qty_picked >= 0)
);

CREATE TABLE pick_tasks (
    id                UUID PRIMARY KEY,
    tenant_id         UUID NOT NULL REFERENCES tenants(id),
    warehouse_id      UUID NOT NULL REFERENCES warehouses(id),
    owner_account_id  UUID NOT NULL REFERENCES owner_accounts(id),
    sales_order_id    UUID NOT NULL REFERENCES sales_orders(id),
    location_id       UUID NOT NULL REFERENCES warehouse_bins(id),
    sku_id            UUID NOT NULL REFERENCES skus(id),
    qty_to_pick       NUMERIC(18,6) NOT NULL CHECK (qty_to_pick > 0),
    qty_picked        NUMERIC(18,6) NOT NULL DEFAULT 0 CHECK (qty_picked >= 0),
    status            VARCHAR(24) NOT NULL DEFAULT 'OPEN'
                      CHECK (status IN ('OPEN','IN_PROGRESS','SHORT_PICK','COMPLETED','CANCELLED')),
    short_pick_reason VARCHAR(120),
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE packing_records (
    id                UUID PRIMARY KEY,
    tenant_id         UUID NOT NULL REFERENCES tenants(id),
    warehouse_id      UUID NOT NULL REFERENCES warehouses(id),
    owner_account_id  UUID NOT NULL REFERENCES owner_accounts(id),
    sales_order_id    UUID NOT NULL REFERENCES sales_orders(id),
    carton_code       VARCHAR(64) NOT NULL,
    weight_kg         NUMERIC(18,6),
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, carton_code)
);

CREATE TABLE shipments (
    id                UUID PRIMARY KEY,
    tenant_id         UUID NOT NULL REFERENCES tenants(id),
    warehouse_id      UUID NOT NULL REFERENCES warehouses(id),
    owner_account_id  UUID NOT NULL REFERENCES owner_accounts(id),
    sales_order_id    UUID NOT NULL REFERENCES sales_orders(id),
    shipment_number   VARCHAR(64) NOT NULL,
    carrier_code      VARCHAR(48),
    tracking_number   VARCHAR(96),
    status            VARCHAR(24) NOT NULL DEFAULT 'READY'
                      CHECK (status IN ('READY','DISPATCHED','DELIVERED','RETURNED')),
    dispatched_at     TIMESTAMPTZ,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, shipment_number)
);

-- Enforce RLS across all V3 tenant-scoped tables
DO $$
DECLARE tbl text;
BEGIN
  FOREACH tbl IN ARRAY ARRAY[
    'receipts','receipt_lines','putaway_tasks','sales_orders','sales_order_lines',
    'pick_tasks','packing_records','shipments'
  ] LOOP
    EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tbl);
    EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tbl);
    EXECUTE format('CREATE POLICY tenant_isolation_%I ON %I USING (tenant_id = app_current_tenant_id()) WITH CHECK (tenant_id = app_current_tenant_id())', tbl, tbl);
  END LOOP;
END $$;
