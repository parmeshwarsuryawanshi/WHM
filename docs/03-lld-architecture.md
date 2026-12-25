> [!WARNING]
> **SUPERSEDED (2026-12-25):** This initial draft referenced NestJS/Next.js/Drizzle. The official approved planning baseline is **`WarehouseOS` (`WOS`) v1.0** using **Java 21 + Spring Boot 3.x + Spring Data JPA/Hibernate + Flyway + React/TypeScript/Vite + PostgreSQL**. See [WOS-ARC-001-HLD-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/architecture/WOS-ARC-001-HLD-v1.0.md) and [DECISIONS.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/DECISIONS.md). The formal `WOS-ARC-002 LLD v1.0` for Spring Boot is queued next.

# 03 — Low-Level Design (LLD) Architecture (Superseded Draft)

> **System Name:** `BizFlow WMS`  
> **Document Version:** 1.0 | **Last Updated:** 2026-12-25  
> **Depends On:** [02-hld-architecture.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/02-hld-architecture.md)

---

## 1. Monorepo Folder Structure (Turborepo + pnpm)

```text
WareHouseManagement/
├── AGENTS.md                         # Mandatory Agile & engineering rules for AI agents
├── agile/                            # Live Agile tracking (single source of truth)
│   ├── backlog.json                  # Epics, milestones, sprints, stories, statuses
│   ├── board.md                      # Auto-generated Kanban & sprint dashboard
│   ├── status/
│   │   ├── metrics.md                # Velocity, burndown, risk register
│   │   └── daily/                    # Async daily standup logs (YYYY-MM-DD.md)
│   └── scripts/
│       └── update-board.ps1          # Validates backlog.json & regenerates board.md
├── docs/                             # Product, HLD, LLD, Agile & Roadmap docs
├── apps/
│   ├── web/                          # Next.js 15+ Web App, Low-Code Studio, POS, Portals
│   ├── api/                          # NestJS + Fastify Modular Monolith + Outbox/Flow Workers
│   ├── mobile/                       # Expo / React Native (WMS PDA + Field Sales DSR)
│   └── edge-gateway/                 # Local LAN bridge: ZPL printers, RFID, scales, IoT MQTT
├── packages/
│   ├── contracts/                    # Shared Zod schemas, DTOs, domain events, error codes
│   ├── db/                           # Drizzle/Prisma schema, migrations, RLS helpers, seeds
│   ├── metadata-core/                # Dynamic object compiler, validators, formula/FLS engine
│   ├── workflow-engine/              # DAG validator, runner, approval & SLA state machines
│   ├── wms-core/                     # Pure domain logic: ledger, FEFO/FIFO, UOM, cartonization
│   ├── integrations/                 # WhatsApp, Email, SMS, GST/GSP, Tally, Marg, Razorpay
│   └── ui/                           # Shared design system (shadcn/ui wrappers + dynamic renderers)
└── infra/
    ├── docker/                       # docker-compose.dev.yml & Dockerfiles
    ├── helm/                         # Kubernetes Helm charts (SaaS & Enterprise)
    └── terraform/                    # Cloud provisioning (IaC)
```

> **Boundary Enforcement:** ESLint `import/no-restricted-paths` / Turborepo tags enforce that `apps/*` depend on `packages/*`, never on each other, and cross-module writes inside `apps/api/src/modules/*` go through public module facades or domain events—never raw table writes into another module's private tables.

---

## 2. Database Entity-Relationship Diagrams (PostgreSQL 16+)

### 2.1 Platform, Tenant, IAM & Metadata Engine ER Diagram

```mermaid
erDiagram
    TENANTS ||--o{ USERS : "employs"
    TENANTS ||--o{ ROLES : "defines"
    TENANTS ||--o{ META_OBJECTS : "owns"
    TENANTS ||--o{ WF_DEFINITIONS : "automates"
    ROLES ||--o{ ROLE_PERMISSIONS : "grants"
    ROLES ||--o{ FIELD_PERMISSIONS : "masks"
    USERS }o--o{ ROLES : "assigned"

    META_OBJECTS ||--o{ META_FIELDS : "contains"
    META_OBJECTS ||--o{ META_LAYOUTS : "renders"
    META_OBJECTS ||--o{ META_VALIDATION_RULES : "validates"
    META_OBJECTS ||--o{ DYNAMIC_RECORDS : "stores"
    DYNAMIC_RECORDS ||--o{ META_INDEX_VALUES : "indexes"

    WF_DEFINITIONS ||--o{ WF_VERSIONS : "versions"
    WF_VERSIONS ||--o{ WF_INSTANCES : "spawns"
    WF_INSTANCES ||--o{ WF_EXECUTION_LOGS : "logs"
    WF_INSTANCES ||--o{ WF_APPROVALS : "requests"

    TENANTS {
        uuid id PK
        string slug UK
        string name
        string plan_tier "BASIC|REGULAR|PREMIUM|ENTERPRISE"
        string isolation_mode "RLS|DEDICATED_DB|SILO"
        jsonb enabled_modules
        jsonb settings
    }
    META_OBJECTS {
        uuid id PK
        uuid tenant_id FK
        string api_name UK
        string label
        string storage_kind "STANDARD_SQL|DYNAMIC_JSON|MATERIALIZED"
        boolean is_system
        boolean audit_enabled
        int schema_version
    }
    META_FIELDS {
        uuid id PK
        uuid tenant_id FK
        uuid object_id FK
        string api_name
        string data_type "TEXT|NUM|DEC|DATE|PICK|LOOKUP|FORMULA|ROLLUP|GPS|FILE"
        boolean is_required
        boolean is_unique
        boolean is_indexed
        jsonb config
    }
    DYNAMIC_RECORDS {
        uuid id PK
        uuid tenant_id FK
        uuid object_id FK
        string record_number
        string status
        jsonb data
        uuid owner_id FK
        int version
        timestamptz deleted_at
    }
    META_INDEX_VALUES {
        uuid id PK
        uuid tenant_id FK
        uuid object_id FK
        uuid field_id FK
        uuid record_id FK
        string val_text
        numeric val_num
        timestamptz val_date
    }
    WF_INSTANCES {
        uuid id PK
        uuid tenant_id FK
        uuid workflow_version_id FK
        string trigger_object
        uuid trigger_record_id
        string status "RUNNING|WAITING|COMPLETED|FAILED|CANCELLED"
        jsonb context_state
        string current_node_id
    }
```

### 2.2 Core WMS Topology, Inventory Ledger & Fulfillment ER Diagram

```mermaid
erDiagram
    WAREHOUSES ||--o{ ZONES : "contains"
    ZONES ||--o{ BINS : "contains"
    ITEMS ||--o{ ITEM_UOMS : "converts"
    ITEMS ||--o{ BATCHES_LOTS : "tracks"
    ITEMS ||--o{ STOCK_BALANCES : "quantifies"
    BINS ||--o{ STOCK_BALANCES : "holds"
    STOCK_BALANCES ||--o{ STOCK_RESERVATIONS : "reserves"

    GRN_HEADERS ||--o{ GRN_LINES : "receives"
    GRN_LINES ||--o{ PUTAWAY_TASKS : "spawns"
    OUTBOUND_ORDERS ||--o{ OUTBOUND_LINES : "demands"
    PICK_WAVES ||--o{ PICK_TASKS : "batches"
    OUTBOUND_ORDERS ||--o{ PICK_TASKS : "fulfills"
    OUTBOUND_ORDERS ||--o{ PACK_CARTONS : "packs"
    PACK_CARTONS ||--o{ SHIPMENTS : "dispatches"

    WAREHOUSES {
        uuid id PK
        uuid tenant_id FK
        string code UK
        string kind "RM|FG|GENERAL|QUARANTINE|RETURNS|TRANSIT|3PL"
        uuid client_party_id FK
    }
    BINS {
        uuid id PK
        uuid tenant_id FK
        uuid warehouse_id FK
        uuid zone_id FK
        string barcode UK
        string aisle
        string rack
        string shelf
        string bin_type "BULK|PICK_FACE|STAGING|DOCK|QC"
        numeric max_weight_kg
        numeric max_volume_m3
        string velocity_class "A|B|C"
    }
    ITEMS {
        uuid id PK
        uuid tenant_id FK
        string sku UK
        string name
        string hsn_sac
        uuid base_uom_id FK
        string tracking_mode "NONE|BATCH|SERIAL|BATCH_EXPIRY"
        numeric reorder_level
        jsonb custom_fields
    }
    STOCK_LEDGER {
        uuid id PK
        uuid tenant_id FK
        timestamptz created_at PK
        uuid warehouse_id FK
        uuid bin_id FK
        uuid item_id FK
        uuid batch_id FK
        uuid serial_id FK
        string lpn
        string txn_type "GRN|PUTAWAY|PICK|PACK|SHIP|ADJ|TRANSFER|RETURN|MFG_IN|MFG_OUT|SCRAP"
        numeric qty_delta "NUMERIC(18,6)"
        numeric unit_cost "NUMERIC(18,6)"
        string ref_object
        uuid ref_id
        uuid client_event_id UK
        uuid actor_id FK
    }
    STOCK_BALANCES {
        uuid id PK
        uuid tenant_id FK
        uuid warehouse_id FK
        uuid bin_id FK
        uuid item_id FK
        uuid batch_id FK
        string lpn
        numeric qty_on_hand "NUMERIC(18,6)"
        numeric qty_reserved "NUMERIC(18,6)"
        numeric qty_quarantine "NUMERIC(18,6)"
        int version
    }
```

### 2.3 Key Business Suite Tables (Summary Schema)

| Domain | Core Tables |
| :--- | :--- |
| **Parties & Pricing** | `parties` (customer/vendor/distributor/transporter flags, GSTIN, credit_limit), `party_addresses`, `price_lists`, `price_list_items`, `trade_schemes` |
| **Billing / POS / GST** | `quotations`, `sales_orders`, `delivery_challans`, `invoices`, `invoice_lines`, `tax_rules_gst`, `einvoice_records` (IRN, signed QR), `eway_bills`, `payments`, `payment_allocations` |
| **Accounting (Books)** | `accounts` (COA tree), `journal_entries`, `journal_lines` (strict `SUM(debit) = SUM(credit)` check), `fiscal_years`, `cost_centers` |
| **Manufacturing** | `bom_headers`, `bom_lines` (multi-level), `work_orders`, `wo_material_issues`, `wo_fg_receipts`, `qc_inspections`, `scrap_records`, `job_work_challans` |
| **CRM & Field Force** | `crm_leads`, `crm_opportunities`, `territories`, `beats`, `beat_customers`, `dsr_visits` (GPS lat/lng, check-in/out, photo), `collections` |
| **HRMS & Labor** | `employees`, `departments`, `shifts`, `attendance_logs`, `leave_requests`, `payroll_runs`, `payslips`, `labor_tasks`, `labor_metrics_hourly` |
| **E-Com & Loyalty** | `catalogues`, `catalogue_items`, `ecom_channels`, `ecom_order_map`, `loyalty_programs`, `loyalty_wallets`, `loyalty_txns` |
| **Platform Infra** | `outbox_events`, `notifications_outbox`, `audit_logs`, `idempotency_keys`, `sync_cursors`, `iot_devices`, `iot_telemetry`, `print_jobs`, `files` |

---

## 3. Core PostgreSQL RLS & DDL Conventions

```sql
-- Standard multi-tenant RLS policy applied to EVERY tenant-scoped table
ALTER TABLE stock_balances ENABLE ROW LEVEL SECURITY;
ALTER TABLE stock_balances FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_policy ON stock_balances
  USING (tenant_id = NULLIF(current_setting('app.current_tenant', true), '')::uuid)
  WITH CHECK (tenant_id = NULLIF(current_setting('app.current_tenant', true), '')::uuid);

-- Precision & Concurrency Standards:
-- 1. Quantities & monetary values ALWAYS use NUMERIC(18, 6) / NUMERIC(18, 2) — NEVER FLOAT/DOUBLE.
-- 2. All timestamps are TIMESTAMPTZ stored in UTC.
-- 3. Primary keys use UUIDv7 (time-ordered) for B-tree index locality and safe client-generated offline IDs.
-- 4. Stock Ledger rows are APPEND-ONLY (REVOKE UPDATE, DELETE ON stock_ledger FROM app_role).
-- 5. Optimistic concurrency via `version INT NOT NULL DEFAULT 1` on mutable balances/documents.
```

---

## 4. API Design Standards & Representative Endpoints

### 4.1 Conventions
- **Base URL:** `/api/v1` (OpenAPI 3.1 auto-generated at `/api/docs`)
- **Headers:** `Authorization: Bearer <jwt>`, `X-Tenant-Id` (for multi-tenant admin/API key), `Idempotency-Key: <uuid-v7>` (mandatory for stock postings, payments, offline scan sync), `X-Request-Id`
- **Pagination:** Keyset/cursor pagination (`?limit=50&cursor=...`) for large lists; `?sort=created_at:desc&filter=...`
- **Errors:** RFC 9457 Problem Details (`type`, `title`, `status`, `detail`, `code`, `errors[]`, `traceId`)

### 4.2 Core Endpoint Catalog

| Area | Endpoint | Purpose |
| :--- | :--- | :--- |
| **Auth / Tenant** | `POST /auth/login`, `POST /auth/refresh`, `GET /tenants/me/entitlements` | OIDC login, token rotation, active modules/plan |
| **Metadata Studio** | `GET/POST /meta/objects`, `POST /meta/objects/:apiName/fields`, `POST /meta/objects/:apiName/publish` | Define & version custom objects/fields/layouts |
| **Dynamic Records** | `GET/POST /data/:objectApiName`, `GET/PATCH/DELETE /data/:objectApiName/:id` | Unified CRUD for standard & custom objects (FLS + Validation enforced) |
| **Workflow Engine** | `POST /workflows`, `POST /workflows/:id/publish`, `POST /approvals/:id/decide`, `GET /workflow-instances/:id/logs` | Visual DAG CRUD, publish, approval decisions, traces |
| **WMS Topology** | `GET/POST /wms/warehouses`, `POST /wms/warehouses/:id/bins/bulk-generate`, `GET /wms/bins/by-barcode/:code` | Warehouse setup & barcode-driven bin lookup |
| **Inbound** | `POST /wms/grn`, `POST /wms/grn/:id/qc-submit`, `POST /wms/grn/:id/post`, `POST /wms/putaway/tasks/:id/complete` | Receiving → QC → ledger post → directed putaway |
| **Inventory** | `GET /wms/inventory/balances`, `GET /wms/inventory/ledger`, `POST /wms/inventory/transfers`, `POST /wms/inventory/adjustments` | Real-time stock, ledger, bin moves, adjustments |
| **Outbound** | `POST /wms/waves`, `POST /wms/pick-tasks/:id/scan-confirm`, `POST /wms/pack-cartons`, `POST /wms/shipments/:id/dispatch` | Wave/batch/zone picking, packing, dispatch challan |
| **Offline Sync** | `POST /sync/push`, `GET /sync/pull?cursor=...` | Batched idempotent PDA & DSR offline replay |
| **Billing & GST** | `POST /sales/invoices`, `POST /sales/invoices/:id/einvoice`, `POST /sales/invoices/:id/eway-bill`, `GET /gst/gstr1-export` | Invoicing, e-Invoice/e-Way adapters, GST filing exports |
| **Edge / IoT** | `POST /edge/scans/rfid-batch`, `POST /edge/telemetry`, `POST /edge/print-jobs` | RFID bulk ingest, cold-chain IoT, ZPL thermal print |

---

## 5. Key Sequence Diagrams

### 5.1 Inbound GRN → QC → Directed Putaway → Stock Ledger + WhatsApp

```mermaid
sequenceDiagram
    autonumber
    actor Op as Warehouse Operator (PDA)
    participant API as WMS API
    participant Inv as InventoryPostingService
    participant DB as PostgreSQL (RLS)
    participant Bus as Outbox / BullMQ
    participant Flow as Workflow Engine
    participant Notif as Notification Hub

    Op->>API: POST /wms/grn (Idempotency-Key, PO items, batch/expiry, scans)
    API->>DB: Verify PO tolerances & idempotency key
    API->>Inv: postGrnReceipt(lines)
    activate Inv
    Inv->>DB: BEGIN TX -> Lock stock_balances (UUID sorted)
    Inv->>DB: INSERT immutable stock_ledger (+qty -> DOCK/QC bin)
    Inv->>DB: UPSERT stock_balances (qty_quarantine or qty_on_hand)
    Inv->>DB: INSERT outbox_events (wms.grn.posted)
    Inv->>DB: COMMIT TX
    deactivate Inv
    Inv-->>Op: 201 GRN Posted + ZPL Barcode Label Jobs

    Bus->>Flow: Dispatch wms.grn.posted
    Flow->>DB: Run Slotting Rule -> Create PutawayTask (target bin)
    Flow->>Notif: Queue Vendor/Manager Alert (Email/WhatsApp)
    Op->>API: POST /wms/putaway/tasks/:id/complete (scan LPN + target bin)
    API->>Inv: moveBin(DOCK -> PICK_FACE/BULK)
    Inv->>DB: Atomic -qty source / +qty dest ledger entries + Outbox
```

### 5.2 Offline-First PDA Barcode Picking → Conflict-Safe Sync

```mermaid
sequenceDiagram
    autonumber
    actor Op as Picker (PDA Offline)
    participant SQLite as Local SQLite Queue
    participant Sync as Sync Controller
    participant Inv as InventoryPostingService
    participant Sup as Supervisor Exception Queue

    Note over Op,SQLite: Wi-Fi Dead Zone in Aisle C
    Op->>SQLite: Scan Bin C-02 + Item SKU + Qty (client_event_id = UUIDv7)
    SQLite-->>Op: Instant green beep + local task decremented

    Note over SQLite,Sync: Wi-Fi Reconnected
    SQLite->>Sync: POST /sync/push [batch of pending_mutations]
    loop For each mutation
        Sync->>Sync: Check idempotency_keys(client_event_id)
        alt Already processed
            Sync-->>SQLite: ACK (duplicate ignored)
        else New mutation & stock available
            Sync->>Inv: postPick() atomically
            Inv-->>Sync: ACK (committed)
        else Conflict (bin stock depleted by another picker)
            Sync->>Sup: Create ExceptionTask (SHORT_PICK_CONFLICT)
            Sync-->>SQLite: ACK_WITH_CONFLICT (payload + resolution instructions)
        end
    end
```

---

## 6. Core Runtime Algorithms & Business Invariants

### 6.1 Non-Negotiable Invariants
1. **Ledger = Balance Truth:** At any point, `stock_balances.qty_on_hand == SUM(stock_ledger.qty_delta)` for `(tenant_id, warehouse_id, bin_id, item_id, batch_id, lpn)`. Enforced by nightly reconciliation worker.
2. **Deadlock-Free Locking:** Any transaction locking multiple `stock_balances` rows sorts composite keys `(warehouse_id, bin_id, item_id, batch_id, lpn)` lexicographically before `SELECT ... FOR UPDATE`.
3. **Balanced Double-Entry Accounting:** Every `journal_entry` enforces `SUM(debit) == SUM(credit)` inside the posting transaction before status moves to `POSTED`.
4. **No Silent Data Loss Offline:** Conflicting offline scans NEVER drop; they materialize as `ExceptionTask` records for supervisor review.
5. **Exact UOM Conversion:** All stock ledger quantities are stored in the item's `base_uom`; display/order UOM conversions use `NUMERIC(18, 6)` factors with deterministic rounding rules per UOM.

### 6.2 Directed Putaway & FEFO/FIFO Allocation Pseudocode

```typescript
// Allocation Strategy (packages/wms-core/src/allocation.ts)
export function allocateStock(
  demandQty: Decimal,
  candidates: StockBalance[],
  policy: 'FIFO' | 'FEFO' | 'LIFO' | 'NEAREST_BIN' | 'BULK_FIRST',
  today: Date
): AllocationPlan {
  // 1. Filter eligible: not quarantined, not expired (if shelf-life rule active), available > 0
  const eligible = candidates.filter(c =>
    c.qtyAvailable.gt(0) &&
    (!c.expiryDate || c.expiryDate > addDays(today, c.minRemainingShelfLifeDays))
  );

  // 2. Sort deterministically by policy
  const sorted = eligible.sort(getComparator(policy));

  // 3. Greedy allocate across bins/batches
  let remaining = demandQty;
  const picks: AllocationLine[] = [];
  for (const bin of sorted) {
    if (remaining.lte(0)) break;
    const take = Decimal.min(remaining, bin.qtyAvailable);
    picks.push({ binId: bin.binId, batchId: bin.batchId, lpn: bin.lpn, qty: take });
    remaining = remaining.sub(take);
  }
  return { picks, shortfall: remaining };
}
```

### 6.3 Low-Code Dynamic Validation & Schema Compilation
1. On `meta_objects` publish, compile field metadata into a cached **JSON Schema + Zod schema** + SQL projection map.
2. On every `POST/PATCH /data/:objectApiName`:
   - Enforce **FLS Write Mask** (strip or reject read-only/unauthorized fields).
   - Validate types, required fields, regex, picklist enums, numeric ranges.
   - Evaluate declarative `meta_validation_rules` via **CEL/JSONata** sandbox (timeout 25 ms, zero network/FS access).
   - Compute `FORMULA` fields and enqueue parent `ROLLUP` recalculation.
   - Persist record + `meta_index_values` + `audit_logs` + `outbox_events` in one atomic PostgreSQL transaction.

---

## 7. Security Implementation Checklist (Pre-Production Gate)
- [ ] Every SQL query runs inside a tenant-scoped RLS transaction helper (`withTenant(tenantId, fn)`).
- [ ] Zero raw string SQL interpolation (parameterized Drizzle/Prisma queries only).
- [ ] Outbound HTTP webhooks validate resolved IPs against private CIDR blocklist (SSRF protection).
- [ ] File uploads validate MIME type, max size, random S3 keys, and presigned expiring download URLs.
- [ ] JWT verification checks `iss`, `aud`, `exp`, `tid`, and revocation list for high-privilege actions.
- [ ] Sandbox script execution (if enabled on Enterprise) uses strict memory (64 MB) and CPU (100 ms) limits.
