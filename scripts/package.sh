#!/usr/bin/env bash
# Packages the remapped release jar produced by the gradle build as the ONLY
# file inside blacklist-client.zip.
#
# Usage: ./scripts/package.sh [build/libs]
#   1. Finds the release jar (skips -sources/-dev/-shadow etc.)
#   2. Verifies the rebrand (no net/ccbluex or com/larp paths, fabric.mod.json present)
#   3. Creates blacklist-client.zip containing exactly ONE file: blacklist-client.jar
set -euo pipefail

ARTIFACT_NAME="blacklist-client.jar"
ZIP_NAME="blacklist-client.zip"
LIBS_DIR="${1:-build/libs}"

echo "== Selecting release jar from $LIBS_DIR =="
JAR=$(find "$LIBS_DIR" -maxdepth 1 -name '*.jar' \
  ! -name '*-sources.jar' ! -name '*-javadoc.jar' \
  ! -name '*-dev.jar' ! -name '*-all.jar' ! -name '*-shadow.jar' \
  -printf '%T@ %p\n' 2>/dev/null | sort -nr | head -1 | cut -d' ' -f2-)

if [ -z "$JAR" ]; then
  echo "ERROR: no release jar found in $LIBS_DIR" >&2
  exit 1
fi
echo "Release jar: $JAR"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
cp "$JAR" "$TMP/$ARTIFACT_NAME"

echo "== Verifying jar =="
python3 - "$TMP/$ARTIFACT_NAME" <<'PY'
import sys, zipfile, json
jar = sys.argv[1]
# GPL attribution / service URLs that are REQUIRED to stay inside metadata
ALLOWED = ["liquidbounce.net", "ccbluex.net", "github.com/ccbluex/liquidbounce",
           "liquidbounce-cef"]  # nested jij artifact name injected by loom
def check(meta_text):
    for allowed in ALLOWED:
        meta_text = meta_text.replace(allowed, "")
    for brand in ("liquidbounce", "aslera", "larpclient", "ccbluex"):
        if brand in meta_text:
            return brand
    return None
with zipfile.ZipFile(jar) as z:
    names = z.namelist()
    bad = [n for n in names if "net/ccbluex" in n or "com/larp" in n
           or n.endswith("aslera-menu/metadata.json")]
    if bad:
        print("ERROR: unrenamed paths inside jar:", bad[:10], file=sys.stderr)
        sys.exit(1)
    if "fabric.mod.json" not in names:
        print("ERROR: fabric.mod.json missing", file=sys.stderr)
        sys.exit(1)
    raw = z.open("fabric.mod.json").read().decode("utf-8", "replace")
    hit = check(raw.lower())
    if hit:
        # contributor names (GPL attribution, e.g. upstream authors) may contain
        # brand tokens - exclude them from the check, check the rest strictly
        try:
            meta = json.loads(raw)
            meta.pop("contributors", None)
            meta.pop("authors", None)
            hit = check(json.dumps(meta).lower())
        except Exception:
            pass
    if hit:
        print(f"ERROR: fabric.mod.json still contains '{hit}'", file=sys.stderr)
        sys.exit(1)
    print(f"OK: {len(names)} entries, fabric.mod.json valid")
PY

echo "== Creating $ZIP_NAME =="
rm -f "$ZIP_NAME"
python3 - "$ZIP_NAME" "$TMP/$ARTIFACT_NAME" <<'PY'
import sys, zipfile
zip_name, jar = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(zip_name, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
    z.write(jar, "blacklist-client.jar")
with zipfile.ZipFile(zip_name) as z:
    names = z.namelist()
    assert names == ["blacklist-client.jar"], f"zip must contain exactly one jar: {names}"
    assert z.testzip() is None
    print(f"OK: {zip_name} contains exactly one jar ({len(names)} entry)")
PY

ls -la "$ZIP_NAME"
echo "DONE: $ZIP_NAME (single mod jar, ready for the mods folder)"
