# 04 — Automated Agile Methodology & AI-Agent Governance

> **Purpose:** Ensure this project runs on **strict, auditable Agile methodology** automatically — even when AI agents write the code, tests, and docs — so human stakeholders always have real-time visibility into status, velocity, quality, risks, and sprint progress.  
> **Companion Rule File:** [AGENTS.md](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/AGENTS.md)

---

## 1. Agile Operating Model (Human + AI Agent Hybrid Scrum)

| Role | Filled By | Core Accountability |
| :--- | :--- | :--- |
| **Product Owner (PO)** | Human User | Approves vision, milestone sign-offs, priority changes, business rules, and scope trade-offs. |
| **Scrum Master / Tracker** | Automated AI Workflow + `update-board.ps1` | Enforces DoR/DoD, WIP limits, updates `agile/backlog.json`, regenerates `agile/board.md`, flags blockers. |
| **Architect / Tech Lead Agent** | AI Agent (with Human review on ADRs) | Owns HLD/LLD integrity, DB migrations, API contracts, security boundaries. |
| **Feature Dev Agents** | AI Agents (Backend / Frontend / Mobile / Edge) | Pull 1 `READY` story at a time from the active sprint, implement cleanly with tests. |
| **QA & Security Review Agent** | AI Agent / CI Pipeline | Verifies acceptance criteria, unit/integration/E2E tests, lint, typecheck, SAST, RLS isolation. |

---

## 2. Sprint Cadence & Lifecycle

- **Sprint Length:** 2 weeks (10 working days) — *AI-accelerated delivery may close sprints early once 100% of committed stories pass DoD and PO review.*
- **Baseline Roadmap:** **12 Sprints (24 Weeks)** across **7 Milestones (M0 → M6)**.
- **Estimation Scale:** Fibonacci Story Points — `1` (trivial), `2` (small), `3` (standard), `5` (medium), `8` (complex), `13` (must split before pulling into a sprint!).
- **WIP Limit:** Max **2 stories `IN_PROGRESS` simultaneously** per agent/stream to prevent merge conflicts and half-finished work.

### Story State Machine (Enforced in `agile/backlog.json`)

```mermaid
stateDiagram-v2
    [*] --> BACKLOG
    BACKLOG --> READY : Passes DoR + Dependencies Done
    READY --> IN_PROGRESS : Claimed by Agent / Dev
    IN_PROGRESS --> BLOCKED : External Blocker Logged
    BLOCKED --> IN_PROGRESS : Blocker Resolved
    IN_PROGRESS --> IN_REVIEW : Code + Tests + Docs Complete
    IN_REVIEW --> IN_PROGRESS : Review / CI Failed
    IN_REVIEW --> DONE : All DoD Gates Passed + Verified
    DONE --> [*]
```

---

## 3. Definition of Ready (DoR) — Before Starting Any Story
A story **cannot** move to `IN_PROGRESS` unless:
1. It has a clear **"As a ... I want ... So that ..."** statement.
2. It has testable **Acceptance Criteria** (`Given / When / Then`).
3. It is sized ≤ `8` story points (otherwise decompose it first).
4. All blocking **dependencies** (`dependsOn`) are `DONE`.
5. Relevant HLD/LLD contract or ADR exists if it introduces a new table, API, or external integration.

---

## 4. Definition of Done (DoD) — Before Marking Any Story `DONE`
An AI agent **MUST NOT** mark a story `DONE` unless every applicable gate passes:
1. **Code Complete:** Clean, minimal, adheres to monorepo boundaries & conventions.
2. **Typecheck & Lint:** Zero TypeScript errors, zero ESLint/formatter errors.
3. **Tests Passing:** Unit tests for domain logic + integration tests for API/DB/RLS + key UI/E2E flow coverage.
4. **Database Safety:** Migrations are reversible/safe, RLS policy included on every new tenant table, `NUMERIC(18,6)` used for qty/money.
5. **Security Check:** No hardcoded secrets, parameterized queries only, RBAC/FLS guard verified, `Idempotency-Key` checked on mutating floor/payment endpoints.
6. **Documentation Sync:** OpenAPI/contract updated; LLD/ADR updated if design shifted.
7. **Tracker Updated (Automatic):**
   - `agile/backlog.json` updated (`status`, `completedAt`, `notes`, `actualPoints` if variance occurred)
   - `agile/scripts/update-board.ps1` executed so `agile/board.md` stays accurate
   - Daily async log appended to `agile/status/daily/YYYY-MM-DD.md`

---

## 5. Agile Ceremonies (Automated)

| Ceremony | Trigger | Output Artifact |
| :--- | :--- | :--- |
| **Sprint Planning** | Start of each Sprint | Commit stories into `activeSprintId` in `agile/backlog.json`; run `update-board.ps1`. |
| **Daily Async Standup** | End of each work session / batch | Append *Done / Next / Blockers / Velocity* to `agile/status/daily/YYYY-MM-DD.md`. |
| **Backlog Refinement** | When a story is >8 pts or ambiguous | Split stories, refine AC, log questions for Human PO. |
| **Sprint Review & Demo** | All sprint stories `DONE` | Present working build, passing test summary, and updated `agile/board.md` for Human PO sign-off. |
| **Sprint Retrospective** | After Sprint Review | Record *What went well / What slowed us / Rule updates* in `agile/status/metrics.md` (and persist reusable learnings into `AGENTS.md`). |

---

## 6. Traceability & Git Conventions

Every commit, branch, and PR **must** reference its User Story ID:
- **Branch:** `feat/US-021-grn-receiving`, `fix/US-025-negative-stock-race`, `docs/US-001-hld`
- **Conventional Commit:** `feat(wms): [US-021] implement GRN posting with immutable stock ledger`
- **PR Checklist:** Links Story ID, lists Acceptance Criteria checked, attaches test run output, confirms `agile/backlog.json` & `agile/board.md` updated.

---

## 7. Change Control & Risk Management

- **Scope Change:** Any new requirement mid-sprint goes into `BACKLOG` (never silently injected into an active sprint) unless the Human PO explicitly approves swapping out equal story points.
- **Architectural Change:** Requires updating/adding an ADR in `docs/02-hld-architecture.md` before coding.
- **Risk Escalation:** Any `BLOCKED` story lasting >1 session or any security/data-loss risk is flagged at the top of `agile/status/metrics.md` and reported immediately to the Human PO.

---

## 8. Tracking Script Usage

Run anytime on Windows PowerShell 5.1 to validate `agile/backlog.json` and regenerate the live dashboard `agile/board.md`:

```powershell
powershell -ExecutionPolicy Bypass -File .\agile\scripts\update-board.ps1
```
