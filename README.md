# WarehouseOS (`WOS`) — Enterprise WMS & Low-Code Platform

> Multi-tenant, 3PL-aware **Warehouse Management System (WMS)** paired with a metadata-driven **No-Code / Low-Code Application Studio** (`React + TypeScript + Vite` · `Java 21 + Spring Boot 3.4` · `PostgreSQL 16 + Flyway` · `React Native Android`).

## Project Status (Honest Baseline)
- **Agile Progress:** **42 / 43 stories `DONE` (270 / 275 pts — 98.2%)** — see [board.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/agile/board.md)
- **Backend Verification:** `mvn -f backend/warehouse-os-api/pom.xml test` → **42 / 42 passing (`BUILD SUCCESS`)**, ArchUnit boundary checks green
- **Frontend Verification:** `cd frontend/warehouse-os-web && npm run build` → **`tsc --noEmit && vite build` green**
- **Pending Production Gates:** See [WOS-REL-001-Release-Readiness-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/releases/WOS-REL-001-Release-Readiness-v1.0.md) (`WOS-PLT-003` live PG container test, human security review on JWT/refresh tokens, Android device run)

## Repository Layout
```text
WareHouseManagement/
├── AGENTS.md                        # Mandatory Agile & engineering rules for AI agents
├── PROJECT_CONTEXT.md               # Official baseline & frozen stack
├── DECISIONS.md                     # Architecture Decision Records (ADR-001..014)
├── backend/warehouse-os-api/        # Java 21 + Spring Boot 3.4 modular monolith (20 modules + Flyway V1-V4)
├── frontend/warehouse-os-web/       # React 18 + TypeScript + Vite (WMS, Low-Code Studio, Admin, 3PL Portal)
├── mobile/warehouse-mobile/         # Expo React Native Android scanner app scaffold
├── infrastructure/docker/           # Local docker-compose.dev.yml (PostgreSQL 16 + Redis 7)
├── .github/workflows/ci.yml         # Backend verify + frontend build CI pipeline
├── docs/                            # HLD, LLD, DB Design, OpenAPI 3.1, UI/UX, PM & Release Readiness
└── agile/                           # backlog.json, board.md, Jira CSV export, metrics & daily standups
```

## Quick Start (Local Development)

### 1. Start PostgreSQL & Redis (requires Docker Desktop)
```powershell
docker compose -f infrastructure/docker/docker-compose.dev.yml up -d
```

### 2. Run Backend Tests & API
```powershell
mvn -f backend/warehouse-os-api/pom.xml test
mvn -f backend/warehouse-os-api/pom.xml spring-boot:run
```
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health Probe: `http://localhost:8080/actuator/health`

### 3. Run Web App (including Low-Code Studio at `/studio/apps`)
```powershell
cd frontend/warehouse-os-web
npm install
npm run dev
```

### 4. Regenerate Live Agile Board & Jira Import CSV
```powershell
powershell -ExecutionPolicy Bypass -File .\agile\scripts\update-board.ps1
powershell -ExecutionPolicy Bypass -File .\agile\scripts\export-jira-csv.ps1
```

## Core Architecture Documents
- **HLD v1.0:** [WOS-ARC-001-HLD-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/architecture/WOS-ARC-001-HLD-v1.0.md)
- **LLD v1.0:** [WOS-ARC-002-LLD-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/architecture/WOS-ARC-002-LLD-v1.0.md)
- **Database Design v1.0:** [WOS-DB-001-Database-Design-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/database/WOS-DB-001-Database-Design-v1.0.md)
- **OpenAPI 3.1 Contract:** [WOS-API-001-openapi-v1.0.yaml](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/api/WOS-API-001-openapi-v1.0.yaml)
- **UI/UX Spec v1.0:** [WOS-UI-001-UI-UX-Spec-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/ui-ux/WOS-UI-001-UI-UX-Spec-v1.0.md)
- **Jira-Ready Backlog & CSV:** [WOS-PM-001-Jira-Ready-Backlog-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/pm/WOS-PM-001-Jira-Ready-Backlog-v1.0.md) · [jira-import-wos-v1.0.csv](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/agile/jira-import-wos-v1.0.csv)
