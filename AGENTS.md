# AGENTS.md — Mandatory Agile & Engineering Rules for AI Agents (`WarehouseOS`)

Every AI agent operating inside this repository (`WarehouseOS` / `WOS`) **MUST** follow this Agile workflow automatically so humans retain full visibility, architectural control, and honest status tracking.

## 1. Read First Before Any Task
1. [PROJECT_CONTEXT.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/PROJECT_CONTEXT.md) — Official baseline, frozen stack (`React + TypeScript + Vite`, `Java 21 + Spring Boot 3.x`, `PostgreSQL`, `Flyway`, `React Native`).
2. [DECISIONS.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/DECISIONS.md) — Architecture Decision Records (`ADR-001` through `ADR-014`).
3. [WOS-ARC-001-HLD-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/architecture/WOS-ARC-001-HLD-v1.0.md) — Official HLD Blueprint.
4. `agile/board.md` and `agile/backlog.json` — Active sprint (`activeSprintId`), `READY` tickets, blockers, and WIP limits.

## 2. Ticket & Scope Rules (Mandatory)
- Every task **must** link to a ticket ID (`WOS-<MOD>-###`, `WOS-TASK-###`, `WOS-BUG-###`, `WOS-CR-###`).
- Do **not** modify unrelated modules or silently inject scope into an active sprint. Add new scope to `BACKLOG` and ask the Human Product Owner.
- Do **not** start a story > 8 pts without splitting it first during refinement.
- Do **not** claim unverified Bizonet internals as facts — label evidence as `Verified` (public), `Benchmark` (industry docs), or `Proposed`.
- Max **2 stories `IN_PROGRESS`** simultaneously per delivery stream.

## 3. Non-Negotiable Architecture & Engineering Invariants
- **Modular Monolith:** Follow `com.warehouseos.<module>/{api,application,domain,infrastructure,events}`. Never inject another module's JPA repository directly — use public facades or domain events (enforced via ArchUnit).
- **Multi-Tenancy + 3PL Ownership:** Every tenant-scoped table MUST carry `tenant_id` + PostgreSQL RLS policy. Every stock/inventory dimension MUST include `owner_account_id` (`Tenant → Org → Warehouse → Inventory Owner → SKU → Location → Stock`).
- **Dual-Core Model:** Core WMS entities use strongly typed relational tables (`NUMERIC(18,6)` / `BigDecimal`, NEVER `FLOAT`/`DOUBLE`). Customer extensions use versioned metadata tables with `Draft → Validate → Test → Publish → Monitor → Rollback`.
- **Migrations:** ALL schema changes MUST use **Flyway** SQL migrations — never rely on Hibernate `ddl-auto=update`.
- **Inventory Integrity:** Never mutate balances directly without inserting immutable `stock_movements` entries and updating balances atomically with deterministic locking + idempotency key checks. `Available = OnHand - Reserved - Blocked`.
- **Reliable Events:** Publish domain events via the **Transactional Outbox** (`outbox_events`) inside the same DB transaction.
- **Security:** Spring Security JWT/OIDC, enforce tenant context from verified principal (never blind client header override), RBAC + org/warehouse/owner ABAC + FLS, parameterized queries only, SSRF-safe HMAC webhooks.

## 4. Before Marking Any Story `DONE` (Strict DoD)
1. All Acceptance Criteria satisfied (positive + negative + authorization + cross-tenant tests).
2. Clean build, unit tests (JUnit 5), integration tests (Testcontainers PG), ArchUnit checks, and Playwright E2E (where applicable) pass.
3. Flyway migrations tested against fresh PostgreSQL DB.
4. OpenAPI docs and architectural docs updated if contracts shifted.
5. Security-sensitive changes flagged for **human review** (agents must NOT merge/approve their own security-sensitive PRs or deploy to prod without approval).
6. Update `agile/backlog.json` (`status: "DONE"`, `completedAt`, concise `notes` reporting what was implemented, tested, and NOT tested).
7. Run `powershell -ExecutionPolicy Bypass -File .\agile\scripts\update-board.ps1` to validate JSON and regenerate `agile/board.md`.
8. Append a brief standup line (Done / Next / Blockers) to `agile/status/daily/YYYY-MM-DD.md`.

## 5. Git Traceability
- Branch: `feat/WOS-INV-001-view-stock`, `docs/WOS-ARC-001-hld`
- Commit: `feat(inventory): [WOS-INV-001] add tenant-scoped stock balance query`
