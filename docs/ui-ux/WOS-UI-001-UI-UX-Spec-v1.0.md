# WarehouseOS — Complete UI/UX Specification v1.0

| Document Control | Value |
| :--- | :--- |
| **Document ID** | `WOS-UI-001` |
| **Version** | `1.0` |
| **Status** | Draft — Pending UX/UI Designer & Product Owner Review |
| **Frontend Stack** | React + TypeScript + Vite · TanStack Query · Zustand · Reusable Component Library |
| **Mobile Stack** | React Native (Android-First Warehouse Execution) |
| **Accessibility Target** | WCAG 2.1 AA (Web) · Glove-friendly ≥48dp tap targets (Mobile PDA) |
| **Last Updated** | 2026-12-25 |

---

## 1. Information Architecture — Four Unified Workspaces + Mobile App

```mermaid
flowchart LR
    AUTH["Auth & Tenant\nLogin / MFA / Workspace Switch"] --> SHELL["Unified App Shell\n(RBAC + Module Filtered)"]
    SHELL --> ADM["1. Platform & Tenant Admin\nTenants · Orgs · 3PL Owners ·\nRoles/FLS · Subscriptions · Audit"]
    SHELL --> WMS["2. WMS Workspace\nDashboards · Master Data ·\nInventory · Inbound · Outbound ·\nCounts · Workforce · Reports"]
    SHELL --> STU["3. Low-Code Studio\nApp Builder · Entity/Field Builder ·\nForm/List/Page Designer ·\nWorkflow DAG · Publish/Rollback"]
    SHELL --> PRT["4. 3PL / Customer Portal\nOwner-Scoped Stock · Orders ·\nTracking · Downloads"]
    MOB["5. Android PDA Mobile App\nScan · Receive · Putaway ·\nPick · Pack · Move · Count"]
```

---

## 2. Design System & UX Principles
1. **High-Density Operational Clarity:** Warehouse managers scan hundreds of SKUs/orders quickly — compact data tables, sticky filters, keyboard navigation, crisp tabular numerals (`font-variant-numeric: tabular-nums`) for all quantities.
2. **Explicit Inventory Buckets:** Never show a single ambiguous "Stock" column. Always display **`On Hand` · `Reserved` · `Blocked` · `Available`** with color-coded status pills (`AVAILABLE` green, `QUARANTINE` amber, `DAMAGED/BLOCKED` red).
3. **3PL Owner Context Chip:** Always visible in the top bar for multi-owner tenants (switch `All Authorized Owners` or filter to one specific 3PL client).
4. **Zero-Surprise State Transitions:** Action buttons reflect valid state-machine transitions (`Submit`, `Approve`, `Release Wave`, `Confirm Dispatch`) and hide/disable unauthorized actions based on RBAC/FLS.
5. **Dual-Mode Feedback on Mobile PDA:** Every scan triggers immediate **color + sound + haptic** confirmation (Green chime = valid; Red buzz = wrong bin/SKU/over-qty).

---

## 3. Complete Screen Inventory

### A. Platform & Admin Console
| Route | Screen | Key Elements |
| :--- | :--- | :--- |
| `/login`, `/mfa` | Authentication | Email/password, SSO button, TOTP step, tenant selector if multi-tenant |
| `/admin/tenants` | Tenant Directory (Platform) | Provision tenant, plan tier, activate/suspend, audit link |
| `/admin/organizations` | Org & **3PL Owner Accounts** | Org tree, create `INTERNAL` / `3PL_CLIENT` owner accounts |
| `/admin/users` & `/admin/roles` | IAM, Scopes & FLS Matrix | Invite users, assign org/warehouse/owner scopes, grid of Field-Level permissions |
| `/admin/audit` | Audit Log Explorer | Filter by actor, entity, date, correlation ID; JSON before/after diff drawer |

### B. WMS Operational Workspace
| Route | Screen | Key Flows & UX Details |
| :--- | :--- | :--- |
| `/wms/dashboard` | Operational Command Center | KPI cards (Pending GRNs, Open Waves, Dispatches Today, Low Stock, Quarantined), alerts feed |
| `/wms/warehouses` | Warehouse & Location Topology | Tree explorer: `Warehouse → Zone → Aisle → Rack → Shelf → Bin` + **Bulk Bin Generator** + printable barcode sheet |
| `/wms/products` | Product & SKU Master | SKU grid, variants, UOM conversion editor, barcode generator, batch/serial toggles, **dynamic `custom_fields` section** |
| `/wms/inventory` | Stock Balances (`WOS-INV-001`) | Warehouse/Owner/SKU/Barcode/Bin filters, `OnHand/Reserved/Blocked/Available` columns, drill-down to **Stock Movement Ledger** |
| `/wms/inventory/adjust` | Adjustment & Transfer Wizard | Paired source→dest preview, mandatory reason code, approval threshold warning badge |
| `/wms/inbound/po` & `/receipts` | PO & GRN Receiving | Expected vs Received vs Damaged table, barcode input focus trap, lot/expiry entry, OS&D discrepancy flag |
| `/wms/inbound/quality` & `/putaway` | QC & Directed Putaway Queue | Inspection pass/fail/rework form, recommended target bin badge, override reason input |
| `/wms/outbound/orders` | Sales Orders & Allocation | Status tabs, FIFO/FEFO allocate action, shortfall banner highlighting backordered lines |
| `/wms/outbound/waves` & `/picks` | Wave Planner & Pick Console | Group orders into waves, assign pickers, live completion progress bar, short-pick exception queue |
| `/wms/outbound/packing` | Packing Station | Scan pick tote → add carton → enter weight/dims → print packing slip & shipping label |
| `/wms/outbound/shipments` | Dispatch & POD | Manifest checklist, carrier/LR entry, dispatch confirm, POD photo/signature viewer |
| `/wms/counts` | Cycle Count & Stocktake | Blind count sheet, variance approval screen |
| `/wms/reports` | Reporting & Exports | Pre-built Inventory/Receiving/Fulfillment/Aging reports, CSV/XLSX/PDF export |

### C. Low-Code Studio (`/studio/*`)
| Route | Screen | Capabilities |
| :--- | :--- | :--- |
| `/studio/apps` | App Gallery & Version Manager | Create custom app, status pills (`DRAFT`/`TESTING`/`PUBLISHED`), **Diff, Publish & Rollback** |
| `/studio/entities/:id` | Entity & Field Builder | Drag fields (Text, Number, Decimal, Date, Picklist, Lookup, Formula), validation rules, FLS defaults |
| `/studio/forms/:id` | Visual Form & Page Designer | Multi-column canvas, sections, tabs, conditional visibility/required rule builder, live preview |
| `/studio/views/:id` | List & Kanban View Builder | Column chooser, default filters, inline edit toggles, Kanban group-by field |
| `/studio/workflows/:id` | Visual Workflow & Approval Designer | Node graph canvas: Trigger → Condition → Approval → Action (Notify/Webhook/Update), execution history & DLQ replay |
| `/studio/data/:entityApiName` | Generated Runtime UI | Dynamically rendered list, Kanban, detail, and form screens driven by published metadata |

### D. Android PDA Mobile App (Task-First Navigation)
1. **Login / Select Warehouse & Owner** (persists device token).
2. **My Work Queue** (large cards: `Receive`, `Putaway`, `Pick`, `Pack`, `Move`, `Cycle Count`, badge count).
3. **Guided Scan Screen** (single-action-per-step: *Step 1: Scan Location → Step 2: Scan SKU → Step 3: Enter/Confirm Qty → Done*).
4. **Offline / Interrupted Banner** (amber pill when disconnected showing queued scan count; sync conflict summary card when reconnected).

---

## 4. Responsive & Accessibility Checklist
- Desktop (`≥1280px`): Full sidebar + split master-detail drawers + dense grids.
- Tablet (`768px–1279px`): Collapsible icon sidebar + touch-friendly packing station layout.
- Mobile PDA (`360px–480px`): Single-column, ≥48dp tap targets, zero horizontal scrolling, high-contrast warehouse lighting palette.
- Keyboard shortcuts on core WMS web screens (`/` global search, `F2` barcode focus, `Esc` close drawer).
