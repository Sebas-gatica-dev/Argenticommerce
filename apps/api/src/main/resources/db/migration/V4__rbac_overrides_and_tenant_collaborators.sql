CREATE TABLE user_permission_overrides (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    permission_code VARCHAR(120) NOT NULL REFERENCES permissions(code),
    granted BOOLEAN NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, permission_code)
);

CREATE INDEX idx_user_permission_overrides_user_id ON user_permission_overrides(user_id);

INSERT INTO permissions (code)
SELECT 'TENANT:COLLABORATOR:MANAGE'
WHERE NOT EXISTS (
    SELECT 1 FROM permissions WHERE code = 'TENANT:COLLABORATOR:MANAGE'
);

INSERT INTO roles (code)
SELECT 'ROLE_TENANT_COLLABORATOR'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE code = 'ROLE_TENANT_COLLABORATOR'
);

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code = 'TENANT:COLLABORATOR:MANAGE'
WHERE r.code IN ('ROLE_PLATFORM_ADMIN', 'ROLE_TENANT_SELLER')
AND NOT EXISTS (
    SELECT 1
    FROM role_permissions rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
);

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code = 'TENANT:PRODUCT:READ'
WHERE r.code = 'ROLE_TENANT_COLLABORATOR'
AND NOT EXISTS (
    SELECT 1
    FROM role_permissions rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
);

INSERT INTO users (id, email, password_hash, display_name, scope, tenant_id, enabled)
SELECT
    'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
    'collab@mateando.local',
    crypt('password', gen_salt('bf')),
    'Mateando Collaborator',
    'TENANT',
    '11111111-1111-1111-1111-111111111111',
    TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'collab@mateando.local'
);

INSERT INTO user_roles (user_id, role_id)
SELECT 'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee', r.id
FROM roles r
WHERE r.code = 'ROLE_TENANT_COLLABORATOR'
AND NOT EXISTS (
    SELECT 1
    FROM user_roles ur
    WHERE ur.user_id = 'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee'
    AND ur.role_id = r.id
);
