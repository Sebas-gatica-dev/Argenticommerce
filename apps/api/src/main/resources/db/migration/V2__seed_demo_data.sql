INSERT INTO tenants (id, slug, name, selected_template, subscription_status, active)
VALUES ('11111111-1111-1111-1111-111111111111', 'mateando', 'Mateando Store', 'TEMPLATE_A', 'TRIAL', TRUE);

INSERT INTO permissions (code) VALUES
('TENANT:PRODUCT:READ'),
('TENANT:PRODUCT:WRITE'),
('TENANT:DESIGN:EDIT'),
('TENANT:PRICING:BULK'),
('TENANT:FEATURE_FLAGS:WRITE'),
('TENANT:INVENTORY:QR'),
('TENANT:ARCA:INVOICE'),
('PLATFORM:TENANT:READ'),
('PLATFORM:TENANT:WRITE'),
('PLATFORM:COLLABORATOR:WRITE'),
('PLATFORM:BREAK_GLASS:USE'),
('PLATFORM:IMPERSONATE'),
('PLATFORM:SUBSCRIPTION:WRITE');

INSERT INTO roles (code) VALUES
('ROLE_PLATFORM_ADMIN'),
('ROLE_PLATFORM_COLLABORATOR'),
('ROLE_TENANT_SELLER'),
('ROLE_TENANT_BUYER');

-- PLATFORM ADMIN = all permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.code = 'ROLE_PLATFORM_ADMIN';

-- PLATFORM COLLABORATOR = read-only + controlled ops
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('PLATFORM:TENANT:READ', 'PLATFORM:SUBSCRIPTION:WRITE')
WHERE r.code = 'ROLE_PLATFORM_COLLABORATOR';

-- TENANT SELLER = tenant management
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN (
    'TENANT:PRODUCT:READ',
    'TENANT:PRODUCT:WRITE',
    'TENANT:DESIGN:EDIT',
    'TENANT:PRICING:BULK',
    'TENANT:FEATURE_FLAGS:WRITE',
    'TENANT:INVENTORY:QR',
    'TENANT:ARCA:INVOICE'
)
WHERE r.code = 'ROLE_TENANT_SELLER';

-- TENANT BUYER = catalog read
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('TENANT:PRODUCT:READ')
WHERE r.code = 'ROLE_TENANT_BUYER';

INSERT INTO users (id, email, password_hash, display_name, scope, tenant_id, enabled)
VALUES
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'admin@argenti.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Platform Admin', 'PLATFORM', NULL, TRUE),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'collab@argenti.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Platform Collaborator', 'PLATFORM', NULL, TRUE),
('cccccccc-cccc-cccc-cccc-cccccccccccc', 'seller@mateando.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Mateando Owner', 'TENANT', '11111111-1111-1111-1111-111111111111', TRUE),
('dddddddd-dddd-dddd-dddd-dddddddddddd', 'buyer@mateando.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Mateando Buyer', 'TENANT', '11111111-1111-1111-1111-111111111111', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', id FROM roles WHERE code = 'ROLE_PLATFORM_ADMIN';
INSERT INTO user_roles (user_id, role_id)
SELECT 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', id FROM roles WHERE code = 'ROLE_PLATFORM_COLLABORATOR';
INSERT INTO user_roles (user_id, role_id)
SELECT 'cccccccc-cccc-cccc-cccc-cccccccccccc', id FROM roles WHERE code = 'ROLE_TENANT_SELLER';
INSERT INTO user_roles (user_id, role_id)
SELECT 'dddddddd-dddd-dddd-dddd-dddddddddddd', id FROM roles WHERE code = 'ROLE_TENANT_BUYER';

INSERT INTO products (id, tenant_id, name, description, base_price, current_price, stock, visible, category, tags_csv, image_urls_csv)
VALUES
('20000000-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'Mate Clasico', 'Yerba premium 500g', 4200, 4200, 35, TRUE, 'Yerba', 'yerba,clasico', 'https://picsum.photos/seed/mate1/800/600'),
('20000000-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'Bombilla Acero', 'Bombilla acero inoxidable', 3800, 3800, 50, TRUE, 'Accesorios', 'bombilla,acero', 'https://picsum.photos/seed/mate2/800/600'),
('20000000-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'Termo 1L', 'Termo doble capa 1L', 21000, 21000, 20, TRUE, 'Termos', 'termo,acero', 'https://picsum.photos/seed/mate3/800/600');

INSERT INTO store_pages (id, tenant_id, slug, template_code, layout_json)
VALUES (
    '30000000-0000-0000-0000-000000000001',
    '11111111-1111-1111-1111-111111111111',
    'home',
    'TEMPLATE_A',
    '{"sections":[{"type":"hero","order":1,"config":{"title":"Mateando","subtitle":"Tienda demo","cta":"Comprar"}},{"type":"productGrid","order":2,"config":{"title":"Productos","limit":12}},{"type":"banner","order":3,"config":{"text":"Paga seguro con Mercado Pago"}}]}'
);

INSERT INTO subscription_plans (id, code, name, amount, interval_type, mp_plan_id)
VALUES ('40000000-0000-0000-0000-000000000001', 'starter', 'Plan Starter', 14990, 'monthly', 'mock_plan_starter');

INSERT INTO tenant_subscriptions (id, tenant_id, plan_id, status, mp_subscription_id, current_period_end)
VALUES (
    '50000000-0000-0000-0000-000000000001',
    '11111111-1111-1111-1111-111111111111',
    '40000000-0000-0000-0000-000000000001',
    'TRIAL',
    'mock_sub_001',
    NOW() + INTERVAL '30 days'
);

INSERT INTO feature_flags (tenant_id, flag_key, enabled) VALUES
('11111111-1111-1111-1111-111111111111', 'inventory.qr', TRUE),
('11111111-1111-1111-1111-111111111111', 'arca.invoicing', FALSE),
('11111111-1111-1111-1111-111111111111', 'marketplace.oauth', FALSE),
('11111111-1111-1111-1111-111111111111', 'ab_testing.sections', FALSE),
('11111111-1111-1111-1111-111111111111', 'seo.automation', FALSE),
('11111111-1111-1111-1111-111111111111', 'cart.recovery', FALSE),
('11111111-1111-1111-1111-111111111111', 'whatsapp.notifications', FALSE),
('11111111-1111-1111-1111-111111111111', 'cohort.analytics', FALSE);

INSERT INTO inventory_items (id, tenant_id, sku, qr_code, status)
VALUES
('60000000-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'SKU-MATE-001', 'INV:11111111-1111-1111-1111-111111111111:sample-1', 'AVAILABLE');
