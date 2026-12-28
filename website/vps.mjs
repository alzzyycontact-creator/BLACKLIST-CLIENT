// VPS tam-yığın sunucu: Cloudflare Worker kodunu (worker/index.ts) Node içinde
// SQLite + yerel dosya shim'leriyle çalıştırır. Tek süreç: site + API + lisans.
// Gereksinim: Node >= 22.18 (tip soyma + node:sqlite gömülü gelir).
// Başlatma: npm run build && node vps.mjs   (env: PORT, DATA_DIR, APP_ORIGIN, ...)
// worker/index.ts DEĞİŞTİRİLMEZ — D1/R2 oturumları bu dosyada taklit edilir.
import http from 'node:http';
import { existsSync, mkdirSync, readFileSync, readdirSync, statSync, writeFileSync, rmSync } from 'node:fs';
import { extname, join, normalize, dirname } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';
import { DatabaseSync } from 'node:sqlite';

const HERE = dirname(fileURLToPath(import.meta.url));
const TYPES = {
  '.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8',
  '.mjs': 'text/javascript; charset=utf-8', '.css': 'text/css; charset=utf-8',
  '.json': 'application/json', '.png': 'image/png', '.jpg': 'image/jpeg',
  '.svg': 'image/svg+xml', '.ico': 'image/x-icon', '.woff2': 'font/woff2',
  '.woff': 'font/woff', '.jar': 'application/java-archive',
  '.txt': 'text/plain; charset=utf-8', '.webmanifest': 'application/manifest+json',
  '.webp': 'image/webp',
};
const clean = (v) => (v === undefined ? null : v);

class Bound {
  constructor(stmt, params) { this.stmt = stmt; this.params = params.map(clean); }
  bind(...p) { return new Bound(this.stmt, p); }
  first() { return this.stmt.get(...this.params) ?? null; }
  all() { return { results: this.stmt.all(...this.params), success: true }; }
  run() { const r = this.stmt.run(...this.params); return { success: true, meta: { changes: Number(r.changes ?? 0) } }; }
}

export function createDB(dbPath) {
  mkdirSync(dirname(dbPath), { recursive: true });
  const db = new DatabaseSync(dbPath);
  db.exec('PRAGMA foreign_keys=ON; PRAGMA journal_mode=WAL;');
  const shim = {
    prepare(sql) { return new Bound(db.prepare(sql), []); },
    batch(stmts) { return stmts.map((s) => (s instanceof Bound ? s.run() : { success: true })); },
    exec(sql) { db.exec(sql); },
    _db: db,
  };
  return shim;
}

export function applyMigrations(shim, migrationsDir) {
  const db = shim._db;
  db.exec('CREATE TABLE IF NOT EXISTS _migrations (name TEXT PRIMARY KEY, applied_at INTEGER NOT NULL)');
  const done = new Set(db.prepare('SELECT name FROM _migrations').all().map((r) => r.name));
  for (const file of readdirSync(migrationsDir).filter((f) => f.endsWith('.sql')).sort()) {
    if (done.has(file)) continue;
    db.exec(readFileSync(join(migrationsDir, file), 'utf8'));
    db.prepare('INSERT INTO _migrations(name, applied_at) VALUES (?, ?)').run(file, Date.now());
    console.log(`migration uygulandı: ${file}`);
  }
}

export function createDownloads(dir) {
  mkdirSync(dir, { recursive: true });
  const resolve = (key) => {
    const p = join(dir, normalize(key).replace(/^(\.\.[/\\])+/, ''));
    if (!p.startsWith(dir)) throw new Error('kötü anahtar');
    return p;
  };
  return {
    async get(key) {
      const p = resolve(key);
      if (!existsSync(p)) return null;
      const bytes = readFileSync(p);
      const stream = new ReadableStream({ start(c) { c.enqueue(bytes); c.close(); } });
      return { body: stream, size: bytes.length };
    },
    async put(key, value) {
      const p = resolve(key);
      mkdirSync(dirname(p), { recursive: true });
      const bytes = value instanceof Uint8Array ? value : new Uint8Array(await new Response(value).arrayBuffer());
      writeFileSync(p, bytes);
      return { key, size: bytes.length };
    },
    async head(key) {
      const p = resolve(key);
      return existsSync(p) ? { size: statSync(p).size } : null;
    },
    async delete(key) { rmSync(resolve(key), { force: true }); },
  };
}

export function createAssets(distDir) {
  return {
    async fetch(req) {
      const url = new URL(req.url);
      const cleanPath = normalize(url.pathname).replace(/^(\.\.[/\\])+/, '/');
      let file = join(distDir, cleanPath);
      if (!file.startsWith(distDir) || !existsSync(file) || statSync(file).isDirectory()) {
        file = join(distDir, 'index.html');
      }
      const ext = extname(file).toLowerCase();
      const headers = { 'Content-Type': TYPES[ext] || 'application/octet-stream' };
      if (file.includes('/assets/')) headers['Cache-Control'] = 'public, max-age=31536000, immutable';
      else if (ext === '.html') headers['Cache-Control'] = 'no-cache';
      return new Response(readFileSync(file), { headers });
    },
  };
}

export function createEnv({ dataDir, distDir, migrationsDir, vars = {} }) {
  const DB = createDB(join(dataDir, 'blacklist.db'));
  applyMigrations(DB, migrationsDir);
  return {
    DB,
    DOWNLOADS: createDownloads(join(dataDir, 'downloads')),
    ASSETS: createAssets(distDir),
    APP_ORIGIN: vars.APP_ORIGIN || '',
    DISCORD_CLIENT_ID: vars.DISCORD_CLIENT_ID || '',
    DISCORD_CLIENT_SECRET: vars.DISCORD_CLIENT_SECRET || '',
    DISCORD_BOT_TOKEN: vars.DISCORD_BOT_TOKEN || '',
    DISCORD_GUILD_ID: vars.DISCORD_GUILD_ID || '',
    DISCORD_INVITE_URL: vars.DISCORD_INVITE_URL || '',
    BOT_EVENT_SECRET: vars.BOT_EVENT_SECRET || '',
    PADDLE_API_KEY: vars.PADDLE_API_KEY || '',
    PADDLE_WEBHOOK_SECRET: vars.PADDLE_WEBHOOK_SECRET || '',
    PADDLE_PRICE_ID: vars.PADDLE_PRICE_ID || '',
    PADDLE_PRICE_7D: vars.PADDLE_PRICE_7D || '',
    PADDLE_PRICE_30D: vars.PADDLE_PRICE_30D || '',
    PADDLE_PRICE_LIFETIME: vars.PADDLE_PRICE_LIFETIME || '',
    PLUS_DAYS: vars.PLUS_DAYS || '',
    ADMIN_SECRET: vars.ADMIN_SECRET || '',
  };
}

async function importWorker() {
  try {
    return (await import(pathToFileURL(join(HERE, 'worker/index.ts')).href)).default;
  } catch (err) {
    console.error('worker/index.ts yüklenemedi. Node >= 22.18 gerekli (tip soyma).', err);
    process.exit(1);
  }
}

async function toRequest(req) {
  const url = `http://${req.headers.host || 'localhost'}${req.url || '/'}`;
  const headers = new Headers();
  for (let i = 0; i < req.rawHeaders.length; i += 2) headers.append(req.rawHeaders[i], req.rawHeaders[i + 1]);
  const method = (req.method || 'GET').toUpperCase();
  let body;
  if (method !== 'GET' && method !== 'HEAD') {
    const chunks = [];
    let total = 0;
    for await (const chunk of req) {
      total += chunk.length;
      if (total > 8 * 1024 * 1024) throw new Error('gövde çok büyük');
      chunks.push(chunk);
    }
    body = Buffer.concat(chunks);
    if (body.length === 0) body = undefined;
  }
  return new Request(url, { method, headers, body, redirect: 'manual' });
}

async function sendResponse(res, resp) {
  const headers = {};
  resp.headers.forEach((v, k) => { headers[k] = v; });
  res.writeHead(resp.status, headers);
  if (!resp.body) return res.end();
  const reader = resp.body.getReader();
  while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    res.write(value);
  }
  res.end();
}

export async function startServer() {
  const port = Number(process.env.PORT || 8080);
  const dataDir = process.env.DATA_DIR || join(HERE, 'data');
  const env = createEnv({
    dataDir,
    distDir: join(HERE, 'dist'),
    migrationsDir: join(HERE, 'migrations'),
    vars: process.env,
  });
  if (!env.APP_ORIGIN) env.APP_ORIGIN = `http://localhost:${port}`;
  const worker = await importWorker();

  const server = http.createServer(async (req, res) => {
    try {
      const pathname = new URL(req.url || '/', 'http://localhost').pathname;
      if (pathname === '/health') {
        res.writeHead(200, { 'Content-Type': 'application/json' });
        return res.end(JSON.stringify({ ok: true, service: 'blacklist-web-vps' }));
      }
      const request = await toRequest(req);
      const resp = await worker.fetch(request, env);
      await sendResponse(res, resp);
    } catch (err) {
      console.error('istek hatası:', err);
      if (!res.headersSent) res.writeHead(503, { 'Content-Type': 'application/json' });
      res.end(JSON.stringify({ error: 'service_unavailable', message: 'Servis şu an kullanılamıyor.' }));
    }
  });

  // Saatlik temizlik: Worker scheduled() ile aynı iş.
  const cleanup = () => worker.scheduled?.({}, env)?.catch?.((e) => console.error('temizlik hatası:', e));
  setInterval(cleanup, 60 * 60 * 1000).unref?.();
  setTimeout(cleanup, 10_000).unref?.();

  server.listen(port, '0.0.0.0', () => console.log(`blacklist-web-vps listening on 0.0.0.0:${port} (data=${dataDir})`));
  return server;
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  startServer();
}
