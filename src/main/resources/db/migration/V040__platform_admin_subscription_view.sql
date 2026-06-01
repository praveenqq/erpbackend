INSERT INTO role_permissions (role_id, permission_id)
SELECT '00000000-0000-4000-8000-000000000101', p.id
FROM permissions p
WHERE p.code = 'SUBSCRIPTION_VIEW'
  AND NOT EXISTS (
    SELECT 1 FROM role_permissions rp
    WHERE rp.role_id = '00000000-0000-4000-8000-000000000101'
      AND rp.permission_id = p.id
  );
