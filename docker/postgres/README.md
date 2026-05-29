# PostgreSQL Infrastructure

Local PostgreSQL for the ERP SaaS backend.

## Layout

```text
docker/postgres/
├── init/
│   ├── 001_create_extensions.sql   # uuid-ossp, pgcrypto
│   ├── 002_create_app_database.sql # database comments / schema defaults
│   └── 003_create_app_roles.sql    # erp_app + erp_readonly roles
└── postgresql.conf                 # dev-oriented tuning
```

## Roles

| Role | Purpose |
|------|---------|
| `erp_admin` | Container superuser (`POSTGRES_USER`) — admin only |
| `erp_app` | Spring Boot application runtime |
| `erp_readonly` | Reporting / read replicas |

## MVP model

- Shared PostgreSQL database (`erp_db`)
- Shared schema (`public`)
- `tenant_id` on every tenant-owned table
- Schema changes via **Flyway only** (`ddl-auto: validate`)

## First-time start

```bash
./scripts/db/create-local-db.sh
./scripts/db/run-migrations.sh
```

Init scripts run only when the Docker volume is empty. To re-run init, use `./scripts/db/reset-local-db.sh`.
