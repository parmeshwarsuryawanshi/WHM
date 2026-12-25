# WarehouseOS (WOS) - Live Agile Board

> **Auto-generated** from `agile/backlog.json` via `agile/scripts/update-board.ps1` - do not edit manually.
> **Last Generated:** 2026-12-25 17:03:52 +05:30

## Overall Project Snapshot

| Metric | Value |
| :--- | :--- |
| **Active Sprint** | `S20` - Sprint 20: App Publishing, Rollback & Hardening |
| **Sprint Goal** | Draft->Publish->Rollback, package export/import, security & load gates |
| **Overall Progress (Points)** | **270 / 275 pts (98.2%)** |
| **Stories Done / Total** | **42 / 43** |
| **Active Sprint Progress** | **8 / 8 pts** |
| **WIP (In Progress)** | 0 (limit: 2 per stream) |
| **Blocked Stories** | 0 |

## Active Sprint Kanban (`S20`)

| ID | Status | Pts | Priority | Owner | Depends On | Title |
| :--- | :--- | :---: | :---: | :--- | :--- | :--- |
| `WOS-STU-003` | **DONE** | 8 | P1 | DevOps / QA Agent | WOS-STU-002, WOS-WFL-002 | Config lifecycle (Draft->Validate->Test->Publish->Monitor->Rollback) & launch gates |

## Milestones Progress

| Milestone | Name | Status | Done / Total Pts | Stories Done |
| :--- | :--- | :---: | :---: | :---: |
| `M0` | Product Discovery, Architecture & Backlog | **DONE** | 44 / 44 | 7 / 7 |
| `M1` | Platform Foundation (Tenant, IAM, Org, CI/CD) | **IN_REVIEW** | 80 / 85 | 16 / 17 |
| `M2` | WMS Foundation (Warehouse, SKU, Stock Ledger) | **DONE** | 37 / 37 | 5 / 5 |
| `M3` | Core Operations (Inbound -> Dispatch & Mobile) | **DONE** | 64 / 64 | 8 / 8 |
| `M4` | Enterprise Operations (Workforce, Quality, Integrations) | **DONE** | 8 / 8 | 1 / 1 |
| `M5` | Low-Code Studio & Workflow Automation | **DONE** | 29 / 29 | 4 / 4 |
| `M6` | Enterprise Readiness (Security, Load, AI, Pilot) | **DONE** | 8 / 8 | 1 / 1 |

## Sprint Summary

| Sprint | Milestone | Status | Done / Total Pts | Goal |
| :--- | :---: | :---: | :---: | :--- |
| `S00` | `M0` | **DONE** | 44 / 44 | Freeze Charter, BRD, HLD v1.0, LLD v1.0, DB Design, API Spec, UI/UX Spec & Jira-ready Backlog |
| `S01` | `M1` | **DONE** | 21 / 21 | Spring Boot + React/Vite repos, API standards, ADRs, observability baseline |
| `S02` | `M1` | **IN_REVIEW** | 5 / 10 | Flyway migrations, CI pipeline, Testcontainers, security baseline |
| `S03` | `M1` | **DONE** | 26 / 26 | Tenant CRUD, RLS isolation, org hierarchy & 3PL owner accounts |
| `S04` | `M1` | **DONE** | 28 / 28 | JWT/OIDC, RBAC, warehouse scope, refresh tokens, audit, MFA |
| `S05` | `M2` | **DONE** | 8 / 8 | Warehouses, zones, aisles, racks, bins, docks, capacity rules |
| `S06` | `M2` | **DONE** | 8 / 8 | Products, SKUs, UOMs, conversions, barcodes, batch/serial config, import/export |
| `S07` | `M2` | **DONE** | 13 / 13 | Balances, immutable movements, adjustments, idempotency, owner dimension |
| `S08` | `M2` | **DONE** | 8 / 8 | Reservations, available qty, transfers, cycle count, reconciliation |
| `S09` | `M3` | **DONE** | 8 / 8 | Expected receipts, PO receiving, partial/discrepancies, GRN |
| `S10` | `M3` | **DONE** | 8 / 8 | QC inspections, quarantine, supplier returns, directed putaway |
| `S11` | `M3` | **DONE** | 8 / 8 | Sales/dispatch orders, import, stock allocation, shortfall handling |
| `S12` | `M3` | **DONE** | 16 / 16 | Single/batch/wave picking, barcode confirm, short-picks, packing, labels |
| `S13` | `M3` | **DONE** | 8 / 8 | Shipments, dispatch confirmation, tracking, POD, customer returns |
| `S14` | `M3` | **DONE** | 8 / 8 | Audit events, reconciliation report, core dashboards & exports |
| `S15` | `M3` | **DONE** | 8 / 8 | React Native Android app: auth, scan, receive, putaway, pick, count |
| `S16` | `M4` | **DONE** | 8 / 8 | End-to-end integration tests, workforce tasks, quality hardening |
| `S17` | `M5` | **DONE** | 8 / 8 | Custom apps, custom entities, fields, relationships & permissions |
| `S18` | `M5` | **DONE** | 8 / 8 | Visual form builder, list views, pages, validations & dashboards |
| `S19` | `M5` | **DONE** | 13 / 13 | Visual workflow DAG, triggers, conditions, approvals, retries, history |
| `S20` | `M6` | **DONE** | 8 / 8 | Draft->Publish->Rollback, package export/import, security & load gates |
