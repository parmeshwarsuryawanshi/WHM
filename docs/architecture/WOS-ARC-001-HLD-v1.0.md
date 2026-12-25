# WarehouseOS — Complete High-Level Design (HLD) v1.0
## Enterprise Architecture Blueprint

| Document Control | Value |
| :--- | :--- |
| **Document ID** | `WOS-ARC-001` |
| **Version** | `1.0` |
| **Status** | Draft — Pending Solution Architect & Human PO Review |
| **Product** | WarehouseOS (`WOS`) — Enterprise WMS + No-Code/Low-Code Application Platform |
| **Owner** | Solution Architect |
| **Reviewers** | Human Product Owner, Engineering Lead, Security Lead, Database Engineer, QA Lead |
| **Last Updated** | 2026-12-25 |
| **Related ADRs** | [DECISIONS.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/DECISIONS.md) (`ADR-001` through `ADR-014`) |
| **Related Context** | [PROJECT_CONTEXT.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/PROJECT_CONTEXT.md) |
| **Research Basis** | Public-only Bizonet (`bizonet.in` / `bizwms.in`) audit + SAP EWM, Dynamics 365 SCM, Oracle Inventory, ServiceNow App Engine & Salesforce Platform benchmarks |

---

## 1. Executive Summary & Architectural Goals

**WarehouseOS** is an enterprise, multi-tenant SaaS platform combining two tightly coordinated cores inside **one modular monolith**:

1. **Warehouse Operating System (WMS Core):** Strongly typed, ACID-safe physical warehouse execution — topology, SKU/batch/serial/LPN tracking, immutable stock ledger, inbound (PO/ASN/GRN/QC/putaway), outbound (allocation/wave/pick/pack/dispatch/POD/returns), workforce/labor tasks, and reporting.
2. **Low-Code / No-Code Enterprise Platform (Studio Runtime):** Metadata-driven extensibility modeled on Salesforce/ServiceNow — custom apps, custom entities, custom fields, forms, pages, list views, validation rules, visual workflows, multi-level approvals, notifications, dashboards, and role/field permissions — governed by an immutable configuration lifecycle.

### Key Architectural Quality Goals
- **Transactional Integrity:** Zero phantom inventory; atomic double-entry ledger updates; strict idempotency on scanner/mobile/API retries.
- **Strict Multi-Tenancy + 3PL Ownership:** Zero cross-tenant leakage and strict `owner_account_id` isolation inside shared 3PL warehouses.
- **Extensibility Without Rewrites:** Businesses configure forms, custom objects, workflows, and approvals without modifying Java code or redeploying.
- **Pragmatic Scalability:** Modular monolith deployed simply on Docker/VPS today, with clean domain seams to extract heavy workloads (Workflow Workers, Integration Hub, IoT/RFID Ingestion, Analytics) into microservices later without rewriting business logic.
- **AI-Agent Friendly:** Clear module boundaries, Flyway migrations, OpenAPI contracts, and strict ADRs allow ~19–21 human roles and AI coding agents to collaborate safely in parallel.

---

## 2. System Context Architecture (C4 Level 1)

```mermaid
flowchart TB
    subgraph Users["Human Actors & Personas"]
        PA["Platform Admin\n(SaaS Ops / Billing)"]
        TA["Tenant Admin & Citizen Dev\n(Low-Code Studio / IAM)"]
        WM["Warehouse Manager / Supervisor\n(Ops, Waves, Approvals, KPIs)"]
        OP["Warehouse Operator\n(Receiving, Putaway, Pick, Pack, Count)"]
        EXT["3PL Customer / Supplier /\nB2B Buyer (Portal)"]
    end

    WOS["WarehouseOS Platform (WOS)\nEnterprise WMS + Low-Code Studio\n(Web Workspaces + REST API + Mobile)"]

    subgraph Devices["Floor Hardware & Edge"]
        PDA["Android Handhelds / Scanners\n(Barcode / QR / DataWedge)"]
        PRT["Label Printers\n(ZPL / ESC-POS / PDF)"]
        IOT["RFID Readers / Scales / IoT\n(Future P2 Edge Adapter)"]
    end

    subgraph External["External Enterprise Systems (Adapters)"]
        ERP["ERP & Accounting\n(Tally, BIZY, MARG, BIZ-Books)"]
        CRM["CRM & E-Commerce\n(Orders & Stock Sync)"]
        CAR["Shipping Carriers & EDI\n(Labels, Tracking, POD)"]
        MSG["Notification Providers\n(Email, SMS, WhatsApp)"]
        IDP["External Identity Provider\n(OIDC / SAML SSO)"]
    end

    PA & TA & WM & EXT -->|HTTPS| WOS
    OP -->|HTTPS / Mobile| PDA --> WOS
    WOS --> PRT
    IOT --> WOS
    WOS <--> ERP & CRM & CAR & MSG & IDP
```

---

## 3. Container & Deployment Architecture (C4 Level 2)

```mermaid
flowchart LR
    subgraph Clients["Client Layer"]
        FE_ADM["Platform Admin UI\n(React + TS + Vite)"]
        FE_WMS["WMS Workspace UI\n(React + TS + Vite)"]
        FE_STU["Low-Code Studio UI\n(React + TS + Vite)"]
        FE_PRT["Customer / 3PL Portal\n(React + TS + Vite)"]
        MOB["Warehouse Mobile App\n(React Native - Android First)"]
    end

    subgraph Edge["Ingress & Security Edge"]
        RP["Reverse Proxy / TLS Gateway\n(Nginx / Caddy, HTTPS, Rate Limit,\nSecurity Headers, Routing)"]
    end

    subgraph AppTier["Application Tier (Docker Containers)"]
        API["WarehouseOS Core API\n(Java 21, Spring Boot 3.x,\nSpring Security, Modular Monolith)"]
        WRK["Async Worker Process (Same Artifact,\nworker profile initially)\nOutbox Relay · Workflows · Exports · Retries"]
    end

    subgraph DataTier["Persistence & Infrastructure"]
        PG[("PostgreSQL 16+\nShared Schema + tenant_id + RLS\nFlyway Migrations · WAL PITR")]
        RED[("Redis 7\nMetadata Cache · Rate Limits ·\nDistributed Locks · Sessions")]
        OBJ[("S3-Compatible Object Storage\n(MinIO / Cloud S3)\nLabels · Docs · POD Photos · Exports")]
        RMQ["RabbitMQ (Phase 2 Optional)\nEnabled when Outbox polling\nneeds multi-worker fanout"]
    end

    subgraph Obs["Observability Stack"]
        PROM["Prometheus\n(Micrometer Metrics)"]
        GRAF["Grafana Dashboards\n& Alertmanager"]
        LOGS["Centralized Structured Logs\n(JSON + Correlation IDs)"]
    end

    Clients --> RP --> API
    API --> PG & RED & OBJ
    WRK --> PG & RED & OBJ
    WRK -.->|Phase 2| RMQ
    API --> PROM & LOGS
    WRK --> PROM & LOGS
    PROM --> GRAF
```

### Deployment Topology Strategy
- **Local Development:** Docker Compose (`postgres:16`, `redis:7`, `minio`, `mailpit`) + Spring Boot dev profile + Vite HMR.
- **CI / Staging / Pilot (Initial Prod):** Hardened **Linux VPS** with Docker Compose, automated Nginx/Caddy HTTPS (TLS 1.3), private Docker network (DB/Redis never exposed to internet), encrypted automated backups to off-box S3 storage.
- **Enterprise Scale-Out Path (Post-V1):** Identical container images scale horizontally behind a load balancer (`API` stateless replicas + `worker` replicas + managed HA PostgreSQL + Redis Sentinel + RabbitMQ + dedicated DB option for Enterprise tenants).

---

## 4. Modular Monolith Component Architecture (C4 Level 3)

### 4.1 Bounded Business Modules (19 Modules)

```mermaid
flowchart TB
    subgraph Foundation["Layer 0 — Platform & Security Kernel"]
        SHR["shared\n(Kernel, TenantCtx, Errors,\nIdempotency, Outbox, Money/Qty)"]
        PLT["platform\n(Tenants, Subscriptions,\nEntitlements, Environments)"]
        IAM["identity\n(Users, Roles, RBAC/ABAC/FLS,\nOIDC/JWT, MFA, Sessions)"]
        ORG["organization\n(Companies, Branches,\n3PL Inventory Owners)"]
        AUD["audit\n(Immutable Audit Log,\nBefore/After Diffs)"]
    end

    subgraph WMSCore["Layer 1 — Strongly Typed WMS Core"]
        WHS["warehouse\n(Facilities, Zones, Aisles,\nRacks, Bins, Docks, Capacity)"]
        PRD["product\n(Items, SKU, Variants, UOM,\nBarcodes, Dimensions, Policies)"]
        INV["inventory\n(Balances, Lots, Serials, LPN,\nStock Ledger, Reserve, Count)"]
        PRC["procurement\n(Suppliers, Purchase Orders)"]
        INB["inbound\n(ASN, Gate, GRN, Putaway,\nCross-Dock, Supplier Returns)"]
        QTY["quality\n(Inspection Plans, Quarantine,\nPass/Fail/Rework Disposition)"]
        OUT["outbound\n(Customers, Orders, Allocation,\nWaves, Customer Returns)"]
        PCK["picking & packing\n(Pick Tasks, Short-Pick,\nStations, Cartons, Labels)"]
        SHP["shipping\n(Manifests, Dispatch, Carriers,\nTracking, POD)"]
        WRK["workforce\n(Workers, Shifts, Work Queues,\nTask Tracking, Productivity)"]
    end

    subgraph PlatformExt["Layer 2 — Low-Code, Automation & Intelligence"]
        LOW["lowcode\n(Apps, Entities, Fields, Forms,\nPages, Views, Versioning)"]
        WFL["workflow\n(DAG Engine, Rules, Approvals,\nScheduled Jobs, SLA Timers)"]
        ANL["analytics\n(KPIs, Dashboards, Reports,\nExports, Future AI Hooks)"]
        NOT["notification\n(Templates, Email, SMS,\nWhatsApp, In-App, Delivery Log)"]
        INT["integration\n(REST/Webhooks, Tally/BIZY/MARG,\nCRM, E-Com, Carriers, EDI, RFID)"]
    end

    WMSCore --> Foundation
    PlatformExt --> Foundation
    LOW -.->|Custom Fields & UI Extensions| WMSCore
    WFL <-->|Outbox Domain Events| WMSCore
    INT <-->|Ports & Adapters| WMSCore
    ANL -->|Read Models / Views| WMSCore
    NOT <--|Event Subscriptions| WFL & WMSCore
```

### 4.2 Internal Module Architecture (Clean Hexagonal-Lite)
Every module under `com.warehouseos.<module>` strictly follows 5 sub-packages:
```text
<module>/
├── api/             # REST Controllers, Request/Response DTOs, Bean Validation, OpenAPI tags
├── application/     # Use-case Services, Command/Query Handlers, @Transactional boundaries, Public Facade
├── domain/          # Entities/Aggregates, Value Objects, Domain Policies, State Machines (pure business rules)
├── infrastructure/  # Spring Data JPA Repositories, DB Mappers, External Client Adapters
└── events/          # Immutable Domain Events published to Outbox / consumed via handlers
```

### 4.3 Dependency Governance (Enforced by ArchUnit in CI)
1. **No Cross-Module Repository Access:** Module `inbound` **never** injects `InventoryBalanceRepository`. It calls `InventoryFacade` (`inventory.application`) or reacts to domain events.
2. **No Cyclic Dependencies** between bounded modules (validated on every build with **ArchUnit**).
3. **Domain Purity:** `domain` packages do not import `api` DTOs or external HTTP SDKs.
4. **Shared Kernel Discipline:** `shared` holds only primitives (`TenantId`, `OwnerAccountId`, `Quantity`, `Money`, `ErrorCode`, `DomainEvent`), never feature logic.

---

## 5. Multi-Tenancy, Organization Hierarchy & 3PL Inventory Ownership

### 5.1 Logical Data Ownership Hierarchy (`ADR-005`, `ADR-013`)

```text
WarehouseOS SaaS Platform
 └── Tenant (tenant_id)                          ← Isolation Boundary (Customer Account)
      └── Organization / Legal Entity (org_id)   ← Multi-company / Branch hierarchy
           └── Warehouse / Facility (warehouse_id)
                └── Inventory Owner (owner_account_id)  ← 3PL Client Isolation Dimension
                     └── SKU / Batch / Serial / LPN
                          └── Zone → Aisle → Rack → Shelf → Bin (location_id)
                               └── Stock Balance & Immutable Movement Ledger
```

- **Standard Enterprise / Distributor:** `owner_account_id` defaults to the Organization's own internal owner record (transparent to simple users!).
- **3PL Operator:** One warehouse houses stock for Client A, Client B, and Client C simultaneously. `owner_account_id` is part of every balance key, reservation, order, movement, and portal query — Client A **can never** view, allocate, or pick Client B's stock even in the same physical aisle.

### 5.2 Defense-in-Depth Isolation Layers
1. **Identity Extraction:** `TenantContext` is populated *exclusively* from the verified JWT/OIDC principal (or verified API key mapping). Client-supplied `X-Tenant-Id` headers may select among memberships only after authorization verification—never override tenant scope.
2. **Application-Layer Scoping:** Every Hibernate session enables a `tenantFilter` (`WHERE tenant_id = :tid`), and org/warehouse/owner scopes apply via `AccessScopeEvaluator`.
3. **Database-Layer Enforcement (PostgreSQL RLS):** `ALTER TABLE ... ENABLE ROW LEVEL SECURITY; FORCE ROW LEVEL SECURITY;` with session variable `SET LOCAL app.current_tenant = '<uuid>'` inside every transactional connection.
4. **Unique Constraint Hygiene:** Every business key is scoped (`UNIQUE (tenant_id, code)`, `UNIQUE (tenant_id, sku)`).
5. **Async & Export Propagation:** Every `outbox_events` row, background job, report export, and cached Redis key carries `tenant_id` explicitly (`wos:{tenantId}:{module}:{key}`).

### 5.3 Future Enterprise Isolation Options
- **Phase 1 (Baseline):** Shared DB, shared schema, `tenant_id` + RLS.
- **Phase 2 (Enterprise Upgrade):** Schema-per-tenant or dedicated PostgreSQL DB via dynamic `AbstractRoutingDataSource` with zero module rewrite.

---

## 6. Dual-Core Architecture: WMS Core + Low-Code Studio Runtime

### 6.1 Architectural Boundary Decision (`ADR-006`, `ADR-007`)
| Concern | Storage Strategy | Why |
| :--- | :--- | :--- |
| **Core WMS Transactions** (`inventory_balances`, `stock_movements`, `receipts`, `sales_orders`, `pick_tasks`, `shipments`) | **Strongly-typed relational tables** | ACID guarantees, FK integrity, exact `NUMERIC(18,6)` math, predictable indexing & row locking. |
| **Custom Fields on Core Entities** | Controlled `custom_fields JSONB` extension column validated against `field_definition` metadata | Adds fields to SKU, PO, GRN, Order, Bin with zero DDL downtime while keeping core columns typed. |
| **Customer-Built Apps & Custom Entities** | **Metadata tables** (`app_definition`, `entity_definition`, `field_definition`, `form_definition`, `page_definition`, `list_view_definition`) + `custom_records` (with typed projection index table for filtering/uniqueness) | Full ServiceNow/Salesforce-style no-code app creation without altering core DB schema or redeploying. |

### 6.2 Immutable Configuration Lifecycle
Every low-code asset (App, Entity, Form, Page, View, Rule, Workflow, Approval, Notification Template) follows a governed lifecycle:

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> VALIDATING : Schema & Dependency Check
    VALIDATING --> DRAFT : Validation Errors
    VALIDATING --> TESTING : Sandbox Preview Ready
    TESTING --> DRAFT : Revisions Needed
    TESTING --> PUBLISHED : Approved & Immutable Snapshot
    PUBLISHED --> MONITORED : Active Executions Traced to Version ID
    MONITORED --> SUPERSEDED : Newer Version Published
    PUBLISHED --> ROLLED_BACK : One-Click Revert to Prior Version
```

- **Version Traceability:** Every workflow instance, approval record, and validation audit stores `config_version_id`. Modifying a workflow creates `v2` in `DRAFT`; in-flight `v1` approvals finish cleanly under `v1` rules!
- **Sandboxed Expressions:** Declarative business rules, calculated fields, and conditional form visibility execute via a safe expression evaluator (SpEL restricted sandbox / CEL / JSONata — zero arbitrary Java class loading, strict CPU timeout & memory caps).
- **Environment Promotion (P2):** Export/Import signed JSON configuration packages across `Sandbox → Staging → Production` with dependency verification and diff preview.

---

## 7. Inventory Ledger, Concurrency & Idempotency Architecture

### 7.1 Core Stock Quantities Model
Every inventory query distinguishes exact operational buckets:
$$\text{Available} = \text{OnHand} - \text{Reserved} - \text{Blocked}$$
- **Tracked Separately (never collapsed into one number):** `OnHand`, `Reserved`, `Allocated`, `Picked`, `InTransit`, `Quarantined`, `Damaged`, `ExpectedInbound`.
- **Dimensions Key:** `(tenant_id, org_id, warehouse_id, owner_account_id, location_id, sku_id, lot_id, serial_id, lpn_id, stock_status)`.
- **Precision Rule:** All quantities use `NUMERIC(18, 6)` (`BigDecimal` in Java); monetary amounts use `NUMERIC(18, 2)` or currency-appropriate precision. **Never `FLOAT`/`DOUBLE`.**

### 7.2 Atomic Double-Entry Posting Flow
1. Request enters with mandatory **`Idempotency-Key`** (UUIDv7) for all stock mutations (`GRN`, `Putaway`, `Transfer`, `Adjustment`, `Pick`, `Pack`, `Dispatch`, `Return`).
2. `IdempotencyGuard` checks `(tenant_id, idempotency_key)` inside the DB transaction — returning cached result on retries (critical for flaky warehouse Wi-Fi & scanners!).
3. Affected `inventory_balances` rows are acquired with `SELECT ... FOR UPDATE` in **deterministic lexicographical key order** (prevents deadlocks during concurrent wave allocations!).
4. Business rules validate non-negative available stock (except explicit authorized variance adjustments), lot/expiry rules (FEFO/FIFO), blocked/quarantine status, and serial uniqueness.
5. Immutable `stock_movements` rows are inserted (`+qty` / `-qty` sharing a `transaction_ref_id`), `inventory_balances` updated with optimistic `version++`, `audit_logs` written, and domain event written to `outbox_events` — **all in one PostgreSQL transaction**.
6. Scheduled nightly **Reconciliation Job** verifies `balance.on_hand == SUM(movements.qty_delta)` per dimension and raises P1 alerts on any discrepancy.

---

## 8. Event-Driven Workflow, Rules & Approval Architecture (`ADR-011`)

```mermaid
sequenceDiagram
    autonumber
    participant Mod as Domain Module (e.g. Inventory)
    participant DB as PostgreSQL (Single TX)
    participant Relay as Outbox Relay Worker
    participant WF as Workflow & Rules Engine
    participant App as Approval Inbox / SLA Timer
    participant Out as Notification / Webhook Adapters

    Mod->>DB: Commit Business State + INSERT outbox_events
    Relay->>DB: Poll/SKIP LOCKED unpublished events
    Relay->>WF: Dispatch event (with tenant_id + config_version_id)
    WF->>WF: Match published trigger rules (idempotent execution ID)
    alt Approval Required (e.g. adj > 10,000 units)
        WF->>App: Create ApprovalInstance (status = WAITING)
        App->>Out: Send Email / WhatsApp / In-App approval notice
        Note over WF,App: Manager Approves -> Resumes Workflow DAG
    end
    WF->>Out: Execute downstream actions (Webhook / Notify / Update Status)
    WF->>DB: Record immutable workflow_execution_log
```

**Reliability & Safety Guardrails:**
- `FOR UPDATE SKIP LOCKED` allows multiple worker instances to poll outbox safely without duplicate processing.
- Exponential backoff retries + **Dead-Letter Queue (DLQ)** table with admin inspection and one-click replay.
- Max DAG depth & loop-prevention guard (prevents infinite self-triggering update workflows).
- Workflow actions execute under explicit **authorization context** — a citizen developer cannot build a workflow that bypasses tenant isolation or forbidden permissions (`FR-WFL-010`).

---

## 9. Mobile & Hardware Ecosystem Architecture (`ADR-012`, `ADR-014`)

- **React Native Mobile App (Android-First):**
  - Optimized for industrial handheld terminals (Zebra, Honeywell, Chainway via DataWedge / hardware keyboard-wedge intents) **and** standard Android phones (camera barcode/QR scanning).
  - Operator-focused large-tap UI (`≥48dp` targets), audio/haptic pass-fail feedback, minimal typing.
  - **Task Interruption Recovery (`FR-WRK-007`):** Persists active scan progress locally & server-side so battery/network drops resume mid-pick cleanly.
  - **Controlled Offline Mode (`FR-WRK-009`, P2):** Queues permitted floor mutations with `client_event_id` (UUIDv7); server validates stock atomically on sync and routes conflicts (e.g., depleted bin) to a **Supervisor Exception Queue** instead of silently dropping scans.
- **Device & Print Adapters:**
  - Server generates PDF documents (GRN, Pick List, Packing Slip, Challan) and raw thermal commands (**ZPL / ESC-POS**) via a `PrintAdapter` seam (local LAN print agent / browser bridge / IP printer).
  - **RFID / BLE / IoT Scales (P2):** Abstracted behind `EdgeEventIngestionPort` (batch deduplication window + schema validation + idempotency).

---

## 10. Security, AuthN/AuthZ & Compliance Architecture

| Security Layer | Design Control |
| :--- | :--- |
| **Transport & Storage** | TLS 1.3 everywhere; AES-256 at-rest encryption for DB volumes, S3 objects, backups, and encrypted tenant connector secrets. |
| **Authentication** | Spring Security OAuth2 Resource Server; short-lived JWT access tokens + rotating refresh tokens (HttpOnly/Secure cookies for web); device-bound tokens for PDAs; Argon2id/BCrypt password hashing; TOTP MFA (P1); OIDC/SAML SSO (P1). |
| **Authorization (4 Layers)** | 1) **Tenant Isolation** (RLS + `TenantContext`) → 2) **Module Entitlement** (Subscription) → 3) **RBAC Action Permissions** (`module:entity:action`) → 4) **ABAC Scope + Field-Level Security (FLS)** (Org, Warehouse, 3PL Owner, masked/read-only fields). |
| **API Hardening** | Strict DTO validation, parameterized JPA/SQL only, Redis token-bucket rate limiting, CORS allowlist, CSRF protection on cookie flows, RFC 9457 error sanitization (never leak stack traces or SQL). |
| **Webhook / SSRF Safety** | Outbound HTTP calls reject private/loopback/link-local IP ranges (`127.0.0.0/8`, `10.0.0.0/8`, `169.254.0.0/16`, etc.), enforce timeouts, and sign payloads with **HMAC-SHA256**. |
| **File Security** | MIME/magic-byte check, max size limits, random UUID storage keys, short-lived presigned URLs, no inline SVG/HTML execution. |
| **Audit & Compliance** | Append-only `audit_logs` (DB-role revoked `UPDATE`/`DELETE`), correlation IDs across HTTP/jobs, retention policy hooks, OWASP ASVS / Top 10 verification in CI (`dependency-check`, SAST, container scan). |

---

## 11. Integration Architecture (Bizonet Parity & Enterprise Ecosystem)

All external integrations sit inside `integration` behind **Ports & Adapters** with:
- Unified `integration_connections` (encrypted credentials, active status, tenant-scoped).
- `integration_logs` (request/response metadata, latency, redacted payloads, retry count).
- Deterministic **Mock Sandbox Providers** so dev/QA/CI run end-to-end without live vendor keys.

| Integration Category | Adapters Planned | Sync Pattern |
| :--- | :--- | :--- |
| **Accounting & ERP (Bizonet Parity)** | **Tally**, **BIZY**, **MARG**, **BIZ-Books**, Generic ERP CSV/REST | Scheduled/Event batch + idempotent upsert |
| **Commerce & CRM** | CRM order sync, E-Commerce storefronts/marketplaces | Inbound Webhooks + outbound ATP stock push |
| **Carriers & EDI** | Carrier label/tracking adapters, EDI (X12/EDIFACT, P2) | REST/Webhook async with retries |
| **Notifications** | Email (SMTP/SES), SMS gateway, **WhatsApp Business API** | Async Outbox → Template Engine → Provider + delivery log |
| **Hardware** | Barcode/QR scanners, ZPL/ESC-POS printers, RFID (P2), IoT (P2) | Intent wedge / print agent / ingestion API |

---

## 12. Observability, Resilience, Backup/DR & NFR Targets

| NFR Category | Target | Verification / Control |
| :--- | :--- | :--- |
| **Availability** | **99.9%** monthly target | Health checks (`/actuator/health/readiness`), graceful shutdown, auto-restart |
| **Read Latency** | **P95 < 500 ms** (standard reads) | Proper composite indexes, Redis caching for metadata/reference data, k6 load tests |
| **Inventory Txn Latency** | **P95 < 1,000 ms** under agreed load | Short DB transactions, sorted row locks, no external HTTP inside `@Transactional` |
| **Consistency & Isolation** | 100% ledger match; **0 cross-tenant leaks** | Nightly reconciliation job + automated Testcontainers RLS & concurrency suites |
| **Recovery (RPO / RTO)** | **RPO ≤ 15 min / RTO ≤ 4 hr** (initial) | Continuous PostgreSQL WAL archiving + daily encrypted snapshots + quarterly restore drills |
| **Observability** | Logs + Metrics + Alerts | JSON structured logs (`traceId`, `tenantId`, `userId`, `module`), Micrometer → Prometheus → Grafana dashboards & alert rules (error spikes, outbox lag, DLQ depth, reconciliation drift, disk/RAM) |
| **Browser & Accessibility** | Chrome, Edge, Firefox (latest); **WCAG 2.1 AA** | Playwright cross-browser suite + automated axe checks |
| **Localization** | i18n-ready (UTF-8, UTC timestamps, currency/UOM codes) | Externalized message bundles; timezone rendering on client |

---

## 13. Microservice Extraction Criteria (When to Split Later)
Remain a modular monolith **until** a concrete bottleneck hits one of these triggers:
1. **Workflow / Integration Hub:** External retry bursts or long-running jobs contend with API thread pools → deploy `worker` separately first, then split queue via RabbitMQ.
2. **Analytics / Heavy Reporting:** Complex OLAP aggregations slow transactional PostgreSQL → add PostgreSQL Read Replica first, then materialized views / dedicated OLAP store.
3. **IoT / High-Frequency RFID:** >5,000 scan events/sec bursts → extract `edge-ingestion` service.
4. **Enterprise Dedicated Silos:** Regulated customers require isolated DB/compute → deploy tenant-dedicated container stack using existing Helm/Docker images.

---

## 14. Traceability & Immediate Next Deliverables (Phase 3 Handoff)

This HLD unlocks the following **exact sequence** of Architecture & Requirements artifacts before Sprint 1 implementation begins:

1. **`WOS-ARC-002` — Complete LLD v1.0** (Spring Boot module facades, domain state machines, exact service contracts, concurrency/lock specs, transaction boundaries, error code catalog, ArchUnit rules)
2. **`WOS-DB-001` — Complete Database Design v1.0** (Full PostgreSQL ERD, DDL/Flyway baseline, composite indexes, RLS policies, 3PL `owner_account_id` keys, Data Dictionary)
3. **`WOS-API-001` — Complete API Contract v1.0** (OpenAPI 3.1 YAML covering `/api/v1/*`, DTOs, pagination, RFC 9457 errors, idempotency, RBAC matrix)
4. **`WOS-UI-001` — Complete UI/UX Specification** (Navigation maps, role workspaces, core WMS + Low-Code Studio wireframes, design system tokens, mobile scanner flows)
5. **Jira-Ready Backlog v1.0** (Refined stories across `EP-001`..`EP-023` synced to `agile/backlog.json` and optionally Jira/Confluence)
6. **AI Development Governance (`WOS-AI-001`)** (Updated [AGENTS.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/AGENTS.md) enforcing Java/Spring Boot, Flyway, Testcontainers, and PR review gates)

---

### Document Change History
| Version | Date | Author | Summary |
| :--- | :--- | :--- | :--- |
| `1.0` | 2026-12-25 | Solution Architect (AI) | Initial complete Enterprise HLD Blueprint aligned to `WarehouseOS` baseline (`React + Java 21/Spring Boot + PostgreSQL + 3PL + Low-Code`). |
