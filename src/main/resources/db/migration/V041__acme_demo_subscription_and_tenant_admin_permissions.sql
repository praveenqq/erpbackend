-- Demo Acme tenant: active subscription, setup progress, and org-admin permissions.

SELECT set_config('app.bypass_rls', 'true', true);

INSERT INTO permissions (id, code, description, created_at, updated_at) VALUES
    (uuid_generate_v4(), 'TENANT_UPDATE', 'Update tenant organization profile and setup', now(), now())
ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT '00000000-0000-4000-8000-000000000201', p.id
FROM permissions p
WHERE p.code IN ('TENANT_VIEW', 'TENANT_UPDATE')
ON CONFLICT DO NOTHING;

INSERT INTO plans (
    id, code, name, description, visibility, status, plan_type,
    is_public, is_custom, trial_days, current_version,
    billing_cycle, price_amount, currency, created_at, updated_at
) VALUES (
    '00000000-0000-4000-8000-000000000301',
    'ACME_BUSINESS',
    'Acme Business',
    'Demo business plan for Acme Corporation',
    'PUBLIC',
    'PUBLISHED',
    'STANDARD',
    true,
    false,
    14,
    1,
    'MONTHLY',
    99.0000,
    'USD',
    now(),
    now()
) ON CONFLICT (code) DO NOTHING;

INSERT INTO plan_versions (
    id, plan_id, version, code, name, billing_cycle, price_amount, currency,
    included_modules, limits_json, active, status, effective_from, created_at, updated_at
) VALUES (
    '00000000-0000-4000-8000-000000000302',
    '00000000-0000-4000-8000-000000000301',
    1,
    'ACME_BUSINESS',
    'Acme Business v1',
    'MONTHLY',
    99.0000,
    'USD',
    '["EXPENSES","EMPLOYEES"]'::jsonb,
    '{}'::jsonb,
    true,
    'PUBLISHED',
    now(),
    now(),
    now()
) ON CONFLICT (plan_id, version) DO NOTHING;

INSERT INTO plan_module_entitlements (id, plan_version_id, module_code, status, is_included, created_at, updated_at)
SELECT uuid_generate_v4(), '00000000-0000-4000-8000-000000000302', m.code, 'INCLUDED', true, now(), now()
FROM (VALUES ('EXPENSES'), ('EMPLOYEES')) AS m(code)
WHERE NOT EXISTS (
    SELECT 1 FROM plan_module_entitlements e
    WHERE e.plan_version_id = '00000000-0000-4000-8000-000000000302'
      AND e.module_code = m.code
);

INSERT INTO subscriptions (
    id, tenant_id, plan_id, plan_version_id, status, billing_cycle,
    starts_at, ends_at, current_period_start, current_period_end,
    trial_start, trial_end, cancel_at_period_end, plan_version,
    currency, payment_provider, plan_code, plan_name, price_amount,
    included_modules_snapshot, limits_snapshot, metadata,
    is_current, auto_renewal_enabled, created_at, updated_at, version
)
SELECT
    '00000000-0000-4000-8000-000000000303',
    '00000000-0000-4000-8000-000000000002',
    '00000000-0000-4000-8000-000000000301',
    '00000000-0000-4000-8000-000000000302',
    'ACTIVE',
    'MONTHLY',
    now(),
    now() + interval '1 year',
    now(),
    now() + interval '1 month',
    null,
    null,
    false,
    1,
    'USD',
    'MANUAL',
    'ACME_BUSINESS',
    'Acme Business',
    99.0000,
    '["EXPENSES","EMPLOYEES"]'::jsonb,
    '{}'::jsonb,
    '{}'::jsonb,
    true,
    true,
    now(),
    now(),
    0
WHERE NOT EXISTS (
    SELECT 1 FROM subscriptions s
    WHERE s.tenant_id = '00000000-0000-4000-8000-000000000002'
      AND s.is_current = true
);

INSERT INTO tenant_setup_progress (
    id, tenant_id, setup_progress_percent,
    completed_steps_json, pending_steps_json, blocking_steps_json,
    created_at, updated_at
) VALUES (
    '00000000-0000-4000-8000-000000000304',
    '00000000-0000-4000-8000-000000000002',
    100,
    '["COMPANY_PROFILE","BRANCHES","DEPARTMENTS","DESIGNATIONS","COST_CENTRES","APPROVAL_HIERARCHY","EMPLOYEE_IMPORT"]'::jsonb,
    '[]'::jsonb,
    '[]'::jsonb,
    now(),
    now()
) ON CONFLICT (tenant_id) DO UPDATE SET
    setup_progress_percent = EXCLUDED.setup_progress_percent,
    completed_steps_json = EXCLUDED.completed_steps_json,
    pending_steps_json = EXCLUDED.pending_steps_json,
    blocking_steps_json = EXCLUDED.blocking_steps_json,
    updated_at = now();

INSERT INTO user_company_memberships (id, user_id, tenant_id, company_id, status, is_default, created_at, updated_at)
SELECT uuid_generate_v4(), u.id, u.tenant_id, '00000000-0000-4000-8000-000000000210', 'ACTIVE', true, now(), now()
FROM users u
WHERE u.tenant_id = '00000000-0000-4000-8000-000000000002'
  AND NOT EXISTS (
      SELECT 1 FROM user_company_memberships m
      WHERE m.user_id = u.id
        AND m.tenant_id = u.tenant_id
        AND m.company_id = '00000000-0000-4000-8000-000000000210'
  );

SELECT set_config('app.bypass_rls', 'false', true);
