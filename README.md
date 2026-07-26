# RateWatch

Rate limiting and abuse-blocking service built on Spring Boot 4. Every incoming request is
matched against a policy, counted in Redis, and — after repeated violations — the client is
blocked for a configurable period. Policies, blocks and audit records are managed over a
REST API.

## Features

- **Two algorithms** — token bucket (atomic, Lua script in Redis) and fixed window
- **Policy per path** — Ant-style path patterns (`/api/**`) with optional HTTP method and priority
- **Client scope** — limit by IP, by authenticated user, or "user if logged in, otherwise IP"
- **Auto-blocking** — after N violations the client is blocked; the block lives in Redis (TTL)
  and is mirrored to Postgres for history
- **Audit log** — every `RATE_LIMITED`, `AUTO_BLOCKED` and `BLOCKED_REQUEST` event is recorded
  with a JSONB detail column
- **JWT auth** — stateless, role-based (`USER` / `ADMIN`)
- **Swagger UI + Prometheus metrics**

## Tech stack

Java 25 · Spring Boot 4.1 · Spring Security · Spring Data JPA · PostgreSQL · Flyway ·
Redis (Lettuce) · Caffeine · MapStruct · Lombok · springdoc-openapi · Micrometer

## Requirements

- JDK 25
- PostgreSQL with a `ratewatch` database
- Redis on `localhost:6379`

```bash
createdb ratewatch
docker run -d -p 6379:6379 redis:7-alpine
```

## Setup

Configuration is read from `.env` in the project root (`spring.config.import` in
`application.yaml` picks it up). Copy the template and fill it in:

```bash
cp .env.example .env
```

| Variable | Description |
| --- | --- |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL connection. `DB_PASSWORD` is required. |
| `REDIS_HOST`, `REDIS_PORT` | Redis connection. |
| `JWT_SECRET` | HMAC signing key, **at least 32 characters**. Required. |
| `JWT_EXPIRATION` | Token lifetime, ISO-8601 duration (`PT1H`, `PT15M`). |
| `ADMIN_USERNAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Admin account created on first startup. Leave the password empty to skip seeding. |

`.env` is gitignored; `.env.example` is not — never put real secrets in the example file.

Run it:

```bash
./mvnw spring-boot:run
```

Flyway applies `src/main/resources/db/migration` on startup, then `AdminSeeder` creates the
admin account if that username does not exist yet.

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health
- Prometheus: http://localhost:8080/actuator/prometheus

## How limiting works

1. `RateLimitFilter` resolves the policy for the request path and method — the highest-priority
   enabled match wins; if nothing matches, the defaults from `ratewatch.defaults` are used.
2. The client key comes from `ClientIdentifierResolver`: `u:<username>` when authenticated,
   otherwise `i:<ip>` (`X-Forwarded-For` / `X-Real-IP` aware).
3. If the client is already blocked, the request is rejected immediately.
4. Otherwise the algorithm consumes a token. Every response carries `X-RateLimit-Limit`,
   `X-RateLimit-Remaining` and `X-RateLimit-Policy`.
5. On rejection the violation counter is incremented. When it reaches
   `violationThreshold`, the client is blocked for `blockDurationMs`.

Rejected requests return `429 Too Many Requests` with a `Retry-After` header:

```json
{ "error": "TOO_MANY_REQUESTS", "policy": "api-default", "retryAfterSeconds": 12, "blocked": false }
```

`/actuator/**`, `/v3/api-docs/**` and `/swagger-ui/**` bypass the filter.

Expired blocks are deactivated by a scheduled job every 5 minutes.

## API

Public:

| Method | Path | Description |
| --- | --- | --- |
| POST | `/api/auth/register` | Register (always creates a `USER`) |
| POST | `/api/auth/login` | Returns a JWT |
| GET | `/api/public/ping` | Test endpoint |
| POST | `/api/public/echo` | Test endpoint |

Admin only (`ROLE_ADMIN`, send `Authorization: Bearer <token>`):

| Method | Path | Description |
| --- | --- | --- |
| GET/POST | `/api/admin/policies` | List / create policies |
| GET/PATCH/DELETE | `/api/admin/policies/{id}` | Read / update / delete a policy |
| GET | `/api/admin/blocklist?q=&page=&size=` | Active blocks |
| POST | `/api/admin/blocklist/block` | Block a client manually |
| POST | `/api/admin/blocklist/unblock` | Unblock a client |
| GET | `/api/admin/audit` | Audit log |
| GET | `/api/admin/users` | Users |

Example:

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"..."}' | jq -r .token)

curl -X POST http://localhost:8080/api/admin/policies \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{
    "name": "login-strict",
    "pathPattern": "/api/auth/login",
    "httpMethod": "POST",
    "scope": "IP",
    "algorithm": "FIXED_WINDOW",
    "capacity": 5,
    "refillTokens": 5,
    "refillPeriodMs": 60000,
    "blockDurationMs": 900000,
    "violationThreshold": 3,
    "priority": 10,
    "enabled": true
  }'
```

`scope`: `IP` · `USER` · `IP_OR_USER` — `algorithm`: `TOKEN_BUCKET` · `FIXED_WINDOW`

Lower `priority` wins, so give specific policies a value below 100 (the fallback priority).

## Default policy

When no policy matches, `ratewatch.defaults` in `application.yaml` applies: token bucket,
60 requests per minute, 3 violations → 15 minute block.

## Project layout

```
config/      security, redis + Lua script, property records, admin seeder
controller/  REST endpoints
domain/      JPA entities and enums
dto/         request/response records
filter/      RateLimitFilter
mapper/      MapStruct mappers
repository/  Spring Data repositories
security/    JWT service, auth filter, client identifier resolver
service/     rate limiting, blocklist, policies, audit
```

## Build

```bash
./mvnw clean package
java -jar target/RateWatch-0.0.1-SNAPSHOT.jar
```
