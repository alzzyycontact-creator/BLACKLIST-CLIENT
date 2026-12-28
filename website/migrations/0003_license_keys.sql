-- License keys for the loader flow: the buyer enters the key in the loader,
-- the loader validates it here (binding it to one HWID) and then fetches the
-- client payload. Only SHA-256 hashes of keys are stored for validation.
-- `key_plain` exists solely so a just-purchased key can be shown once on the
-- delivery page (lookup by Paddle transaction id); it is wiped immediately
-- after delivery and also by the scheduled cleanup after 7 days.
CREATE TABLE IF NOT EXISTS license_keys (
  key_hash TEXT PRIMARY KEY,
  plan TEXT NOT NULL CHECK (plan IN ('7d', '30d', 'lifetime')),
  days INTEGER NOT NULL DEFAULT 0,
  status TEXT NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'revoked')),
  hwid TEXT,
  discord_id TEXT,
  paddle_txn TEXT,
  key_plain TEXT,
  delivered_at INTEGER,
  created_at INTEGER NOT NULL,
  expires_at INTEGER,
  last_seen_at INTEGER
);
CREATE INDEX IF NOT EXISTS license_keys_txn_idx ON license_keys(paddle_txn);
CREATE INDEX IF NOT EXISTS license_keys_status_idx ON license_keys(status);
