# WarehouseOS — `GATE-02` Security Review Report (`WOS-SEC-001`)

| Field | Value |
| :--- | :--- |
| **Document ID** | `WOS-SEC-001` (`GATE-02`) |
| **Date** | 2026-12-26 |
| **Scope** | `JwtTokenService`, `JwtAuthenticationFilter`, `AuthController`, `PasswordHasher`, `RefreshTokenPolicy` |
| **Reviewer Role** | Security Review Agent (preliminary audit — **human Security Lead sign-off still REQUIRED per `AGENTS.md`**) |
| **Verdict** | **CHANGES REQUIRED BEFORE PRODUCTION PILOT** |

---

## 1. Findings Summary

| ID | Severity | Location | Finding | Recommended Remediation |
| :--- | :---: | :--- | :--- | :--- |
| **`GATE-02-01`** | **CRITICAL** | [JwtTokenService.java](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/backend/warehouse-os-api/src/main/java/com/warehouseos/identity/application/JwtTokenService.java#L34-L42) | Hardcoded dev fallback secret (`dev-only-insecure-secret-change-in-prod-32bytes-min`). If `JWT_SECRET` is omitted in `prod`, the service silently boots with a public Git secret. | Remove the default secret in `prod` (fail fast on startup when `SPRING_PROFILES_ACTIVE=prod` and `JWT_SECRET` is missing or `< 32` bytes). Prefer RS256/OIDC (`JwtDecoder`) for enterprise SSO. |
| **`GATE-02-02`** | **HIGH** | [JwtAuthenticationFilter.java](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/backend/warehouse-os-api/src/main/java/com/warehouseos/identity/api/JwtAuthenticationFilter.java#L38-L62) | Missing `Authorization` header currently passes through to `/api/v1/*` unauthenticated; binds empty `allowedOrgs`/`allowedWarehouses`/`allowedOwners`; builds 401 JSON with manual string interpolation. | Enforce fail-closed auth via Spring Security `SecurityFilterChain` (permitList only `/api/v1/auth/login`, `/api/v1/system/info`, `/actuator/health`); populate ABAC scopes from verified claims/DB; serialize 401 `ProblemDetail` via `ObjectMapper`. |
| **`GATE-02-03`** | **HIGH** | [JwtTokenService.java](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/backend/warehouse-os-api/src/main/java/com/warehouseos/identity/application/JwtTokenService.java#L68-L100) | Does not validate JWT header `alg == "HS256"`, `iss` (issuer), or `aud` (audience) claims. | Strictly parse & verify header `alg`, `iss`, `aud`, and reasonable clock skew. |
| **`GATE-02-04`** | **MEDIUM** | [AuthController.java](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/backend/warehouse-os-api/src/main/java/com/warehouseos/identity/api/AuthController.java#L50-L63) | Issues tokens with empty permissions (`Set.of()`); no login rate limiting, lockout, audit event, refresh endpoint, or TOTP MFA enforcement yet. | Load real RBAC permissions + scopes from DB on login; add rate limiting + audit logging; expose `/api/v1/auth/refresh` using `RefreshTokenPolicy` with persisted token family revocation; add MFA. |
| **`GATE-02-05`** | **MEDIUM** | [PasswordHasher.java](file:///c:/Users/ParmeshwarSuryawansh/M/WareHouseManagement/backend/warehouse-os-api/src/main/java/com/warehouseos/identity/domain/PasswordHasher.java#L33-L45) | `verify()` parses `iterations` and decodes Base64 without catching malformed hash exceptions or bounding max iterations; OWASP recommends higher PBKDF2-HMAC-SHA256 iterations (600,000+) or Argon2id. | Guard parsing exceptions (return `false`), bound iteration range (`100_000..1_000_000`), and upgrade target algorithm to **Argon2id** or **PBKDF2 600k**. |

## 2. Strengths Observed (No Changes Needed)
- **Constant-time comparisons:** Both `PasswordHasher.verify()` and `JwtTokenService.verify()` use `MessageDigest.isEqual(...)` to prevent timing attacks.
- **No raw refresh tokens stored:** `RefreshTokenPolicy` uses 32-byte `SecureRandom` tokens and exposes `tokenHash` (SHA-256 hex) for persistence.
- **ThreadLocal hygiene:** `JwtAuthenticationFilter` always calls `ExecutionContextHolder.clear()` in a `finally` block and never trusts client `X-Tenant-Id` headers.
- **Malformed Base64URL signature handling:** Fixed earlier in commit `36ce570` (`401` instead of `500`).

## 3. Sign-Off Checklist (Human Security Lead Required)
- [x] Code-remediated **`GATE-02-01`** (fail-fast `JWT_SECRET` in `prod` profile + unit test)
- [x] Code-remediated **`GATE-02-02`** (fail-closed auth on protected `/api/v1/*` with public allowlist + `ObjectMapper` 401 ProblemDetail JSON; **note:** DB-backed ABAC scope loading remains pre-prod task)
- [x] Code-remediated **`GATE-02-03`** (strict `alg == HS256`, `iss`, `aud` validation + unit test)
- [x] Partial **`GATE-02-04`** (`LoginRateLimiter` 429 + `/api/v1/auth/refresh` rotation added; **still pending:** Redis-backed limiter, DB refresh token family revocation, real RBAC permission load, MFA)
- [x] Code-remediated **`GATE-02-05`** (`600,000` PBKDF2 iterations + `[100k, 1M]` bounds + malformed hash guard + unit test)
- [ ] Human Security Lead approval recorded in PR / release ticket before production pilot

*(Verified via `mvn -f backend/warehouse-os-api/pom.xml test` → `BUILD SUCCESS`, **59 / 59 tests passed**, ArchUnit **3 / 3 green**.)*
