export interface Env {
  DB: D1Database;
  DOWNLOADS: R2Bucket;
  ASSETS: Fetcher;
  APP_ORIGIN?: string;
  DISCORD_CLIENT_ID?: string;
  DISCORD_CLIENT_SECRET?: string;
  DISCORD_BOT_TOKEN?: string;
  DISCORD_GUILD_ID?: string;
  DISCORD_INVITE_URL?: string;
  BOT_EVENT_SECRET?: string;
  PADDLE_API_KEY?: string;
  PADDLE_WEBHOOK_SECRET?: string;
  PADDLE_PRICE_ID?: string;
  PADDLE_PRICE_7D?: string;
  PADDLE_PRICE_30D?: string;
  PADDLE_PRICE_LIFETIME?: string;
  PLUS_DAYS?: string;
  ADMIN_SECRET?: string;
}
interface User {
  discord_id: string;
  username: string;
  avatar: string | null;
  membership: "unknown" | "member" | "absent";
  observed_at: number;
  cooldown_until: number;
  created_at: number;
}
interface Release {
  channel: "free" | "plus";
  version: string;
  object_key: string;
  filename: string;
  sha256: string;
  size: number;
  published: number;
}
const DAY = 86_400_000;
const SESSION = "__Host-bl_session",
  STATE = "__Host-bl_oauth";
const DISCORD = "https://discord.com/api/v10";
const enc = new TextEncoder();
const idPattern = /^\d{16,22}$/;
class ApiError extends Error {
  status: number;
  code: string;
  constructor(status: number, code: string, message: string) {
    super(message);
    this.status = status;
    this.code = code;
  }
}
const json = (data: unknown, status = 200, headers?: HeadersInit) =>
  new Response(JSON.stringify(data), {
    status,
    headers: { "Content-Type": "application/json; charset=utf-8", ...headers },
  });
const token = () =>
  Array.from(crypto.getRandomValues(new Uint8Array(32)), (b) =>
    b.toString(16).padStart(2, "0"),
  ).join("");
export const hash = async (s: string) =>
  Array.from(
    new Uint8Array(await crypto.subtle.digest("SHA-256", enc.encode(s))),
    (b) => b.toString(16).padStart(2, "0"),
  ).join("");
const cookie = (name: string, value: string, seconds: number) =>
  `${name}=${value}; Path=/; HttpOnly; Secure; SameSite=Lax; Max-Age=${seconds}`;
function cookies(req: Request) {
  return Object.fromEntries(
    (req.headers.get("Cookie") || "").split(";").map((x) => {
      const i = x.indexOf("=");
      return [x.slice(0, i).trim(), x.slice(i + 1)];
    }),
  );
}
function configured(env: Env) {
  if (
    !env.APP_ORIGIN ||
    !env.DISCORD_CLIENT_ID ||
    !env.DISCORD_CLIENT_SECRET ||
    !env.DISCORD_GUILD_ID ||
    !env.DISCORD_BOT_TOKEN
  )
    throw new ApiError(
      503,
      "discord_not_configured",
      "Discord bağlantısı henüz yapılandırılmadı. Yönetici kurulumunu tamamlamalı.",
    );
  const origin = new URL(env.APP_ORIGIN);
  if (
    origin.origin !== env.APP_ORIGIN ||
    (origin.protocol !== "https:" && origin.hostname !== "localhost")
  )
    throw new ApiError(
      503,
      "invalid_configuration",
      "Site adresi yapılandırması geçersiz.",
    );
  return origin.origin;
}
function sameOrigin(req: Request, env: Env) {
  if (req.headers.get("Origin") !== (env.APP_ORIGIN || new URL(req.url).origin))
    throw new ApiError(403, "origin_rejected", "İstek bu siteden yapılmalı.");
}
async function rawBody(req: Request, maxBytes = 4096): Promise<string> {
  if (!req.headers.get("Content-Type")?.startsWith("application/json"))
    throw new ApiError(415, "json_required", "JSON gerekli.");
  // Check streamed size too: Content-Length alone is not a trustworthy limit.
  const reader = req.body?.getReader();
  if (!reader) throw new ApiError(400, "invalid_body", "İstek gövdesi eksik.");
  const chunks: Uint8Array[] = [];
  let size = 0;
  while (true) {
    const next = await reader.read();
    if (next.done) break;
    size += next.value.byteLength;
    if (size > maxBytes) {
      await reader.cancel();
      throw new ApiError(413, "too_large", "İstek çok büyük.");
    }
    chunks.push(next.value);
  }
  const all = new Uint8Array(size);
  let at = 0;
  for (const part of chunks) {
    all.set(part, at);
    at += part.length;
  }
  return new TextDecoder().decode(all);
}
function parseBody(raw: string): Record<string, unknown> {
  try {
    const value = JSON.parse(raw);
    if (!value || typeof value !== "object" || Array.isArray(value)) throw 0;
    return value;
  } catch {
    throw new ApiError(
      400,
      "invalid_body",
      "Geçerli bir JSON nesnesi gerekli.",
    );
  }
}
async function body(req: Request) {
  return parseBody(await rawBody(req));
}
async function rate(env: Env, scope: string, limit: number, period = 60_000) {
  const now = Date.now(),
    bucket = await hash(`${scope}:${Math.floor(now / period)}`);
  const row = await env.DB.prepare(
    "INSERT INTO rate_limits (bucket,hits,expires_at) VALUES (?,1,?) ON CONFLICT(bucket) DO UPDATE SET hits=hits+1 RETURNING hits",
  )
    .bind(bucket, now + period * 2)
    .first<{ hits: number }>();
  if (!row || row.hits > limit)
    throw new ApiError(
      429,
      "rate_limited",
      "Çok fazla istek. Lütfen biraz sonra tekrar dene.",
    );
}
async function current(req: Request, env: Env): Promise<User | null> {
  const raw = cookies(req)[SESSION];
  if (!raw || !/^[a-f0-9]{64}$/.test(raw)) return null;
  return env.DB.prepare(
    "SELECT u.* FROM users u JOIN sessions s ON s.user_id=u.discord_id WHERE s.token_hash=? AND s.expires_at>?",
  )
    .bind(await hash(raw), Date.now())
    .first<User>();
}
async function requireUser(req: Request, env: Env) {
  const user = await current(req, env);
  if (!user)
    throw new ApiError(401, "login_required", "Önce Discord hesabını bağla.");
  return user;
}
async function discordFetch(url: string, init: RequestInit) {
  try {
    return await fetch(url, {
      ...init,
      signal: AbortSignal.timeout(8000),
      redirect: "manual",
    });
  } catch {
    throw new ApiError(
      503,
      "discord_unavailable",
      "Discord şu an doğrulanamıyor. İndirme durduruldu; yeni ceza uygulanmadı.",
    );
  }
}
/** Only a confirmed Discord Unknown Member (10007) is an absence. An outage, bot
 * misconfiguration, 403, generic 404 or rate limit NEVER creates a penalty. */
async function verifyMembership(user: User, env: Env) {
  configured(env);
  const observed = Date.now();
  const res = await discordFetch(
    `${DISCORD}/guilds/${env.DISCORD_GUILD_ID}/members/${user.discord_id}`,
    { headers: { Authorization: `Bot ${env.DISCORD_BOT_TOKEN}` } },
  );
  let membership: "member" | "absent";
  if (res.ok) membership = "member";
  else {
    const error = (await res.json().catch(() => null)) as {
      code?: number;
    } | null;
    if (res.status !== 404 || error?.code !== 10007)
      throw new ApiError(
        503,
        "membership_unavailable",
        "Sunucu üyeliği doğrulanamadı. Yeni indirme cezası uygulanmadı.",
      );
    membership = "absent";
  }
  await env.DB.prepare(
    `UPDATE users SET cooldown_until=CASE WHEN membership='member' AND ?='absent' THEN MAX(cooldown_until,?) ELSE cooldown_until END, membership=?, observed_at=? WHERE discord_id=? AND observed_at<=?`,
  )
    .bind(
      membership,
      observed + 7 * DAY,
      membership,
      observed,
      user.discord_id,
      observed,
    )
    .run();
  return (await env.DB.prepare("SELECT * FROM users WHERE discord_id=?")
    .bind(user.discord_id)
    .first<User>())!;
}
async function access(user: User, channel: string, env: Env) {
  const verified = await verifyMembership(user, env);
  if (verified.cooldown_until > Date.now())
    throw new ApiError(
      403,
      "cooldown_active",
      `İndirme engeli ${new Date(verified.cooldown_until).toISOString()} tarihinde bitecek. Tekrar katılmak süreyi sıfırlamaz.`,
    );
  if (verified.membership !== "member")
    throw new ApiError(
      403,
      "membership_required",
      "İndirmek için Discord sunucusuna katılmalısın.",
    );
  if (channel === "plus") {
    const entitled = await env.DB.prepare(
      "SELECT user_id FROM entitlements WHERE user_id=? AND plan='plus' AND expires_at>?",
    )
      .bind(user.discord_id, Date.now())
      .first();
    if (!entitled)
      throw new ApiError(
        403,
        "plus_required",
        "Bu sürüm için aktif Plus erişimi gerekli. Satış henüz açılmadı.",
      );
  }
}
async function authStart(req: Request, env: Env) {
  const origin = configured(env);
  await rate(
    env,
    `oauth:${req.headers.get("CF-Connecting-IP") || "local"}`,
    20,
    300_000,
  );
  const state = token();
  await env.DB.prepare("INSERT INTO auth_states VALUES (?,?)")
    .bind(await hash(state), Date.now() + 600_000)
    .run();
  const url = new URL("https://discord.com/oauth2/authorize");
  url.search = new URLSearchParams({
    client_id: env.DISCORD_CLIENT_ID!,
    response_type: "code",
    redirect_uri: `${origin}/api/auth/discord/callback`,
    scope: "identify",
    state,
  }).toString();
  return new Response(null, {
    status: 302,
    headers: { Location: url.href, "Set-Cookie": cookie(STATE, state, 600) },
  });
}
async function callback(req: Request, env: Env) {
  const origin = configured(env),
    url = new URL(req.url),
    state = url.searchParams.get("state"),
    code = url.searchParams.get("code");
  if (
    !state ||
    !code ||
    code.length > 2048 ||
    !/^[a-f0-9]{64}$/.test(state) ||
    cookies(req)[STATE] !== state
  )
    throw new ApiError(
      400,
      "invalid_oauth_state",
      "Oturum doğrulaması başarısız. Tekrar bağlan.",
    );
  const consumed = await env.DB.prepare(
    "DELETE FROM auth_states WHERE state_hash=? AND expires_at>? RETURNING state_hash",
  )
    .bind(await hash(state), Date.now())
    .first();
  if (!consumed)
    throw new ApiError(
      400,
      "expired_oauth_state",
      "Bağlantı isteğinin süresi doldu veya zaten kullanıldı.",
    );
  const exchange = await discordFetch("https://discord.com/api/oauth2/token", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({
      client_id: env.DISCORD_CLIENT_ID!,
      client_secret: env.DISCORD_CLIENT_SECRET!,
      grant_type: "authorization_code",
      code,
      redirect_uri: `${origin}/api/auth/discord/callback`,
    }).toString(),
  });
  if (!exchange.ok)
    throw new ApiError(
      400,
      "oauth_exchange_failed",
      "Discord girişi tamamlanamadı. Tekrar bağlan.",
    );
  const credentials = (await exchange.json()) as { access_token?: string };
  if (!credentials.access_token)
    throw new ApiError(
      502,
      "oauth_response_invalid",
      "Discord yanıtı geçersiz.",
    );
  const profileResponse = await discordFetch(`${DISCORD}/users/@me`, {
    headers: { Authorization: `Bearer ${credentials.access_token}` },
  });
  if (!profileResponse.ok)
    throw new ApiError(
      502,
      "profile_unavailable",
      "Discord profili alınamadı.",
    );
  const profile = (await profileResponse.json()) as {
    id: string;
    username: string;
    avatar: string | null;
  };
  if (!idPattern.test(profile.id) || typeof profile.username !== "string")
    throw new ApiError(502, "profile_invalid", "Discord profili geçersiz.");
  const avatar =
    profile.avatar && /^a?_[a-f0-9]+$|^[a-f0-9]+$/.test(profile.avatar)
      ? profile.avatar
      : null;
  await env.DB.prepare(
    "INSERT INTO users(discord_id,username,avatar,created_at) VALUES (?,?,?,?) ON CONFLICT(discord_id) DO UPDATE SET username=excluded.username,avatar=excluded.avatar",
  )
    .bind(profile.id, profile.username.slice(0, 80), avatar, Date.now())
    .run();
  // Tokens are used once for identity, never returned to the browser or persisted.
  const session = token(),
    previous = cookies(req)[SESSION];
  await env.DB.batch([
    env.DB.prepare("DELETE FROM sessions WHERE token_hash=?").bind(
      await hash(previous || ""),
    ),
    env.DB.prepare("INSERT INTO sessions VALUES (?,?,?)").bind(
      await hash(session),
      profile.id,
      Date.now() + 7 * DAY,
    ),
  ]);
  const headers = new Headers({ Location: `${origin}/?panel=1` });
  headers.append("Set-Cookie", cookie(SESSION, session, 7 * 86400));
  headers.append("Set-Cookie", cookie(STATE, "", 0));
  return new Response(null, { status: 302, headers });
}
export async function signEvent(
  secret: string,
  timestamp: string,
  raw: string,
) {
  const key = await crypto.subtle.importKey(
    "raw",
    enc.encode(secret),
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["sign"],
  );
  return Array.from(
    new Uint8Array(
      await crypto.subtle.sign("HMAC", key, enc.encode(`${timestamp}.${raw}`)),
    ),
    (b) => b.toString(16).padStart(2, "0"),
  ).join("");
}
// --- Paddle payments (merchant of record) ------------------------------------
// Entitlement tarayicidan asla verilmez: yalnizca Paddle'dan gelen, imzasi
// dogrulanmis webhook `plus` yetkisini ekleyebilir/uzatabilir/kaldirabilir.
// PADDLE_* gizli degerleri Cloudflare dashboard'da tanimlanana kadar butun
// odeme yollari 503 doner. Saticinin kredi kartina ihtiyaci yoktur; Paddle
// alicidan odemeyi alir, KDV'yi isler ve tutari saticinin banka hesabina
// aktarir.
interface Tier {
  id: "7d" | "30d" | "lifetime";
  days: number; // 0 = lifetime
  priceId?: string;
}
function paddlePlusDays(env: Env) {
  const n = Number(env.PLUS_DAYS);
  return Number.isInteger(n) && n >= 1 && n <= 366 ? n : 30;
}
function paddleTiers(env: Env): Tier[] {
  return [
    { id: "7d", days: 7, priceId: env.PADDLE_PRICE_7D },
    // PADDLE_PRICE_ID eski tek-fiyat kurulumlari icin 30 gunluk kademenin
    // takma adi olarak calismaya devam eder.
    { id: "30d", days: paddlePlusDays(env), priceId: env.PADDLE_PRICE_30D || env.PADDLE_PRICE_ID },
    { id: "lifetime", days: 0, priceId: env.PADDLE_PRICE_LIFETIME },
  ];
}
function paddleTierByPrice(env: Env, items: unknown[]): Tier | null {
  const tiers = paddleTiers(env).filter((t) => t.priceId);
  for (const item of items) {
    const price =
      item && typeof item === "object"
        ? (item as Record<string, unknown>).price
        : null;
    const id =
      price && typeof price === "object"
        ? (price as Record<string, unknown>).id
        : null;
    const found = tiers.find((t) => t.priceId === id);
    if (found) return found;
  }
  return null;
}
function paddleConfigured(env: Env) {
  return !!(
    env.PADDLE_API_KEY &&
    env.PADDLE_WEBHOOK_SECRET &&
    env.PADDLE_WEBHOOK_SECRET.length >= 32 &&
    paddleTiers(env).some((t) => t.priceId)
  );
}
async function verifyPaddleSignature(env: Env, req: Request, raw: string) {
  const secret = env.PADDLE_WEBHOOK_SECRET;
  const header = req.headers.get("Paddle-Signature");
  if (!secret || !header) return false;
  const ts = /(?:^|;)\s*ts=([^;]+)/.exec(header)?.[1]?.trim();
  const h1 = /(?:^|;)\s*h1=([^;]+)/.exec(header)?.[1]?.trim();
  if (!ts || !h1 || !/^\d+$/.test(ts) || !/^[0-9a-f]{64}$/i.test(h1))
    return false;
  const stamp = Number(ts);
  if (!Number.isFinite(stamp) || Math.abs(Date.now() / 1000 - stamp) > 300)
    return false;
  const key = await crypto.subtle.importKey(
    "raw",
    enc.encode(secret),
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["verify"],
  );
  const signature = new Uint8Array(
    h1.match(/../g)!.map((part) => parseInt(part, 16)),
  );
  // Paddle `${timestamp}:${rawBody}` metnini imzalar; govde asla donusturulmemeli.
  return crypto.subtle.verify("HMAC", key, signature, enc.encode(`${ts}:${raw}`));
}
interface PaddleEventRow {
  user_id: string | null;
  applied: number;
}
async function paddleWebhook(req: Request, env: Env) {
  if (!paddleConfigured(env))
    throw new ApiError(503, "payments_unavailable", "Ödeme sistemi henüz yapılandırılmadı.");
  const raw = await rawBody(req, 65_536);
  if (!(await verifyPaddleSignature(env, req, raw)))
    throw new ApiError(401, "invalid_signature", "Ödeme bildirimi doğrulanamadı.");
  const evt = parseBody(raw);
  const eventId = typeof evt.event_id === "string" ? evt.event_id : "";
  const eventType = typeof evt.event_type === "string" ? evt.event_type : "";
  const data =
    evt.data && typeof evt.data === "object" && !Array.isArray(evt.data)
      ? (evt.data as Record<string, unknown>)
      : {};
  if (!eventId || eventId.length > 128 || !eventType)
    throw new ApiError(400, "invalid_body", "Ödeme bildirimi eksik.");
  const now = Date.now();
  const existing = await env.DB.prepare(
    "SELECT user_id,applied FROM payment_events WHERE event_id=?",
  )
    .bind(eventId)
    .first<PaddleEventRow>();
  if (existing?.applied) return json({ ok: true, duplicate: true });
  if (!existing)
    await env.DB.prepare(
      "INSERT OR IGNORE INTO payment_events(event_id,provider,event_type,received_at) VALUES(?,'paddle',?,?)",
    )
      .bind(eventId, eventType, now)
      .run();
  const customData =
    data.custom_data && typeof data.custom_data === "object"
      ? (data.custom_data as Record<string, unknown>)
      : null;
  // Yetki eslesmesi e-posta ile degil, checkout aninda custom_data'ya konan
  // Discord kullanici id'si ile yapilir.
  const userId =
    typeof customData?.user_id === "string" && idPattern.test(customData.user_id)
      ? customData.user_id
      : null;
  const transactionId = typeof data.id === "string" ? data.id : null;
  await env.DB.prepare(
    "UPDATE payment_events SET user_id=?,provider_tx=? WHERE event_id=?",
  )
    .bind(userId, transactionId, eventId)
    .run();
  const items = Array.isArray(data.items) ? data.items : [];
  const tier = paddleTierByPrice(env, items);
  const status = typeof data.status === "string" ? data.status : null;
  if (
    eventType === "transaction.completed" &&
    tier &&
    (!status || status === "completed")
  ) {
    if (userId) {
      const until = tier.days > 0 ? now + tier.days * DAY : LIFETIME_UNTIL;
      await env.DB.prepare(
        `INSERT INTO entitlements(user_id,plan,expires_at) VALUES(?,'plus',?)
         ON CONFLICT(user_id) DO UPDATE SET
           expires_at=MAX(entitlements.expires_at,excluded.expires_at)`,
      )
        .bind(userId, until)
        .run();
    }
    // Lisans anahtari kullanici bagli olsun olmasin uretilir: loader akisi
    // anahtarla calisir, Discord yetkisi yalnizca site indirmeleri icindir.
    // Anahtar, teslim sayfasindan islem id ile tek seferlik alinir.
    await mintLicenseKey(env, tier, userId, transactionId, now);
  } else if (
    eventType === "adjustment.created" ||
    eventType === "adjustment.updated"
  ) {
    const action = data.action;
    if (action === "refund" || action === "chargeback") {
      const originalTx =
        typeof data.transaction_id === "string" ? data.transaction_id : null;
      let revokeUser = userId;
      if (!revokeUser && originalTx) {
        const row = await env.DB.prepare(
          "SELECT user_id FROM payment_events WHERE provider_tx=? AND user_id IS NOT NULL ORDER BY received_at DESC LIMIT 1",
        )
          .bind(originalTx)
          .first<{ user_id: string }>();
        revokeUser = row?.user_id ?? null;
      }
      if (revokeUser)
        await env.DB.prepare(
          "DELETE FROM entitlements WHERE user_id=? AND plan='plus'",
        )
          .bind(revokeUser)
          .run();
      if (originalTx)
        await env.DB.prepare(
          "UPDATE license_keys SET status='revoked',key_plain=NULL WHERE paddle_txn=?",
        )
          .bind(originalTx)
          .run();
    }
  }
  await env.DB.prepare("UPDATE payment_events SET applied=1 WHERE event_id=?")
    .bind(eventId)
    .run();
  return json({ ok: true });
}
async function paddleCheckout(user: User, env: Env, tierId = "30d") {
  if (!paddleConfigured(env))
    throw new ApiError(503, "checkout_unavailable", "Satış henüz açılmadı.");
  const tier = paddleTiers(env).find((t) => t.id === tierId && t.priceId);
  if (!tier) throw new ApiError(400, "invalid_tier", "Geçersiz paket.");
  const res = await fetch("https://api.paddle.com/transactions", {
    method: "POST",
    headers: {
      Authorization: `Bearer ${env.PADDLE_API_KEY}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      items: [{ price_id: tier.priceId, quantity: 1 }],
      custom_data: { user_id: user.discord_id, tier: tier.id },
    }),
  });
  const payload = (await res.json().catch(() => null)) as {
    data?: { checkout_url?: unknown };
  } | null;
  const url = payload?.data?.checkout_url;
  if (!res.ok || typeof url !== "string" || !/^https:\/\//.test(url))
    throw new ApiError(502, "checkout_failed", "Ödeme sayfası açılamadı.");
  return { checkoutUrl: url };
}
// --- License keys + loader -----------------------------------------------------
// Satin alma anahtarla teslim edilir: alici anahtari loader'a girer, loader
// buradan dogrular (ilk kullanimda tek HWID'e baglanir, sure baslar) ve
// VIP payload'ini gorunmez sekilde indirip calistirir. Anahtarlarin yalnizca
// SHA-256 ozeti saklanir; duz metin yalnizca tek seferlik teslim icin tutulur.
const LIFETIME_UNTIL = 4102444800000; // 2100-01-01: lifetime fiilen suresiz
function normalizeKey(key: string) {
  return key.trim().toUpperCase();
}
function newLicenseKey() {
  const hex = Array.from(
    crypto.getRandomValues(new Uint8Array(16)),
    (b) => b.toString(16).padStart(2, "0").toUpperCase(),
  ).join("");
  return `BL-${hex.match(/.{4}/g)!.join("-")}`;
}
interface LicenseRow {
  key_hash: string;
  plan: string;
  days: number;
  status: string;
  hwid: string | null;
  discord_id: string | null;
  paddle_txn: string | null;
  key_plain: string | null;
  delivered_at: number | null;
  created_at: number;
  expires_at: number | null;
  last_seen_at: number | null;
}
async function mintLicenseKey(
  env: Env,
  tier: Tier,
  discordId: string | null,
  paddleTxn: string | null,
  now = Date.now(),
) {
  const plain = newLicenseKey();
  await env.DB.prepare(
    `INSERT INTO license_keys(key_hash,plan,days,discord_id,paddle_txn,key_plain,created_at)
     VALUES(?,?,?,?,?,?,?)`,
  )
    .bind(await hash(plain), tier.id, tier.days, discordId, paddleTxn, plain, now)
    .run();
  return plain;
}
const hwidPattern = /^[A-Za-z0-9_:.\-]{8,128}$/;
async function validateLicense(
  env: Env,
  plainKey: string,
  hwid: string,
): Promise<LicenseRow> {
  if (!hwidPattern.test(hwid))
    throw new ApiError(400, "invalid_hwid", "Cihaz kimliği geçersiz.");
  const row = await env.DB.prepare(
    "SELECT * FROM license_keys WHERE key_hash=?",
  )
    .bind(await hash(normalizeKey(plainKey)))
    .first<LicenseRow>();
  if (!row)
    throw new ApiError(401, "invalid_key", "Lisans anahtarı bulunamadı.");
  if (row.status === "revoked")
    throw new ApiError(403, "key_revoked", "Bu lisans anahtarı iptal edilmiş.");
  const now = Date.now();
  if (row.expires_at && now > row.expires_at)
    throw new ApiError(403, "key_expired", "Bu lisans anahtarının süresi doldu.");
  if (row.hwid && row.hwid !== hwid)
    throw new ApiError(403, "hwid_mismatch", "Bu anahtar başka bir cihaza bağlı.");
  if (!row.hwid) {
    const expires = row.days > 0 ? now + row.days * DAY : null;
    await env.DB.prepare(
      "UPDATE license_keys SET hwid=?,expires_at=?,last_seen_at=? WHERE key_hash=?",
    )
      .bind(hwid, expires, now, row.key_hash)
      .run();
    return { ...row, hwid, expires_at: expires, last_seen_at: now };
  }
  await env.DB.prepare(
    "UPDATE license_keys SET last_seen_at=? WHERE key_hash=?",
  )
    .bind(now, row.key_hash)
    .run();
  return { ...row, last_seen_at: now };
}
async function loaderRequestData(req: Request) {
  const data = await body(req);
  const key = typeof data.key === "string" ? data.key : "";
  const hwid = typeof data.hwid === "string" ? data.hwid : "";
  if (!key)
    throw new ApiError(400, "invalid_body", "Lisans anahtarı gerekli.");
  return { key, hwid };
}
async function loaderValidate(req: Request, env: Env) {
  const { key, hwid } = await loaderRequestData(req);
  await rate(env, `loader:${await hash(normalizeKey(key))}`, 20);
  const row = await validateLicense(env, key, hwid);
  return json({
    ok: true,
    plan: row.plan,
    lifetime: row.days === 0,
    expiresAt: row.expires_at,
  });
}
async function loaderPayload(req: Request, env: Env) {
  const { key, hwid } = await loaderRequestData(req);
  await rate(env, `loader:${await hash(normalizeKey(key))}`, 20);
  await validateLicense(env, key, hwid);
  const release = await env.DB.prepare(
    "SELECT * FROM releases WHERE channel='plus' AND published=1",
  ).first<Release>();
  if (!release)
    throw new ApiError(404, "no_release", "Yayınlanmış VIP sürümü yok.");
  const object = await env.DOWNLOADS.get(release.object_key);
  if (!object)
    throw new ApiError(404, "no_release", "VIP paketi bulunamadı.");
  return new Response(object.body, {
    headers: {
      "Content-Type": "application/java-archive",
      "Content-Length": String(object.size),
      "X-Checksum-Sha256": release.sha256,
      "Cache-Control": "no-store",
    },
  });
}
async function licenseDelivery(req: Request, env: Env) {
  const txn = new URL(req.url).searchParams.get("txn") || "";
  if (!/^[A-Za-z0-9_\-]{4,128}$/.test(txn))
    throw new ApiError(400, "invalid_txn", "Geçersiz işlem.");
  await rate(env, `delivery:${txn}`, 10);
  const row = await env.DB.prepare(
    "SELECT * FROM license_keys WHERE paddle_txn=? ORDER BY created_at DESC LIMIT 1",
  )
    .bind(txn)
    .first<LicenseRow>();
  if (!row)
    throw new ApiError(404, "not_found", "Bu işleme ait anahtar bulunamadı.");
  if (!row.key_plain)
    return json({ ok: true, delivered: true, plan: row.plan });
  // Anahtar tam bir kez gosterilir; sonra duz metin kalici olarak silinir.
  await env.DB.prepare(
    "UPDATE license_keys SET key_plain=NULL,delivered_at=? WHERE key_hash=?",
  )
    .bind(Date.now(), row.key_hash)
    .run();
  return json({ ok: true, delivered: false, plan: row.plan, key: row.key_plain });
}
async function adminMint(req: Request, env: Env) {
  const secret = env.ADMIN_SECRET;
  const given = (req.headers.get("Authorization") || "").replace(
    /^Bearer\s+/i,
    "",
  );
  if (
    !secret ||
    secret.length < 16 ||
    !given ||
    (await hash(given)) !== (await hash(secret))
  )
    throw new ApiError(401, "unauthorized", "Yetkisiz.");
  const data = await body(req);
  const planId = typeof data.plan === "string" ? data.plan : "30d";
  const tier = paddleTiers(env).find((t) => t.id === planId);
  if (!tier) throw new ApiError(400, "invalid_plan", "Geçersiz plan.");
  const count = Number(data.count);
  if (!Number.isInteger(count) || count < 1 || count > 50)
    throw new ApiError(400, "invalid_count", "Adet 1 ile 50 arasında olmalı.");
  const keys: string[] = [];
  for (let i = 0; i < count; i++)
    keys.push(await mintLicenseKey(env, tier, null, null));
  return json({ ok: true, plan: tier.id, keys });
}
async function event(req: Request, env: Env) {
  if (
    !env.BOT_EVENT_SECRET ||
    env.BOT_EVENT_SECRET.length < 32 ||
    !env.DISCORD_GUILD_ID
  )
    throw new ApiError(
      503,
      "event_not_configured",
      "Bot bağlantısı yapılandırılmadı.",
    );
  const stamp = req.headers.get("X-BL-Timestamp") || "",
    signature = req.headers.get("X-BL-Signature") || "";
  if (
    !/^\d{13}$/.test(stamp) ||
    Math.abs(Date.now() - Number(stamp)) > 300_000 ||
    !/^[a-f0-9]{64}$/.test(signature)
  )
    throw new ApiError(401, "invalid_signature", "Olay imzası geçersiz.");
  const raw = await rawBody(req);
  const data = parseBody(raw);
  // Both are fixed-length values; compare via a second WebCrypto verify, not JS equality.
  const key = await crypto.subtle.importKey(
    "raw",
    enc.encode(env.BOT_EVENT_SECRET),
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["verify"],
  );
  const bytes = Uint8Array.from(signature.match(/../g)!, (h) =>
    parseInt(h, 16),
  );
  if (
    !(await crypto.subtle.verify(
      "HMAC",
      key,
      bytes,
      enc.encode(`${stamp}.${raw}`),
    ))
  )
    throw new ApiError(401, "invalid_signature", "Olay imzası geçersiz.");
  const { eventId, userId, guildId, kind, occurredAt } = data;
  const time = typeof occurredAt === "number" ? occurredAt : NaN;
  if (
    typeof eventId !== "string" ||
    !/^[a-zA-Z0-9:_-]{8,150}$/.test(eventId) ||
    typeof userId !== "string" ||
    !idPattern.test(userId) ||
    guildId !== env.DISCORD_GUILD_ID ||
    !["join", "leave"].includes(String(kind)) ||
    !Number.isSafeInteger(time) ||
    time > Date.now() + 30_000 ||
    time < Date.now() - DAY
  )
    throw new ApiError(
      400,
      "invalid_event",
      "Olay alanları geçersiz veya çok eski.",
    );
  const known = await env.DB.prepare(
    "SELECT discord_id FROM users WHERE discord_id=?",
  )
    .bind(userId)
    .first();
  if (!known) return json({ accepted: true, ignored: true }); // Do not collect unrelated guild members.
  await env.DB.batch([
    env.DB.prepare(
      "INSERT OR IGNORE INTO membership_events(event_id,user_id,kind,occurred_at,received_at) VALUES (?,?,?,?,?)",
    ).bind(eventId, userId, kind, time, Date.now()),
    env.DB.prepare(
      `UPDATE users SET membership=CASE WHEN observed_at<=? THEN ? ELSE membership END, observed_at=MAX(observed_at,?), cooldown_until=CASE WHEN ?='leave' THEN MAX(cooldown_until,?) ELSE cooldown_until END WHERE discord_id=? AND EXISTS(SELECT 1 FROM membership_events WHERE event_id=? AND applied=0)`,
    ).bind(
      time,
      kind === "leave" ? "absent" : "member",
      time,
      kind,
      time + 7 * DAY,
      userId,
      eventId,
    ),
    env.DB.prepare(
      "UPDATE membership_events SET applied=1 WHERE event_id=?",
    ).bind(eventId),
  ]);
  return json({ accepted: true });
}
async function route(req: Request, env: Env): Promise<Response> {
  const path = new URL(req.url).pathname,
    method = req.method;
  if (path === "/api/health" && method === "GET")
    return json({ ok: true, service: "blacklist-web" });
  if (path === "/api/catalog" && method === "GET") {
    const releases = await env.DB.prepare(
      "SELECT channel,version,filename,sha256,size FROM releases WHERE published=1",
    ).all();
    const invite =
      env.DISCORD_INVITE_URL &&
      /^https:\/\/(discord\.gg\/|discord\.com\/invite\/)[a-zA-Z0-9-]+$/.test(
        env.DISCORD_INVITE_URL,
      )
        ? env.DISCORD_INVITE_URL
        : null;
    return json({
      releases: releases.results,
      discordConfigured: !!(
        env.APP_ORIGIN &&
        env.DISCORD_CLIENT_ID &&
        env.DISCORD_CLIENT_SECRET &&
        env.DISCORD_BOT_TOKEN &&
        env.DISCORD_GUILD_ID
      ),
      inviteUrl: invite,
      checkoutEnabled: paddleConfigured(env),
      tiers: paddleTiers(env).map((tier) => ({
        id: tier.id,
        enabled: !!tier.priceId,
      })),
    });
  }
  if (path === "/api/auth/discord" && method === "GET")
    return authStart(req, env);
  if (path === "/api/auth/discord/callback" && method === "GET")
    return callback(req, env);
  if (path === "/api/me" && method === "GET") {
    const user = await current(req, env);
    if (!user) return json({ user: null });
    const entitlement = await env.DB.prepare(
      "SELECT expires_at FROM entitlements WHERE user_id=? AND plan='plus' AND expires_at>?",
    )
      .bind(user.discord_id, Date.now())
      .first<{ expires_at: number }>();
    return json({
      user: {
        id: user.discord_id,
        username: user.username,
        avatar: user.avatar
          ? `https://cdn.discordapp.com/avatars/${user.discord_id}/${user.avatar}.png?size=128`
          : null,
        membership: user.membership,
        cooldownUntil: user.cooldown_until,
        observedAt: user.observed_at,
        plan: entitlement ? "plus" : "free",
        plusUntil: entitlement?.expires_at || null,
      },
    });
  }
  if (path === "/api/logout" && method === "POST") {
    sameOrigin(req, env);
    const session = cookies(req)[SESSION];
    if (session)
      await env.DB.prepare("DELETE FROM sessions WHERE token_hash=?")
        .bind(await hash(session))
        .run();
    return json({ ok: true }, 200, { "Set-Cookie": cookie(SESSION, "", 0) });
  }
  if (path === "/api/membership/refresh" && method === "POST") {
    sameOrigin(req, env);
    const user = await requireUser(req, env);
    await rate(env, `refresh:${user.discord_id}`, 8);
    await verifyMembership(user, env);
    return json({ ok: true });
  }
  if (path === "/api/checkout" && method === "POST") {
    sameOrigin(req, env);
    const user = await requireUser(req, env);
    await rate(env, `checkout:${user.discord_id}`, 6);
    let tierId = "30d";
    try {
      const data = await body(req);
      if (typeof data.tier === "string") tierId = data.tier;
    } catch {
      // Govde istege bagli; varsayilan 30 gunluk paket kullanilir.
    }
    return json(await paddleCheckout(user, env, tierId));
  }
  if (path === "/api/webhooks/paddle" && method === "POST") {
    return paddleWebhook(req, env);
  }
  if (path === "/api/loader/validate" && method === "POST") {
    return loaderValidate(req, env);
  }
  if (path === "/api/loader/payload" && method === "POST") {
    return loaderPayload(req, env);
  }
  if (path === "/api/license/delivery" && method === "GET") {
    return licenseDelivery(req, env);
  }
  if (path === "/api/admin/license-keys" && method === "POST") {
    return adminMint(req, env);
  }
  if (path === "/api/downloads/authorize" && method === "POST") {
    sameOrigin(req, env);
    const user = await requireUser(req, env);
    await rate(env, `download:${user.discord_id}`, 10);
    const data = await body(req);
    if (data.channel !== "free" && data.channel !== "plus")
      throw new ApiError(400, "invalid_channel", "Sürüm geçersiz.");
    await access(user, data.channel, env);
    const release = await env.DB.prepare(
      "SELECT * FROM releases WHERE channel=? AND published=1",
    )
      .bind(data.channel)
      .first<Release>();
    if (!release)
      throw new ApiError(
        503,
        "release_unavailable",
        "Bu sürüm henüz yayınlanmadı.",
      );
    const raw = token();
    await env.DB.prepare("INSERT INTO download_tickets VALUES (?,?,?,?)")
      .bind(await hash(raw), user.discord_id, data.channel, Date.now() + 60_000)
      .run();
    return json({ url: `/api/downloads/file/${raw}`, expiresIn: 60 });
  }
  if (path.startsWith("/api/downloads/file/") && method === "GET") {
    const user = await requireUser(req, env);
    await rate(env, `file:${user.discord_id}`, 15);
    const raw = path.split("/").at(-1)!;
    if (!/^[a-f0-9]{64}$/.test(raw))
      throw new ApiError(404, "ticket_invalid", "İndirme bağlantısı geçersiz.");
    const digest = await hash(raw);
    const ticket = await env.DB.prepare(
      "SELECT channel FROM download_tickets WHERE token_hash=? AND user_id=? AND expires_at>?",
    )
      .bind(digest, user.discord_id, Date.now())
      .first<{ channel: string }>();
    if (!ticket)
      throw new ApiError(
        410,
        "ticket_expired",
        "İndirme bağlantısı kullanıldı veya süresi doldu.",
      );
    await access(user, ticket.channel, env); // Recheck membership/penalty/entitlement at delivery, not just ticket issue.
    const release = await env.DB.prepare(
      "SELECT * FROM releases WHERE channel=? AND published=1",
    )
      .bind(ticket.channel)
      .first<Release>();
    if (!release)
      throw new ApiError(
        503,
        "release_unavailable",
        "Sürüm yayından kaldırıldı.",
      );
    const file = await env.DOWNLOADS.get(release.object_key);
    if (
      !file ||
      file.size !== release.size ||
      release.object_key !== `sha256/${release.sha256}.jar`
    ) {
      await file?.body.cancel();
      throw new ApiError(
        503,
        "artifact_unavailable",
        "Yayın dosyası veya sürüm manifesti hazır değil.",
      );
    }
    const used = await env.DB.prepare(
      "DELETE FROM download_tickets WHERE token_hash=? AND user_id=? AND expires_at>? RETURNING token_hash",
    )
      .bind(digest, user.discord_id, Date.now())
      .first();
    if (!used) {
      await file.body.cancel();
      throw new ApiError(410, "ticket_expired", "Bağlantı zaten kullanıldı.");
    }
    const filename = /^[a-zA-Z0-9._-]+\.jar$/.test(release.filename)
      ? release.filename
      : `BlackList-${ticket.channel}.jar`;
    return new Response(file.body, {
      headers: {
        "Content-Type": "application/java-archive",
        "Content-Disposition": `attachment; filename="${filename}"`,
        "Content-Length": String(file.size),
        "X-Content-SHA256": release.sha256,
      },
    });
  }
  if (path === "/api/internal/membership-event" && method === "POST") {
    return event(req, env);
  }
  if (path.startsWith("/api/"))
    throw new ApiError(404, "not_found", "Bu uç nokta bulunamadı.");
  return env.ASSETS.fetch(req);
}
const security = {
  "X-Content-Type-Options": "nosniff",
  "Referrer-Policy": "no-referrer",
  "X-Frame-Options": "DENY",
  "Permissions-Policy": "camera=(), microphone=(), geolocation=()",
  "Content-Security-Policy":
    "default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' https://cdn.discordapp.com data:; connect-src 'self'; font-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'; form-action 'self' https://discord.com",
};
export default {
  async fetch(req: Request, env: Env): Promise<Response> {
    let res: Response;
    try {
      res = await route(req, env);
    } catch (e) {
      res =
        e instanceof ApiError
          ? json({ error: e.code, message: e.message }, e.status)
          : json(
              {
                error: "service_unavailable",
                message: "Servis şu an kullanılamıyor. Lütfen tekrar dene.",
              },
              503,
            );
    }
    const response = new Response(res.body, res);
    for (const [key, value] of Object.entries(security))
      response.headers.set(key, value);
    if (new URL(req.url).pathname.startsWith("/api/"))
      response.headers.set("Cache-Control", "no-store, private");
    return response;
  },
  async scheduled(_event: ScheduledEvent, env: Env) {
    const now = Date.now();
    await env.DB.batch([
      env.DB.prepare("DELETE FROM sessions WHERE expires_at<?").bind(now),
      env.DB.prepare("DELETE FROM auth_states WHERE expires_at<?").bind(now),
      env.DB.prepare("DELETE FROM download_tickets WHERE expires_at<?").bind(
        now,
      ),
      env.DB.prepare("DELETE FROM rate_limits WHERE expires_at<?").bind(now),
      env.DB.prepare("DELETE FROM membership_events WHERE received_at<?").bind(
        now - 7 * DAY,
      ),
      env.DB.prepare(
        "UPDATE license_keys SET key_plain=NULL WHERE key_plain IS NOT NULL AND delivered_at IS NULL AND created_at<?",
      ).bind(now - 7 * DAY),
      env.DB.prepare("DELETE FROM payment_events WHERE received_at<?").bind(
        now - 30 * DAY,
      ),
    ]);
  },
};
