# 05 — Product Roadmap, Milestones, Epics & User Stories

> **System Name:** `BizFlow WMS`  
> **Baseline Timeline:** 12 Sprints (24 Weeks) | **Target Velocity:** ~28–36 Story Points / Sprint  
> **Single Source of Truth (Machine-Readable):** [backlog.json](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/agile/backlog.json)  
> **Live Dashboard:** [board.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/agile/board.md)

---

## 1. Release Roadmap & Milestones

```mermaid
flowchart LR
    M0["M0: Architecture & Planning\n(Sprint 0 - Done)"] --> M1["M1: Foundation, IAM &\nLow-Code Core Studio\n(Sprints 1–3)"]
    M1 --> M2["M2: Simple WMS MVP\n& Ledger Core\n(Sprint 4)"]
    M2 --> M3["M3: Detailed BizWMS,\nMobile PDA & Barcoding\n(Sprints 5–7)"]
    M3 --> M4["M4: Billing, POS, GST,\nBooks & Notifications\n(Sprints 8–9)"]
    M4 --> M5["M5: Mfg, CRM/Beat, HRMS,\nE-Com & BizReward\n(Sprints 10–11)"]
    M5 --> M6["M6: RFID/BLE/IoT Edge,\nAnalytics & Enterprise\n(Sprint 12)"]
```

| Milestone | Sprints | Weeks | Exit Gate / Demo Deliverable |
| :--- | :--- | :--- | :--- |
| **M0 — Discovery & Blueprint** | Sprint 0 | Done | Scope Matrix, HLD, LLD, ADRs, Agile Governance, `backlog.json`, `board.md`, `AGENTS.md` approved. |
| **M1 — Platform & Low-Code Core** | S1–S3 | W1–W6 | Multi-tenant RLS, OIDC/RBAC/FLS, Custom Objects/Fields/Layouts/Views, Visual Flow Engine, Approvals, SLAs, Outbox. |
| **M2 — Simple WMS MVP** | S4 | W7–W8 | Godowns, Items, Multi-UOM, Immutable Double-Entry Stock Ledger, Opening/In/Out/Adjust, Product Ledger, Quick Barcodes. |
| **M3 — Detailed BizWMS + PDA** | S5–S7 | W9–W14 | Zones/Aisles/Racks/Bins, Batch/Expiry/Serial/LPN, PO/ASN/GRN/QC, Directed Putaway, Waves/Picking/Packing/Challan/POD, Cycle Count, RMA, Labor Tracking, Offline-First Mobile PDA + ZPL labels. |
| **M4 — Commerce, GST, Books & Alerts** | S8–S9 | W15–W18 | Quotations, SO, POS Fast Checkout, GST Engine, e-Invoice/e-Way adapters, GSTR exports, Double-Entry Books, WhatsApp/Email/SMS alerts. |
| **M5 — Extended Bizonet Suite** | S10–S11 | W19–W22 | Manufacturing (BOM/WO/RM-FG/Scrap), CRM & Field DSR Route/Beat GPS, HRMS/Shifts/Payroll, Distributor & Digital Catalogue/E-Com, BizReward Loyalty. |
| **M6 — Automation, IoT Edge & Enterprise** | S12 | W23–W24 | RFID/BLE/IoT Edge Gateway, Tally/Marg & Payment connectors, 3PL multi-client billing, Sandbox→Prod packages, Report/Dashboard Builder, Security/Load/DR sign-off. |

---

## 2. Epic Catalog

| Epic ID | Name | Priority | Milestone | Parity Tag |
| :--- | :--- | :--- | :--- | :--- |
| **E01** | Discovery, Architecture & Agile Setup | Must | M0 | Platform |
| **E02** | Monorepo, Infra, CI/CD & Multi-Tenant IAM | Must | M1 | Verified + Extension |
| **E03** | Low-Code Metadata Engine & Dynamic UI Studio | Must | M1 | Platform Extension |
| **E04** | Visual Workflow, Approval & SLA Engine | Must | M1 | Platform Extension |
| **E05** | Simple Warehouse Inventory & Stock Ledger Core | Must | M2 | Verified Public |
| **E06** | Detailed WMS Topology, Inbound & Putaway | Must | M3 | Verified + Extension |
| **E07** | Outbound Fulfillment, Pack, Dispatch & Returns | Must | M3 | Verified + Extension |
| **E08** | Cycle Count, Labor Control & Offline PDA App | Must | M3 | Verified + Extension |
| **E09** | Billing, POS, Delivery Challan & GST Compliance | Must | M4 | Verified + Extension |
| **E10** | Accounting & Books (`Bizonet Books`) | Must | M4 | Verified + Inferred |
| **E11** | Omnichannel Notifications (WhatsApp/Email/SMS) | Must | M4 | Verified Public |
| **E12** | Manufacturing, CRM/Beat, HRMS, E-Com & Loyalty | Should | M5 | Verified Public |
| **E13** | Hardware/IoT Edge, RFID/BLE & Integrations | Should | M6 | Verified + Extension |
| **E14** | Analytics Builder, Packaging & Enterprise QA | Must | M6 | Platform Extension |

---

## 3. Detailed User Stories (Traceable Backlog)

### Milestone M0 — Discovery & Planning (Sprint 0 — Completed)
- **`US-001` (5 pts, Done, E01):** *As a* Product Owner, *I want* Bizonet/BizWMS/BizCRM capabilities researched and mapped into a parity matrix *so that* nothing is missed in our clone-plus-platform scope.  
  - **AC:** Given public Bizonet sources, when the scope doc is reviewed, then all verified, inferred, and extended modules are tagged clearly.
- **`US-002` (5 pts, Done, E01):** *As an* Architect, *I want* HLD, ADRs, tech stack decisions, and multi-tenancy architecture documented *so that* all agents share one consistent blueprint.  
  - **AC:** Given the HLD, then system context diagram, NFRs, isolation tiers, and ADRs 001–006 are documented.
- **`US-003` (8 pts, Done, E01):** *As a* Tech Lead, *I want* LLD with ER diagrams, RLS SQL standards, API catalog, sequences, and invariants *so that* Sprint 1 can build immediately without guesswork.  
  - **AC:** Given the LLD, then platform & WMS ERDs, sequence diagrams, invariants, and monorepo tree are defined.
- **`US-004` (5 pts, Done, E01):** *As a* PO, *I want* automated Agile governance, `AGENTS.md`, `backlog.json`, `update-board.ps1`, and live `board.md` *so that* AI agents automatically track progress under Scrum.  
  - **AC:** Given `update-board.ps1` runs on Windows PowerShell 5.1, then `board.md` regenerates cleanly with exact points and story statuses.

---

### Milestone M1 — Foundation, IAM & Low-Code Core Studio (Sprints 1–3)

#### Sprint 1: Foundation, Multi-Tenancy, IAM & Core Outbox (31 pts)
- **`US-010` (5 pts, E02, Must):** *As a* Developer Agent, *I want* a Turborepo + pnpm monorepo with `apps/web`, `apps/api`, `apps/mobile`, `apps/edge-gateway`, and shared `packages/*` *so that* code and contracts compile cleanly end-to-end.  
  - **AC:** `pnpm install && pnpm typecheck && pnpm lint` succeeds; boundary rules block illegal cross-app imports; `docker-compose.dev.yml` boots PG16, Redis, MinIO, Mailpit.
- **`US-011` (5 pts, E02, Must):** *As a* Platform Admin, *I want* tenant provisioning with PostgreSQL RLS isolation (`withTenant`) and plan entitlements (Basic/Regular/Premium/Enterprise) *so that* tenant data can never leak across accounts.  
  - **AC:** Automated RLS integration test proves Tenant A cannot read/update/delete Tenant B rows even without an application `WHERE` clause.
- **`US-012` (5 pts, E02, Must):** *As a* User, *I want* secure login (JWT access + rotating refresh cookies), password hashing (Argon2id), optional TOTP MFA, and password reset *so that* accounts are protected.  
  - **AC:** Expired/tampered tokens return 401; refresh rotation invalidates reused tokens; failed logins rate-limited.
- **`US-013` (5 pts, E02, Must):** *As a* Tenant Admin, *I want* RBAC roles, object permissions (CRUD/Export/Approve), ABAC record scope (e.g., warehouse/beat), and Field-Level Security (FLS) *so that* each employee only accesses authorized data.  
  - **AC:** User without read permission on `cost_price` receives masked/omitted field in API & UI; unauthorized writes return 403.
- **`US-014` (3 pts, E02, Must):** *As an* Auditor, *I want* immutable append-only `audit_logs` capturing before/after JSON diffs, actor, IP, device, and request ID *so that* all changes are traceable.  
  - **AC:** Updating/deleting a record writes an audit entry in the same TX; `UPDATE`/`DELETE` on `audit_logs` is blocked at DB role level.
- **`US-015` (5 pts, E02, Must):** *As a* Platform Engineer, *I want* Transactional Outbox (`outbox_events`) + BullMQ relay worker + RFC 9457 error handler + OpenTelemetry tracing *so that* events never get lost and errors are diagnosable.  
  - **AC:** Rolling back a DB transaction rolls back the outbox event; committing delivers the event at least once to a subscriber.
- **`US-016` (3 pts, E02, Must):** *As a* User, *I want* the base app shell (navigation sidebar, module switcher, global command search, dark/light theme, tenant branding) *so that* every module feels unified.  
  - **AC:** Responsive desktop & tablet shell renders menus filtered by user RBAC and active subscription modules.

#### Sprint 2: Metadata Engine & Dynamic UI Studio (33 pts)
- **`US-020` (5 pts, E03, Must):** *As a* Tenant Admin, *I want* to create, edit, version, and publish Custom Objects (`meta_objects`) via UI and API *so that* I can model domain-specific entities with zero code.  
  - **AC:** Creating `c_pallet_inspection` registers API name, auto-numbering prefix, audit toggle, and publishes `schema_version = 1`.
- **`US-021` (8 pts, E03, Must):** *As a* Tenant Admin, *I want* to add Custom Fields (Text, Number, Decimal, Date, Boolean, Picklist, Multi-Picklist, Lookup, File, GPS, Auto-Number) *so that* both Standard and Custom objects are extensible.  
  - **AC:** Dynamic Zod validator compiles & caches in Redis; invalid payloads fail with clear field-level 422 errors; indexed fields write to `meta_index_values`.
- **`US-022` (5 pts, E03, Must):** *As a* Tenant Admin, *I want* Formula (computed) and Rollup Summary fields plus declarative Validation Rules using a safe expression sandbox (CEL/JSONata) *so that* business logic runs safely without RCE risk.  
  - **AC:** Validation rule blocks save with custom message; formulas recompute on save; expression timeout capped at 25 ms.
- **`US-023` (5 pts, E03, Must):** *As a* Developer/Integration, *I want* unified CRUD REST API (`/api/v1/data/:objectApiName`) with cursor pagination, filter DSL, sort, bulk import (CSV/XLSX), and export *so that* every object is instantly API-enabled.  
  - **AC:** Works identically for `c_*` custom objects and standard objects; enforces FLS, validation rules, and audit logs.
- **`US-024` (5 pts, E03, Must):** *As a* Tenant Admin, *I want* a drag-and-drop Form & Page Layout Designer (sections, columns, conditional visibility/required/read-only, related lists) *so that* forms adapt to business rules without code.  
  - **AC:** Reordering fields and setting "Show `expiry_reason` if `status == 'EXPIRED'`" immediately reflects on runtime record screens.
- **`US-025` (5 pts, E03, Must):** *As a* User, *I want* Dynamic List Views with saved filters, column chooser, inline editing, and Kanban board view *so that* I can manage any object visually.  
  - **AC:** Dragging a card across Kanban columns updates status via API and triggers validation rules/workflows.

#### Sprint 3: Visual Workflow, Approvals & SLA Engine (31 pts)
- **`US-030` (8 pts, E04, Must):** *As a* Tenant Admin, *I want* a visual Flow Designer (`@xyflow/react`) supporting Triggers (record event, schedule, webhook, scan) and Nodes (condition, branch, create/update record, HTTP webhook, notify, timer) *so that* I can automate processes low-code.  
  - **AC:** Publishing a DAG flow validates no broken edges; creating a matching record executes the flow durably via BullMQ worker.
- **`US-031` (5 pts, E04, Must):** *As a* Manager, *I want* a multi-level Approval Engine (sequential, parallel all/any, role-based, delegation) with in-app inbox and signed action links *so that* POs, adjustments, and discounts get governed approval.  
  - **AC:** Approval pauses `wf_instance` in `WAITING` state; approving resumes downstream nodes; rejecting triggers alternate branch.
- **`US-032` (5 pts, E04, Must):** *As an* Ops Lead, *I want* State Machine lifecycle definitions and SLA Policies (warning/breach timers, auto-escalation) *so that* overdue warehouse/service tasks escalate automatically.  
  - **AC:** Invalid status transition returns 409; SLA timer fires escalation event when threshold elapses without completion.
- **`US-033` (5 pts, E04, Must):** *As a* Tenant Admin, *I want* Flow Execution Logs, recursion guardrails, DLQ inspection, and one-click retry/replay *so that* failed automations are observable and recoverable.  
  - **AC:** Infinite self-triggering flow halts at max depth and alerts admin; fixed webhook replays cleanly from DLQ.
- **`US-034` (3 pts, E04, Should):** *As a* Tenant Admin, *I want* a drag-and-drop Print & Barcode Template Builder (PDF documents + ZPL/ESC-POS thermal labels) *so that* I can customize invoices, challans, and labels without developers.  
  - **AC:** Template merges dynamic record placeholders and QR/Code-128 barcodes into printable PDF and ZPL output.
- **`US-035` (5 pts, E04, Must):** *As a* Tenant Admin, *I want* a Sandboxed Script Action option + Outbound Signed Webhooks (HMAC-SHA256, SSRF protection) *so that* pro-code extensions work safely.  
  - **AC:** Private IP webhook targets (`127.0.0.1`, `169.254.*`) are rejected; valid webhooks include `X-Signature-256`.

---

### Milestone M2 — Simple WMS MVP & Immutable Stock Ledger (Sprint 4 — 29 pts)
- **`US-040` (5 pts, E05, Must):** *As an* Admin, *I want* Item Master (SKU, name, category, brand, HSN/SAC, pricing, MRP, reorder level, tracking mode, custom fields) + Multi-UOM conversions *so that* all goods are standardized.  
  - **AC:** Converting 2 Cartons (12 pcs/carton) posts exactly `24.000000` base UOM units.
- **`US-041` (3 pts, E05, Must):** *As an* Admin, *I want* Simple Warehouse / Godown setup (multi-godown, RM/FG/General types, default active godown) *so that* SMBs can start immediately without configuring bins.  
  - **AC:** Simple Mode hides bin/rack fields until Detailed WMS mode is toggled on.
- **`US-042` (8 pts, E05, Must):** *As a* System, *I want* an immutable double-entry `InventoryPostingService` (`stock_ledger` + locked `stock_balances` + reconciliation check) *so that* stock accuracy is always 100%.  
  - **AC:** Concurrent deductions never go negative (unless tenant opts in); sorted row locking prevents deadlocks; ledger sum equals balance exactly.
- **`US-043` (5 pts, E05, Must):** *As a* Storekeeper, *I want* Opening Stock, Stock-In, Stock-Out, Inter-Godown Transfer, and Reason-Coded Adjustment screens *so that* I can manage daily inventory simply.  
  - **AC:** Every transaction creates balanced ledger entries and updates real-time stock views instantaneously.
- **`US-044` (3 pts, E05, Must):** *As a* Manager, *I want* Product Ledger report (inward/outward/running balance by date/godown) and Low-Stock Alert trigger *so that* I can audit items and avoid stockouts.  
  - **AC:** Filterable by date, SKU, godown; exports CSV/XLSX/PDF; stock dropping below reorder level fires workflow event.
- **`US-045` (5 pts, E05, Must):** *As a* Storekeeper, *I want* instant Barcode/QR generation (Code-128, EAN-13, QR) and batch label printing + webcam/USB-scanner lookup *so that* items can be tagged and checked rapidly.  
  - **AC:** Scanning any SKU barcode displays live stock across godowns in <250 ms.

---

### Milestone M3 — Detailed BizWMS, Mobile PDA & Barcoding (Sprints 5–7)

#### Sprint 5: Topology, Batch/Serial/LPN, Inbound, QC & Putaway (34 pts)
- **`US-050` (5 pts, E06, Must):** *As a* Warehouse Manager, *I want* hierarchical topology (Zone → Aisle → Rack → Shelf → Bin) with bulk bin generator, barcodes, capacity limits, bin types, and ABC velocity class *so that* every slot is mapped accurately.  
  - **AC:** Bulk generator creates 500 bins with unique barcodes and printable rack label sheet in <3 s.
- **`US-051` (5 pts, E06, Must):** *As an* Ops Lead, *I want* Batch/Lot, Manufacturing/Expiry Dates, Serial Numbers, License Plate Numbers (LPN), and Catch/Net Weight tracking *so that* pharma, FMCG, and electronics are fully traceable.  
  - **AC:** Items with `BATCH_EXPIRY` block posting without batch + expiry; duplicate active serial raises 409.
- **`US-052` (5 pts, E06, Must):** *As a* Procurement Officer, *I want* Vendor Master, Purchase Orders (PO), Approval flow integration, and Advance Shipping Notices (ASN) *so that* inbound shipments are expected and controlled.  
  - **AC:** PO supports partial receipts and tolerance % rules; ASN links supplier cartons/LPNs to incoming dock slot.
- **`US-053` (3 pts, E06, Should):** *As a* Gate Clerk, *I want* Dock Scheduling & Gate Entry / Yard Check-In (vehicle, driver, LR/challan, seal, weighbridge gross/tare) *so that* truck turnaround is controlled.  
  - **AC:** Checking in a vehicle logs timestamp, links PO/ASN, and marks dock occupied.
- **`US-054` (8 pts, E06, Must):** *As a* Receiving Clerk, *I want* GRN Receiving (blind or guided against PO/ASN) with OS&D discrepancy logging and automatic quarantine routing *so that* incoming discrepancies are captured at the dock.  
  - **AC:** Short/damaged qty posts to `QUARANTINE` or logs variance alert; accepted qty triggers barcode/LPN labels and `wms.grn.posted`.
- **`US-055` (3 pts, E06, Must):** *As a* QC Inspector, *I want* QC Inspection queues with checklist templates, sampling rules, and Pass/Fail/Rework disposition *so that* defective stock never reaches pickable bins.  
  - **AC:** Passing moves qty from `QUARANTINE` to putaway pool; failing routes to `SCRAP` or vendor return queue.
- **`US-056` (5 pts, E06, Must):** *As a* Warehouse Manager, *I want* rule-based Directed Putaway & Slotting engine (velocity, zone affinity, capacity, existing batch grouping, cross-dock override) *so that* staff store goods optimally without guessing.  
  - **AC:** Putaway task suggests optimal bin with fallback if bin full/overweight; operator scan confirms move to ledger.

#### Sprint 6: Outbound Fulfillment, Waves, Pack, Dispatch & Returns (31 pts)
- **`US-060` (5 pts, E07, Must):** *As a* Planner, *I want* configurable Stock Allocation Engine (`FIFO`, `FEFO`, `LIFO`, `NearestBin`, `BulkFirst`) with shelf-life rules and reservation locking *so that* expiry losses drop to near zero.  
  - **AC:** FEFO allocates earliest non-expired lot first; insufficient stock surfaces exact shortfall & backorder status.
- **`US-061` (8 pts, E07, Must):** *As a* Warehouse Supervisor, *I want* Wave / Batch / Zone / Single-Order / Cluster Pick Planning with multi-user collaborative fulfillment on large orders *so that* fulfillment throughput increases 35%+.  
  - **AC:** Splitting a 100-line order across 3 pickers creates non-overlapping pick tasks linked to the same order header.
- **`US-062` (5 pts, E07, Must):** *As a* Packer, *I want* Packing Station workflow (cartonization, multi-box split, net/gross weight, dimensions, packing slip, shipping label) *so that* orders ship accurately and damage-free.  
  - **AC:** Unpicked or mismatched SKU scan fails loudly; closing carton locks weight/dimensions and prints carton barcode.
- **`US-063` (5 pts, E07, Must):** *As a* Dispatch Clerk, *I want* Staging Lanes, Loading Manifest, Delivery Challan generation, Transporter/LR capture, and Dispatch Confirmation *so that* trucks leave verified and documented.  
  - **AC:** Confirming dispatch posts `-qty` shipped ledger entries, emits `wms.order.dispatched` (triggers WhatsApp/Email), and generates challan PDF.
- **`US-064` (5 pts, E07, Should):** *As a* Driver/Customer, *I want* digital Proof of Delivery (POD) with e-signature, delivery photo, geo-stamp, and partial rejection notes *so that* disputes are eliminated.  
  - **AC:** POD photo uploads to S3; shipment status moves to `DELIVERED` and notifies customer.
- **`US-065` (3 pts, E07, Should):** *As a* Returns Clerk, *I want* Returns Management (RMA) for customer/vendor returns with inspection grading (Restock / Refurbish / Quarantine / Scrap) *so that* reverse logistics stays auditable.  
  - **AC:** Restocked RMA creates inbound ledger entry referencing original invoice/order and triggers credit-note draft.

#### Sprint 7: Cycle Count, Labor Control & Offline-First Mobile PDA (34 pts)
- **`US-070` (5 pts, E08, Must):** *As an* Inventory Controller, *I want* Replenishment tasks (bulk → pick-face min/max) and Bin-to-Bin directed moves *so that* pick faces never run dry mid-wave.  
  - **AC:** Dropping below pick-face min auto-creates replenishment task from bulk reserve bin.
- **`US-071` (5 pts, E08, Must):** *As an* Auditor, *I want* Cycle Counting (ABC schedule, blind count, variance tolerance, supervisor recount/approval) and Full Physical Stocktake *so that* inventory stays reconciled continuously.  
  - **AC:** Variances above tolerance require manager approval before adjustment ledger entry posts.
- **`US-072` (5 pts, E08, Must):** *As a* Warehouse Manager, *I want* Labor/Resource Task Allocation & Productivity Tracking (picks/hr, lines/hr, accuracy %, idle time, training-curve view) *so that* I control workforce output like BizWMS.  
  - **AC:** Completing tasks captures elapsed time and operator ID; dashboard shows hourly productivity and SLA attainment.
- **`US-073` (8 pts, E08, Must):** *As a* Warehouse Operator, *I want* the Mobile/Industrial PDA App (Expo/RN, glove-friendly UI, Zebra/Honeywell DataWedge intent bridge + camera scanner) covering GRN, Putaway, Pick, Pack, Move, and Count *so that* I execute every workflow hands-free/fast.  
  - **AC:** Hardware barcode trigger scans straight into active field without tapping; wrong bin/SKU vibrates & alerts red.
- **`US-074` (8 pts, E08, Must):** *As a* Warehouse Operator, *I want* Offline-First SQLite sync queue (`POST /sync/push`, `GET /sync/pull`) with `client_event_id` idempotency and Supervisor Conflict Queue *so that* Wi-Fi drops never stall operations or lose scans.  
  - **AC:** Performing 20 picks offline and reconnecting syncs all cleanly; conflicting bin depletion creates `SHORT_PICK_CONFLICT` exception task.
- **`US-075` (3 pts, E08, Should):** *As a* Manager, *I want* Kit/Assembly & De-kitting / Repackaging workflows *so that* bundles and combo packs are tracked without manual math.  
  - **AC:** Assembling 5 kits deducts component SKUs and receives 5 kit SKUs atomically.

---

### Milestone M4 — Billing, POS, GST, Accounting Books & Notifications (Sprints 8–9)

#### Sprint 8: Billing, POS, GST Compliance & Delivery Challan (31 pts)
- **`US-080` (5 pts, E09, Must):** *As a* Sales Clerk, *I want* Customer/Party Master (GSTIN validation, credit limit, price lists, trade schemes) and Quote → Proforma → Sales Order lifecycle *so that* sales orders feed WMS directly.  
  - **AC:** Exceeding credit limit triggers configurable block or approval workflow; SO reserves stock in WMS.
- **`US-081` (8 pts, E09, Must):** *As a* Cashier, *I want* Fast Counter POS checkout (keyboard shortcuts, barcode scan, split Cash/UPI/Card/Credit payments, hold/resume bill, thermal receipt) *so that* retail billing takes seconds.  
  - **AC:** Completing a POS sale deducts real-time stock, prints thermal receipt, and posts accounting entry atomically.
- **`US-082` (8 pts, E09, Must):** *As a* Billing Officer, *I want* Tax Invoice, Credit/Debit Notes, and Delivery Challan with automated GST calculation (CGST/SGST/IGST/Cess, place of supply, HSN summary, reverse charge) *so that* every bill is statutory compliant.  
  - **AC:** Intra-state computes CGST+SGST; inter-state computes IGST; rounding & HSN totals pass golden tax test cases.
- **`US-083` (5 pts, E09, Must):** *As an* Accountant, *I want* GSTR-1 / GSTR-3B export reports and HSN summary sheets *so that* monthly GST filing is effortless.  
  - **AC:** Exports valid JSON/XLSX reconcilable against issued invoices and credit/debit notes.
- **`US-084` (5 pts, E09, Should):** *As a* Billing Officer, *I want* pluggable e-Invoice (IRN + Signed QR) and e-Way Bill (Part A/B, validity, transporter) adapter layer with mock sandbox provider *so that* GSP credentials plug in cleanly.  
  - **AC:** Invoice above threshold flags e-Invoice/e-Way pending; sandbox adapter returns and embeds mock IRN/QR on PDF.

#### Sprint 9: Accounting Books (`Bizonet Books`) & Omnichannel Notifications (31 pts)
- **`US-090` (5 pts, E10, Must):** *As an* Accountant, *I want* Chart of Accounts tree, Fiscal Years, and immutable double-entry Journal Engine (`SUM(debit) == SUM(credit)`) *so that* financial records are audit-grade.  
  - **AC:** Unbalanced journal entry is rejected atomically; closed fiscal period blocks backdated postings.
- **`US-091` (8 pts, E10, Must):** *As an* Accountant, *I want* automated posting rules linking GRN, Invoices, POS, Payments, Returns, Adjustments, and Payroll straight into Books *so that* zero double data entry is needed.  
  - **AC:** Posting a ₹1,180 GST invoice auto-creates balanced AR, Sales, and Output GST journal lines.
- **`US-092` (5 pts, E10, Must):** *As a* Finance Officer, *I want* Customer/Vendor Ledgers, payment receipts & allocations, aging reports (30/60/90+), Cash/Bank books, and payment reminders *so that* receivables stay healthy.  
  - **AC:** Allocating a partial payment updates outstanding bill balance and party ledger running total immediately.
- **`US-093` (5 pts, E10, Must):** *As a* CFO, *I want* Trial Balance, P&L, Balance Sheet, and Inventory Valuation reports (FIFO / Weighted Average) *so that* profitability is visible in real time.  
  - **AC:** Trial Balance debits equal credits; stock valuation reconciles with ledger cost basis.
- **`US-094` (5 pts, E11, Must):** *As a* Customer/Manager, *I want* Event-driven Omnichannel Notification Hub (**WhatsApp Business API**, Email SMTP/SES, SMS, In-App Push) with templates, retry queue, delivery logs, and opt-out *so that* picking/packing/dispatch/invoice alerts arrive automatically.  
  - **AC:** Order moving to `PACKED` and `DISPATCHED` sends templated WhatsApp/Email update with tracking link; failures retry with exponential backoff.
- **`US-095` (3 pts, E11, Must):** *As a* Customer, *I want* a tokenized self-service Order Tracking Page (no login required) *so that* I can see live picking, packing, dispatch, and POD status.  
  - **AC:** Link from WhatsApp/Email shows sanitized order timeline without exposing internal warehouse bins or costs.

---

### Milestone M5 — Extended Bizonet Suite (Sprints 10–11)

#### Sprint 10: Manufacturing Automation & CRM / Field Sales Force (32 pts)
- **`US-100` (5 pts, E12, Should):** *As a* Mfg Engineer, *I want* multi-level Bill of Materials (BOM) with component qty, scrap %, alternate items, and routing steps *so that* production requirements are exact.  
  - **AC:** Exploding a BOM computes total raw material requirement across nested sub-assemblies.
- **`US-101` (8 pts, E12, Should):** *As a* Production Manager, *I want* Work Orders linked to RM/FG warehouses (material issue, WIP tracking, FG receipt, rejection/scrap/rework loops) *so that* shop floor and warehouse stay synced.  
  - **AC:** Issuing RM posts `MFG_OUT` from RM warehouse; completing WO posts `MFG_IN` to FG warehouse and updates product cost.
- **`US-102` (3 pts, E12, Should):** *As a* Production Manager, *I want* Job-Work (subcontracting) challan & vendor material reconciliation *so that* outsourced processes don't leak RM inventory.  
  - **AC:** Tracks material sent to job worker vs FG/scrap returned against challan.
- **`US-103` (5 pts, E12, Should):** *As a* Sales Manager, *I want* CRM Leads, Contacts, Deals Pipeline (Kanban), Follow-ups, and Activities *so that* sales funnels are tracked end-to-end.  
  - **AC:** Converting a Won Lead auto-creates Customer Party + Draft Quotation/SO.
- **`US-104` (8 pts, E12, Should):** *As a* Field Sales Rep (DSR), *I want* Mobile Beat/Route Planning, GPS Check-in/out, Missed-Visit Alerts, Smart-Bucket Order Booking, and Cash/UPI Collection with WhatsApp Receipt *so that* field sales mirror BizCRM.  
  - **AC:** Orders booked in the field push straight into WMS fulfillment queue; check-in captures GPS + timestamp + distance variance.
- **`US-105` (3 pts, E12, Should):** *As a* Manager, *I want* DSR Live Territory Dashboard (visits planned vs actual, orders, collections, distance covered) *so that* field execution is transparent.  
  - **AC:** Filterable by date, territory, and DSR; shows missed outlets clearly.

#### Sprint 11: HRMS, Distributor/E-Commerce Portal & BizReward Loyalty (30 pts)
- **`US-110` (5 pts, E12, Should):** *As an* HR Admin, *I want* Employee Directory, Departments, Designations, Docs, Shifts, and Roster Management *so that* staff records link cleanly to warehouse labor tasks.  
  - **AC:** Active employee record can be linked to system User & Warehouse Shift.
- **`US-111` (5 pts, E12, Should):** *As an* Employee/HR, *I want* Attendance (web/mobile GPS/biometric import), Leave Requests with Approval Workflow, and Holiday Calendars *so that* attendance feeds payroll accurately.  
  - **AC:** Leave approval triggers Flow Engine and blocks shift allocation for approved leave dates.
- **`US-112` (5 pts, E12, Should):** *As an* HR/Payroll Admin, *I want* basic Payroll Runs (earnings/deductions/attendance-linked), Payslip PDFs, and Accounting Journal posting *so that* payroll closes in one click.  
  - **AC:** Finalizing payroll generates PDFs and balanced salary expense/payable journal entries.
- **`US-113` (5 pts, E12, Should):** *As a* Distributor/Buyer, *I want* Distributor Hierarchy, Secondary Sales, Credit Controls, and shareable **Digital Catalogue** with live stock & B2B ordering *so that* partners self-serve orders 24/7.  
  - **AC:** Placing a catalogue order creates a real SO and decrements available-to-promise (ATP) stock.
- **`US-114` (5 pts, E12, Should):** *As a* Merchant, *I want* E-Commerce Storefront / Marketplace Sync Adapter (webhook orders → WMS, real-time stock push back) *so that* online and warehouse stock never oversell.  
  - **AC:** Incoming order webhook maps SKU, reserves stock, and pushes updated ATP count back on fulfillment.
- **`US-115` (5 pts, E12, Should):** *As a* Retail Manager, *I want* Customer Loyalty & Rewards (`BizReward`): earn/burn rules, digital reward wallet, referrals, tiers, and retention analytics *so that* repeat business grows automatically.  
  - **AC:** Eligible POS/Invoice posts reward points; redemption applies verified wallet discount and records immutable wallet txn.

---

### Milestone M6 — Automation, RFID/BLE/IoT Edge, Analytics & Enterprise Hardening (Sprint 12 — 33 pts)
- **`US-120` (8 pts, E13, Must):** *As a* Warehouse Engineer, *I want* `apps/edge-gateway` with ZPL/ESC-POS LAN print bridge, Weighbridge serial/TCP reader, RFID bulk scan dedupe API, BLE beacon adapter, and MQTT IoT cold-chain telemetry *so that* modern automated warehouses plug in seamlessly.  
  - **AC:** Simulated MQTT temperature breach fires Flow Engine alert; RFID burst deduplicates duplicate EPC tags inside configurable window.
- **`US-121` (5 pts, E13, Should):** *As an* Enterprise Admin, *I want* bidirectional ERP/Accounting Connectors (**Tally**, **Marg ERP** XML/CSV/API adapters) + **Razorpay/UPI/Stripe** payment webhook reconciliation + Shipping Carrier adapter interface *so that* existing tools integrate smoothly.  
  - **AC:** Tally XML export matches vouchers & ledgers; signed Razorpay webhook reconciles payment and sends WhatsApp receipt.
- **`US-122` (5 pts, E13, Should):** *As a* 3PL Operator, *I want* Multi-Client Warehousing mode (client stock ownership segregation, storage/handling rate cards, automated billing logs) *so that* one warehouse can serve multiple brands.  
  - **AC:** Client A portal only sees Client A stock; monthly bill computes pallet-days + pick/pack touches.
- **`US-123` (5 pts, E14, Must):** *As an* Executive, *I want* No-Code Report & Dashboard Builder (tables, pivots, bar/line/pie/KPI cards, drill-down, scheduled WhatsApp/Email delivery) *so that* KPIs require zero SQL.  
  - **AC:** Admin builds a custom report over any standard or custom object and pins it to a role dashboard.
- **`US-124` (5 pts, E14, Must):** *As a* Platform Admin, *I want* Customization Package Export/Import (Sandbox → Staging → Prod with diff preview & rollback) + SaaS Metering / Plan Upgrade flow *so that* low-code changes promote safely.  
  - **AC:** Exporting custom objects/layouts/flows from Sandbox imports cleanly into a fresh tenant with zero broken references.
- **`US-125` (5 pts, E14, Must):** *As a* Security & SRE Lead, *I want* Production Hardening (k6 load test ≥500 scan ops/s target, OWASP/SAST audit, RLS penetration tests, PITR backup/restore drill, Helm charts, runbooks) *so that* the platform launches reliably.  
  - **AC:** Zero critical/high vulnerabilities; restore drill meets RPO ≤5 min / RTO ≤30 min; CI/CD green with OpenTelemetry dashboards live.
