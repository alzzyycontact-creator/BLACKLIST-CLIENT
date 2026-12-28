// VPS sürümü: JAR'ı DATA_DIR/downloads altına content-addressed yazar ve
// releases satırını SQLite'a işler (publish-release.mjs'in VPS karşılığı).
// Kullanım: DATA_DIR=/data node scripts/publish-release-vps.mjs plus 0.2.7 dosya.jar
import { readFileSync } from 'node:fs';
import { createHash } from 'node:crypto';
import { resolve, basename, dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { createEnv } from '../vps.mjs';

const [channel, version, path] = process.argv.slice(2);
if (!['free', 'plus'].includes(channel) || !/^[a-zA-Z0-9._-]{1,60}$/.test(version || '') || !path?.endsWith('.jar')) {
  throw Error('Usage: node scripts/publish-release-vps.mjs free|plus VERSION path.jar');
}
const file = resolve(path);
const bytes = readFileSync(file);
if (!bytes.length || bytes[0] !== 0x50 || bytes[1] !== 0x4b) throw Error('Expected a nonempty JAR/ZIP.');
const sha256 = createHash('sha256').update(bytes).digest('hex');
const key = `sha256/${sha256}.jar`;
const filename = `BlackList-${channel}-${version}.jar`;
const HERE = dirname(fileURLToPath(import.meta.url));
const env = createEnv({
  dataDir: process.env.DATA_DIR || join(HERE, '..', 'data'),
  distDir: join(HERE, '..', 'dist'),
  migrationsDir: join(HERE, '..', 'migrations'),
  vars: process.env,
});
await env.DOWNLOADS.put(key, bytes);
env.DB.prepare(
  `INSERT INTO releases(channel,version,object_key,filename,sha256,size,published)
   VALUES (?,?,?,?,?,?,1)
   ON CONFLICT(channel) DO UPDATE SET version=excluded.version,object_key=excluded.object_key,
     filename=excluded.filename,sha256=excluded.sha256,size=excluded.size,published=1`,
).bind(channel, version, key, filename, sha256, bytes.length).run();
console.log(`Yayınlandı: ${basename(file)} (${bytes.length} bayt) SHA-256 ${sha256} -> ${key}`);
console.log('downloads klasörü herkese açık olmamalı; indirme yine /api/downloads/file akışından yapılır.');
