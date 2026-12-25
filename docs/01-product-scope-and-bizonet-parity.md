# 01 — Product Scope, Vision & Bizonet Parity Matrix

> **Project Codename:** `BizFlow WMS` (Working Title — configurable via Tenant Branding)  
> **Document Version:** 1.0  
> **Last Updated:** 2026-12-25  
> **Status:** Draft — Pending Human PO Sign-Off (Milestone M0)

---

## 1. Product Vision

Build an enterprise-grade, **no-code / low-code Warehouse Management System (WMS) and Modular Business Operating Platform** that delivers:

1. **Full Functional Parity with Bizonet (`bizonet.in` / `bizwms.in` / `bizcrm.co.in`)**: Covering simple & detailed warehouse inventory, real-time stock ledgers, barcoding/RFID/BLE/IoT, billing/POS/GST/challan, accounting books, CRM & field beat tracking, manufacturing (RM/FG + BOM), HRMS, distributor & e-commerce storefronts, loyalty rewards, and WhatsApp/Email/SMS customer notifications.
2. **Salesforce / ServiceNow / SAP-Class Low-Code Extensibility**: Everything—entities (custom objects), fields, forms, layouts, list views, reports, dashboards, approval chains, state machines, SLAs, rules, and integrations—is **metadata-driven** and customizable without writing code, while supporting sandboxed pro-code extensions (custom scripts, webhooks, SDK plugins) for complex enterprise requirements.
3. **Composable Modular Architecture**: Businesses activate only the modules they need (mirroring Bizonet's modular setup and tiered SaaS plans from SMB shared multi-tenant to Enterprise dedicated instances).

---

## 2. Research Verification Notice

During initial discovery on `2026-12-25`:
- Direct interactive Chrome browser inspection of `https://bizonet.in/` was **blocked** because Chrome remote debugging (`DevToolsActivePort`) was unavailable in the local environment.
- Discovery was therefore completed using publicly indexed web data across `bizonet.in`, `bizwms.in`, `bizcrm.co.in`, Google Play Store listings, and public product summaries.
- Every requirement below is explicitly tagged with its provenance:
  - **`[Verified Public]`**: Directly confirmed from Bizonet / BizWMS / BizCRM public web sources.
  - **`[Inferred Parity]`**: Standard sub-features behind login walls or implied by the verified Bizonet modules (to be validated during optional live browser walkthrough once remote debugging is enabled or demo access is provided).
  - **`[Platform Extension]`**: Added to fulfill the user's requirement for a *complete* enterprise WMS + Salesforce/SAP/ServiceNow-grade no-code/low-code platform.

---

## 3. Target Personas & RBAC Baseline

| Persona | Primary Responsibilities | Key Modules |
| :--- | :--- | :--- |
| **Platform Super Admin** | Tenant provisioning, plans, billing, global templates, infrastructure health | Admin Console, Metering, Audit |
| **Tenant / System Admin** | Low-code schema builder, workflow/flow designer, roles/FLS, integrations, branding | Low-Code Studio, IAM, Integrations |
| **Warehouse Manager** | Warehouse layout, slotting rules, wave planning, labor allocation, KPIs, cycle counts | Detailed WMS, Labor, Analytics |
| **Warehouse Supervisor** | Task assignment, GRN verification, exception handling, QC approvals, dispatch sign-off | Inbound/Outbound, Tasks, Alerts |
| **Warehouse Operator (PDA/Mobile)** | Barcode/QR/RFID scanning, putaway, picking, packing, bin transfers, stocktaking | Mobile/PDA App (Offline-First) |
| **Procurement / Inventory Planner** | POs, reorder rules, vendor management, RM/FG balancing, batch/expiry monitoring | Procurement, Inventory Ledger |
| **Sales / Billing / POS Clerk** | Quotations, sales orders, POS checkout, GST invoices, delivery challans, returns | Billing/POS, Challan, Customers |
| **Field Sales Rep (DSR)** | Route/beat execution, GPS check-ins, order booking, cash/UPI collection, WhatsApp receipts | CRM / Field Force Mobile |
| **Accountant / Finance Officer** | Chart of accounts, ledgers, GST returns, reconciliation, payables/receivables | Books / Accounting, GST |
| **Production / Mfg Manager** | BOM definitions, work orders, WIP tracking, RM issue, FG receipt, scrap/rework | Manufacturing |
| **HR / Payroll Admin** | Employee records, shifts, attendance, leave, payroll runs | HRMS |
| **External Customer / Vendor / 3PL** | Order status portal, ASN submission, digital catalogue ordering, reward wallet | Portals / E-Commerce |

---

## 4. Complete Module & Feature Matrix

### M01 — No-Code / Low-Code Platform Studio `[Platform Extension]`
*Salesforce Object Model + ServiceNow Flow Designer + SAP Extensibility.*
- **Custom Object Builder**: Create/edit custom entities (e.g., `ColdStorageUnit`, `PalletInspection`, `DistributorAgreement`) with API names, labels, icons, numbering rules, audit toggle, and soft-delete.
- **Custom Field Engine**: Text, LongText, Number, Decimal/Currency, Date/DateTime, Boolean, Picklist/Multi-Picklist, Lookup/Master-Detail Relationship, Formula (computed), Rollup Summary, Auto-Number, Barcode/QR, File/Image, GPS Coordinates, JSON.
- **Dynamic Form & Page Designer**: Drag-and-drop multi-column layouts, tabs, sections, conditional visibility/read-only/required rules, sub-grids (related lists), embedded KPI widgets.
- **Dynamic List Views & Kanban**: Saved filters, column chooser, sorting, inline editing, bulk actions, CSV/XLSX import & export, Kanban board mode for any picklist/status field.
- **Validation & Business Rules**: Declarative condition builder + expression engine preventing invalid saves with custom localized error messages.
- **Workflow / Flow Designer (Visual DAG)**: Trigger types (record create/update/delete, schedule/cron, webhook, barcode scan event, stock threshold). Nodes: Condition/Branch, Loop, Wait/Timer, Approval (single/parallel/hierarchical), Create/Update Record, Stock Posting, Send Notification (WhatsApp/Email/SMS), Call HTTP Webhook, Run Sandboxed Script, Sub-Flow.
- **State Machine & SLA Engine**: Visual status lifecycle with allowed transitions, guard conditions, SLA timers, escalation policies.
- **No-Code Report & Dashboard Builder**: Drag-and-drop grouped tables, pivots, bar/line/pie/funnel/KPI cards, drill-down, scheduled email/WhatsApp delivery.
- **App/Module Switcher & Packaging**: Compose custom apps/workspaces from objects, pages, and menus; export/import customization packages (Sandbox → Staging → Production) with versioning & rollback.
- **UI & Print Template Builder**: Drag-and-drop templates for GST invoices, delivery challans, GRN slips, pick lists, and thermal barcode labels (PDF + ZPL/ESC-POS).

### M02 — Simple Warehouse Inventory Module `[Verified Public]`
*Targeted at SMBs upgrading from registers/spreadsheets (mirrors Bizonet's "Simple Warehouse Inventory Module").*
- Single/multi-godown item master with SKU, HSN/SAC, category, brand, UOM, MRP, purchase/sale price, reorder level.
- Opening stock, stock-in, stock-out, stock adjustment with mandatory reason codes.
- Real-time stock balance across godowns and low-stock alerts.
- Product ledger report (date-range inward/outward/closing balance). `[Verified Public]`
- Quick barcode generation, printing & scanning for item lookup and stock updates. `[Verified Public]`

### M03 — Detailed Warehouse Management (BizWMS Core) `[Verified Public + Platform Extension]`
*Mirrors Bizonet's "Detail Warehouse Inventory Module" + BizWMS, extended to full Tier-1 WMS.*
- **Warehouse Topology**: Multi-company, multi-branch, multi-warehouse (Raw Material `RM`, Finished Goods `FG`, Quarantine, Returns, Transit, Bonded). `[Verified Public]`
- **Location Hierarchy**: Zone → Aisle → Rack → Shelf → Bin with capacity limits (weight, volume, dimensions, pallet positions), temperature class, hazmat class, and velocity class (ABC/XYZ). `[Verified Public + Extension]`
- **Tracking Granularity**: Multi-UOM conversions (Each / Box / Carton / Pallet), Batch/Lot tracking, Manufacturing & Expiry dates, Serial Number tracking, License Plate Numbers (LPN/Pallet/Container IDs), Catch-weight / Net-weight calculations. `[Verified Public + Extension]`
- **Inventory Ledger**: Immutable double-entry stock movement ledger supporting full traceability from supplier receipt to customer invoice. `[Verified Public + Extension]`
- **Inbound Operations**:
  - Purchase Order (PO) & Advance Shipping Notice (ASN) management `[Inferred Parity + Extension]`
  - Dock scheduling & gate entry / yard check-in `[Platform Extension]`
  - Goods Receipt Note (GRN) with blind/guided receiving, over/short/damaged (OS&D) discrepancy logging `[Verified Public]`
  - Quality Control (QC) hold, sampling, pass/fail/rework disposition `[Inferred Parity]`
  - Rule-based **Directed Putaway** & Slotting optimization (ABC velocity, zone affinity, FEFO/FIFO grouping, bin capacity) `[Verified Public + Extension]`
  - Cross-docking (direct inbound-to-outbound staging) `[Platform Extension]`
- **Internal Operations**:
  - Directed bin-to-bin moves, replenishment tasks (bulk → pick-face min/max) `[Platform Extension]`
  - Kit/Assembly & De-kitting, repackaging, relabeling `[Platform Extension]`
  - Cycle counting (ABC frequency, blind counts, variance tolerance approval) & full physical stocktaking `[Verified Public]`
  - Stock quarantine, freeze/hold, expiry write-off, damage scrap `[Inferred Parity + Extension]`
- **Outbound Operations**:
  - Sales Order / Transfer Order allocation with FIFO, FEFO, LIFO, or manual lot reservation `[Extension]`
  - **Order Fulfillment Modes**: Single-order picking, Batch picking, Zone picking, Wave picking, Cluster picking `[Verified Public + Extension]`
  - Multi-user collaborative fulfillment on large orders `[Verified Public]`
  - Packing station: cartonization, container dimension & net/gross weight calculation, packing slip & shipping label printing `[Verified Public + Extension]`
  - Staging lane assignment, vehicle/manifest loading, Delivery Challan generation, Proof of Delivery (POD) with signature/photo `[Verified Public + Extension]`
  - Returns Management (RMA): customer/vendor return authorization, grading, restock/quarantine/scrap `[Platform Extension]`
- **3PL & Multi-Client Warehousing `[Platform Extension]`**: Client-owned stock segregation, rate cards, storage/handling billing logs.

### M04 — Warehouse Workforce / Labor Management `[Verified Public]`
*Direct BizWMS differentiator: human factor & productivity tracking.*
- Task pool & dynamic operator assignment across receiving, putaway, picking, packing, loading, cycle count. `[Verified Public]`
- Shift/skill/zone eligibility matching. `[Extension]`
- Real-time operator productivity metrics (lines/hr, units/hr, picks/hr, accuracy %, idle time, SLA attainment). `[Verified Public]`
- Resource utilization & training-curve dashboards with guided on-screen instructions to reduce training time. `[Verified Public]`

### M05 — Hardware, Automation & Edge Connectivity `[Verified Public + Extension]`
- **Mobile & Industrial PDA App** (Android/iOS, rugged scanners, camera fallback, hardware intent wedges like Zebra/Honeywell/Chainway). `[Verified Public]`
- **Offline-First Sync Engine**: Queue scans locally when WLAN drops; conflict-safe replay on reconnect. `[Extension]`
- **Barcode & QR**: EAN-13, Code 128, GS1-128, DataMatrix, QR automated generation & thermal label printing (ZPL/EPL/TSPL/ESC-POS). `[Verified Public]`
- **RFID & BLE**: Passive/active RFID portal & handheld bulk scan adapter, BLE beacon location tracking adapter. `[Verified Public]`
- **IoT & Machine Vision Gateway**: MQTT/HTTP ingestion for temperature/humidity sensors, weighbridge/digital scales, conveyor/sorter triggers, and machine-vision scan cameras. `[Verified Public]`
- **Enterprise WLAN Diagnostics**: Device connectivity heartbeat & sync lag monitoring. `[Verified Public]`

### M06 — Billing, POS & Statutory GST Compliance `[Verified Public]`
- Counter POS fast checkout (keyboard + barcode optimized), split payments (Cash/UPI/Card/Credit), hold/resume bill. `[Verified Public]`
- Quotations / Estimates → Proforma → Sales Order → Delivery Challan → Tax Invoice → Credit/Debit Notes. `[Verified Public]`
- GST compliance engine (CGST/SGST/IGST/Cess, HSN/SAC summary, GSTIN validation, reverse charge, place of supply). `[Verified Public]`
- Adapter-ready **e-Invoicing (IRN/QR)** and **e-Way Bill** generation (Part A/B, transporter details, validity tracking). `[Inferred Parity + Extension]`
- GST filing export reports (GSTR-1, GSTR-3B reconciliation data). `[Verified Public]`

### M07 — Accounting & Books (`Bizonet Books` Parity) `[Verified Public + Inferred Parity]`
- Chart of Accounts (Assets, Liabilities, Equity, Income, Expense).
- Automated double-entry journal posting from GRN, Invoices, POS, Payments, Returns, Payroll, Inventory Adjustments.
- Customer & Vendor ledgers, aging analysis (30/60/90+), payment allocation, reminders.
- Cash/Bank books, UPI/payment gateway reconciliation, TDS basics.
- Trial Balance, P&L, Balance Sheet, Stock Valuation reports (FIFO / Weighted Average).

### M08 — CRM & Field Sales Force (`BizCRM` Parity) `[Verified Public]`
- Lead, contact, account/retailer management & visual sales pipeline. `[Verified Public]`
- Territory, **Route & Beat Planning** for Direct Sales Representatives (DSRs). `[Verified Public]`
- Mobile GPS check-in/check-out, live location tracking, visit logs, missed-visit alerts. `[Verified Public]`
- Field order booking ("smart bucket" repeat order suggestions) synced straight into WMS fulfillment. `[Verified Public]`
- Cash/UPI collection capture with instant WhatsApp digital receipts. `[Verified Public]`
- Expense & daily activity summaries. `[Inferred Parity]`

### M09 — Manufacturing & Production Automation `[Verified Public]`
- Multi-level Bill of Materials (BOM) & routing/operations. `[Verified Public]`
- Production / Work Orders linked to RM & FG warehouses. `[Verified Public]`
- Material issue to shop floor, WIP tracking, finished goods receipt. `[Verified Public]`
- Quality checks, rejections, scrap & rework tracking loops. `[Verified Public]`
- Job-work (subcontracting) challan tracking. `[Inferred Parity]`

### M10 — HRMS & Internal Staff Management `[Verified Public]`
- Employee directory, departments, designations, documents. `[Verified Public]`
- Attendance (web/mobile GPS/biometric adapter), shifts, rosters, leave management. `[Verified Public]`
- Payroll calculation (earnings, deductions, attendance-linked), payslips, accounting posting. `[Verified Public]`

### M11 — Distributor Management, Digital Catalogue & E-Commerce `[Verified Public]`
- Distributor/dealer hierarchy, schemes, discounts, credit limits, secondary sales tracking. `[Inferred Parity]`
- Shareable **Digital Catalogue** with live stock availability & B2B/B2C order placement. `[Verified Public]`
- Storefront / E-Commerce sync (orders flow straight into WMS pick-pack-dispatch; inventory pushes back in real time). `[Verified Public]`

### M12 — Customer Loyalty & Rewards (`BizReward` Parity) `[Verified Public]`
- Configurable points earn/burn rules (built on the Low-Code Rules Engine).
- Digital customer reward wallet, referral bonuses, tier levels, retention analytics.

### M13 — Omnichannel Notifications & Customer Transparency `[Verified Public]`
- Event-driven notification templates triggered at pick, pack, dispatch, delivery, invoice, payment receipt, low stock, expiry, SLA breach. `[Verified Public]`
- Channels: **WhatsApp Business API**, Email (SMTP/SES/Resend), SMS, In-App Push, Webhooks. `[Verified Public]`
- Delivery status logs, retry queue, opt-out/consent management.

### M14 — Integrations, APIs & Data Migration `[Verified Public + Platform Extension]`
- **Accounting/ERP Connectors**: Bidirectional sync adapters for **Tally**, **Marg ERP**, SAP/generic CSV/REST ERP. `[Verified Public]`
- **Payments**: UPI / Razorpay / Stripe / webhook reconciliation. `[Verified Public]`
- **Logistics / Shipping Carriers**: Extensible adapter interface (Shiprocket, Delhivery, BlueDart, custom fleet). `[Extension]`
- **Developer Platform**: Versioned REST API (`/api/v1`), dynamic metadata CRUD API, OAuth2/API Keys, signed Webhooks, Swagger/OpenAPI docs, Bulk Import/Export wizard. `[Platform Extension]`

---

## 5. SaaS Tiering & Deployment Model (Bizonet Parity)

Mirrors Bizonet's verified public pricing tiers while adding an Enterprise 3PL/Low-Code tier:

| Tier | Target Profile (Bizonet Ref) | Infrastructure Isolation | Key Capabilities |
| :--- | :--- | :--- | :--- |
| **Basic** | Turnover < ₹1.5 Cr (`₹499/mo` ref) `[Verified Public]` | Shared DB (PostgreSQL RLS) | Simple WMS, Billing/POS, Basic Accounting, GST Reports, Standard Templates |
| **Regular** | Turnover < ₹10 Cr (`₹1,999/mo` ref) `[Verified Public]` | Shared DB (RLS + Priority Queue) | Detailed WMS, Barcode, RBAC/FLS, Workflow Automation, Custom Fields, CRM, WhatsApp Alerts |
| **Premium** | Turnover < ₹75 Cr (`₹3,999/mo` ref) `[Verified Public]` | Dedicated Schema/DB or Dedicated Server | Full Low-Code Studio, Manufacturing, HRMS, E-Commerce, Tally/Marg Sync, Dedicated Support |
| **Enterprise** | Large / 3PL / Custom | Dedicated Cluster / VPC / Self-Hosted | Multi-Client 3PL, RFID/BLE/IoT Edge Gateway, Custom Scripts, SSO/SAML, HA SLA, Sandbox→Prod |

---

## 6. Out-of-Scope for Initial 24-Week Baseline (Future Phases)
- Custom PLC/ASRS robotic crane firmware drivers (we provide MQTT/REST/OPC-UA adapters only).
- Full statutory payroll filings across non-India tax jurisdictions (pluggable rule packs).
- Native AI/ML demand forecasting model training pipeline (analytics & export hooks included; ML forecasting queued post-M6).
