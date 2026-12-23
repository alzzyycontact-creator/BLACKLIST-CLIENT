// Railway (ve her genel Node hostu) için bağımlılıksız üretim sunucusu.
// - dist/ altındaki siteyi sunar (SPA fallback ile)
// - GET /health -> Railway healthcheck
// - /api/* isteklerini CLOUDFLARE_ORIGIN adresindeki Cloudflare Worker'a vekiller.
//   Production API Worker'dır; bu sunucu yedek/önizleme katmanıdır.
// Kullanım: npm run build && PORT=3000 node server.mjs
import http from 'node:http';
import { createReadStream, existsSync, statSync } from 'node:fs';
import { extname, join, normalize } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(fileURLToPath(new URL('.', import.meta.url)), 'dist');
const port = Number(process.env.PORT || 8080);
const upstream = (process.env.CLOUDFLARE_ORIGIN || '').replace(/\/$/, '');

const TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.mjs': 'text/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.woff2': 'font/woff2',
  '.woff': 'font/woff',
  '.jar': 'application/java-archive',
  '.txt': 'text/plain; charset=utf-8',
  '.webmanifest': 'application/manifest+json',
};

function sendJson(res, status, body) {
  const data = JSON.stringify(body);
  res.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8', 'Content-Length': Buffer.byteLength(data) });
  res.end(data);
}

async function proxy(req, res) {
  if (!upstream) {
    return sendJson(res, 503, { error: 'upstream_not_configured', message: 'CLOUDFLARE_ORIGIN tanımlı değil; API şu an kapalı.' });
  }
  const target = upstream + req.url;
  const headers = { ...req.headers };
  delete headers.host;
  headers['x-forwarded-host'] = req.headers.host || '';
  headers['x-forwarded-proto'] = 'https';
  // Gövdeyi olduğu gibi aktar (webhook imzaları da dahil).
  const chunks = [];
  for await (const chunk of req) chunks.push(chunk);
  const body = chunks.length ? Buffer.concat(chunks) : undefined;
  try {
    const up = await fetch(target, { method: req.method, headers, body, redirect: 'manual' });
    const outHeaders = {};
    for (const [k, v] of up.headers) {
      if (k === 'transfer-encoding' || k === 'connection') continue;
      outHeaders[k] = v;
    }
    res.writeHead(up.status, outHeaders);
    if (up.body) {
      for await (const chunk of up.body) res.write(chunk);
    }
    res.end();
  } catch (err) {
    sendJson(res, 502, { error: 'upstream_unreachable', message: String(err?.message || err) });
  }
}

const server = http.createServer((req, res) => {
  const url = new URL(req.url || '/', 'http://localhost');
  if (url.pathname === '/health') {
    return sendJson(res, 200, { ok: true, service: 'blacklist-web', dist: existsSync(join(root, 'index.html')), upstream: !!upstream });
  }
  if (url.pathname.startsWith('/api/')) return proxy(req, res);

  const clean = normalize(url.pathname).replace(/^(\.\.[/\\])+/, '/');
  let file = join(root, clean);
  if (!file.startsWith(root) || !existsSync(file) || statSync(file).isDirectory()) {
    file = join(root, 'index.html'); // SPA fallback
  }
  const ext = extname(file).toLowerCase();
  const headers = { 'Content-Type': TYPES[ext] || 'application/octet-stream' };
  if (file.includes('/assets/') || file.includes('\\assets\\')) headers['Cache-Control'] = 'public, max-age=31536000, immutable';
  else if (ext === '.html') headers['Cache-Control'] = 'no-cache';
  res.writeHead(200, headers);
  createReadStream(file).pipe(res);
});

server.listen(port, '0.0.0.0', () => {
  console.log(`blacklist-web listening on 0.0.0.0:${port} upstream=${upstream || '(yok)'}`);
});
