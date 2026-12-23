-- Paddle webhook bookkeeping. One row per provider event: the primary key
-- makes redeliveries idempotent, `applied` marks events whose entitlement
-- change has been fully processed, and `provider_tx` links a refund or
-- chargeback adjustment back to the original transaction (and its user).
CREATE TABLE IF NOT EXISTS payment_events (
  event_id TEXT PRIMARY KEY,
  provider TEXT NOT NULL,
  user_id TEXT,
  event_type TEXT NOT NULL,
  provider_tx TEXT,
  applied INTEGER NOT NULL DEFAULT 0,
  received_at INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS payment_events_tx_idx
  ON payment_events(provider_tx);
CREATE INDEX IF NOT EXISTS payment_events_received_idx
  ON payment_events(received_at);
