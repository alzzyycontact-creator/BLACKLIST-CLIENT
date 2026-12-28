import { env, applyD1Migrations, fetchMock } from "cloudflare:test";
import { beforeAll, beforeEach, afterEach, describe, it, expect } from "vitest";
import worker, { hash, signEvent, type Env } from "../worker";
const e = env as unknown as Env & { TEST_MIGRATIONS: D1Migration[] };
const uid = "123456789012345678",
  origin = "https://blacklist.test",
  rawSession = "a".repeat(64);
const guildRoute = `/api/v10/guilds/${e.DISCORD_GUILD_ID}/members/${uid}`;
function req(path: string, method = "GET", data?: unknown, session = true) {
  return new Request(origin + path, {
    method,
    headers: {
      Origin: origin,
      ...(session ? { Cookie: `__Host-bl_session=${rawSession}` } : {}),
      ...(data ? { "Content-Type": "application/json" } : {}),
    },
    body: data ? JSON.stringify(data) : undefined,
  });
}
const run = (request: Request) => worker.fetch(request, e);
const data = async (response: Response) => (await response.json()) as any;
async function user(membership = "member", cooldown = 0) {
  await e.DB.prepare(
    "INSERT INTO users(discord_id,username,membership,cooldown_until,created_at) VALUES (?,?,?,?,?)",
  )
    .bind(uid, "tester", membership, cooldown, Date.now())
    .run();
  await e.DB.prepare("INSERT INTO sessions VALUES (?,?,?)")
    .bind(await hash(rawSession), uid, Date.now() + 600_000)
    .run();
}
function discord(status = 200, body: unknown = { user: { id: uid } }) {
  fetchMock
    .get("https://discord.com")
    .intercept({ path: guildRoute })
    .reply(status, body);
}
async function release(channel = "free") {
  const contents = new TextEncoder().encode("test-jar-fixture"),
    digest = await hash("test-jar-fixture");
  await e.DOWNLOADS.put(`sha256/${digest}.jar`, contents, {
    customMetadata: { sha256: digest },
  });
  await e.DB.prepare("INSERT INTO releases VALUES (?,?,?,?,?,?,1)")
    .bind(
      channel,
      "test",
      `sha256/${digest}.jar`,
      `BlackList-${channel}.jar`,
      digest,
      contents.length,
    )
    .run();
}
async function signed(
  kind: string,
  time = Date.now(),
  eventId = "event-12345678",
) {
  const raw = JSON.stringify({
    eventId,
    userId: uid,
    guildId: e.DISCORD_GUILD_ID,
    kind,
    occurredAt: time,
  });
  const stamp = String(Date.now());
  return new Request(origin + "/api/internal/membership-event", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "X-BL-Timestamp": stamp,
      "X-BL-Signature": await signEvent(e.BOT_EVENT_SECRET!, stamp, raw),
    },
    body: raw,
  });
}
beforeAll(async () => {
  await applyD1Migrations(e.DB, e.TEST_MIGRATIONS);
  fetchMock.activate();
  fetchMock.disableNetConnect();
});
beforeEach(async () => {
  await e.DB.exec(
    "DELETE FROM download_tickets; DELETE FROM sessions; DELETE FROM entitlements; DELETE FROM membership_events; DELETE FROM payment_events; DELETE FROM license_keys; DELETE FROM users; DELETE FROM releases; DELETE FROM auth_states; DELETE FROM rate_limits;",
  );
});
afterEach(() => {
  fetchMock.assertNoPendingInterceptors();
});
describe("account and OAuth boundaries", () => {
  it("returns a logged-out account, private headers, and no SPA fallback for API", async () => {
    const r = await run(req("/api/me"));
    expect(await data(r)).toEqual({ user: null });
    expect(r.headers.get("cache-control")).toContain("no-store");
    expect((await run(req("/api/missing"))).status).toBe(404);
  });
  it("reports unconfigured OAuth honestly", async () => {
    const r = await worker.fetch(req("/api/auth/discord"), {
      ...e,
      DISCORD_CLIENT_SECRET: "",
    });
    expect(r.status).toBe(503);
    expect((await data(r)).error).toBe("discord_not_configured");
  });
  it("requests identify only and sets secure state cookie", async () => {
    const r = await run(req("/api/auth/discord"));
    expect(r.status).toBe(302);
    const location = new URL(r.headers.get("location")!);
    expect(location.searchParams.get("scope")).toBe("identify");
    expect(location.searchParams.get("redirect_uri")).toBe(
      origin + "/api/auth/discord/callback",
    );
    expect(r.headers.get("set-cookie")).toContain(
      "HttpOnly; Secure; SameSite=Lax",
    );
  });
  it("rejects missing or mismatched OAuth state", async () => {
    const r = await run(
      req("/api/auth/discord/callback?code=fake&state=" + "b".repeat(64)),
    );
    expect(r.status).toBe(400);
  });
  it("completes OAuth once, stores hashed session but not OAuth access token", async () => {
    const start = await run(req("/api/auth/discord"));
    const state = new URL(start.headers.get("location")!).searchParams.get(
      "state",
    )!;
    fetchMock
      .get("https://discord.com")
      .intercept({ path: "/api/oauth2/token", method: "POST" })
      .reply(200, { access_token: "sensitive-test-access-token" });
    fetchMock
      .get("https://discord.com")
      .intercept({ path: "/api/v10/users/@me" })
      .reply(200, { id: uid, username: "tester", avatar: null });
    const request = () =>
      new Request(
        origin + `/api/auth/discord/callback?code=code&state=${state}`,
        { headers: { Cookie: `__Host-bl_oauth=${state}` } },
      );
    const r = await run(request());
    expect(r.status).toBe(302);
    expect(r.headers.get("location")).toBe(origin + "/?panel=1");
    const cookie = r.headers.get("set-cookie")!;
    expect(cookie).not.toContain("sensitive-test");
    const raw = /__Host-bl_session=([a-f0-9]{64})/.exec(cookie)![1];
    expect(
      await e.DB.prepare("SELECT token_hash FROM sessions").first(),
    ).toEqual({ token_hash: await hash(raw) });
    expect((await run(request())).status).toBe(400);
  });
  it("blocks cross-origin POST and unauthenticated downloads", async () => {
    await user();
    const r = await run(
      new Request(origin + "/api/logout", {
        method: "POST",
        headers: { Origin: "https://evil.test" },
      }),
    );
    expect(r.status).toBe(403);
    expect(
      (
        await run(
          req("/api/downloads/authorize", "POST", { channel: "free" }, false),
        )
      ).status,
    ).toBe(401);
  });
  it("logs out and invalidates server session", async () => {
    await user();
    expect((await run(req("/api/logout", "POST"))).status).toBe(200);
    expect(await data(await run(req("/api/me")))).toEqual({ user: null });
  });
  it("offers checkout only when Paddle is configured", async () => {
    await user();
    expect((await data(await run(req("/api/catalog")))).checkoutEnabled).toBe(
      true,
    );
    fetchMock
      .get("https://api.paddle.com")
      .intercept({ path: "/transactions", method: "POST" })
      .reply(201, { data: { checkout_url: "https://buy.paddle.com/test" } });
    const r = await run(req("/api/checkout", "POST"));
    expect(r.status).toBe(200);
    expect((await data(r)).checkoutUrl).toBe("https://buy.paddle.com/test");
    const off = {
      ...e,
      PADDLE_PRICE_ID: undefined,
      PADDLE_PRICE_7D: undefined,
      PADDLE_PRICE_LIFETIME: undefined,
    } as unknown as Env;
    expect((await worker.fetch(req("/api/checkout", "POST"), off)).status).toBe(
      503,
    );
    expect(
      (await data(await worker.fetch(req("/api/catalog"), off)))
        .checkoutEnabled,
    ).toBe(false);
  });
});
describe("membership and penalties", () => {
  it("starts seven days on confirmed departure", async () => {
    await user();
    discord(404, { code: 10007 });
    const before = Date.now();
    expect((await run(req("/api/membership/refresh", "POST"))).status).toBe(
      200,
    );
    const u = await e.DB.prepare("SELECT * FROM users").first<any>();
    expect(u.membership).toBe("absent");
    expect(u.cooldown_until).toBeGreaterThanOrEqual(before + 7 * 86400000);
  });
  it.each([403, 429, 500, 404])(
    "does not penalize an unconfirmed Discord failure %s",
    async (status) => {
      await user();
      discord(status, { code: 50001 });
      expect((await run(req("/api/membership/refresh", "POST"))).status).toBe(
        503,
      );
      const u = await e.DB.prepare("SELECT * FROM users").first<any>();
      expect(u.cooldown_until).toBe(0);
      expect(u.membership).toBe("member");
    },
  );
  it("does not penalize a first login that was never a member", async () => {
    await user("unknown");
    discord(404, { code: 10007 });
    expect((await run(req("/api/membership/refresh", "POST"))).status).toBe(
      200,
    );
    expect(
      (await e.DB.prepare("SELECT cooldown_until FROM users").first<any>())
        .cooldown_until,
    ).toBe(0);
  });
  it("rejoin does not clear active penalty", async () => {
    const until = Date.now() + 86400000;
    await user("absent", until);
    discord();
    const r = await run(
      req("/api/downloads/authorize", "POST", { channel: "free" }),
    );
    expect((await data(r)).error).toBe("cooldown_active");
    expect(
      (await e.DB.prepare("SELECT cooldown_until FROM users").first<any>())
        .cooldown_until,
    ).toBe(until);
  });
  it("requires membership even after cooldown expires", async () => {
    await user("absent", Date.now() - 1);
    discord(404, { code: 10007 });
    expect(
      (
        await data(
          await run(
            req("/api/downloads/authorize", "POST", { channel: "free" }),
          ),
        )
      ).error,
    ).toBe("membership_required");
  });
  it("applies signed leave events immediately and ignores replay/stale joins", async () => {
    await user();
    const time = Date.now() - 1000;
    expect((await run(await signed("leave", time))).status).toBe(200);
    const until = (
      await e.DB.prepare("SELECT cooldown_until FROM users").first<any>()
    ).cooldown_until;
    expect(until).toBe(time + 7 * 86400000);
    await run(await signed("join", time - 1000, "event-older-join"));
    expect(
      (await e.DB.prepare("SELECT membership FROM users").first<any>())
        .membership,
    ).toBe("absent");
    await run(await signed("leave", Date.now(), "event-12345678"));
    expect(
      (await e.DB.prepare("SELECT cooldown_until FROM users").first<any>())
        .cooldown_until,
    ).toBe(until);
  });
  it("delayed leave after a newer rejoin still applies cooldown without regressing membership", async () => {
    await user();
    const now = Date.now();
    await e.DB.prepare("UPDATE users SET observed_at=?").bind(now).run();
    await run(await signed("leave", now - 2000, "event-delayed-leave"));
    const u = await e.DB.prepare("SELECT * FROM users").first<any>();
    expect(u.membership).toBe("member");
    expect(u.observed_at).toBe(now);
    expect(u.cooldown_until).toBe(now - 2000 + 7 * 86400000);
  });
  it("rejects forged events", async () => {
    await user();
    const request = await signed("leave");
    request.headers.set("X-BL-Signature", "0".repeat(64));
    expect((await run(request)).status).toBe(401);
    expect(
      (await e.DB.prepare("SELECT cooldown_until FROM users").first<any>())
        .cooldown_until,
    ).toBe(0);
  });
  it("rejects old signed delivery timestamp", async () => {
    const request = await signed("leave");
    request.headers.set("X-BL-Timestamp", String(Date.now() - 400000));
    expect((await run(request)).status).toBe(401);
  });
  it("ignores unrelated guild users rather than retaining their data", async () => {
    expect((await run(await signed("leave"))).status).toBe(200);
    expect(
      (
        await e.DB.prepare(
          "SELECT COUNT(*) n FROM membership_events",
        ).first<any>()
      ).n,
    ).toBe(0);
  });
});
describe("private artifact delivery", () => {
  it("rejects invalid channels before calling Discord", async () => {
    await user();
    expect(
      (
        await run(
          req("/api/downloads/authorize", "POST", { channel: "../plus" }),
        )
      ).status,
    ).toBe(400);
  });
  it("never issues a public artifact URL", async () => {
    await user();
    await release();
    discord();
    const r = await run(
      req("/api/downloads/authorize", "POST", { channel: "free" }),
    );
    expect(r.status).toBe(200);
    expect((await data(r)).url).toMatch(
      /^\/api\/downloads\/file\/[a-f0-9]{64}$/,
    );
  });
  it("streams once with attachment and checksum headers; consumed ticket cannot replay", async () => {
    await user();
    await release();
    discord();
    const ticket = await data(
      await run(req("/api/downloads/authorize", "POST", { channel: "free" })),
    );
    discord();
    const r = await run(req(ticket.url));
    expect(r.status).toBe(200);
    expect(r.headers.get("content-disposition")).toContain("attachment");
    expect(r.headers.get("x-content-sha256")).toBe(
      await hash("test-jar-fixture"),
    );
    expect(new TextDecoder().decode(await r.arrayBuffer())).toBe(
      "test-jar-fixture",
    );
    expect((await run(req(ticket.url))).status).toBe(410);
  });
  it("checks membership AGAIN after ticket issue", async () => {
    await user();
    await release();
    discord();
    const ticket = await data(
      await run(req("/api/downloads/authorize", "POST", { channel: "free" })),
    );
    discord(404, { code: 10007 });
    expect((await data(await run(req(ticket.url)))).error).toBe(
      "cooldown_active",
    );
  });
  it("prevents another logged-in account from stealing a ticket", async () => {
    await user();
    await release();
    discord();
    const ticket = await data(
      await run(req("/api/downloads/authorize", "POST", { channel: "free" })),
    );
    await e.DB.prepare("DELETE FROM sessions").run();
    await e.DB.prepare(
      "INSERT INTO users(discord_id,username,created_at) VALUES (?,?,?)",
    )
      .bind("223456789012345678", "other", Date.now())
      .run();
    await e.DB.prepare("INSERT INTO sessions VALUES (?,?,?)")
      .bind(await hash(rawSession), "223456789012345678", Date.now() + 60000)
      .run();
    expect((await run(req(ticket.url))).status).toBe(410);
  });
  it.each([0, -1000])(
    "rejects missing/expired Plus entitlement %s",
    async (delta) => {
      await user();
      if (delta)
        await e.DB.prepare("INSERT INTO entitlements VALUES (?,'plus',?)")
          .bind(uid, Date.now() + delta)
          .run();
      discord();
      expect(
        (
          await data(
            await run(
              req("/api/downloads/authorize", "POST", { channel: "plus" }),
            ),
          )
        ).error,
      ).toBe("plus_required");
    },
  );
  it("allows active Plus entitlement but still needs published release", async () => {
    await user();
    await e.DB.prepare("INSERT INTO entitlements VALUES (?,'plus',?)")
      .bind(uid, Date.now() + 60000)
      .run();
    discord();
    expect(
      (
        await data(
          await run(
            req("/api/downloads/authorize", "POST", { channel: "plus" }),
          ),
        )
      ).error,
    ).toBe("release_unavailable");
  });
  it("rejects an expired ticket", async () => {
    await user();
    const raw = "b".repeat(64);
    await e.DB.prepare("INSERT INTO download_tickets VALUES (?,?,?,?)")
      .bind(await hash(raw), uid, "free", Date.now() - 1)
      .run();
    expect((await run(req("/api/downloads/file/" + raw))).status).toBe(410);
  });
  it("rejects malformed and oversized requests", async () => {
    await user();
    const r = await run(
      new Request(origin + "/api/downloads/authorize", {
        method: "POST",
        headers: {
          Origin: origin,
          Cookie: `__Host-bl_session=${rawSession}`,
          "Content-Type": "application/json",
        },
        body: "x".repeat(5000),
      }),
    );
    expect(r.status).toBe(413);
  });
  it("rate limits repeated refresh attempts", async () => {
    await user();
    for (let i = 0; i < 8; i++) {
      discord();
      expect((await run(req("/api/membership/refresh", "POST"))).status).toBe(
        200,
      );
    }
    expect((await run(req("/api/membership/refresh", "POST"))).status).toBe(
      429,
    );
  });
});

describe("paddle webhooks", () => {
  const secret = "test-paddle-webhook-secret-32chars";
  async function paddleSign(raw: string, ts = Math.floor(Date.now() / 1000)) {
    const key = await crypto.subtle.importKey(
      "raw",
      new TextEncoder().encode(secret),
      { name: "HMAC", hash: "SHA-256" },
      false,
      ["sign"],
    );
    const sig = await crypto.subtle.sign(
      "HMAC",
      key,
      new TextEncoder().encode(`${ts}:${raw}`),
    );
    const h1 = Array.from(new Uint8Array(sig))
      .map((b) => b.toString(16).padStart(2, "0"))
      .join("");
    return `ts=${ts};h1=${h1}`;
  }
  function paddleReq(raw: string, signature?: string) {
    return new Request(origin + "/api/webhooks/paddle", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        ...(signature ? { "Paddle-Signature": signature } : {}),
      },
      body: raw,
    });
  }
  const completed = (over: Record<string, unknown> = {}) =>
    JSON.stringify({
      event_id: "evt_1",
      event_type: "transaction.completed",
      data: {
        id: "txn_1",
        status: "completed",
        items: [{ price: { id: "pri_test_plus" } }],
        custom_data: { user_id: uid },
        ...over,
      },
    });
  const plan = async () =>
    (await data(await run(req("/api/me")))).user.plan;
  it("rejects unsigned webhooks and grants nothing", async () => {
    await user();
    expect((await run(paddleReq(completed()))).status).toBe(401);
    expect(await plan()).toBe("free");
  });
  it("grants plus on a verified completion and stays idempotent", async () => {
    await user();
    const raw = completed();
    expect(
      (await run(paddleReq(raw, await paddleSign(raw)))).status,
    ).toBe(200);
    const me = (await data(await run(req("/api/me")))).user;
    expect(me.plan).toBe("plus");
    expect(me.plusUntil).toBeGreaterThan(Date.now());
    const dup = await run(paddleReq(raw, await paddleSign(raw)));
    expect((await data(dup)).duplicate).toBe(true);
    const again = (await data(await run(req("/api/me")))).user;
    expect(again.plusUntil).toBe(me.plusUntil);
  });
  it("does not grant for a wrong price or a missing user id", async () => {
    await user();
    const wrongPrice = completed({
      items: [{ price: { id: "pri_other" } }],
    });
    expect(
      (await run(paddleReq(wrongPrice, await paddleSign(wrongPrice)))).status,
    ).toBe(200);
    const noUser = JSON.stringify({
      event_id: "evt_2",
      event_type: "transaction.completed",
      data: {
        id: "txn_2",
        status: "completed",
        items: [{ price: { id: "pri_test_plus" } }],
        custom_data: {},
      },
    });
    expect(
      (await run(paddleReq(noUser, await paddleSign(noUser)))).status,
    ).toBe(200);
    expect(await plan()).toBe("free");
  });
  it("revokes plus on a refund adjustment", async () => {
    await user();
    const raw = completed();
    await run(paddleReq(raw, await paddleSign(raw)));
    expect(await plan()).toBe("plus");
    const adj = JSON.stringify({
      event_id: "evt_3",
      event_type: "adjustment.created",
      data: { id: "adj_1", action: "refund", transaction_id: "txn_1" },
    });
    expect(
      (await run(paddleReq(adj, await paddleSign(adj)))).status,
    ).toBe(200);
    expect(await plan()).toBe("free");
  });
  it("stays disabled without Paddle secrets", async () => {
    const raw = completed();
    const off = {
      ...e,
      PADDLE_WEBHOOK_SECRET: undefined,
    } as unknown as Env;
    expect(
      (await worker.fetch(paddleReq(raw, await paddleSign(raw)), off)).status,
    ).toBe(503);
  });
});

describe("license keys and loader", () => {
  const adminHeaders = {
    Origin: origin,
    Authorization: "Bearer test-admin-secret-32-characters-long",
    "Content-Type": "application/json",
  };
  async function mint(plan = "30d", count = 1, headers = adminHeaders) {
    const r = await run(
      new Request(origin + "/api/admin/license-keys", {
        method: "POST",
        headers,
        body: JSON.stringify({ plan, count }),
      }),
    );
    return { status: r.status, body: await data(r) };
  }
  const loaderBody = (key: string, hwid: string) =>
    new Request(origin + "/api/loader/validate", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ key, hwid }),
    });
  const payloadBody = (key: string, hwid: string) =>
    new Request(origin + "/api/loader/payload", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ key, hwid }),
    });
  it("requires the admin secret to mint keys", async () => {
    const r = await mint("30d", 1, { Origin: origin, "Content-Type": "application/json" });
    expect(r.status).toBe(401);
  });
  it("validates a key once and binds it to the first HWID", async () => {
    const { body } = await mint();
    const key = body.keys[0] as string;
    expect(key).toMatch(/^BL-[0-9A-F-]{39}$/);
    const first = await run(loaderBody(key, "hwid-device-001"));
    expect(first.status).toBe(200);
    const firstBody = await data(first);
    expect(firstBody.plan).toBe("30d");
    expect(firstBody.lifetime).toBe(false);
    expect(firstBody.expiresAt).toBeGreaterThan(Date.now());
    expect((await run(loaderBody(key, "hwid-device-001"))).status).toBe(200);
    const other = await run(loaderBody(key, "hwid-device-002"));
    expect(other.status).toBe(403);
    expect((await data(other)).error).toBe("hwid_mismatch");
  });
  it("treats lifetime keys as never expiring and rejects unknown keys", async () => {
    const { body } = await mint("lifetime");
    const key = body.keys[0] as string;
    const ok = await data(await run(loaderBody(key, "hwid-device-009")));
    expect(ok.lifetime).toBe(true);
    expect(ok.expiresAt).toBeNull();
    const bad = await run(loaderBody("BL-0000-0000-0000-0000", "hwid-device-009"));
    expect(bad.status).toBe(401);
    expect((await data(bad)).error).toBe("invalid_key");
  });
  it("serves the VIP payload only to a valid bound key", async () => {
    const { body } = await mint("7d");
    const key = body.keys[0] as string;
    await release("plus");
    const r = await run(payloadBody(key, "hwid-device-777"));
    expect(r.status).toBe(200);
    expect(await r.text()).toBe("test-jar-fixture");
    expect((await run(payloadBody(key, "hwid-other-888"))).status).toBe(403);
  });
  it("delivers a purchased key exactly once by transaction id", async () => {
    await user();
    const secret = "test-paddle-webhook-secret-32chars";
    const raw = JSON.stringify({
      event_id: "evt_key_1",
      event_type: "transaction.completed",
      data: {
        id: "txn_key_1",
        status: "completed",
        items: [{ price: { id: "pri_test_7d" } }],
        custom_data: { user_id: uid, tier: "7d" },
      },
    });
    const ts = Math.floor(Date.now() / 1000);
    const skey = await crypto.subtle.importKey(
      "raw",
      new TextEncoder().encode(secret),
      { name: "HMAC", hash: "SHA-256" },
      false,
      ["sign"],
    );
    const sig = await crypto.subtle.sign("HMAC", skey, new TextEncoder().encode(`${ts}:${raw}`));
    const h1 = Array.from(new Uint8Array(sig)).map((b) => b.toString(16).padStart(2, "0")).join("");
    const wr = await run(new Request(origin + "/api/webhooks/paddle", {
      method: "POST",
      headers: { "Content-Type": "application/json", "Paddle-Signature": `ts=${ts};h1=${h1}` },
      body: raw,
    }));
    expect(wr.status).toBe(200);
    const first = await data(await run(req("/api/license/delivery?txn=txn_key_1", "GET", undefined, false)));
    expect(first.key).toMatch(/^BL-/);
    expect(first.plan).toBe("7d");
    const second = await data(await run(req("/api/license/delivery?txn=txn_key_1", "GET", undefined, false)));
    expect(second.delivered).toBe(true);
    expect(second.key).toBeUndefined();
  });
  it("rejects an unknown checkout tier", async () => {
    await user();
    expect((await run(req("/api/checkout", "POST", { tier: "nope" }))).status).toBe(400);
  });
});
