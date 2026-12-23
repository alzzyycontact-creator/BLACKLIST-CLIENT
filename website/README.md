# BlackList — VIP Loader website

React/TypeScript frontend + Cloudflare Worker API + D1 + private R2 storage.
This is a working local website/backend foundation, **not a deployed production
service or a newly compiled VIP loader executable**. The Java client is unchanged.

## Brand and languages

- Original BL logo from `assets/blacklist/textures/gui/logo-hd.png` (transparent
  padding cropped), original nebula artwork, purple accent `#9B5CFF` from
  `ModernGuiController.MODERN_VIOLET`. No generated cube or emoji feature cards.
- Turkish/English selection follows the first preferred browser language: `tr-*`
  selects Turkish; everything else falls back to English. Auto / Türkçe / English
  can be selected manually and is saved locally. Changing browser languages while
  Auto is selected updates the page. API errors are translated by stable codes.
- Client menu/module/cosmetic screenshots are authentic prior client captures.
  Low-FPS world photos have been removed from the public site. This does NOT
  change client FPS or claim a performance improvement. Original evidence is
  retained offline in the handoff package; see `public/client/PROVENANCE.md`.
- `src/GlassPreview.tsx` is a lazy-loaded Three.js material study: procedural
  block-style hands/body, OrbitControls, mouse/touch orbit, zoom/reset/keyboard,
  and a glass roughness slider. It is NOT the actual Minecraft Glass shader.
  The page discloses that distinction. No fake gameplay screenshot is used.
- `src/SkyPreview.tsx` runs the client's seven sky functions in WebGL2. Drag or
  use the arrows to look around with unbounded 360-degree yaw and bounded pitch;
  zoom/reset buttons, keyboard and focused-wheel zoom are available. Offscreen/
  hidden rendering is paused; reduced-motion stops automatic animation but not
  user interaction. WebGL failure shows an honest textual notice, not a photo.
  There is no in-game-photo mode. Thumbnail art comes from the shader viewer.
- The page calls the paid channel VIP; the internal API/database channel remains
  `plus` for consistency with the initial backend schema.

## Local setup

Node 22.16+:

```sh
cd website
npm ci
npm run build
npm run db:local
npm run preview
```

Open port 8787. Worker binds `0.0.0.0`; browser API requests use same-origin `/api`
paths. No mock login, mock payment, mock session or public download URL is used.
Without Discord credentials the panel explains that setup is incomplete.

For frontend hot reload, keep Wrangler running on 8787 and run `npm run dev`
on 5173; Vite proxies `/api` to the local Worker.

```sh
npm test
npm run build
```

`npm test`: 32 backend integration tests on the Workers runtime with real local
D1/R2 bindings and mocked Discord HTTP, plus 9 language tests. Discord itself is
not contacted. `scripts/browser-review.mjs` uses Playwright/@sparticuz/chromium to
check both locales, manual persistence, client image tabs, interactive 3D Glass modes/camera/material controls, seven
distinct nonblank WebGL skies, 360-degree pointer/keyboard/zoom/reset behavior,
localized panel notices, navigation and 320/390/768/1440px layouts.
Minimal Linux environments may need NSS/NSPR libraries for headless Chromium.
Browser evidence is deliberately excluded from Git's generated cache folders.

## Cloudflare connection and deployment

No Cloudflare account was connected or changed in this session. The Arena
Cloudflare connector was reported unsupported; outbound Cloudflare API access
is also not available from this sandbox. Do not put account passwords or tokens
in chat or in the repository.

A legitimate route is Cloudflare's own Workers Git integration, connected by the
account owner to this GitHub repository, with root directory `website`, build
command `npm ci && npm run build`, deploy command `npx wrangler deploy`. Initially
select this session's branch only when deliberately testing it; no automatic
production deployment is configured here. Alternatively run Wrangler from your
own authenticated workstation. Account ownership stays with you.

One-time setup on your authorized machine / Cloudflare dashboard:

1. Sign in to your own Cloudflare account (`npx wrangler login` locally).
2. Create the database: `npx wrangler d1 create blacklist-web`. Replace the explicit
   `CONFIGURE_BEFORE_DEPLOY` database ID in `wrangler.jsonc` with the returned ID.
3. Create storage: `npx wrangler r2 bucket create blacklist-downloads`. Leave both
   public development URLs and custom public bucket domains **disabled**. R2 may
   require enabling billing; review your account's charges before proceeding.
4. Set the non-secret vars `APP_ORIGIN` (bare HTTPS origin, no trailing slash),
   `DISCORD_CLIENT_ID`, `DISCORD_GUILD_ID`, `DISCORD_INVITE_URL` in the config.
5. Set secrets through the dashboard or interactive `wrangler secret put`:
   `DISCORD_CLIENT_SECRET`, `DISCORD_BOT_TOKEN`, `BOT_EVENT_SECRET` (32+ random
   characters). Do not use `VITE_*` variables for secrets. For local tests only,
   copy `.dev.vars.example` to ignored `.dev.vars` and fill it locally.
6. Apply schema: `npx wrangler d1 migrations apply blacklist-web --remote`.
7. Build and deploy only when authorized: `npm run deploy`. Configure your custom
   domain on the Worker, then make `APP_ORIGIN` match that final origin exactly.
8. Configure the Discord app callback to
   `https://YOUR-DOMAIN/api/auth/discord/callback`. OAuth requests only `identify`.
   The bot must be present in the target guild. Enable Guild Members intent for
   the always-on bridge, and obtain approval if Discord requires it.
9. Run the membership bridge on a reliable always-on Node host; ordinary Worker
   request execution does not keep a Discord gateway process running. See below.
10. Test genuine authorized accounts: member, nonmember, departure, rejoin,
    cooldown expiry, active/expired VIP, and rate-limited/unavailable Discord.

Cloudflare connection is not permanent autonomous administration. Future changes
can be developed in this repository; live account actions require an authorized
integration or operator. Do not grant full account administrator access just to
deploy this Worker. A production deployment should have human approval, backups,
billing limits, rate/WAF protections and health monitoring.

## Discord membership bridge

`bot/index.mjs` is an optional Node 22.16+ discord.js gateway bridge. The existing
bot's source/language is not known; do not start a duplicate gateway instance
blindly. Either integrate this event contract into that bot or use this separate
bridge intentionally.

```sh
cd bot
npm ci
cp .env.example .env
# Fill .env securely on the bot host; use the same BOT_EVENT_SECRET as the Worker.
npm start
```

The bridge persists signed events in a SQLite outbox before delivery and retries
with backoff. Keep the `data/` directory persistent and access-restricted. Do not
expose the bot token or outbox as web content. It sends:

- POST `/api/internal/membership-event`
- JSON: `eventId`, `userId`, `guildId`, `kind` (`join`/`leave`), `occurredAt` (ms)
- `X-BL-Timestamp`: current delivery epoch milliseconds
- `X-BL-Signature`: HMAC-SHA256 hex of `timestamp + '.' + exact_request_body`

The receiver checks the signature, ±5-minute delivery window, guild, field/size
limits, 24-hour event age, and event-ID replay. It stores only events for users
who have linked the website. Delayed departures still create a cooldown even
if a newer membership observation exists, without regressing that newer status.

**Coverage limitation / launch blocker:** Discord dispatches do not include an
authoritative departure timestamp; the bridge records gateway receipt time.
Events during a non-resumable gateway outage can be missed. A leave-and-rejoin
entirely inside such an outage cannot be reconstructed by a current-member REST
check. This build does not automatically gate on bridge heartbeat or reconcile
missed events. Monitor gateway and queue health, stop downloads while coverage
is uncertain, reconcile before resuming, and add monitored fail-closed bridge
health/reconciliation before promising uninterrupted 7-day enforcement. Events
queued for over 24 hours need operator reconciliation; they are not discarded.
The bridge was syntax-checked, not connected to a live Discord gateway here.

## Download security and policy

- Server-held opaque sessions, only SHA-256 hashes stored in D1. Cookies are
  Secure, HttpOnly, SameSite=Lax with `__Host-` prefix. State is expiring,
  browser-bound and single use. OAuth tokens are not persisted or sent to the UI.
- Same-origin POST checks; no permissive CORS; API responses use `no-store`.
- A confirmed transition from member to absent starts 7 days. A signed leave
  event starts 7 days from event receipt time. Rejoining does not clear it.
  A new departure may extend it. This is the policy chosen in the draft and
  should be confirmed before production.
- First-time users who were never known members must join but are not given an
  invented departure penalty. Only Discord `404 / code 10007` confirms absence;
  outages, 403, 429 or generic 404 do not create penalties. Downloads fail closed
  when membership cannot be verified.
- Download authorization and actual file delivery both verify membership,
  cooldown and VIP entitlement. A 60-second single-use ticket is bound to the
  logged-in account; no client-supplied user IDs or entitlement flags are trusted.
- File delivery reads a private R2 object, verifies manifest key/size, atomically
  consumes the ticket, then streams an attachment. This does not revoke files
  already downloaded. An already-running transfer is not continuously revoked.
- SHA-256 is calculated by the authorized publishing script. Objects use
  `sha256/<digest>.jar` keys and should never be overwritten with other bytes.
  The Worker checks the content-addressed key and size; it does not buffer and
  rehash the whole object before streaming. Storage administrators are trusted.
- Hourly scheduled cleanup removes expired sessions, OAuth states, tickets,
  request counters and event records older than 7 days. User records have no
  automatic deletion; an operator deletion process/contact is needed at launch.

## Publish actual releases (operator only)

No release files are seeded and **no checkout is enabled**. Do not publish the
same client under two plan names and imply that a feature split exists.
After approving each real JAR and its distribution rights:

```sh
npm run publish:release -- free VERSION /path/to/approved-free.jar --remote
npm run publish:release -- plus VERSION /path/to/approved-vip.jar --remote
```

Use `--local` for a disposable local test. This script performs real writes in
`--remote` mode: R2 upload first, D1 manifest publication second. It uses your
local Wrangler authentication, never browser credentials. If D1 publication
fails, the private object can remain unlisted; rerun deliberately after diagnosis.
The script has not uploaded or published a real JAR in this session.

VIP entitlements currently require an authorized D1 operator to insert/update
`entitlements` for an already-linked user, using an expiry epoch in milliseconds.
There is intentionally no public admin grant endpoint or fake purchase-success
flow. A payment provider, signed verified webhooks, idempotent order storage,
refund/revocation handling and real licence policy remain to be implemented after
pricing and plan scope are approved. This is not a finished licensing product.

## Remaining before public launch

- Actual Cloudflare setup, custom domain, Discord app/guild/invite and secrets.
- Reliable bot hosting plus fail-closed gateway health and outage reconciliation.
- Approved Free/VIP feature split, actual loader binaries and release manifests.
- Payment/licensing work if sales are requested; legal/operator/privacy details,
  deletion workflow, retention review and redistribution/provenance checks.
- Real-account end-to-end OAuth/download tests, Windows/browser matrix and
  actual Windows/OBS/Discord capture validation. No new Minecraft run was
  performed during this website revision; prior client captures are identified.

`director.zip` was safely extracted to the ignored local reference cache. It
contains an animation/film skill, not a website skill. No bundled commands were
executed, no third-party runtime was installed into the website, and it was not
represented as a source of real client screenshots.
