-- Production-style demo identities (Keycloak subjects match realm user IDs)

SELECT set_config('app.bypass_rls', 'true', true);

ALTER TABLE users ADD COLUMN IF NOT EXISTS keycloak_subject VARCHAR(255);
CREATE UNIQUE INDEX IF NOT EXISTS uq_users_keycloak_subject ON users(keycloak_subject) WHERE keycloak_subject IS NOT NULL;

-- Platform operator tenant (GENEX internal — not a customer)
INSERT INTO tenants (
    id, legal_name, display_name, slug, code, status, type, setup_status,
    country_code, default_currency, default_timezone, default_locale,
    primary_contact_email, metadata, created_at, updated_at, version
) VALUES (
    '00000000-0000-4000-8000-000000000001',
    'GENEX Platform', 'GENEX Platform', 'genex-platform', 'GENEX',
    'ACTIVE', 'INTERNAL', 'COMPLETED',
    'US', 'USD', 'UTC', 'en-US',
    'platform-admin@genex.io', '{}'::jsonb, now(), now(), 0
) ON CONFLICT (id) DO NOTHING;

-- Customer demo tenant (Acme)
INSERT INTO tenants (
    id, legal_name, display_name, slug, code, status, type, setup_status,
    country_code, default_currency, default_timezone, default_locale,
    primary_contact_email, metadata, created_at, updated_at, version
) VALUES (
    '00000000-0000-4000-8000-000000000002',
    'Acme Corporation', 'Acme Corp', 'acme-corp', 'ACME',
    'ACTIVE', 'STANDARD', 'COMPLETED',
    'US', 'USD', 'UTC', 'en-US',
    'admin@acme.demo', '{}'::jsonb, now(), now(), 0
) ON CONFLICT (id) DO NOTHING;

-- Permissions catalog (global)
INSERT INTO permissions (id, code, description, created_at, updated_at) VALUES
    (uuid_generate_v4(), 'SUPER_ADMIN_ACCESS', 'Platform super administrator', now(), now()),
    (uuid_generate_v4(), 'SUPER_ADMIN_TENANT_READ', 'Read all tenants', now(), now()),
    (uuid_generate_v4(), 'SUPER_ADMIN_TENANT_WRITE', 'Manage tenants', now(), now()),
    (uuid_generate_v4(), 'SUPER_ADMIN_MODULE_MANAGE', 'Manage module registry', now(), now()),
    (uuid_generate_v4(), 'SUPER_ADMIN_SUBSCRIPTION_READ', 'Read subscriptions', now(), now()),
    (uuid_generate_v4(), 'SUPER_ADMIN_SUBSCRIPTION_MANAGE', 'Manage subscriptions', now(), now()),
    (uuid_generate_v4(), 'SUPER_ADMIN_PROVISIONING_MANAGE', 'Manage provisioning', now(), now()),
    (uuid_generate_v4(), 'SUPER_ADMIN_AUDIT_READ', 'Read platform audit', now(), now()),
    (uuid_generate_v4(), 'PLAN_VIEW_INTERNAL', 'View internal plans', now(), now()),
    (uuid_generate_v4(), 'PLAN_CREATE', 'Create plans', now(), now()),
    (uuid_generate_v4(), 'PLAN_UPDATE', 'Update plans', now(), now()),
    (uuid_generate_v4(), 'PLAN_PUBLISH', 'Publish plans', now(), now()),
    (uuid_generate_v4(), 'TENANT_VIEW', 'View tenants', now(), now()),
    (uuid_generate_v4(), 'TENANT_CREATE', 'Create tenants', now(), now()),
    (uuid_generate_v4(), 'USER_VIEW', 'View users', now(), now()),
    (uuid_generate_v4(), 'USER_MANAGE', 'Manage users', now(), now()),
    (uuid_generate_v4(), 'ROLE_VIEW', 'View roles', now(), now()),
    (uuid_generate_v4(), 'ROLE_MANAGE', 'Manage roles', now(), now()),
    (uuid_generate_v4(), 'SUBSCRIPTION_VIEW', 'View subscription', now(), now()),
    (uuid_generate_v4(), 'MODULE_ENABLE', 'Enable modules', now(), now()),
    (uuid_generate_v4(), 'EXPENSE_APPROVE', 'Approve expenses', now(), now()),
    (uuid_generate_v4(), 'EMPLOYEE_VIEW', 'View employees', now(), now())
ON CONFLICT (code) DO NOTHING;

-- Platform super-admin role
INSERT INTO roles (id, tenant_id, code, name, created_at, updated_at) VALUES
    ('00000000-0000-4000-8000-000000000101',
     '00000000-0000-4000-8000-000000000001', 'PLATFORM_SUPER_ADMIN', 'Platform Super Admin', now(), now())
ON CONFLICT (tenant_id, code) DO NOTHING;

-- Acme tenant roles
INSERT INTO roles (id, tenant_id, code, name, created_at, updated_at) VALUES
    ('00000000-0000-4000-8000-000000000201',
     '00000000-0000-4000-8000-000000000002', 'TENANT_ADMIN', 'Tenant Administrator', now(), now()),
    ('00000000-0000-4000-8000-000000000202',
     '00000000-0000-4000-8000-000000000002', 'TENANT_USER', 'Tenant User', now(), now())
ON CONFLICT (tenant_id, code) DO NOTHING;

-- Bind platform super-admin permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT '00000000-0000-4000-8000-000000000101', p.id FROM permissions p
WHERE p.code IN (
    'SUPER_ADMIN_ACCESS', 'SUPER_ADMIN_TENANT_READ', 'SUPER_ADMIN_TENANT_WRITE',
    'SUPER_ADMIN_MODULE_MANAGE', 'SUPER_ADMIN_SUBSCRIPTION_READ', 'SUPER_ADMIN_SUBSCRIPTION_MANAGE',
    'SUPER_ADMIN_PROVISIONING_MANAGE', 'SUPER_ADMIN_AUDIT_READ',
    'PLAN_VIEW_INTERNAL', 'PLAN_CREATE', 'PLAN_UPDATE', 'PLAN_PUBLISH',
    'TENANT_VIEW', 'TENANT_CREATE'
)
ON CONFLICT DO NOTHING;

-- Bind Acme tenant admin permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT '00000000-0000-4000-8000-000000000201', p.id FROM permissions p
WHERE p.code IN (
    'USER_VIEW', 'USER_MANAGE', 'ROLE_VIEW', 'ROLE_MANAGE',
    'SUBSCRIPTION_VIEW', 'MODULE_ENABLE', 'EXPENSE_APPROVE', 'EMPLOYEE_VIEW'
)
ON CONFLICT DO NOTHING;

-- Bind Acme tenant user permissions (limited)
INSERT INTO role_permissions (role_id, permission_id)
SELECT '00000000-0000-4000-8000-000000000202', p.id FROM permissions p
WHERE p.code IN ('EXPENSE_APPROVE', 'EMPLOYEE_VIEW')
ON CONFLICT DO NOTHING;

-- ERP users (Keycloak subject = Keycloak user id)
INSERT INTO users (id, tenant_id, email, keycloak_subject, first_name, last_name, status, created_at, updated_at) VALUES
    ('00000000-0000-4000-8000-000000000010', '00000000-0000-4000-8000-000000000001',
     'platform-admin@genex.io', '00000000-0000-4000-8000-000000000010', 'Platform', 'Admin', 'ACTIVE', now(), now()),
    ('00000000-0000-4000-8000-000000000020', '00000000-0000-4000-8000-000000000002',
     'admin@acme.demo', '00000000-0000-4000-8000-000000000020', 'Acme', 'Admin', 'ACTIVE', now(), now()),
    ('00000000-0000-4000-8000-000000000030', '00000000-0000-4000-8000-000000000002',
     'user@acme.demo', '00000000-0000-4000-8000-000000000030', 'Acme', 'User', 'ACTIVE', now(), now())
ON CONFLICT (id) DO UPDATE SET keycloak_subject = EXCLUDED.keycloak_subject;

INSERT INTO user_roles (user_id, role_id) VALUES
    ('00000000-0000-4000-8000-000000000010', '00000000-0000-4000-8000-000000000101'),
    ('00000000-0000-4000-8000-000000000020', '00000000-0000-4000-8000-000000000201'),
    ('00000000-0000-4000-8000-000000000030', '00000000-0000-4000-8000-000000000202')
ON CONFLICT DO NOTHING;

INSERT INTO user_tenant_memberships (id, user_id, tenant_id, status, is_default, created_at, updated_at) VALUES
    (uuid_generate_v4(), '00000000-0000-4000-8000-000000000010', '00000000-0000-4000-8000-000000000001', 'ACTIVE', true, now(), now()),
    (uuid_generate_v4(), '00000000-0000-4000-8000-000000000020', '00000000-0000-4000-8000-000000000002', 'ACTIVE', true, now(), now()),
    (uuid_generate_v4(), '00000000-0000-4000-8000-000000000030', '00000000-0000-4000-8000-000000000002', 'ACTIVE', true, now(), now())
ON CONFLICT (user_id, tenant_id) DO NOTHING;

-- Acme company + module entitlements for demo
INSERT INTO companies (id, tenant_id, code, name, created_at, updated_at) VALUES
    ('00000000-0000-4000-8000-000000000210', '00000000-0000-4000-8000-000000000002', 'MAIN', 'Acme Corporation', now(), now())
ON CONFLICT (tenant_id, code) DO NOTHING;

INSERT INTO tenant_module_entitlements (id, tenant_id, module_code, status, source, created_at, updated_at)
SELECT uuid_generate_v4(), '00000000-0000-4000-8000-000000000002', m.code, 'ENABLED', 'PLAN', now(), now()
FROM (VALUES ('EXPENSES'), ('EMPLOYEES')) AS m(code)
WHERE NOT EXISTS (
    SELECT 1 FROM tenant_module_entitlements t
    WHERE t.tenant_id = '00000000-0000-4000-8000-000000000002' AND t.module_code = m.code
);

SELECT set_config('app.bypass_rls', 'false', true);
