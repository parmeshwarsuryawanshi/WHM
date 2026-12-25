> [!WARNING]
> **SUPERSEDED (2026-12-25):** This initial draft proposed NestJS/Next.js/BullMQ. The official approved planning baseline is **`WarehouseOS` (`WOS`) v1.0** using **Java 21 + Spring Boot 3.x + React/TypeScript/Vite + PostgreSQL + Flyway + Transactional Outbox**. See [WOS-ARC-001-HLD-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/architecture/WOS-ARC-001-HLD-v1.0.md) and [DECISIONS.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/DECISIONS.md). Do NOT implement against this superseded draft.

# 02 — High-Level Design (HLD) Architecture (Superseded Draft)

> **System Name:** `BizFlow WMS` (Low-Code / No-Code Enterprise WMS & Modular ERP Platform)  
> **Architectural Style:** Multi-Tenant, Metadata-Driven **Modular Monolith** (event-driven internally) with clean service boundaries for selective extraction to microservices at scale.  
> **Document Version:** 1.0 | **Last Updated:** 2026-12-25

---

## 1. Architectural Principles

1. **Metadata-First (Salesforce Pattern)**: Core platform objects and tenant custom objects run through the *same* unified metadata runtime (validation, security, query compilation, layout rendering, API exposure, audit logging).
2. **Event-Driven Process Automation (ServiceNow Pattern)**: Every business state change emits a typed domain event onto an internal outbox/bus. The visual Flow Engine subscribes to events to execute approvals, SLAs, stock postings, notifications, and webhooks reliably.
3. **Immutable Double-Entry Inventory Core (SAP Pattern)**: Physical stock never mutates in place blindly. Every quantity change is a signed ledger entry (`stock_ledger`), with transactional balance projections (`stock_balances`) guarded by optimistic locking and strict invariants.
4. **Offline-First Edge Execution**: Warehouse floor operations (PDA/Android) cannot stall when Wi-Fi drops. All scan commands carry `client_event_id` idempotency keys and replay safely through the sync endpoint.
5. **Modular Monolith First → Microservices When Justified**: Starting as a strictly bounded modular monolith (enforced via workspace package boundaries and domain event contracts) delivers 3× faster velocity for both humans and AI agents while keeping extraction trivial for heavy workloads (IoT Edge, Workflow Workers, Analytics).
6. **Security & Tenant Isolation by Default**: PostgreSQL Row-Level Security (RLS) enforced at the DB session level plus application-level RBAC/ABAC/FLS.

---

## 2. System Context & High-Level Component Architecture

```mermaid
flowchart TB
    subgraph Clients["Client Surfaces"]
        WEB["Web App & Low-Code Studio\n(Next.js + React + TS)"]
        POS["POS Fast Checkout\n(Web / PWA Offline)"]
        PDA["Warehouse PDA / Mobile\n(React Native / Expo Offline-First)"]
        DSR["Field Sales CRM Mobile\n(GPS / Beat / Orders)"]
        PORTAL["Customer / Vendor / B2B Portal\n& Digital Catalogue"]
    end

    subgraph Edge["Edge & Hardware Layer"]
        GW["API Gateway / Reverse Proxy\n(TLS, Rate Limit, Tenant Router, Auth)"]
        EDGE["Warehouse Edge Gateway\n(MQTT/HTTP: RFID, BLE, IoT Scales,\nVision Cameras, ZPL Print Bridge)"]
    end

    subgraph Core["Application Platform (NestJS Modular Monolith + Workers)"]
        IAM["IAM, Tenant & Subscription\n(OIDC, RBAC/ABAC/FLS, Metering)"]
        META["Metadata & Low-Code Engine\n(Objects, Fields, Layouts, Views, Rules)"]
        FLOW["Workflow & SLA Engine\n(DAG Runner, Approvals, Scripts, Cron)"]
        WMS["WMS Core Domain\n(Topology, Inbound, Putaway, Pick/Pack,\nDispatch, Cycle Count, Labor, RMA)"]
        BIZ["Business Suite Modules\n(Billing/POS, GST, Books, Mfg,\nCRM/Beat, HRMS, E-Com, Reward)"]
        INTG["Integration & Notification Hub\n(WhatsApp, Email, SMS, Tally/Marg,\nPayments, e-Invoice/e-Way, Webhooks)"]
    end

    subgraph Data["Data & Messaging Infrastructure"]
        PG[("PostgreSQL 16+\n(RLS, JSONB, Double-Entry Ledger,\nPartitioned Audit & Events)")]
        REDIS[("Redis 7\n(Cache, Sessions, Locks,\nRate Limits, BullMQ)")]
        MQ["Message Broker / Outbox\n(BullMQ + Transactional Outbox\n-> NATS/Kafka Ready)"]
        SEARCH[("OpenSearch / Typesense\n(Fast SKU, Order & Record Search)")]
        OBJ[("S3 / MinIO Object Storage\n(Labels, PDFs, POD Photos, Docs)")]
    end

    subgraph External["External Systems"]
        WA["WhatsApp Business / SMS / Email"]
        TAX["GST GSP (e-Invoice / e-Way Bill)"]
        PAY["UPI / Razorpay / Stripe"]
        ERP["Tally / Marg / External ERP"]
        SHIP["3PL / Shipping Carriers"]
    end

    Clients --> GW
    EDGE --> GW
    GW --> IAM & META & WMS & BIZ & INTG
    META <--> FLOW
    WMS <--> META
    WMS --> MQ
    BIZ <--> WMS
    BIZ --> MQ
    FLOW <--> MQ
    INTG <--> MQ

    IAM & META & FLOW & WMS & BIZ & INTG --> PG
    IAM & META & FLOW & WMS --> REDIS
    META & WMS & BIZ --> SEARCH
    INTG & WMS & BIZ --> OBJ

    INTG --> WA & TAX & PAY & ERP & SHIP
```

---

## 3. Technology Stack Decision Matrix

| Layer | Chosen Technology | Rationale & Trade-offs |
| :--- | :--- | :--- |
| **Monorepo** | **Turborepo + pnpm** | Shared TypeScript types, validation schemas, API contracts, and UI components across Web, API, Mobile, and Edge. Maximizes AI-agent accuracy and eliminates drift. |
| **Web & Low-Code Studio** | **Next.js (App Router), React 19, TypeScript, Tailwind CSS, shadcn/ui** | Fast SSR/CSR hybrid, accessible enterprise components, huge ecosystem. |
| **Visual Builders** | **React Flow (`@xyflow/react`)** for Flow/State Designer; **dnd-kit** for Form/Page/Label Designer; **Recharts / Apache ECharts** for Dashboards | Production-proven, extensible, MIT/Apache licensed, renders smoothly at scale. |
| **Mobile / Industrial PDA** | **React Native (Expo) + SQLite (`op-sqlite` / WatermelonDB) + Hardware Intent Bridge** | Single codebase for Android PDAs (Zebra/Honeywell DataWedge intents), consumer phones (camera barcode), and Field Sales GPS app. Full offline-first SQLite sync queue. |
| **Backend API & Workers** | **Node.js 22 LTS + NestJS (TypeScript) + Fastify adapter** | Strong DI/module boundaries for modular monolith, native OpenAPI generation, high throughput, shared Zod/TS contracts with frontend. |
| **Primary Database** | **PostgreSQL 16+** | ACID transactions for double-entry stock ledger & books, native **RLS** for multi-tenancy, **JSONB + GIN** for low-code custom fields, table partitioning for audit logs/ledger. |
| **Cache, Locks & Queues** | **Redis 7 + BullMQ** (phase-1); **NATS JetStream / Kafka** optional at scale | Durable background jobs (flows, webhooks, notifications, label batches, Tally sync) + distributed locks for wave allocation & sequence counters. |
| **Expression / Script Sandbox** | **JSONata / CEL** (declarative rules, zero RCE risk) + **`isolated-vm`** or **QuickJS WASM** (optional pro-code scripts with CPU/memory caps) | Safe multi-tenant execution of formulas, validation rules, and workflow logic. |
| **Search** | **Typesense or OpenSearch** (PostgreSQL FTS/trigram fallback for Basic tier) | Sub-50ms autocomplete across millions of SKUs, batches, orders, and custom records. |
| **Object Storage** | **S3-compatible (AWS S3 / MinIO for on-prem/self-host)** | POD photos, invoices, challans, barcode PDFs, employee docs, import files. |
| **Print & Edge** | **Node.js / Go Edge Agent** (MQTT, HTTP, Serial/USB/TCP ZPL printer bridge, RFID reader SDK adapters) | Runs locally on warehouse LAN to bridge scales, RFID portals, and thermal printers with zero browser restrictions. |
| **Observability** | **OpenTelemetry + Grafana + Loki + Prometheus + Sentry** | End-to-end distributed traces across API → Outbox → Flow Worker → Notification. |
| **Infrastructure & CI/CD** | **Docker + GitHub Actions + Terraform + Kubernetes (or Docker Compose for single-tenant)** | Supports both SaaS multi-tenant cloud and dedicated/on-prem Enterprise deployments. |

---

## 4. Multi-Tenancy & Isolation Architecture

Mirrors Bizonet's verified Basic/Regular (shared) vs. Premium/Enterprise (dedicated) deployment model:

| Isolation Mode | Tier | Implementation |
| :--- | :--- | :--- |
| **Pool Model (RLS)** | Basic, Regular | Single PostgreSQL cluster; every row has `tenant_id UUID NOT NULL`; `SET LOCAL app.current_tenant = '...'` executed inside every DB transaction middleware; RLS policies block cross-tenant reads/writes even if a query forgets a `WHERE` clause. |
| **Bridge Model (Schema/DB-per-Tenant)** | Premium | Dedicated PostgreSQL database (or schema) resolved dynamically by `TenantConnectionManager` from encrypted connection config. Zero noisy-neighbor risk. |
| **Silo Model (Dedicated VPC / On-Prem)** | Enterprise | Isolated Kubernetes namespace or on-prem Docker/K8s stack running identical container images and Helm charts. |

**Data Partitioning & Hot-Path Strategy:**
- High-growth append-only tables (`stock_ledger`, `audit_logs`, `wf_execution_logs`, `notifications_outbox`, `iot_telemetry`) are **range-partitioned monthly** by `created_at` (with `tenant_id` leading in composite indexes).
- Dynamic low-code `custom_data JSONB` columns carry GIN indexes for general lookup, plus **promoted index columns** (stored generated columns or sidecar index table `meta_index_values`) for high-selectivity tenant-indexed fields so custom objects query as fast as native SQL tables.

---

## 5. Low-Code / No-Code Platform Core

### 5.1 Metadata Engine (Salesforce-Style)
- **Unified Schema Registry**: Both *Standard Objects* (e.g., `item`, `warehouse`, `inbound_order`, `sales_order`, `invoice`) and *Custom Objects* (e.g., `c_cold_room_log`) are registered in `meta_objects` and `meta_fields`.
- **Hybrid Storage Strategy**:
  - Core high-throughput entities (WMS ledger, orders, bins, accounting) use **strongly-typed SQL columns** for maximum ACID speed + an extensible `custom_fields JSONB` bag governed by `meta_fields`.
  - Purely user-created Custom Objects live in `dynamic_records` (with typed projection index rows for filtering/sorting/uniqueness/lookups) OR optionally trigger a safe tenant DDL migration (`materialized_custom_table`) on Enterprise tier for analytics-heavy objects.
- **Metadata Cache**: Compiled JSON schema + Zod validator + FLS mask cached in Redis per `(tenant_id, object_api_name, schema_version)` and invalidated via Pub/Sub on publish.
- **Customization Lifecycle**: `Draft` → `Validated` → `Published` (semantic versioned). Supports Sandbox → Production package export/import as signed JSON bundles.

### 5.2 Visual Workflow & Automation Engine (ServiceNow-Style)
- **Transactional Outbox Pattern**: Domain transactions write business data + an `outbox_events` row atomically in the *same* PostgreSQL transaction. A relay worker publishes events to BullMQ/broker, guaranteeing **at-least-once** delivery with zero lost triggers.
- **DAG Execution Runtime**: Each workflow version compiles to a Directed Acyclic Graph (JSON). A worker executes nodes durably, persisting checkpoint state in `wf_instances` and `wf_execution_logs` so pauses (approvals, timers, human tasks) consume zero RAM and survive restarts.
- **Loop & Recursion Guardrails**: Max execution depth, max node executions per instance, per-tenant concurrency quotas, and dead-letter queue (DLQ) with one-click admin replay.
- **Approval Engine**: Supports sequential, parallel (all/any), role/hierarchy-based, and dynamic-approver rules with in-app, email, and WhatsApp one-tap approval links (signed short-lived JWT tokens).

### 5.3 Declarative Security Model (IAM + RBAC + ABAC + FLS)
Authorization evaluates in 4 ordered layers:
1. **Tenant Scope** (PostgreSQL RLS + token `tid`)
2. **Module Entitlement** (active subscription plan & enabled modules)
3. **Object & Action Permission** (`RBAC`: Create / Read / Update / Delete / Export / Approve / Admin)
4. **Record Scope (`ABAC`) & Field-Level Security (`FLS`)** (e.g., operator only sees assigned `warehouse_id`; clerk cannot read `cost_price` or edit `approved_by`; DSR only sees assigned `beat_id`).

---

## 6. WMS Domain & Hardware Edge Architecture

- **Real-Time Stock Integrity**: All stock movements pass through a single internal `InventoryPostingService` that writes immutable `stock_ledger` entries (`+qty` / `-qty`), locks affected `stock_balances` rows in deterministic UUID order (preventing deadlocks!), enforces non-negative availability (unless tenant explicitly enables negative stock for Simple Mode), and emits `inventory.posted` events.
- **Allocation Engine (Strategy Pattern)**: Pluggable strategies — `FIFO`, `FEFO` (expiry-critical pharma/FMCG), `LIFO`, `NearestBin`, `BulkFirst`, `PickFaceFirst` — configurable per tenant, warehouse, or item category.
- **Offline-First Sync Protocol (PDA/Mobile)**:
  1. Device downloads scoped master snapshot (bins, items, assigned tasks) + `sync_cursor`.
  2. Floor scans execute locally against SQLite and append to `pending_mutations` with UUIDv7 `client_event_id`, device timestamp, and operator ID.
  3. On reconnect, client batches `POST /api/v1/sync/push` → server applies idempotently, resolves conflicts (e.g., bin already depleted → creates Supervisor Exception task rather than silently failing or losing scan data!), and returns updated deltas via `GET /api/v1/sync/pull`.
- **Edge Gateway**: Lightweight local service connecting:
  - Thermal printers (ZPL / TSPL / ESC-POS via raw TCP/USB)
  - RFID readers (EPC Gen2 bulk gate/handheld streams deduplicated within a time window)
  - Weighbridges & bench scales (RS-232/TCP → live weight capture in packing/GRN)
  - IoT cold-chain sensors (MQTT → threshold breach events → Flow Engine alerts)

---

## 7. Security, Compliance & Auditability

- **Authentication**: OIDC / OAuth2 (JWT short-lived access + rotating refresh tokens in HttpOnly cookies for web; device-bound tokens for PDAs), optional TOTP MFA, Enterprise SAML 2.0 SSO.
- **Secrets Management**: Per-tenant encrypted credentials (KMS/Vault envelope encryption) for WhatsApp, SMTP, Payment Gateways, GSP e-Invoice APIs, and dedicated DB strings.
- **Immutable Audit Trail**: Append-only `audit_logs` capturing `who`, `when`, `tenant`, `object`, `record_id`, `action`, `before_diff`, `after_diff`, `ip`, `device_id`, `request_id`.
- **India GST & Statutory Readiness**: Modular `TaxProvider` interface implementing GST (CGST/SGST/IGST/Cess, HSN summary, reverse charge) and adapter stubs for NIC/GSP e-Invoicing (IRN/QR) and e-Way Bill APIs.
- **Data Protection**: TLS 1.3 in transit, AES-256 at rest, DPDP/GDPR-aligned data export & soft-delete/anonymization tooling, OWASP Top 10 protections, parameterized queries everywhere, strict CSP & SSRF-protected outbound webhook dispatcher.

---

## 8. Non-Functional Requirements (NFRs) & Performance Budgets

| Category | Target | Measurement / Mechanism |
| :--- | :--- | :--- |
| **API Latency (p95)** | < 150 ms standard CRUD; < 250 ms barcode scan commit | OpenTelemetry histograms + load tests (k6) |
| **Search Latency (p95)** | < 80 ms SKU / order autocomplete | Typesense / OpenSearch + Redis |
| **Availability SLA** | 99.5% (Shared) / 99.9% (Dedicated/Enterprise) | Multi-AZ deployment, health checks, auto-restart |
| **Inventory Accuracy** | 100% ledger-to-balance reconciliation | Automated nightly invariant check job |
| **Throughput** | 500+ concurrent scan ops/sec per cluster (horizontal scale) | Stateless API pods + ordered row locks + PG pooler |
| **RPO / RTO** | RPO ≤ 5 min (WAL archiving), RTO ≤ 30 min | Automated PG PITR backups + restore drills |
| **Accessibility & UX** | WCAG 2.1 AA on web; glove-friendly ≥48dp tap targets on PDA | Automated axe checks + mobile UX guidelines |

---

## 9. Deployment Topologies

- **Local Development**: `docker-compose.dev.yml` (PostgreSQL 16, Redis 7, MinIO, Mailpit, Typesense) + Turborepo watch mode.
- **Cloud SaaS (Staging & Prod)**: Containerized images on Kubernetes (Helm charts), PgBouncer connection pooling, managed PostgreSQL HA + Redis Sentinel, S3 + CDN, Cloudflare/Nginx Ingress.
- **Dedicated / On-Prem Enterprise**: Single Helm release or hardened Docker Compose bundle with offline license verification option.

---

## 10. Key Architecture Decision Records (ADRs)

| ADR | Decision | Status | Consequence / Why |
| :--- | :--- | :--- | :--- |
| **ADR-001** | Modular Monolith (NestJS) over Microservices initially | Accepted | Faster delivery, atomic cross-domain transactions (WMS ↔ Books ↔ Outbox), clean extraction seams. |
| **ADR-002** | TypeScript end-to-end monorepo (Turborepo + pnpm) | Accepted | Single contract layer across Web, API, Mobile, and Edge; ideal for AI-agent collaboration. |
| **ADR-003** | PostgreSQL 16 with RLS + Hybrid JSONB Metadata | Accepted | Strong ACID for inventory/accounting + Salesforce-style flexibility without polyglot DB complexity. |
| **ADR-004** | Immutable Double-Entry `stock_ledger` | Accepted | Complete auditability, zero phantom inventory, trivial point-in-time stock valuation & reconciliation. |
| **ADR-005** | Transactional Outbox + BullMQ for Events & Flows | Accepted | Zero lost workflow triggers/notifications; clean future upgrade path to NATS/Kafka. |
| **ADR-006** | React Native (Expo) Offline-First for PDA & Field CRM | Accepted | Shared code across Android PDAs, iOS phones, and DSR field app; resilient to warehouse Wi-Fi dead zones. |
