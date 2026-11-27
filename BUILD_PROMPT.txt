# BUILD PROMPT — paste everything below this line into the AI

You are an expert Minecraft Fabric build engineer. Produce a runnable, rebranded Fabric client mod from the LiquidBounce source (pinned commit below), fully rebranded to **Blacklist**, then package it as a zip containing exactly ONE jar.

## IMPORTANT VERSION FACTS (2026)

- The pinned source targets Minecraft **26.2–26.3** (`gradle.properties` says `mod_mc_version=>26.2 <26.4`). Minecraft 26.x uses calendar versioning; the game ships **deobfuscated with no published mappings**, so Fabric Loom's mapping setup does NOT apply the classic way — the build uses the plain `java` Gradle plugin with `compileOnly` dependencies (Phase 2).
- Minecraft **1.21.11** is the LAST OBFUSCATED version. It HAS `client_mappings` and Yarn mappings, so a 1.21.11 build uses **Fabric Loom + Yarn** normally (Phase 3 port).
- MC 26.3 requires **Java 25**; MC 1.21.11 requires **Java 21**.
- The client source already contains ViaFabricPlus integration (`VfpCompatibility`, `ProtocolUtil` checks for 1.21.11). A 26.3 build CAN connect to 1.21.11 servers through ViaFabricPlus.

## GOAL

1. **Phase 1–2 (REQUIRED, known-good):** rebrand the source and build `blacklist-client.jar` for **MC 26.3** using the no-Loom recipe. Package as `blacklist-client.zip` (exactly one jar).
2. **Phase 3 (REQUIRED IF a real 1.21.11 game-jar target is demanded):** port the rebranded source to **MC 1.21.11** APIs, build with Loom + Yarn, package as `blacklist-client-1.21.11.zip` (exactly one jar). Expect a large compile-fix loop; the Phase 2 jar stays as the fallback deliverable.

## LEGAL CONTEXT

LiquidBounce is GPL-3.0. Keep the LICENSE file and "This file is part of LiquidBounce"-style attribution headers intact; add "modified by Blacklist (c) 2026" notices. Do not strip the license.

## PHASE 1 — Source, assets, rebrand

### 1a. Source

```bash
git clone https://github.com/CCBlueX/LiquidBounce liquidbounce-upstream
cd liquidbounce-upstream
git checkout 826ee0e1656a11f1f3a57075c81a485b4699a754   # v0.41.0 — matches the fork's decompiled sources exactly (MC 26.3)
```

### 1b. Brand assets

```bash
git clone -b arena/1d446cb0-blacklist-client https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT brand-repo
cp -r brand-repo/brand .
```

`brand/` contains: `blacklist-icon.png` (BL monogram, 512px transparent), `blacklist-wordmark.png`/`.svg` (BLACKLIST+ text logo), `blacklist-star.svg` (BL monogram vector for star logo slots).

### 1c. Rebrand — file/dir renames FIRST, using FULL relative-path rules (not per-segment)

| Old path | New path |
|---|---|
| `net/ccbluex/liquidbounce/…` | `net/blacklist/client/…` |
| `com/larpclient/…` and `com/larp/…` | `com/blacklist/…` |
| leftover `ccbluex` path segments | `blacklist` |
| `aslera-menu` / `aslera-premium-menu` theme folders | `blacklist-menu` / `blacklist-premium-menu` |
| `.aslera-bundled` marker | `.blacklist-bundled` |

Class-file names: `LiquidBounce`→`Blacklist`, `LiquidInstruction`→`BlacklistInstruction`, `Aslera`→`Blacklist`, `LarpClient`→`BlacklistClient`, `LARP`→`BLACKLIST`→`Blacklist`, `Lb(?=[A-Z])`→`Bl`, `lb-logo`→`blacklist-logo`, `aslera-flame`→`blacklist-icon`, `aslera-star`→`blacklist-star`.

### 1d. Rebrand — content replacements IN THIS ORDER (longest first), for .kt .java .json .properties .xml .html .js .css .svg .gradle .kts .toml .txt .md

1. `net.ccbluex.liquidbounce`→`net.blacklist.client`; `net/ccbluex/liquidbounce`→`net/blacklist/client`
2. `com.larpclient`/`com.larpclient`→`com.blacklist`/`com.blacklist`; `com.larp.`→`com.blacklist.`; slashes likewise
3. `CCBlueX`→`Blacklist` (EXCEPT LICENSE + GPL attribution headers — keep the original there)
4. `Liquid Bounce`→`Blacklist`; `LiquidBounce`→`Blacklist`; `LIQUIDBOUNCE`→`BLACKLIST`; `Liquidbounce`→`Blacklist`; `liquidBounce`→`blacklist`; `liquidbounce`→`blacklist`
5. `lb-logo`→`blacklist-logo`; `aslera-flame`→`blacklist-icon`; `aslera-star`→`blacklist-star`
6. `larpclient.com`→`blacklistclient.com`; `LarpClient`→`BlacklistClient`; `larpclient`→`blacklistclient`; `larp-client`→`blacklist-client`; `LARP`→`BLACKLIST`; `Larp`→`Blacklist`; `larp`→`blacklist`
7. `Aslera`→`Blacklist`; `ASLERA`→`BLACKLIST`; `aslera`→`blacklist`
8. Regex `Lb(?=[A-Z])`→`Bl`; token `\bLB\b`→`BL` (share-code prefix `"LB-"`→`"BL-"`) — do NOT touch ISO country data tables where `LB` = Lebanon
9. `LiquidInstruction`→`BlacklistInstruction`; `"LiquidLauncher"`→`"BlacklistLauncher"`; `"LiquidChat"`→`"BlacklistChat"`

**DO NOT rename** Minecraft liquid GAMEPLAY modules: `LiquidWalk`, `LiquidFiller`, `LiquidPlace`, `liquidwalk` package, `LiquidBlock`, `ModuleLiquid*`. Lower-case "liquid" in game contexts stays.

Kotlin `@Metadata` annotation `d2={…}` arrays contain plain class-name strings — the replacements above already cover them.

Avoid double-word artifacts: `AsleraPremiumLarp` must become `BlacklistPremiumCore` (not `BlacklistPremiumBlacklist`). After renaming, verify these WRONG trees do not exist: `net/blacklist/blacklist/…`, `com/blacklistclient/…` (move them to `net/blacklist/client/…` and `com/blacklist/…`).

Also update configs:
- `gradle.properties`: `mod_version=1.0.0`, `maven_group=net.blacklist`, `archives_base_name=blacklist-client` (keep loom/gradle settings otherwise). Leave `mod_mc_version` untouched in Phase 2 (26.2–26.4 is correct there).
- `fabric.mod.json`: `id`→`blacklistclient`, `name`→`Blacklist`, `authors`→`["Blacklist"]`, `version`→`1.0.0`, license stays GPL-3.0; icon → new brand icon; entrypoints point at renamed classes.
- Every `*.mixins.json`: renamed package + explicit class refs. DELETE any committed refmap JSONs (the build regenerates them).
- Config-root folder string becomes `Blacklist` (so configs live in `.minecraft/Blacklist/`).

Replace logo/icon assets (mod icon, Discord RPC assets, GUI watermark images, theme `img/` logos) with the `brand/` files — keep the ORIGINAL file names referenced by theme code (check `index.html`/JS) for compatibility, and keep GPL headers in SVGs with a "Modified by Blacklist" line added.

Final grep gate: `grep -rniE "ccbluex|liquidbounce|aslera|larp" --exclude-dir=.git --exclude=LICENSE .` must return only LICENSE/attributions (and the intentional `blacklistclient.com` URL).

## PHASE 2 — Build for MC 26.3 (no Loom; plain `java` plugin)

### 2a. Environment

- JDK 25 (e.g. `openjdk-25-jdk-headless`), Gradle 9.8.2+, internet access to `piston-meta.mojang.com`, `piston-data.mojang.com`, `maven.fabricmc.net`, `libraries.minecraft.net`, `repo.maven.apache.org`.

### 2b. Fetch dependencies — `scripts/fetch_deps.py`

Write and run a Python script that caches everything into `$DEPS_DIR` (e.g. `/tmp/blacklist-deps`):

1. Read `https://piston-meta.mojang.com/mc/game/version_manifest_v2.json` → find version `26.3` → its JSON → download `client.jar` (`downloads.client.url`) and all `libraries` (Linux rules) into `$DEPS_DIR/mc-libs/`.
2. From `https://maven.fabricmc.net/` download: `net/fabricmc/fabric-loader/<L>/fabric-loader-<L>.jar` (L=0.20.1 or newer), `net/fabricmc/sponge-mixin/<M>/sponge-mixin-<M>.jar` (M=0.17.4+mixin.0.8.7 or newer), and `net/fabricmc/fabric-api/fabric-api/<F>/fabric-api-<F>.jar` with F = a `0.160.5+26.3`-compatible release (resolve the newest `…+26.3` suffix from `fabric-api/maven-metadata.xml`). Extract the nested `META-INF/jars/*.jar` of fabric-api into `$DEPS_DIR/fabric-api/`.

### 2c. `build.gradle.kts`

```kotlin
plugins { java }
java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) }
repositories { mavenCentral() }
val depsDir = System.getenv("DEPS_DIR") ?: "/tmp/blacklist-deps"
dependencies {
    compileOnly(fileTree("$depsDir/fabric-api") { include("*.jar") })
    compileOnly(files(
        "$depsDir/minecraft-26.3.jar",
        "$depsDir/fabric-loader.jar",
        "$depsDir/sponge-mixin.jar",
        "org.ow2.asm:asm:9.10.1", "org.ow2.asm:asm-tree:9.10.1",   // mixin AP fix
        "org.ow2.asm:asm-analysis:9.10.1", "org.ow2.asm:asm-commons:9.10.1"
    ))
    annotationProcessor("org.ow2.asm:asm:9.10.1")
    annotationProcessor("org.ow2.asm:asm-tree:9.10.1")
}
tasks.jar { archiveBaseName.set("blacklist-client"); archiveVersion.set("1.0.0") }
```

Critical Mixin AP fix: without ASM 9.10.1 (`asm` + `asm-tree`) on the annotationProcessor and compileOnly classpaths, the Mixin AP dies with `NoClassDefFoundError: org/objectweb/asm/tree/MethodNode`.

Note: the upstream repo ships its own Loom buildscript — REPLACE the build files with this plain setup (or isolate the relevant source sets). Delete committed refmaps; regenerate nothing manually. Also keep the resources (assets/, assets/<id>/**, themes if bundled) so they land in the jar.

### 2d. Compile + package

```bash
DEPS_DIR=/tmp/blacklist-deps JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64 gradle clean jar --no-daemon
# output: build/libs/blacklist-client-1.0.0.jar
```

Then run `scripts/package.sh` (below) → `blacklist-client.zip` with exactly ONE jar. This jar runs on **MC 26.3** (Fabric Loader 0.20.1+, Fabric API on classpath is NOT needed at runtime for compiled mods? — VERIFY: since everything was compileOnly, declare Fabric API as a runtime dependency in `fabric.mod.json` `depends`, and instruct the user to install Fabric API normally in .minecraft/mods).

## PHASE 3 — Port to MC 1.21.11 (only for a true 1.21.11 jar)

1.21.11 is obfuscated-but-mapped: use **Fabric Loom + Yarn mappings** (standard `fabric-example-mod` buildscript; `minecraft_version=1.21.11`, yarn `1.21.11+build.<latest>`, loader latest 0.2x, Fabric API newest `…+1.21.11` from maven-metadata). JDK toolchain 21.

Then port the 26.3-only APIs — revert these across the codebase (compile-fix loop until `gradle build` passes):

| 26.3 API (current source) | 1.21.11 equivalent |
|---|---|
| `GuiGraphicsExtractor` + `extractRenderState(...)` | `GuiGraphics` draw calls (direct) |
| `InputConstants.Type.KEYBOARD`, `KeyEvent`, `MouseButtonEvent`, `CharacterEvent` | GLFW-based `InputConstants` key/mouse handling used in 1.21.11 (LWJGL GLFW callbacks / Fabric screen events) |
| `KeyMappingHelper.registerKeyMapping(...)` | `KeyBindingHelper.registerKeyBinding(...)` (fabric-api) |
| `HudElementRegistry.addLast(...)` | keep — exists in 1.21.11 fabric-api |
| `Identifier.fromNamespaceAndPath(...)` (`net.minecraft.resources`) | keep — exists in 1.21.11 |
| Everything the compiler flags | fix iteratively; mixins targeting renamed MC members need their targets updated to 1.21.11 Yarn/Mojang names |

`fabric.mod.json` `depends.minecraft` → `=1.21.11` (or `~1.21.11`). Package as `blacklist-client-1.21.11.zip` (same single-jar rule).

This phase is a LARGE rewrite (hundreds of call sites). If the port stalls, STOP and deliver the Phase 2 jar — it is fully functional on MC 26.3 and connects to 1.21.11 servers via ViaFabricPlus (built into the client).

## PACKAGING SCRIPT — `scripts/package.sh` (the "one zip, one jar" deliverable)

```bash
#!/usr/bin/env bash
set -euo pipefail
ARTIFACT_NAME="blacklist-client.jar"; ZIP_NAME="${2:-blacklist-client.zip}"; LIBS_DIR="${1:-build/libs}"
JAR=$(find "$LIBS_DIR" -maxdepth 1 -name '*.jar' ! -name '*-sources.jar' ! -name '*-javadoc.jar' \
  ! -name '*-dev.jar' ! -name '*-all.jar' ! -name '*-shadow.jar' -printf '%T@ %p\n' | sort -nr | head -1 | cut -d' ' -f2-)
[ -n "$JAR" ] || { echo "ERROR: no release jar in $LIBS_DIR" >&2; exit 1; }
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT; cp "$JAR" "$TMP/$ARTIFACT_NAME"
python3 - "$TMP/$ARTIFACT_NAME" <<'PY'
import sys, zipfile
with zipfile.ZipFile(sys.argv[1]) as z:
    names = z.namelist()
    bad = [n for n in names if "net/ccbluex" in n or "com/larp" in n]
    if bad: print("ERROR: unrenamed paths:", bad[:10], file=sys.stderr); sys.exit(1)
    if "fabric.mod.json" not in names: print("ERROR: fabric.mod.json missing", file=sys.stderr); sys.exit(1)
    meta = z.read("fabric.mod.json").decode("utf-8","replace").lower()
    for brand in ("liquidbounce","aslera","larpclient","ccbluex"):
        if brand in meta: print(f"ERROR: fabric.mod.json contains '{brand}'", file=sys.stderr); sys.exit(1)
    print(f"OK: {len(names)} entries")
PY
rm -f "$ZIP_NAME"
python3 - "$ZIP_NAME" "$TMP/$ARTIFACT_NAME" <<'PY'
import sys, zipfile
with zipfile.ZipFile(sys.argv[1], "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
    z.write(sys.argv[2], "blacklist-client.jar")
with zipfile.ZipFile(sys.argv[1]) as z:
    assert z.namelist() == ["blacklist-client.jar"] and z.testzip() is None
print("OK:", sys.argv[1])
PY
ls -la "$ZIP_NAME"
```

## ACCEPTANCE CHECKLIST

1. Phase 2: `blacklist-client.zip` with exactly one jar; jar has no `net/ccbluex`/`com/larp` paths; `fabric.mod.json` clean (`blacklistclient`, MC 26.3 deps); builds without errors.
2. Phase 3 (if attempted): `blacklist-client-1.21.11.zip` with exactly one jar; `depends.minecraft` = 1.21.11; Loom build passes.
3. In-game (Phase 2): loads on Fabric + MC 26.3; watermark/menu/config folder show "Blacklist"; can connect to 1.21.11 servers via ViaFabricPlus.
4. LICENSE + GPL-3 attributions preserved.

## TROUBLESHOOTING

- Mixin AP `NoClassDefFoundError: org/objectweb/asm/tree/MethodNode` → add ASM 9.10.1 (asm + asm-tree) to annotationProcessor + compileOnly.
- Unresolved rebrand references → grep case-insensitively for `ccbluex|liquidbounce|aslera|larp` and fix every hit (mixin JSONs, @Metadata strings).
- Wrong trees after rename (`net/blacklist/blacklist`, `com/blacklistclient`) → merge into `net/blacklist/client` / `com/blacklist`.
- Loom sources-remap failures on 26.x → expected (no mappings); use plain `compileOnly`/`implementation`, not `modImplementation`, in the no-Loom setup.
- Gradle memory: `org.gradle.jvmargs=-Xmx4G`.

## FINAL DELIVERABLE

Report: built jar names, zip paths, checklist results, and every deviation (with reason).
