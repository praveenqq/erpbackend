-- Backfill plan versions and subscription plan_version_id for existing rows

UPDATE plans SET status = 'ACTIVE', visibility = 'PUBLIC', is_public = TRUE
WHERE status IS NULL OR status = 'DRAFT';

INSERT INTO plan_versions (id, plan_id, version, code, name, billing_cycle, price_amount, currency, status, active, created_at, updated_at)
SELECT uuid_generate_v4(), p.id, COALESCE(p.current_version, 1), p.code, p.name,
       COALESCE(p.billing_cycle, 'MONTHLY'), COALESCE(p.price_amount, 0), COALESCE(p.currency, 'USD'),
       'ACTIVE', TRUE, p.created_at, p.updated_at
FROM plans p
WHERE NOT EXISTS (
    SELECT 1 FROM plan_versions pv WHERE pv.plan_id = p.id AND pv.version = COALESCE(p.current_version, 1)
);

UPDATE subscriptions s
SET plan_version_id = pv.id
FROM plan_versions pv
WHERE s.plan_version_id IS NULL
  AND pv.plan_id = s.plan_id
  AND pv.version = COALESCE(s.plan_version, 1);

-- Seed module entitlements from legacy plan_features where present
INSERT INTO plan_module_entitlements (plan_version_id, module_code, status, is_included)
SELECT pv.id, pf.feature_code, 'INCLUDED', pf.enabled
FROM plan_features pf
JOIN plan_versions pv ON pv.plan_id = pf.plan_id AND pv.version = 1
WHERE pf.enabled = TRUE
ON CONFLICT (plan_version_id, module_code) DO NOTHING;
