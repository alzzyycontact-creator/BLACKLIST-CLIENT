#!/usr/bin/env python3
"""Post-rebrand metadata patch + brand asset placement.

Usage: python3 patch_metadata.py <lb-root> <brand-dir>
"""
import os
import re
import sys

lb = sys.argv[1]
brand = sys.argv[2]

# 1. gradle.properties: version + archive name
gp = os.path.join(lb, "gradle.properties")
with open(gp, encoding="utf-8") as fh:
    props = fh.read()
props = re.sub(r"(?m)^mod_version=.*$", "mod_version=1.0.0", props)
props = re.sub(r"(?m)^archives_base_name=.*$", "archives_base_name=blacklist-client", props)
with open(gp, "w", encoding="utf-8") as fh:
    fh.write(props)
print("gradle.properties patched")

# 2. locate the resource icon dir (renamed to resources/blacklist)
icon_dir = None
for dirpath, dirnames, _ in os.walk(os.path.join(lb, "src", "main", "resources")):
    if dirpath.endswith(os.path.join("resources", "blacklist")):
        icon_dir = dirpath
        break
if icon_dir is None:
    print("WARN: resources/blacklist dir not found", file=sys.stderr)
else:
    try:
        from PIL import Image
        icon = Image.open(os.path.join(brand, "blacklist-icon.png")).convert("RGBA")
        for s in (64, 32, 16):
            icon.resize((s, s), Image.LANCZOS).save(
                os.path.join(icon_dir, f"icon_{s}x{s}.png"))
        print("icons written:", icon_dir)
    except Exception as e:
        # fallback: copy the 512px icon under the three names
        with open(os.path.join(brand, "blacklist-icon.png"), "rb") as src:
            data = src.read()
        for s in (64, 32, 16):
            with open(os.path.join(icon_dir, f"icon_{s}x{s}.png"), "wb") as dst:
                dst.write(data)
        print("icons copied (no PIL):", icon_dir, e)

# 3. src-theme logo (renamed lb-logo.svg -> blacklist-logo.svg)
theme_logo = os.path.join(lb, "src-theme", "public", "img", "blacklist-logo.svg")
if os.path.exists(theme_logo):
    with open(os.path.join(brand, "blacklist-wordmark.svg"), encoding="utf-8") as src:
        svg = src.read()
    with open(theme_logo, "w", encoding="utf-8") as dst:
        dst.write(svg)
    print("theme logo replaced:", theme_logo)
else:
    print("WARN: theme logo not found at", theme_logo, file=sys.stderr)

# 4. sanity: fabric.mod.json id/name
fmj_path = None
for dirpath, _, files in os.walk(os.path.join(lb, "src", "main", "resources")):
    if "fabric.mod.json" in files:
        fmj_path = os.path.join(dirpath, "fabric.mod.json")
        break
if fmj_path:
    with open(fmj_path, encoding="utf-8") as fh:
        fmj = fh.read()

    # 4a. point contact + modmenu links at the Blacklist repo (user-visible in
    #     launcher mod lists; upstream links would still say LiquidBounce)
    REPO = "https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT"
    fmj = fmj.replace("https://github.com/CCBlueX/LiquidBounce/issues", REPO + "/issues")
    fmj = fmj.replace("https://github.com/CCBlueX/LiquidBounce/", REPO + "/")
    fmj = fmj.replace("https://github.com/CCBlueX/LiquidBounce", REPO)
    fmj = fmj.replace("https://liquidbounce.net/", REPO)
    fmj = fmj.replace("https://liquidbounce.net", REPO)
    fmj = fmj.replace("https://forums.ccbluex.net/", REPO)
    fmj = fmj.replace("https://forums.ccbluex.net", REPO)
    fmj = fmj.replace("support@liquidbounce.net", "contact@blacklistclient.com")
    with open(fmj_path, "w", encoding="utf-8") as fh:
        fh.write(fmj)
    print("fabric.mod.json contact/links patched:", fmj_path)

    import json
    try:
        meta = json.loads(re.sub(r"\$\{[^}]*\}", "x", fmj))
        print("id:", meta.get("id"), "| name:", meta.get("name"))
    except Exception as e:
        print("fabric.mod.json has \${...} placeholders:", e)
else:
    print("WARN: fabric.mod.json not found", file=sys.stderr)

# 5. runtime-visible upstream repo URLs -> Blacklist repo
#    (license attribution header lines "This file is part of ..." stay untouched)
REPO = "github.com/alzzyycontact-creator/BLACKLIST-CLIENT"
url_files = 0
for dirpath, dirnames, files in os.walk(lb):
    if ".git" in dirnames:
        dirnames.remove(".git")
    if "node_modules" in dirnames:
        dirnames.remove("node_modules")
    for f in files:
        if not f.endswith((".kt", ".java", ".properties", ".ts", ".svelte",
                           ".html", ".js", ".json", ".md", ".kts")):
            continue
        p = os.path.join(dirpath, f)
        try:
            with open(p, encoding="utf-8", errors="surrogateescape") as fh:
                lines = fh.readlines()
        except Exception:
            continue
        changed = False
        for i, line in enumerate(lines):
            if "github.com/CCBlueX/LiquidBounce" in line \
                    and "This file is part of" not in line:
                lines[i] = line.replace(
                    "github.com/CCBlueX/LiquidBounce", REPO)
                changed = True
        if changed:
            with open(p, "w", encoding="utf-8", errors="surrogateescape") as fh:
                fh.writelines(lines)
            url_files += 1
print(f"upstream repo URLs patched in {url_files} files (headers kept)")
