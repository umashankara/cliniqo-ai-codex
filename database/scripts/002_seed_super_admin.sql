-- Default development/platform admin.
-- Password: Admin@123
-- Change this password immediately in any shared or production environment.

INSERT INTO users (id, clinic_id, email, password_hash, full_name, role, active, created_at, updated_at, created_by)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    NULL,
    'admin@cliniqo.local',
    '$2a$10$9USNkoUWSClC2u0bR6iMNuvaRwPZWedfz.Hl6ydlqtLRnDVKND.ra',
    'Cliniqo Super Admin',
    'SUPER_ADMIN',
    TRUE,
    NOW(),
    NOW(),
    'system'
)
ON CONFLICT (email) DO NOTHING;
