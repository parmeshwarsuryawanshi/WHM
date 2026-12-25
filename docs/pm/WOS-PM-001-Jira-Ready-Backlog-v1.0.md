# WarehouseOS — Jira-Ready Backlog v1.0 (`WOS-PM-001`)

| Document Control | Value |
| :--- | :--- |
| **Document ID** | `WOS-PM-001` |
| **Version** | `1.0` |
| **Status** | Complete — `S00` Closed, `S01` Activated |
| **Single Source of Truth** | [backlog.json](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/agile/backlog.json) |
| **1-Click Jira CSV** | [jira-import-wos-v1.0.csv](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/agile/jira-import-wos-v1.0.csv) |
| **Live Board** | [board.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/agile/board.md) |
| **Last Updated** | 2026-12-25 |

---

## 1. Phase `S00` Exit Gate Summary
Every Phase 0 architecture & planning artifact is now complete and internally consistent:

| Deliverable | File | Status |
| :--- | :--- | :---: |
| Project Context | [PROJECT_CONTEXT.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/PROJECT_CONTEXT.md) | Done |
| ADRs (`ADR-001`..`ADR-014`) | [DECISIONS.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/DECISIONS.md) | Done |
| HLD v1.0 (`WOS-ARC-001`) | [WOS-ARC-001-HLD-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/architecture/WOS-ARC-001-HLD-v1.0.md) | Done |
| LLD v1.0 (`WOS-ARC-002`) | [WOS-ARC-002-LLD-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/architecture/WOS-ARC-002-LLD-v1.0.md) | Done |
| Database Design v1.0 (`WOS-DB-001`) | [WOS-DB-001-Database-Design-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/database/WOS-DB-001-Database-Design-v1.0.md) | Done |
| OpenAPI 3.1 Contract (`WOS-API-001`) | [WOS-API-001-openapi-v1.0.yaml](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/api/WOS-API-001-openapi-v1.0.yaml) | Done |
| UI/UX & Studio Spec (`WOS-UI-001`) | [WOS-UI-001-UI-UX-Spec-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/ui-ux/WOS-UI-001-UI-UX-Spec-v1.0.md) | Done |
| AI & Agile Rules | [AGENTS.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/AGENTS.md) | Done |
| Jira-Ready CSV Export | [jira-import-wos-v1.0.csv](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/agile/jira-import-wos-v1.0.csv) | Done |

---

## 2. Backlog Refinement Completed
- Split **`WOS-WFL-001` (13 pts)** into two compliant stories:
  - **`WOS-WFL-001` (8 pts):** Workflow DAG definitions, event triggers, conditions & Outbox runner.
  - **`WOS-WFL-002` (5 pts):** Multi-level approval instances, notifications, retries & execution history.
- **Zero stories exceed 8 story points** — 100% DoR size compliant.
- **Traceability Matrix:** Every story maps `Milestone → Sprint → Epic → Story ID → Role → Dependencies → Acceptance Gate`.

---

## 3. Sprint `S01` Kickoff Packet (Ready to Build!)

**Sprint Goal:** Working Java 21 / Spring Boot 3.x modular monolith scaffold, React + TypeScript + Vite frontend workspaces, REST/RFC-9457 conventions, observability baseline, and config profiles.

| Story ID | Status | Pts | Owner | Acceptance Gate Summary |
| :--- | :---: | :---: | :--- | :--- |
| **`WOS-PLT-001`** | **READY** | 5 | Backend Agent | Java 21 + Spring Boot 3.x builds, 19-module package layout, `/actuator/health`, ArchUnit test passes, OpenAPI UI served |
| **`WOS-PLT-002`** | **READY** | 5 | Frontend Agent | React + TS + Vite builds, routing, auth layout, workspace switcher shell, env config |
| **`WOS-PLT-007`** | **READY** | 3 | Backend Agent | Global `ProblemDetail` RFC 9457 handler, paging DTOs, correlation ID filter, validation error format |
| `WOS-PLT-004` | BACKLOG | 3 | DevOps Agent | Structured JSON logs, Micrometer Prometheus metrics (depends on `WOS-PLT-001`) |
| `WOS-PLT-006` | BACKLOG | 3 | DevOps Agent | `application-{dev,test,prod}.yml`, `.env.example`, zero committed secrets (depends on `WOS-PLT-001`) |
| `WOS-PLT-008` | **DONE** | 2 | Architect | `DECISIONS.md` (`ADR-001`..`ADR-014`) committed |

---

## 4. Importing into Jira (Optional 1-Click)
1. In Jira, create project **WarehouseOS** (Key: `WOS`, Scrum template).
2. Go to **Project Settings → System → External System Import → CSV**.
3. Upload [jira-import-wos-v1.0.csv](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/agile/jira-import-wos-v1.0.csv).
4. Map columns: `Issue Type`, `Summary`, `Epic Link`, `Priority`, `Story Points`, `Status`, `Sprint`, `Labels`, `Description`.
5. To regenerate anytime after updating `backlog.json`, run:
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\agile\scripts\export-jira-csv.ps1
   ```
