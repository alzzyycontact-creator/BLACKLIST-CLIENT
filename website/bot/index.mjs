// Optional standalone gateway bridge. If an existing bot is available, integrate
// this event contract instead of starting a second bot instance.
import { Client, GatewayIntentBits, Events } from "discord.js";
import { createHmac, randomUUID } from "node:crypto";
import { DatabaseSync } from "node:sqlite";
import { mkdirSync } from "node:fs";
import { dirname } from "node:path";
const {
  DISCORD_BOT_TOKEN,
  DISCORD_GUILD_ID,
  BLACKLIST_ORIGIN,
  BOT_EVENT_SECRET,
} = process.env;
if (
  !DISCORD_BOT_TOKEN ||
  !/^\d{16,22}$/.test(DISCORD_GUILD_ID || "") ||
  !BOT_EVENT_SECRET ||
  BOT_EVENT_SECRET.length < 32 ||
  !BLACKLIST_ORIGIN
)
  throw Error("Configure the bot environment before starting.");
const origin = new URL(BLACKLIST_ORIGIN);
if (origin.protocol !== "https:" || origin.origin !== BLACKLIST_ORIGIN)
  throw Error("BLACKLIST_ORIGIN must be a bare HTTPS origin.");
const path = process.env.OUTBOX_PATH || "./data/outbox.sqlite";
mkdirSync(dirname(path), { recursive: true, mode: 0o700 });
const db = new DatabaseSync(path);
db.exec(
  "PRAGMA journal_mode=WAL; CREATE TABLE IF NOT EXISTS outbox(id TEXT PRIMARY KEY, body TEXT NOT NULL, created_at INTEGER NOT NULL, attempts INTEGER NOT NULL DEFAULT 0, next_attempt INTEGER NOT NULL DEFAULT 0);",
);
const client = new Client({
  intents: [GatewayIntentBits.Guilds, GatewayIntentBits.GuildMembers],
});
function enqueue(member, kind) {
  if (member.guild.id !== DISCORD_GUILD_ID) return;
  const now = Date.now(),
    eventId = randomUUID();
  // Discord dispatch has no authoritative departure timestamp: record gateway receipt.
  const body = JSON.stringify({
    eventId,
    userId: member.id,
    guildId: member.guild.id,
    kind,
    occurredAt: now,
  });
  db.prepare("INSERT INTO outbox(id,body,created_at) VALUES (?,?,?)").run(
    eventId,
    body,
    now,
  );
  void flush();
}
let flushing = false;
async function flush() {
  if (flushing) return;
  flushing = true;
  try {
    for (const row of db
      .prepare(
        "SELECT * FROM outbox WHERE next_attempt<=? ORDER BY created_at LIMIT 20",
      )
      .all(Date.now())) {
      if (Date.now() - row.created_at > 86400000) {
        console.error(
          "Membership delivery older than 24h: operator reconciliation required.",
        );
        continue;
      }
      const timestamp = String(Date.now()),
        signature = createHmac("sha256", BOT_EVENT_SECRET)
          .update(`${timestamp}.${row.body}`)
          .digest("hex");
      try {
        const response = await fetch(
          `${BLACKLIST_ORIGIN}/api/internal/membership-event`,
          {
            method: "POST",
            redirect: "manual",
            signal: AbortSignal.timeout(10000),
            headers: {
              "Content-Type": "application/json",
              "X-BL-Timestamp": timestamp,
              "X-BL-Signature": signature,
            },
            body: row.body,
          },
        );
        await response.body?.cancel();
        if (!response.ok) throw Error(`Delivery status ${response.status}`);
        db.prepare("DELETE FROM outbox WHERE id=?").run(row.id);
      } catch {
        const delay = Math.min(300000, 1000 * 2 ** Math.min(8, row.attempts));
        db.prepare(
          "UPDATE outbox SET attempts=attempts+1,next_attempt=? WHERE id=?",
        ).run(Date.now() + delay, row.id);
        console.error(
          "Membership delivery failed; queued for retry. Check bridge health.",
        );
      }
    }
  } finally {
    flushing = false;
  }
}
client.on(Events.GuildMemberRemove, (m) => enqueue(m, "leave"));
client.on(Events.GuildMemberAdd, (m) => enqueue(m, "join"));
client.on(Events.ClientReady, () => {
  console.log("Membership bridge ready.");
  void flush();
});
client.on(Events.ShardDisconnect, () =>
  console.error(
    "Gateway disconnected: membership-event coverage is interrupted.",
  ),
);
client.on(Events.Error, () =>
  console.error("Discord client error: check host and configuration."),
);
setInterval(() => void flush(), 5000);
await client.login(DISCORD_BOT_TOKEN);
