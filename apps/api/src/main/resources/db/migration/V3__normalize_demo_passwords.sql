CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Normalize demo credentials so seeded users can login with password: password
UPDATE users
SET password_hash = crypt('password', gen_salt('bf'))
WHERE email IN (
    'admin@argenti.local',
    'collab@argenti.local',
    'seller@mateando.local',
    'buyer@mateando.local'
);