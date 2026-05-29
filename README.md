# ERP Backend

Multi-tenant SaaS ERP modular monolith built with **Java 17+** and **Spring Boot 3.4**, following hexagonal/clean architecture.

## Architecture layers

| Layer | Packages |
|-------|----------|
| SaaS Platform | `platform.tenants`, `plans`, `subscriptions`, `moduleaccess`, `provisioning`, `superadmin` |
| Tenant isolation | `tenancy.*` (runtime enforcement — never trust frontend `tenant_id`) |
| Security / RBAC | `security.*` |
| ERP foundation | `organization.*`, `identity.*` |
| Business modules | `modules.*` (expenses fully scaffolded as reference) |
| Integrations | `integrations.*` |

## PostgreSQL infrastructure (first-class layer)

PostgreSQL is not only a connection string — it has a dedicated setup layer:

```text
erp-backend/
├── docker/postgres/          # Extensions, roles, postgresql.conf
├── scripts/db/               # create, reset, backup, restore, migrate
├── src/main/resources/db/migration/   # Flyway (V001–V010)
├── application-dev.yml       # Local datasource + HikariCP
└── application-prod.yml      # Production datasource
```

| Component | Purpose |
|-----------|---------|
| `docker/postgres/init/` | `uuid-ossp`, `pgcrypto`, `erp_app` role (non-superuser) |
| `scripts/db/*.sh` | Same DB setup for every developer |
| Flyway `V001`–`V010` | Version-controlled schema |
| HikariCP | Connection pooling (see `application.yml`) |
| Indexes | `tenant_id`, `company_id`, `status`, `created_at` on business tables |
| `tenant_id` | Required on all tenant-owned tables (shared DB, shared schema) |

### Database quick start

```bash
cp .env.example .env
./scripts/db/create-local-db.sh
./scripts/db/run-migrations.sh
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Flyway migrations

| Version | Description |
|---------|-------------|
| V001 | Platform tenants |
| V002 | Platform plans |
| V003 | Platform modules & entitlements |
| V004 | Subscriptions |
| V005 | Identity (users, roles, permissions) |
| V006 | Organization (companies, branches, departments) |
| V007 | Workflow engine |
| V008 | Audit & notifications |
| V009 | Employees |
| V010 | Leave, attendance, expenses, requisitions |

**Rule:** use `spring.jpa.hibernate.ddl-auto=validate` — never `update`. All schema changes go through Flyway.

### Backup / restore

```bash
./scripts/db/backup-db.sh
./scripts/db/restore-db.sh backups/erp_db_YYYYMMDD_HHMMSS.sql.gz
```

### Reset local database

```bash
./scripts/db/reset-local-db.sh
./scripts/db/run-migrations.sh
```

## Module pattern (hexagonal)

Each business module uses:

```text
api/ → application/ → domain/ → infrastructure/
                      ↘ internal/ (cross-module API)
```

## Prerequisites

- Java 17+
- Maven 3.9+
- Docker (for PostgreSQL/Redis)

## Run application

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

API base: `http://localhost:8080/api`

## Run tests

```bash
mvn test
```

Tests use in-memory H2 with Flyway disabled; PostgreSQL is validated via Docker + Flyway in dev.

## Key endpoints (scaffold)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/platform/tenants` | List tenants (super admin) |
| POST | `/api/v1/platform/tenants` | Create tenant (`slug` required) |
| GET | `/api/v1/expenses` | List tenant expenses |
| POST | `/api/v1/expenses` | Create expense claim |
| POST | `/api/v1/expenses/{id}/submit` | Submit for approval |
| POST | `/api/v1/expenses/{id}/approve` | Approve expense |

## Configuration

| Property | Description |
|----------|-------------|
| `ERP_DB_*` | PostgreSQL host, port, database, app user |
| `ERP_REDIS_PORT` | Local Redis host port (default `6380`) |
| `erp.jwt.secret` | JWT signing secret |
| `HIKARI_MAX_POOL_SIZE` | Production pool size (default 30) |

Copy `.env.example` to `.env` for local overrides.
