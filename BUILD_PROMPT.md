# BUILD PROMPT — paste everything below this line into the AI

You are an expert Minecraft Fabric build engineer. Your job is to produce a runnable, rebranded Fabric client mod for Minecraft 1.21.11 and package it. Follow the steps exactly, in order.

## GOAL

Build ONE working Fabric mod jar named `blacklist-client.jar` for **Minecraft 1.21.11** from the LiquidBounce source (pinned commit below), fully rebranded to **Blacklist**, then create `blacklist-client.zip` that contains **exactly ONE file** — that jar. Nothing else goes in the zip.

## LEGAL CONTEXT

LiquidBounce is GPL-3.0 licensed. This fork MUST stay GPL-3.0: keep the LICENSE file, keep "This file is part of LiquidBounce"-style attribution headers in source files, and add a notice that this is a modified fork named Blacklist. Rebranding the brand strings is fine; stripping the license is not.

## STEP 1 — Get the exact upstream source

```bash
git clone https://github.com/CCBlueX/LiquidBounce liquidbounce-upstream
cd liquidbounce-upstream
git checkout 826ee0e1656a11f1f3a57075c81a485b4699a754   # "release: 0.41.0" — the exact build this fork is based on; targets MC 1.21.11
```

Do NOT use a different commit. The rebrand mapping below matches this source tree.

## STEP 2 — Fetch the brand assets

```bash
git clone -b arena/1d446cb0-blacklist-client https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT brand-repo
cp -r brand-repo/brand .
```

The `brand/` folder contains:
- `blacklist-icon.png` — 512x512 BL monogram icon (transparent, white letters)
- `blacklist-wordmark.png` — BLACKLIST+ text logo raster
- `blacklist-wordmark.svg` — BLACKLIST+ text logo vector
- `blacklist-star.svg` — BL monogram vector for star-shaped logo slots

## STEP 3 — Apply the rebrand

### 3a. Rename files and directories FIRST (bottom-up, deepest paths first)

Use **full relative path rules**, not per-segment rules (naive segment renaming creates wrong nesting):

| Old path (anywhere in tree) | New path |
|---|---|
| `net/ccbluex/liquidbounce/…` | `net/blacklist/client/…` |
| `com/larpclient/…` | `com/blacklist/…` |
| `com/larp/…` | `com/blacklist/…` |
| any leftover `ccbluex` segment | `blacklist` |
| `aslera-menu` (theme folder) | `blacklist-menu` |
| `aslera-premium-menu` (theme folder) | `blacklist-premium-menu` |
| `.aslera-bundled` marker file | `.blacklist-bundled` |

Then rename class files by string rules (also inside file names only, not contents yet):
- `LiquidBounce` → `Blacklist` (e.g. `LiquidBounce.kt` → `Blacklist.kt`)
- `LiquidInstruction` → `BlacklistInstruction`
- `Aslera` → `Blacklist` (e.g. `AsleraSky.java` → `BlacklistSky.java` — apply wherever present)
- `LarpClient` → `BlacklistClient`, `LARP` → `BLACKLIST` then `Larp` → `Blacklist`
- `lb-logo` → `blacklist-logo`, `aslera-flame` → `blacklist-icon`, `aslera-star` → `blacklist-star`

### 3b. Rewrite file contents (apply replacements in THIS order, longest/most specific first)

All text files: `.kt`, `.java`, `.json`, `.properties`, `.xml`, `.html`, `.js`, `.css`, `.svg`, `.gradle`, `.kts`, `.toml`, `.txt`, `.md`.

1. `net.ccbluex.liquidbounce` → `net.blacklist.client`
2. `net/ccbluex/liquidbounce` → `net/blacklist/client`
3. `com.larpclient` → `com.blacklist` and `com/larpclient` → `com/blacklist`
4. `com.larp.` → `com.blacklist.` and `com/larp/` → `com/blacklist/`
5. `CCBlueX` → `Blacklist` (EXCEPT inside LICENSE file and license attribution headers, where the original must stay)
6. `Liquid Bounce` → `Blacklist`; `LiquidBounce` → `Blacklist`; `LIQUIDBOUNCE` → `BLACKLIST`; `Liquidbounce` → `Blacklist`; `liquidBounce` → `blacklist`; `liquidbounce` → `blacklist`
7. `lb-logo` → `blacklist-logo`; `aslera-flame` → `blacklist-icon`; `aslera-star` → `blacklist-star`
8. `larpclient.com` → `blacklistclient.com`; `LarpClient` → `BlacklistClient`; `larpclient` → `blacklistclient`; `larp-client` → `blacklist-client`; `LARP` → `BLACKLIST`; `Larp` → `Blacklist`; `larp` → `blacklist`
9. `Aslera` → `Blacklist`; `ASLERA` → `BLACKLIST`; `aslera` → `blacklist`
10. Regex `Lb(?=[A-Z])` → `Bl` (class identifiers like `LbAddon` → `BlAddon`)
11. Standalone token `\bLB\b` → `BL` (e.g. share-code prefix `"LB-"` → `"BL-"`) — but do NOT touch country-code data tables where `LB` means Lebanon
12. `LiquidInstruction` → `BlacklistInstruction`; the strings `LiquidLauncher` → `BlacklistLauncher` and `"LiquidChat"` → `"BlacklistChat"` (notifications only)

**DO NOT rename** gameplay modules about Minecraft liquids — they are features, not brand:
`LiquidWalk`, `LiquidFiller`, `LiquidPlace`, `liquidwalk` package, `LiquidBlock`, `LiquidInteraction`, `ModuleLiquid*`. The word "liquid" in lower-case in game contexts stays.

Kotlin `@Metadata` annotations embed plain class-name strings inside `d2={…}` arrays — the plain replacements above already cover them. Do not try to parse them specially.

### 3c. Update build/metadata configs

- `fabric.mod.json`: `id` → `blacklistclient`, `name` → `Blacklist`, `authors` → `["Blacklist"]`, `version` → `1.0.0`, `license` stays `GPL-3.0`. Keep upstream `depends` values (fabricloader, fabric-api, minecraft, java) EXCEPT make sure `minecraft` declares `~1.21.11` and entrypoints point at the renamed classes (`net.blacklist.client.Blacklist` etc.). Mod icon → point to the new icon asset (Step 4).
- Every mixin config JSON (`*.mixins.json`): replace `net.ccbluex.liquidbounce` → `net.blacklist.client`, `com.larpclient`/`com.larp` → `com.blacklist` in the `package` field and every explicit class ref. If a compiled refmap JSON is committed to the repo, DELETE it — the build regenerates it; committed refmaps break the build.
- `gradle.properties` / root `build.gradle.kts`: change archive/base name so the produced jar is `blacklist-client-<version>.jar`; keep everything else (mappings, loom version, java version) exactly as upstream.
- Any place that writes config folders: the config root folder name string should become `Blacklist` (e.g. `.minecraft/Blacklist/`) — it becomes `Blacklist` automatically via rule 6/9 if it was derived from the client name; double-check the string literal that builds the root folder path.

## STEP 4 — Replace logo/icon assets

- Mod icon (`fabric.mod.json` `icon`, typically `assets/<id>/icon.png`): place 16/32/64 px PNGs generated from `brand/blacklist-icon.png`.
- Any bundled Discord RPC assets, GUI watermark/logo images, theme `img/` logos: replace with the brand files. In both theme folders (`blacklist-menu`, `blacklist-premium-menu`), replace the old star logo SVG with `brand/blacklist-star.svg` and the old text-logo SVG with `brand/blacklist-wordmark.svg` (keep the ORIGINAL file names referenced by the theme code — check `index.html`/JS for which file names are used and keep them consistent).
- Keep all GPL attribution comments in SVG/XML headers; add "Modified by Blacklist (c) 2026" where the original author header existed.

## STEP 5 — Build

- Use **JDK 21** (or whatever the pinned commit's gradle config requires — check `build.gradle.kts` toolchain).
- Run: `./gradlew build --no-daemon` (Linux/macOS) or `gradlew.bat build` (Windows). First run downloads Minecraft 1.21.11 + mappings + dependencies; allow 10–30+ minutes.
- If the project exposes multiple MC-version targets, pick **1.21.11** (the pinned commit's default target is already 1.21.11).

## STEP 6 — Package and verify

Use this script (save as `scripts/package.sh`, `chmod +x`), or reproduce its logic exactly. The zip MUST contain exactly ONE file:

```bash
#!/usr/bin/env bash
# Packages the remapped release jar as the ONLY file inside blacklist-client.zip.
set -euo pipefail
ARTIFACT_NAME="blacklist-client.jar"
ZIP_NAME="blacklist-client.zip"
LIBS_DIR="${1:-build/libs}"
JAR=$(find "$LIBS_DIR" -maxdepth 1 -name '*.jar' \
  ! -name '*-sources.jar' ! -name '*-javadoc.jar' \
  ! -name '*-dev.jar' ! -name '*-all.jar' ! -name '*-shadow.jar' \
  -printf '%T@ %p\n' 2>/dev/null | sort -nr | head -1 | cut -d' ' -f2-)
[ -n "$JAR" ] || { echo "ERROR: no release jar in $LIBS_DIR" >&2; exit 1; }
echo "Release jar: $JAR"
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
cp "$JAR" "$TMP/$ARTIFACT_NAME"
python3 - "$TMP/$ARTIFACT_NAME" <<'PY'
import sys, zipfile
jar = sys.argv[1]
with zipfile.ZipFile(jar) as z:
    names = z.namelist()
    bad = [n for n in names if "net/ccbluex" in n or "com/larp" in n]
    if bad:
        print("ERROR: unrenamed paths inside jar:", bad[:10], file=sys.stderr); sys.exit(1)
    if "fabric.mod.json" not in names:
        print("ERROR: fabric.mod.json missing", file=sys.stderr); sys.exit(1)
    meta = z.read("fabric.mod.json").decode("utf-8", "replace").lower()
    for brand in ("liquidbounce", "aslera", "larpclient", "ccbluex"):
        if brand in meta:
            print(f"ERROR: fabric.mod.json still contains '{brand}'", file=sys.stderr); sys.exit(1)
    print(f"OK: {len(names)} entries, fabric.mod.json valid")
PY
rm -f "$ZIP_NAME"
python3 - "$ZIP_NAME" "$TMP/$ARTIFACT_NAME" <<'PY'
import sys, zipfile
zip_name, jar = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(zip_name, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
    z.write(jar, "blacklist-client.jar")
with zipfile.ZipFile(zip_name) as z:
    names = z.namelist()
    assert names == ["blacklist-client.jar"], names
    assert z.testzip() is None
    print(f"OK: {zip_name} contains exactly one jar")
PY
ls -la "$ZIP_NAME"
```

The release jar is the **remapped** one in `build/libs/` — plain name like `blacklist-client-1.0.0.jar`; ignore `-sources`, `-dev`, `-all`, `-shadow` suffixed jars.

## ACCEPTANCE CHECKLIST (all must pass)

1. `blacklist-client.zip` exists and contains exactly one entry: `blacklist-client.jar`.
2. The jar has NO paths under `net/ccbluex/`, `com/larpclient/`, or `com/larp/`.
3. `fabric.mod.json` inside the jar: `id=blacklistclient`, `name=Blacklist`, `depends.minecraft` compatible with 1.21.11, no "liquidbounce"/"aslera"/"larpclient"/"ccbluex" strings.
4. Build log has no errors from unresolved rebrand references (all mixin targets resolve — the build compiles).
5. In-game: mod loads on Fabric Loader for MC 1.21.11; main menu / watermark / config root folder show "Blacklist".
6. LICENSE and GPL-3 attribution preserved.

## TROUBLESHOOTING NOTES (pitfalls hit while preparing this prompt)

- Naive per-segment directory renaming produced `net/blacklist/blacklist/…` and `com/blacklistclient/…` — after renaming, check for these two wrong trees and move them to `net/blacklist/client/…` and `com/blacklist/…` respectively.
- `AsleraPremiumLarp` should become a single clean class `BlacklistPremiumCore` (avoid the double-word `BlacklistPremiumBlacklist`).
- CFR/decompile artifacts like local variables named `liquidBounceAddon` are harmless but rename them for cleanliness.
- If the build fails on a missing committed refmap or a mixin target not found, the rebrand missed a string inside a mixin JSON or `@Metadata` — grep the whole tree case-insensitively for `ccbluex|liquidbounce|aslera|larp` (excluding LICENSE files) and fix every hit.
- If gradle needs more memory: `org.gradle.jvmargs=-Xmx4G` in `gradle.properties`.

## FINAL DELIVERABLE

Report back with: the exact jar file name built, the path to `blacklist-client.zip`, the checklist results, and any places where you had to deviate from these instructions (with reasons).
