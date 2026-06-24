-- Dev seed data (only runs with spring.sql.init.mode=always)

-- Agency
INSERT INTO agencies (id, name, email, phone, created_at) VALUES
('11111111-1111-1111-1111-111111111111', 'CleanCrew Ltd', 'admin@cleancrew.com', '07700900000', NOW())
ON CONFLICT (email) DO NOTHING;

-- Admin user (password: password123)
INSERT INTO users (id, agency_id, email, password_hash, name, role, status, created_at) VALUES
('22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', 'john@cleancrew.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John Smith', 'OWNER', 'ACTIVE', NOW())
ON CONFLICT (email) DO NOTHING;

-- Worker 1 user account
INSERT INTO users (id, agency_id, email, password_hash, name, role, status, created_at) VALUES
('33333333-3333-3333-3333-333333333333', '11111111-1111-1111-1111-111111111111', 'dave@test.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Dave Johnson', 'WORKER', 'ACTIVE', NOW())
ON CONFLICT (email) DO NOTHING;

-- Worker 2 user account
INSERT INTO users (id, agency_id, email, password_hash, name, role, status, created_at) VALUES
('44444444-4444-4444-4444-444444444444', '11111111-1111-1111-1111-111111111111', 'sarahw@test.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Sarah Smith', 'WORKER', 'ACTIVE', NOW())
ON CONFLICT (email) DO NOTHING;

-- Worker 1 profile
INSERT INTO workers (id, agency_id, user_id, name, email, phone, skills, status, created_at) VALUES
('55555555-5555-5555-5555-555555555555', '11111111-1111-1111-1111-111111111111', '33333333-3333-3333-3333-333333333333',
 'Dave Johnson', 'dave@test.com', '07700900001', ARRAY['deep_clean', 'dbs_check'], 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

-- Worker 2 profile
INSERT INTO workers (id, agency_id, user_id, name, email, phone, skills, status, created_at) VALUES
('66666666-6666-6666-6666-666666666666', '11111111-1111-1111-1111-111111111111', '44444444-4444-4444-4444-444444444444',
 'Sarah Smith', 'sarahw@test.com', '07700900002', ARRAY['deep_clean', 'warehouse'], 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

-- Client
INSERT INTO clients (id, agency_id, name, company, email, phone, status, created_at) VALUES
('77777777-7777-7777-7777-777777777777', '11111111-1111-1111-1111-111111111111',
 'Sarah Connor', 'Connor Corp', 'sarah@connor.com', '07700900003', 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;
