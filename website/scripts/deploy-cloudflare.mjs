#!/usr/bin/env node
// Cloudflare production deploy — sahibin yapacağı tek iş kendi makinesinde
// `npx wrangler login` demek ve gizli değerleri (varsa) istem üzerine kendi
// terminaline yazmak. Bu script geri kalan her şeyi yapar:
//   build -> D1 bul/yarat + wrangler.jsonc database_id güncelle -> R2 hazırla
//   -> remote migration -> secret kontrolü -> wrangler deploy
//
// Kullanım:
//   cd website
//   npm ci
//   npx wrangler login                 (bir kez, hesap sahibi)
//   node scripts/deploy-cloudflare.mjs --set-secrets   (eksik secret'ları sorar)
//   node scripts/deploy-cloudflare.mjs                 (sonrakiler: tek komut)
// CI: CLOUDFLARE_API_TOKEN + CLOUDFLARE_ACCOUNT_ID env ile login gerekmez.
import { spawnSync } from 'node:child_process';
import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import readline from 'node:readline/promises';

const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');
const CI = process.argv.includes('--ci');
const SET_SECRETS = process.argv.includes('--set-secrets');
const DB_NAME = 'blacklist-web';
const BUCKET = 'blacklist-downloads';
const REQUIRED_SECRETS = [
  'DISCORD_CLIENT_SECRET', 'DISCORD_BOT_TOKEN', 'BOT_EVENT_SECRET',
  'PADDLE_API_KEY', 'PADDLE_WEBHOOK_SECRET',
  'PADDLE_PRICE_7D', 'PADDLE_PRICE_30D', 'PADDLE_PRICE_LIFETIME',
  'ADMIN_SECRET',
];

const run = (args, opts = {}) => {
  const r = spawnSync('npx', ['wrangler', ...args], { cwd: ROOT, encoding: 'utf8', ...opts });
  return { status: r.status, out: `${r.stdout || ''}\n${r.stderr || ''}` };
};
const step = (msg) => console.log(`\n== ${msg}`);
const fail = (msg) => { console.error(`\nHATA: ${msg}`); process.exit(1); };
function parseJson(text) {
  const i = text.indexOf('[');
  const j = text.indexOf('{');
  const start = i >= 0 && (j < 0 || i < j) ? i : j;
  if (start < 0) return null;
  try { return JSON.parse(text.slice(start)); } catch { return null; }
}

// 0) Kimlik kontrolü
step('Cloudflare kimliği kontrol ediliyor');
const who = run(['whoami']);
if (!/You are logged in|accounts/i.test(who.out) && !process.env.CLOUDFLARE_API_TOKEN) {
  console.log(who.out.trim().split('\n').slice(-3).join('\n'));
  fail('Cloudflare oturumu yok. Kendi makinenizde bir kez şunu çalıştırın:  npx wrangler login\n(CI için CLOUDFLARE_API_TOKEN + CLOUDFLARE_ACCOUNT_ID secret:ları yeterli.)');
}
console.log('kimlik tamam');

// 1) Build
step('Site derleniyor (npm run build)');
const build = spawnSync(process.platform === 'win32' ? 'npm.cmd' : 'npm', ['run', 'build'], { cwd: ROOT, encoding: 'utf8', stdio: 'inherit' });
if (build.status !== 0) fail('build başarısız — yukarıdaki hataya bakın.');

// 2) D1 bul veya yarat, database_id'yi wrangler.jsonc'ye yaz
step(`D1 veritabanı hazır (${DB_NAME})`);
const listRes = run(['d1', 'list', '--json']);
let dbs = parseJson(listRes.out);
if (!Array.isArray(dbs)) fail(`wrangler d1 list okunamadı:\n${listRes.out.slice(-800)}`);
let db = dbs.find((d) => d.name === DB_NAME);
if (!db) {
  const created = run(['d1', 'create', DB_NAME, '--json']);
  db = parseJson(created.out);
  if (!db?.uuid) fail(`D1 oluşturulamadı:\n${created.out.slice(-800)}`);
  console.log(`D1 oluşturuldu: ${db.uuid}`);
}
const cfgPath = join(ROOT, 'wrangler.jsonc');
let cfg = readFileSync(cfgPath, 'utf8');
if (!/"database_id":\s*"[^"]+"/.test(cfg)) fail('wrangler.jsonc içinde database_id bulunamadı.');
cfg = cfg.replace(/"database_id":\s*"[^"]+"/, `"database_id": "${db.uuid}"`);
writeFileSync(cfgPath, cfg);
console.log(`database_id güncellendi: ${db.uuid}`);

// 3) R2 bucket hazırla (yoksa yarat)
step(`R2 bucket hazır (${BUCKET})`);
const buckets = run(['r2', 'bucket', 'list']);
if (!buckets.out.includes(BUCKET)) {
  const made = run(['r2', 'bucket', 'create', BUCKET]);
  if (made.status !== 0) fail(`R2 bucket oluşturulamadı:\n${made.out.slice(-800)}`);
  console.log('R2 bucket oluşturuldu.');
} else console.log('R2 bucket zaten var.');

// 4) Remote migration'lar
step('Veritabanı migration remote uygulanıyor');
const mig = run(['d1', 'migrations', 'apply', DB_NAME, '--remote']);
console.log(mig.out.trim().split('\n').slice(-6).join('\n'));
if (mig.status !== 0) fail('migration başarısız.');

// 5) Secret'lar: eksik varsa sahibe sor (yerel, gizli giriş) ya da CI için uyar
step('Secret kontrolü');
const secretList = run(['secret', 'list']);
const have = new Set([...secretList.out.matchAll(/"name":\s*"([A-Z_0-9]+)"/g)].map((m) => m[1]));
if (!have.size && secretList.out.includes('name')) {
  for (const line of secretList.out.split('\n')) {
    const m = line.match(/([A-Z][A-Z_0-9]{3,})/);
    if (m) have.add(m[1]);
  }
}
const missing = REQUIRED_SECRETS.filter((s) => !have.has(s));
if (missing.length) {
  console.log(`Eksik secret (${missing.length}): ${missing.join(', ')}`);
  console.log('Bunlar girilmeden Discord girişi / ödeme kapalı kalır; site yine deploy edilir.');
  if (SET_SECRETS && !CI) {
    const rl = readline.createInterface({ input: process.stdin, output: process.stdout });
    for (const name of missing) {
      const value = await rl.question(`${name} değerini yapıştırın (boş = atla): `);
      if (!value.trim()) continue;
      const put = spawnSync('npx', ['wrangler', 'secret', 'put', name], { cwd: ROOT, input: `${value.trim()}\n`, encoding: 'utf8' });
      console.log(put.status === 0 ? `${name} kaydedildi.` : `${name} kaydedilemedi:\n${(put.stdout || '') + (put.stderr || '')}`);
    }
    rl.close();
  } else if (CI) {
    console.log('CI: secret değerleri Cloudflare Dashboard > Worker > Settings > Variables içinde tanımlanmalı (script sohbete/CI loguna değer sızdırmaz).');
  } else {
    console.log('Doldurmak için: node scripts/deploy-cloudflare.mjs --set-secrets');
  }
} else console.log('tüm secret tanımlı');

// 6) Deploy
step('Deploy ediliyor');
const dep = run(['deploy']);
console.log(dep.out.trim().split('\n').slice(-12).join('\n'));
if (dep.status !== 0) fail('deploy başarısız — yukarıdaki satırlara bakın.');
const urlMatch = dep.out.match(/https:\/\/[^\s"']+/);
console.log(`\nTAMAM${urlMatch ? ` — canlı adres: ${urlMatch[0]}` : ''}`);
console.log('Sonraki adım(lar): adresi docs/DEPLOY-CLOUDFLARE-RAILWAY.md içindeki listeden doğrula;');
console.log('Railway için CLOUDFLARE_ORIGIN değişkenine bu adresi gir.');
