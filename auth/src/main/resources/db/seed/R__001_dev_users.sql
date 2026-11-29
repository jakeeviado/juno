-- DEV ONLY. Loaded by the dev profile (see application-dev.yml); never part of the default migrations.
-- Password for both users: juno-dev-pass
-- The ids match the owners of the seeded wallets in core (R__001_insert_dummy_users.sql).
INSERT INTO users (id, username, password_hash, role) VALUES
    ('11111111-1111-1111-1111-111111111111', 'alice', '$2a$10$Kw76/CfeeYb32sPv9NqYce/MHLaMsa5YXNuG.toS2rJ5Vfei1axLW', 'USER'),
    ('22222222-2222-2222-2222-222222222222', 'bob',   '$2a$10$.pGDWlaxjNjObWNqrFUXsuDWpnhx9avsDTnYEGwJrJRNI0TdY/sn2', 'USER')
ON CONFLICT (id) DO NOTHING;
