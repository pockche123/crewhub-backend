-- Additional clients
INSERT INTO clients (id, agency_id, name, company, email, phone, status, created_at) VALUES
('88888888-8888-8888-8888-888888888888', '11111111-1111-1111-1111-111111111111',
 'James Wilson', 'Wilson Properties', 'james@wilsonprops.com', '07700900010', 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO clients (id, agency_id, name, company, email, phone, status, created_at) VALUES
('99999999-9999-9999-9999-999999999999', '11111111-1111-1111-1111-111111111111',
 'Emma Thompson', 'Fresh Start Hotels', 'emma@freshstart.com', '07700900011', 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO clients (id, agency_id, name, company, email, phone, status, created_at) VALUES
('aaaaaaaa-2222-2222-2222-aaaaaaaaaaaa', '11111111-1111-1111-1111-111111111111',
 'David Chen', 'QuickMove Logistics', 'david@quickmove.co.uk', '07700900012', 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;
