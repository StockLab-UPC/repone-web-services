-- Sample data for local environments. Password of both users: Repone2026!
INSERT INTO users (id, email, password_hash, full_name, active) VALUES
    ('00000000-0000-4000-8000-000000000001', 'rosa.quispe@repone.pe',
     '$2y$10$J.1joa5sGTYEwUWEid62OOKLJ/MZ3tE6ITHl.HE1x8K19CZeMmdU.', 'Rosa Quispe', TRUE),
    ('00000000-0000-4000-8000-000000000002', 'jorge.huaman@repone.pe',
     '$2y$10$J.1joa5sGTYEwUWEid62OOKLJ/MZ3tE6ITHl.HE1x8K19CZeMmdU.', 'Jorge Huamán', TRUE);

INSERT INTO stores (id, name, zone, owner_user_id) VALUES
    ('00000000-0000-4000-8000-000000000101', 'Bodega Rosa', 'San Juan de Lurigancho',
     '00000000-0000-4000-8000-000000000001'),
    ('00000000-0000-4000-8000-000000000102', 'Minimarket Don Jorge', 'Comas',
     '00000000-0000-4000-8000-000000000002');

INSERT INTO memberships (user_id, store_id, role) VALUES
    ('00000000-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000101', 'OWNER'),
    ('00000000-0000-4000-8000-000000000002', '00000000-0000-4000-8000-000000000102', 'OWNER');
