# DECISIONS.md — Architecture Decision Records (ADRs)

> **Product:** WarehouseOS (`WOS`) | **Last Updated:** 2026-12-25  
> Any AI agent or engineer proposing a change to an accepted/baseline ADR **must** submit a Change Request (`WOS-CR-###`) for Solution Architect & Human Product Owner approval before modifying code.

| ADR | Title | Decision | Status | Rationale & Key Trade-Offs |
| :--- | :--- | :--- | :--- | :--- |
| **ADR-001** | Web Frontend Stack | **React + TypeScript + Vite** (+ TanStack Query, Zustand) | Proposed Baseline | Fast SPA builds, strong typing, mature ecosystem for grids, forms, and visual low-code builders (Workspace, Admin, Studio, Portal). |
| **ADR-002** | Backend Stack | **Java 21 + Spring Boot 3.x** (+ Spring Security, Spring Data JPA/Hibernate) | Proposed Baseline | Enterprise durability, strict typing, mature transaction semantics for inventory/ledger concurrency, strong talent pool, clean module enforcement. |
| **ADR-003** | Primary Database | **PostgreSQL** | Proposed Baseline | ACID transactions for inventory ledger, native Row-Level Security (RLS) for defense-in-depth multi-tenancy, JSONB support for dynamic metadata & audit diffs. |
| **ADR-004** | System Architecture Style | **Modular Monolith initially** | Proposed Baseline | Independent bounded modules deployed together first. Lower ops cost, simpler atomic transactions, faster AI-assisted dev; clean extraction seams for future microservices. |
| **ADR-005** | Multi-Tenancy Strategy | **Shared-Schema Multi-Tenancy + `tenant_id` + PostgreSQL RLS** | Proposed Baseline | Cost-efficient SaaS onboarding with defense-in-depth DB isolation (`tenant_id` mandatory + RLS policy + unique composite constraints). Dedicated DB/schema option later for Enterprise. |
| **ADR-006** | Core WMS Data Modeling | **Strongly-Typed Relational Tables** for WMS core | Proposed Baseline | Inventory balances, stock movements, reservations, orders, GRN, picking, and dispatch require strict FK/CHECK constraints, precision (`NUMERIC(18,6)`), and deterministic locking—never generic JSON blobs. |
| **ADR-007** | Low-Code Engine Modeling | **Metadata-Driven Versioned Platform** | Proposed Baseline | Apps, entities, fields, relationships, forms, pages, views, rules, workflows, and permissions live in versioned metadata tables with `Draft → Validate → Test → Publish → Monitor → Rollback`. |
| **ADR-008** | Database Migrations | **Flyway** | Proposed Baseline | Repeatable, versioned SQL migrations validated automatically in CI against real PostgreSQL via Testcontainers. |
| **ADR-009** | API Strategy | **REST API-First** (`/api/v1/...`) + OpenAPI 3.1 / Swagger | Proposed Baseline | Standardized contracts, predictable error payloads (RFC 9457), idempotency headers, easy integration for web, mobile, ERP, Tally, and external partners. |
| **ADR-010** | Delivery Methodology | **Two-Week Agile Scrum** (+ Kanban for defects/ops) | Proposed Baseline | Predictable increments, clear DoR/DoD, human PO acceptance authority, and full traceability across humans and AI agents. |
| **ADR-011** | Async & Event Reliability | **Transactional Outbox** initially; **RabbitMQ** when scale requires | Proposed Baseline | Atomic persistence of domain mutations + domain events inside one DB transaction prevents lost workflows, webhooks, and notifications without early broker complexity. |
| **ADR-012** | Mobile Platform | **React Native (Android-first)** | Proposed Baseline | Covers rugged Android PDAs/handheld scanners and phones using shared TS contracts and camera/hardware intent scanning. |
| **ADR-013** | 3PL Inventory Ownership | **First-Class `owner_account_id` Dimension** from Day 1 | Proposed Baseline | Distinguishes `Tenant → Organization → Warehouse → Inventory Owner → SKU → Location → Stock`, preventing costly schema rework when onboarding 3PL customers sharing facilities. |
| **ADR-014** | Hardware & ERP Adapter Seam | **Ports & Adapters (Hexagonal)** for external systems | Proposed Baseline | Isolates Tally, BIZY, MARG, BIZ-Books, CRM, carriers, e-commerce, WhatsApp/SMS/Email, RFID, and thermal printers behind swappable interfaces with mock sandboxes for dev/QA. |
