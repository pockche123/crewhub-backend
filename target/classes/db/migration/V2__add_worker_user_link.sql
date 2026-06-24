ALTER TABLE workers ADD COLUMN user_id UUID REFERENCES users(id);
CREATE UNIQUE INDEX idx_workers_user ON workers(user_id) WHERE user_id IS NOT NULL;
