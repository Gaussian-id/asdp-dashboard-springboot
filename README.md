# APS Dashboard Backend (Spring Boot)

**Role in the system:** `Next.js (00-front-end) → this service → Oracle (VPS)`
**Status:** POC / reference implementation — see `docs/prd/2026-07-02-springboot-migration-prd.md` in `00-front-end` for the full write-up.

This service exists to be **read**, not just run. It's a small, real Spring Boot
backend built so the team can see working examples of API-key auth, rate limiting,
request validation, and idempotent writes before building the production service
themselves.

---

## 1. What's here

| Concern | Where |
| --- | --- |
| Reads (7 endpoints, existing Oracle stored procedures) | `repository/DashboardReadRepository.java` (`JdbcTemplate`) → `service/DashboardReadService.java` → `controller/*Controller.java` |
| Write (1 endpoint, new rows via JPA) | `entity/ServiceOrder.java`, `entity/ServiceOrderItem.java` → `service/ServiceRequestWriteService.java` → `controller/ServiceRequestController.java` |
| Auth (`AIF-Client-ID` + Bearer token) | `filter/AifAuthFilter.java`, config in `config/AifProperties.java` |
| Rate limiting (Bucket4j, per-client, read/write buckets) | `filter/RateLimitFilter.java` |
| Idempotency (`AIF-Idempotency-Key`) | `interceptor/IdempotencyInterceptor.java`, `service/IdempotencyService.java`, `entity/IdempotencyRecord.java`, migration `V1__create_idempotency_key_table.sql` |
| Validation | `jakarta.validation` annotations on `dto/request/*.java` |
| Standard error/response envelope | `dto/ApiResponse.java`, `dto/ApiError.java`, `exception/GlobalExceptionHandler.java` |
| API docs | springdoc-openapi — see [§4](#4-api-docs) |

All routes live under `/v1/dashboard/*` (URL path versioning, per ASDP convention).

---

## 2. Prerequisites

- JDK 21+ (developed against Java 21 target / Java 26 runtime — see `pom.xml`)
- Maven 3.9+
- Network access to the VPS Oracle instance (same one `00-front-end/oracle/*.sql`
  was applied to — this service does **not** create the base schema, only the new
  `t_idempotency_key` table via Flyway)

## 3. Running locally

This service is **local-only** — it is never deployed. Only the Oracle VPS instance
is deployed; everything else (this service, Next.js) runs on the developer machine.

```powershell
$env:ORACLE_HOST="<vps-ip>"
$env:ORACLE_PORT="20521"
$env:ORACLE_SERVICE="FREE"
$env:ORACLE_USER="APS_USER"
$env:ORACLE_PASSWORD="<password>"
$env:AIF_NEXTJS_TOKEN="nextjs-local-dev-9f3c7a2b4e1d6f80"   # must match 00-front-end/.env.local's SPRING_BOOT_CLIENT_TOKEN

mvn spring-boot:run
```

Server starts on `http://localhost:8080`.

> **Windows resource note:** running `mvn spring-boot:run` (which forks a second
> JVM by default) at the same time as `next dev`'s Turbopack compiler can exhaust
> Windows system resources on memory-constrained machines and crash the session —
> not just slow it down. If that happens: run Spring Boot with a single JVM and a
> capped heap, and run Next.js with webpack instead of Turbopack:
>
> ```powershell
> $env:MAVEN_OPTS="-Xmx450m"
> mvn "-Dspring-boot.run.fork=false" spring-boot:run
> ```
>
> (Next.js's `dev`/`build` npm scripts already default to `--webpack` for this reason.)

### Environment variables

| Variable | Required | Default | Notes |
| --- | --- | --- | --- |
| `ORACLE_HOST`, `ORACLE_PORT`, `ORACLE_SERVICE`, `ORACLE_USER`, `ORACLE_PASSWORD` | Yes | — | Same Oracle VPS instance as `00-front-end` used to talk to directly |
| `AIF_NEXTJS_CLIENT_ID` | No | `nextjs-dashboard` | Client ID the Next.js app authenticates as |
| `AIF_NEXTJS_TOKEN` | No | `local-dev-secret-change-me` | **Change this** — must match `SPRING_BOOT_CLIENT_TOKEN` in `00-front-end/.env.local` |
| `SERVER_PORT` | No | `8080` | |

Full property reference: `src/main/resources/application.yml`. The client registry
(`aif.clients`), rate-limit thresholds (`aif.rate-limit`), and idempotency TTL
(`aif.idempotency.ttl-hours`) are all there and intentionally simple (a POC config
list, not a database-backed client store) — see the migration PRD's non-goals.

---

## 4. API docs

With the service running:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Raw OpenAPI 3.1 spec: `http://localhost:8080/v3/api-docs`
- Committed snapshot (for reviewing without running the service): `00-front-end/docs/openapi/dashboard-backend-v1.openapi.json`

Every endpoint requires three headers (see `AifAuthFilter`):

```text
AIF-Client-ID: nextjs-dashboard
AIF-Authentication: Bearer <token>
AIF-Request-Timestamp: <unix seconds, within 300s of server time>
```

Writes additionally require:

```text
AIF-Idempotency-Key: <client-generated UUID, one per logical submission>
```

---

## 5. Trying the idempotent write endpoint by hand

```bash
KEY=$(uuidgen)  # or any UUID
BODY='{"portId":"33333333-0000-0000-0000-000000000001","items":[{"serviceTypeId":"66666666-0000-0000-0000-000000000002","quantityOrdered":3}]}'

# First call — creates a new T_SERVICE_ORDER row
curl -s -i -X POST http://localhost:8080/v1/dashboard/service-requests \
  -H "AIF-Client-ID: nextjs-dashboard" \
  -H "AIF-Authentication: Bearer nextjs-local-dev-9f3c7a2b4e1d6f80" \
  -H "AIF-Request-Timestamp: $(date +%s)" \
  -H "AIF-Idempotency-Key: $KEY" \
  -H "Content-Type: application/json" -d "$BODY"

# Second call, same key + same body — replays the cached response,
# same serviceOrderId, response header "AIF-Idempotency-Replayed: true"
curl -s -i -X POST http://localhost:8080/v1/dashboard/service-requests \
  -H "AIF-Client-ID: nextjs-dashboard" \
  -H "AIF-Authentication: Bearer nextjs-local-dev-9f3c7a2b4e1d6f80" \
  -H "AIF-Request-Timestamp: $(date +%s)" \
  -H "AIF-Idempotency-Key: $KEY" \
  -H "Content-Type: application/json" -d "$BODY"
```

`serviceTypeId` values must exist in `M_SERVICE_TYPE` — see
`00-front-end/oracle/seed.sql` (SANDAR/BBM/AIR) or `src/lib/serviceTypes.ts` on the
frontend. The same flow is exercised from the browser via the "Service Request
Baru" form on the dashboard, including a one-click "Kirim Ulang (kunci sama)"
button that resubmits with the identical key.

---

## 6. Known limitations

See the migration PRD's Non-Goals section
(`00-front-end/docs/prd/2026-07-02-springboot-migration-prd.md`) — in short: no
deployment, no production secrets management, no failover, single write endpoint,
hardcoded service-type list on the frontend.
