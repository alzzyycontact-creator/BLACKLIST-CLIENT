// Operator-only: authenticated Wrangler uploads immutable content-addressed objects.
// No admin HTTP endpoint is exposed by the Worker.
import { readFileSync, writeFileSync, mkdtempSync, rmSync } from "node:fs";
import { createHash } from "node:crypto";
import { resolve, basename, join } from "node:path";
import { tmpdir } from "node:os";
import { execFileSync } from "node:child_process";
const [channel, version, path, mode] = process.argv.slice(2);
if (
  !["free", "plus"].includes(channel) ||
  !/^[a-zA-Z0-9._-]{1,60}$/.test(version || "") ||
  !path?.endsWith(".jar") ||
  !["--local", "--remote"].includes(mode)
)
  throw Error(
    "Usage: node scripts/publish-release.mjs free|plus VERSION path.jar --local|--remote",
  );
const file = resolve(path),
  bytes = readFileSync(file);
if (!bytes.length || bytes[0] !== 0x50 || bytes[1] !== 0x4b)
  throw Error("Expected a nonempty JAR/ZIP.");
const sha256 = createHash("sha256").update(bytes).digest("hex"),
  key = `sha256/${sha256}.jar`;
const filename = `BlackList-${channel}-${version}.jar`;
const dir = mkdtempSync(join(tmpdir(), "blacklist-publish-"));
const wrangler = resolve("node_modules/wrangler/bin/wrangler.js");
const run = (args) =>
  execFileSync(process.execPath, [wrangler, ...args], { stdio: "inherit" });
try {
  console.log(
    `Publishing ${basename(file)} (${bytes.length} bytes), SHA-256 ${sha256}`,
  );
  run([
    "r2",
    "object",
    "put",
    `blacklist-downloads/${key}`,
    "--file",
    file,
    "--content-type",
    "application/java-archive",
    mode,
  ]);
  const sql = `INSERT INTO releases(channel,version,object_key,filename,sha256,size,published) VALUES ('${channel}','${version}','${key}','${filename}','${sha256}',${bytes.length},1) ON CONFLICT(channel) DO UPDATE SET version=excluded.version,object_key=excluded.object_key,filename=excluded.filename,sha256=excluded.sha256,size=excluded.size,published=1;`;
  const manifest = join(dir, "release.sql");
  writeFileSync(manifest, sql);
  run(["d1", "execute", "blacklist-web", "--file", manifest, mode]);
  console.log("Manifest published. The R2 bucket MUST remain private.");
} finally {
  rmSync(dir, { recursive: true, force: true });
}
