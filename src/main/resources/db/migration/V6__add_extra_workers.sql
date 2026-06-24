-- Worker 3 user account
INSERT INTO users (id, agency_id, email, password_hash, name, role, status, created_at) VALUES
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '11111111-1111-1111-1111-111111111111', 'mike@test.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Mike Taylor', 'WORKER', 'ACTIVE', NOW())
ON CONFLICT (email) DO NOTHING;

-- Worker 4 user account
INSERT INTO users (id, agency_id, email, password_hash, name, role, status, created_at) VALUES
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '11111111-1111-1111-1111-111111111111', 'jess@test.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Jess Williams', 'WORKER', 'ACTIVE', NOW())
ON CONFLICT (email) DO NOTHING;

-- Worker 5 user account
INSERT INTO users (id, agency_id, email, password_hash, name, role, status, created_at) VALUES
('cccccccc-cccc-cccc-cccc-cccccccccccc', '11111111-1111-1111-1111-111111111111', 'tom@test.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Tom Brown', 'WORKER', 'ACTIVE', NOW())
ON CONFLICT (email) DO NOTHING;

-- Worker 3 profile
INSERT INTO workers (id, agency_id, user_id, name, email, phone, skills, status, created_at) VALUES
('aaaaaaaa-1111-1111-1111-aaaaaaaaaaaa', '11111111-1111-1111-1111-111111111111', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
 'Mike Taylor', 'mike@test.com', '07700900004', ARRAY['warehouse', 'forklift'], 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

-- Worker 4 profile
INSERT INTO workers (id, agency_id, user_id, name, email, phone, skills, status, created_at) VALUES
('bbbbbbbb-1111-1111-1111-bbbbbbbbbbbb', '11111111-1111-1111-1111-111111111111', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
 'Jess Williams', 'jess@test.com', '07700900005', ARRAY['deep_clean', 'dbs_check'], 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

-- Worker 5 profile
INSERT INTO workers (id, agency_id, user_id, name, email, phone, skills, status, created_at) VALUES
('cccccccc-1111-1111-1111-cccccccccccc', '11111111-1111-1111-1111-111111111111', 'cccccccc-cccc-cccc-cccc-cccccccccccc',
 'Tom Brown', 'tom@test.com', '07700900006', ARRAY['warehouse', 'events'], 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;
