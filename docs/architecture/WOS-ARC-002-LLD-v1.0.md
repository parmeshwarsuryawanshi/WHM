# WarehouseOS — Complete Low-Level Design (LLD) v1.0

| Document Control | Value |
| :--- | :--- |
| **Document ID** | `WOS-ARC-002` |
| **Version** | `1.0` |
| **Status** | Draft — Pending Solution Architect & Engineering Lead Review |
| **Depends On** | [WOS-ARC-001-HLD-v1.0.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/docs/architecture/WOS-ARC-001-HLD-v1.0.md), [DECISIONS.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/DECISIONS.md) |
| **Stack** | Java 21 · Spring Boot 3.x · Spring Security · Spring Data JPA/Hibernate · PostgreSQL · Flyway |
| **Last Updated** | 2026-12-25 |

---

## 1. Backend Repository & Module Package Layout

```text
backend/warehouse-os-api/
├── pom.xml (or build.gradle.kts)
└── src/
    ├── main/
    │   ├── resources/
    │   │   ├── application.yml
    │   │   ├── application-dev.yml
    │   │   ├── application-prod.yml
    │   │   └── db/migration/           # Flyway versioned SQL (V1__, V2__, ...)
    │   └── java/com/warehouseos/
    │       ├── WarehouseOsApplication.java
    │       ├── shared/                 # Primitives, TenantContext, Errors, Outbox, Idempotency
    │       ├── platform/               # Tenants, Subscriptions, Module Entitlements, Settings
    │       ├── identity/               # Users, Roles, Permissions, ABAC/FLS, JWT/OIDC, Sessions
    │       ├── organization/           # Organizations, Units, 3PL Inventory Owners
    │       ├── audit/                  # Immutable Audit Logging & Diff Writer
    │       ├── warehouse/              # Warehouses, Zones, Aisles, Racks, Bins, Docks, Capacity
    │       ├── product/                # Products, Variants, SKUs, Categories, UOM, Barcodes
    │       ├── inventory/              # Balances, Lots, Serials, LPN, Ledger, Reservations, Counts
    │       ├── procurement/            # Suppliers, Purchase Orders
    │       ├── inbound/                # ASN, Gate Entry, GRN, Putaway, Cross-Dock, Supplier Returns
    │       ├── quality/                # QC Inspections, Quarantine, Disposition
    │       ├── outbound/               # Customers, Sales Orders, Allocation, Customer Returns
    │       ├── picking/                # Waves, Pick Tasks, Short-Pick Exceptions
    │       ├── packing/                # Stations, Packing Records, Cartons, Shipping Labels
    │       ├── shipping/               # Shipments, Manifests, Dispatch, Tracking, POD
    │       ├── workforce/              # Workers, Shifts, Work Queues, Productivity Metrics
    │       ├── lowcode/                # Apps, Entities, Fields, Forms, Pages, Views, Lifecycle
    │       ├── workflow/               # DAG Engine, Rules, Approvals, Timers, Execution Logs
    │       ├── analytics/              # KPIs, Dashboards, Reports, Exports
    │       ├── notification/           # Templates, Email/SMS/WhatsApp Adapters, Delivery Logs
    │       └── integration/            # Webhooks, Tally/BIZY/MARG/BIZ-Books, ERP, Carriers, RFID
    └── test/java/com/warehouseos/
        ├── architecture/
        │   └── ModuleBoundaryTest.java # ArchUnit enforcement in CI
        └── integration/                # Testcontainers PostgreSQL suites (RLS, Concurrency, Flows)
```

Every domain module follows the identical 5-package layout:
`api/` (REST controllers + DTOs) · `application/` (use-case services + public `<Module>Facade`) · `domain/` (aggregates, value objects, state machines, policies) · `infrastructure/` (JPA repos, mappers, adapters) · `events/` (immutable domain event records).

---

## 2. Core Shared Primitives (`com.warehouseos.shared`)

```java
// Strongly-typed value objects prevent parameter transposition bugs
public record TenantId(UUID value) {}
public record OrgId(UUID value) {}
public record WarehouseId(UUID value) {}
public record OwnerAccountId(UUID value) {} // First-class 3PL dimension (ADR-013)
public record LocationId(UUID value) {}
public record SkuId(UUID value) {}
public record IdempotencyKey(UUID value) {}

// Exact precision quantity — NEVER double/float
public record Quantity(BigDecimal value) {
    public Quantity {
        Objects.requireNonNull(value, "Quantity cannot be null");
        value = value.setScale(6, RoundingMode.HALF_UP);
    }
    public static final Quantity ZERO = new Quantity(BigDecimal.ZERO);
    public boolean isNegative() { return value.signum() < 0; }
    public boolean isPositive() { return value.signum() > 0; }
}

// Verified security context bound per request / async job
public record ExecutionContext(
    TenantId tenantId,
    UUID userId,
    Set<OrgId> allowedOrgs,
    Set<WarehouseId> allowedWarehouses,
    Set<OwnerAccountId> allowedOwners,
    Set<String> permissions,
    String correlationId,
    String source // WEB | MOBILE | API | WORKFLOW | JOB
) {}
```

### TenantContext Propagation Rules
1. `TenantAuthFilter` extracts `tenantId`, `userId`, scopes, and permissions **only** from the verified JWT / API key record (never trusts unverified `X-Tenant-Id` header override).
2. `TenantTransactionAspect` runs `SELECT set_config('app.current_tenant', :tenantId, true)` at the start of every `@Transactional` method and enables Hibernate `tenantFilter`.
3. `OutboxEventWriter` copies `tenantId`, `userId`, `correlationId` into every `outbox_events` payload so async workers restore an explicit `ExecutionContext` before executing handlers.
4. `finally` blocks ALWAYS clear `ThreadLocal` `ExecutionContextHolder` (prevents cross-request leakage in pooled Tomcat threads!).

---

## 3. Public Module Facade Contracts (`application` Layer)

Modules communicate **only** through these facades or domain events:

```java
// InventoryFacade (com.warehouseos.inventory.application)
public interface InventoryFacade {
    InventorySnapshot getBalance(InventoryKey key);
    StockPostingResult postMovements(PostMovementsCommand cmd); // Atomic, idempotent, locked
    ReservationResult reserveStock(ReserveStockCommand cmd);
    void releaseReservation(ReleaseReservationCommand cmd);
    List<AllocationCandidate> findAllocatableStock(AllocationQuery query);
}

// WorkflowFacade (com.warehouseos.workflow.application)
public interface WorkflowFacade {
    void dispatchEvent(DomainEventEnvelope event);
    ApprovalStatus getApprovalStatus(UUID referenceEntityId, String referenceType);
    void recordApprovalDecision(ApprovalDecisionCommand cmd);
}

// LowCodeRuntimeFacade (com.warehouseos.lowcode.application)
public interface LowCodeRuntimeFacade {
    CompiledSchema getPublishedSchema(TenantId tenantId, String entityApiName);
    ValidationResult validateCustomFields(String entityApiName, Map<String, Object> customFields);
    int getActiveConfigVersion(TenantId tenantId, String assetType, String assetKey);
}

// AuditFacade & NotificationFacade
public interface AuditFacade {
    void record(AuditCommand cmd); // Same TX as business change
}
public interface NotificationFacade {
    void enqueue(NotificationCommand cmd); // Writes to notifications_outbox inside TX
}
```

### Exact `InventoryKey` & `PostMovementsCommand`
```java
public record InventoryKey(
    TenantId tenantId,
    OrgId orgId,
    WarehouseId warehouseId,
    OwnerAccountId ownerAccountId,
    LocationId locationId,
    SkuId skuId,
    UUID lotId,         // nullable if non-lot SKU
    UUID serialId,      // nullable if non-serial SKU
    UUID lpnId,         // nullable
    StockStatus status  // AVAILABLE | QUARANTINE | DAMAGED | BLOCKED | IN_TRANSIT
) implements Comparable<InventoryKey> {
    // Lexicographical sort key guarantees deadlock-free SELECT FOR UPDATE ordering!
    @Override
    public int compareTo(InventoryKey o) { /* compare each field deterministically */ }
}

public record PostMovementsCommand(
    IdempotencyKey idempotencyKey,
    UUID transactionRefId,        // Groups paired -/+ legs (e.g. bin transfer)
    MovementType movementType,    // OPENING|RECEIPT|PUTAWAY|TRANSFER|ADJUST|PICK|PACK|SHIP|RETURN|SCRAP
    String reasonCode,            // Mandatory for ADJUST / SCRAP / DAMAGE
    String referenceType,         // e.g. RECEIPT | SALES_ORDER | COUNT_TASK
    UUID referenceId,
    List<MovementLeg> legs        // Signed qtyDelta per InventoryKey
) {}
```

---

## 4. Concurrency, Locking & Transaction Boundaries

### 4.1 `InventoryPostingService.postMovements()` Algorithm (Single `@Transactional`)
1. **Authorize:** Verify `AccessScopeEvaluator` permits `tenantId`, `warehouseId`, and `ownerAccountId` (plus RBAC action).
2. **Idempotency Check:** Query `idempotency_keys(tenant_id, key)`. If `COMPLETED`, return stored `StockPostingResult` immediately (HTTP 200 idempotent replay).
3. **Validate Legs:**
   - Reject `qtyDelta == 0`.
   - For `TRANSFER`/`PUTAWAY`, enforce `SUM(qtyDelta) == 0` per `(skuId, lotId, serialId, ownerAccountId)` (`BR-006`).
   - Enforce lot required for batch-tracked SKU (`BR-007`), serial uniqueness/required for serial-tracked SKU (`BR-008`), reason code required for adjustments (`BR-010`).
4. **Deterministic Lock Acquisition:** Sort distinct `InventoryKey`s via `InventoryKey::compareTo`, execute `SELECT ... FROM inventory_balances WHERE ... ORDER BY ... FOR UPDATE`.
5. **Apply Balance Updates:**
   - Verify `onHand + delta >= 0` and for outbound picks verify `available >= abs(delta)` where `available = onHand - reserved - blocked`.
   - Insert immutable `stock_movements` rows (`UPDATE`/`DELETE` revoked at DB role).
   - Upsert `inventory_balances` and increment optimistic `version`.
6. **Persist Side Effects Atomically:**
   - Insert `audit_logs` diff.
   - Insert `outbox_events` (`inventory.movement.posted.v1`).
   - Insert `idempotency_keys` record with response snapshot.
7. **Commit.** *Zero external HTTP calls, email sends, or file I/O are permitted inside `@Transactional`!*

### 4.2 Transactional Outbox Relay (`OutboxRelayWorker`)
- Scheduled every `1s` (configurable) using PostgreSQL `FOR UPDATE SKIP LOCKED` batch claim (`LIMIT 100`).
- Publishes each event inside its own short processing transaction: marks `status = PROCESSING → PUBLISHED`, or increments `attempts` with exponential backoff (`2^n * 5s`, max 6 attempts → `DEAD_LETTER`).
- Alerts fire when `DEAD_LETTER` count > 0 or oldest `PENDING` event lag > 30s.

---

## 5. Domain State Machines

### 5.1 Purchase Order & Inbound Receipt (GRN)
```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> PENDING_APPROVAL : Submit (if rule triggers)
    DRAFT --> APPROVED : Submit (auto)
    PENDING_APPROVAL --> APPROVED : Manager Approves
    PENDING_APPROVAL --> REJECTED : Manager Rejects
    APPROVED --> PARTIALLY_RECEIVED : Partial GRN Posted
    APPROVED --> RECEIVED : Full GRN Posted
    PARTIALLY_RECEIVED --> RECEIVED : Remaining GRN Posted
    PARTIALLY_RECEIVED --> CLOSED_SHORT : Authorized Short-Close
    APPROVED --> CANCELLED : Cancel (zero receipts)
    RECEIVED --> CLOSED
```

### 5.2 Outbound Order → Allocation → Pick → Pack → Dispatch
```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> CONFIRMED : Validate & Submit
    CONFIRMED --> PARTIALLY_ALLOCATED : Shortfall Exists
    CONFIRMED --> ALLOCATED : Full Stock Reserved
    PARTIALLY_ALLOCATED --> ALLOCATED : Replenished / Re-allocated
    ALLOCATED --> PICKING : Pick Wave / Task Released
    PICKING --> SHORT_PICK_EXCEPTION : Short Pick Logged
    SHORT_PICK_EXCEPTION --> PICKING : Re-picked / Re-allocated
    PICKING --> PICKED : All Active Tasks Confirmed
    PICKED --> PACKING : Station Scan Started
    PACKING --> PACKED : Cartons Closed & Labels Printed
    PACKED --> DISPATCHED : Manifest Confirmed (-Stock Ledger)
    DISPATCHED --> DELIVERED : POD Recorded
    CONFIRMED --> CANCELLED : Cancel & Release Reservations
    ALLOCATED --> CANCELLED : Cancel & Release Reservations
```

### 5.3 Low-Code Asset & Workflow Lifecycle
- Valid transitions only: `DRAFT → VALIDATING → TESTING → PUBLISHED → SUPERSEDED` (or `ROLLED_BACK` pointing active pointer to prior immutable snapshot).
- **Guard Rule (`BR-014`):** `PUBLISHED` rows in `workflow_versions` and `app_versions` are **immutable** (any edit clones to `version + 1` in `DRAFT`).

---

## 6. Low-Code Metadata & Expression Runtime Design

1. **Schema Compilation:** On publish, `MetadataCompiler` builds an immutable `CompiledSchema` (field types, required flags, regex, numeric min/max, picklist enums, lookup target entity, FLS tags) and caches it in Redis under `wos:{tenantId}:meta:{entityApiName}:v{version}`.
2. **Custom Fields Validation:** When writing any core entity with `custom_fields`, `LowCodeRuntimeFacade.validateCustomFields()` validates every key against `CompiledSchema`, strips unauthorized FLS write fields, and rejects unknown/invalid keys with `WOS-META-422`.
3. **Safe Expression Engine:** Business rules and workflow branch conditions evaluate via **restricted SpEL `SimpleEvaluationContext.forReadOnlyDataBinding()`** (zero constructor calls, zero type resolution `T(...)`, zero reflection, max expression length 2,000 chars, timeout guard).
4. **Approval Execution:** When a workflow reaches an `APPROVAL` node, it persists `approval_instances` (`status = PENDING`), pauses `workflow_instances` (`status = WAITING_APPROVAL`), and emits notification event. Approving/rejecting calls `recordApprovalDecision()`, verifies approver authority, and resumes the DAG from the next edge.

---

## 7. Standardized Error Code Catalog (RFC 9457 `ProblemDetail`)

All API errors return `application/problem+json`:
```json
{
  "type": "https://docs.warehouseos.dev/errors/WOS-INV-409",
  "title": "Insufficient Available Stock",
  "status": 409,
  "detail": "SKU-1042 has 12.000000 available in bin A-01-02; requested 20.000000.",
  "code": "WOS-INV-409",
  "correlationId": "0194b7d2-...",
  "fieldErrors": []
}
```

| Code Range / Example | HTTP | Meaning |
| :--- | :---: | :--- |
| `WOS-GEN-400` / `422` | 400 / 422 | Validation error (`fieldErrors[]` populated) |
| `WOS-AUTH-401` | 401 | Missing, expired, or invalid token |
| `WOS-AUTH-403` | 403 | Forbidden action, warehouse, org, owner, or FLS denied |
| `WOS-TEN-403` | 403 | Tenant suspended or cross-tenant access attempt blocked |
| `WOS-IDEM-409` | 409 | Duplicate idempotency key with conflicting request payload hash |
| `WOS-INV-409` | 409 | Insufficient available stock / negative stock blocked |
| `WOS-INV-422` | 422 | Unbalanced transfer, missing reason code, missing lot/serial |
| `WOS-OPT-409` | 409 | Optimistic locking conflict (`version` mismatch — retry safely) |
| `WOS-WHS-409` | 409 | Location capacity exceeded or invalid location hierarchy |
| `WOS-META-422` | 422 | Invalid custom field value or validation rule failure |
| `WOS-WFL-409` | 409 | Illegal state transition or immutable published version edit attempt |
| `WOS-WFL-508` | 508 | Workflow recursion/depth limit exceeded |
| `WOS-SYS-500` | 500 | Sanitized internal error (full stack logged with `correlationId` only) |

---

## 8. ArchUnit Boundary Rules (`ModuleBoundaryTest.java`)

```java
@AnalyzeClasses(packages = "com.warehouseos", importOptions = ImportOption.DoNotIncludeTests.class)
public class ModuleBoundaryTest {
    @ArchTest
    static final ArchRule domainMustNotDependOnApiOrInfrastructure =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..api..", "..infrastructure..");

    @ArchTest
    static final ArchRule modulesMustNotAccessOtherModuleRepositories =
        // Enforces: com.warehouseos.A cannot access com.warehouseos.B.infrastructure.*
        slices().matching("com.warehouseos.(*)..")
            .should().beFreeOfCycles();

    @ArchTest
    static final ArchRule controllersMustNotInjectRepositoriesDirectly =
        noClasses().that().resideInAPackage("..api..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure..");
}
```

---

## 9. Testing Strategy per Module (Mandatory for DoD)
- **Unit Tests (JUnit 5 + Mockito):** Pure domain policies (`Quantity`, allocation FEFO/FIFO, state transitions, validation rules, error mapping).
- **Integration Tests (Testcontainers PostgreSQL 16):** Fresh Flyway migration check, **cross-tenant RLS isolation**, **3PL `owner_account_id` isolation**, **concurrent reservation/pick race test** (20 threads fighting for 10 units → exact 10 reserved, 0 negative stock), and **idempotency replay test**.
- **Architecture Tests (ArchUnit):** Zero cycles, zero cross-module repo injection.
- **E2E Tests (Playwright):** Critical flows (login → warehouse → SKU → GRN → putaway → order → pick → pack → dispatch → report).
