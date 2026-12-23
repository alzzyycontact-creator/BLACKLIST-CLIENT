PRAGMA foreign_keys=ON;
CREATE TABLE users (
 discord_id TEXT PRIMARY KEY,
 username TEXT NOT NULL,
 avatar TEXT,
 membership TEXT NOT NULL DEFAULT 'unknown' CHECK(membership IN ('unknown','member','absent')),
 observed_at INTEGER NOT NULL DEFAULT 0,
 cooldown_until INTEGER NOT NULL DEFAULT 0,
 created_at INTEGER NOT NULL
);
CREATE TABLE sessions (token_hash TEXT PRIMARY KEY, user_id TEXT NOT NULL REFERENCES users(discord_id) ON DELETE CASCADE, expires_at INTEGER NOT NULL);
CREATE INDEX sessions_expiry ON sessions(expires_at);
CREATE TABLE auth_states (state_hash TEXT PRIMARY KEY, expires_at INTEGER NOT NULL);
CREATE TABLE entitlements (user_id TEXT PRIMARY KEY REFERENCES users(discord_id) ON DELETE CASCADE, plan TEXT NOT NULL CHECK(plan='plus'), expires_at INTEGER NOT NULL);
CREATE TABLE releases (
 channel TEXT PRIMARY KEY CHECK(channel IN ('free','plus')), version TEXT NOT NULL,
 object_key TEXT NOT NULL UNIQUE, filename TEXT NOT NULL, sha256 TEXT NOT NULL CHECK(length(sha256)=64),
 size INTEGER NOT NULL CHECK(size>0), published INTEGER NOT NULL DEFAULT 0 CHECK(published IN (0,1))
);
CREATE TABLE download_tickets (token_hash TEXT PRIMARY KEY, user_id TEXT NOT NULL REFERENCES users(discord_id) ON DELETE CASCADE, channel TEXT NOT NULL, expires_at INTEGER NOT NULL);
CREATE INDEX tickets_expiry ON download_tickets(expires_at);
CREATE TABLE membership_events (event_id TEXT PRIMARY KEY, user_id TEXT NOT NULL, kind TEXT NOT NULL CHECK(kind IN ('join','leave')), occurred_at INTEGER NOT NULL, received_at INTEGER NOT NULL, applied INTEGER NOT NULL DEFAULT 0);
CREATE INDEX events_retention ON membership_events(received_at);

CREATE TABLE rate_limits (bucket TEXT PRIMARY KEY, hits INTEGER NOT NULL, expires_at INTEGER NOT NULL);
CREATE INDEX rates_expiry ON rate_limits(expires_at);
