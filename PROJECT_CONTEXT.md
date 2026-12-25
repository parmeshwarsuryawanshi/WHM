# PROJECT_CONTEXT.md — WarehouseOS (`WOS`)

> **Version:** 1.0 | **Status:** Baseline Approved for Architecture Phase | **Last Updated:** 2026-12-25  
> Read this file first before picking up any ticket, designing any module, or writing any code.

## 1. Identity & Baseline Decisions
| Property | Official Baseline |
| :--- | :--- |
| **Product Name (Working)** | **WarehouseOS** (Jira/Story Key: `WOS`) |
| **Product Type** | Enterprise Multi-Tenant SaaS **WMS + No-Code/Low-Code Application Platform** |
| **Competitor Evidence** | Public-only research on `bizonet.in` / `bizwms.in` + SAP EWM, Dynamics 365, Oracle, ServiceNow, Salesforce benchmarks (no Bizonet credentials — mark unverified items honestly) |
| **Target Market** | **Horizontal / Multi-Industry** (automotive, FMCG, pharma, retail, e-commerce, manufacturing, 3PL, food & beverage, electronics) |
| **Delivery Strategy** | **Both together**: Strongly-typed WMS Core + Metadata-driven Low-Code foundation from Day 1 |
| **Development Model** | Larger human team (~19–21 roles across 4 streams) + AI coding agents |
| **Methodology** | **Agile Scrum** (2-week sprints, Kanban for urgent bugs/ops, Jira + Confluence + GitHub target) |

## 2. Frozen Technology Stack
- **Web Frontend:** React + TypeScript + Vite, TanStack Query, Zustand, Bootstrap / reusable CSS design system
- **Backend API:** Java 21, Spring Boot 3.x, Spring Security (OIDC/JWT), Spring Data JPA / Hibernate
- **Database:** PostgreSQL (shared cluster, shared schema, `tenant_id` + RLS defense-in-depth, **Flyway** migrations)
- **Cache & Async:** Redis (cache/locks/rate limits) + **Transactional Outbox** initially (`RabbitMQ` when scale requires)
- **Mobile:** React Native (Android-first warehouse execution)
- **API Docs & Contracts:** OpenAPI 3.1 / Swagger, REST API-first (`/api/v1/...`)
- **Testing:** JUnit 5, Testcontainers (real PostgreSQL), Playwright (E2E)
- **CI/CD & Ops:** GitHub Actions, Docker, Linux VPS + Reverse Proxy (HTTPS), Actuator + Micrometer + Prometheus + Grafana

## 3. Non-Negotiable Architecture Rules
1. **Modular Monolith First** — independent business modules inside one Spring Boot deployable; communicate via public application interfaces or domain events, never cross-module repository writes.
2. **3PL Inventory Ownership First-Class** — inventory chain is `Tenant → Organization → Warehouse → Inventory Owner (owner_account_id) → SKU → Location → Stock`.
3. **Dual-Core Data Model** — core WMS transactions live in strongly typed relational tables; custom apps/fields/forms/workflows use versioned metadata tables. Never store core stock movements in generic JSON blobs.
4. **Immutable Ledger & Formula** — every stock change writes a signed `stock_movements` record (`NUMERIC(18,6)`). `Available = OnHand - Reserved - Blocked`. Prevent duplicate scans via idempotency keys.
5. **Immutable Published Config** — low-code lifecycle is `Draft → Validate → Test → Publish → Monitor → Rollback`. Every execution traces back to its published version.
6. **Honest Reporting** — distinguish `Verified` (public evidence) vs `Benchmark` (industry docs) vs `Proposed` (WarehouseOS scope). Never claim unverified features or fake completion.

## 4. Key Documents
- **HLD v1.0 (Current Deliverable):** [WOS-ARC-001-HLD-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/architecture/WOS-ARC-001-HLD-v1.0.md)
- **ADRs:** [DECISIONS.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/DECISIONS.md)
- **AI & Agile Rules:** [AGENTS.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/AGENTS.md)
- **Live Agile Board:** [board.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/agile/board.md) | [backlog.json](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/agile/backlog.json)
