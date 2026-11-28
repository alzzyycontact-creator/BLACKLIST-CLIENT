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

# 4b. splash-screen banner (drawn by ClientLogoTexture on the vanilla
#     LoadingOverlay) - must be exactly 1920x721 RGBA
banner_path = None
if icon_dir is not None:
    banner_path = os.path.join(icon_dir, "logo_banner.png")
if banner_path and os.path.exists(banner_path):
    from PIL import Image
    W, H = 1920, 721
    banner = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    # cinematic background art (user-selected), cover-fit + light scrim
    bg_path = os.path.join(brand, "splash_bg_ai.png")
    if os.path.exists(bg_path):
        bg = Image.open(bg_path).convert("RGBA")
        bs = max(W / bg.width, H / bg.height)
        bg = bg.resize((max(1, int(bg.width * bs + 0.5)),
                        max(1, int(bg.height * bs + 0.5))), Image.LANCZOS)
        bx, by = (bg.width - W) // 2, (bg.height - H) // 2
        banner.alpha_composite(bg.crop((bx, by, bx + W, by + H)))
        banner.alpha_composite(Image.new("RGBA", (W, H), (0, 0, 0, 64)))
    else:
        banner.alpha_composite(Image.new("RGBA", (W, H), (10, 10, 12, 255)))
    icon = Image.open(os.path.join(brand, "blacklist-icon.png")).convert("RGBA")
    word = Image.open(os.path.join(brand, "blacklist-wordmark.png")).convert("RGBA")
    # layout at natural size: BL monogram left + BLACKLIST+ wordmark right
    icon_h = 480
    icon_w = int(icon.width * icon_h / icon.height)
    icon_r = icon.resize((icon_w, icon_h), Image.LANCZOS)
    word_h = 240
    word_w = int(word.width * word_h / word.height)
    word_r = word.resize((word_w, word_h), Image.LANCZOS)
    gap = 90
    layout_w = icon_w + gap + word_w
    layout_h = max(icon_h, word_h)
    layout = Image.new("RGBA", (layout_w, layout_h), (0, 0, 0, 0))
    layout.alpha_composite(icon_r, (0, (layout_h - icon_h) // 2))
    layout.alpha_composite(word_r, (icon_w + gap, (layout_h - word_h) // 2))
    # scale the whole layout to fit the banner with margins
    scale = min((W * 0.86) / layout_w, (H * 0.66) / layout_h, 1.0)
    fw, fh = max(1, int(layout_w * scale)), max(1, int(layout_h * scale))
    canvas = layout.resize((fw, fh), Image.LANCZOS)
    banner.alpha_composite(canvas, ((W - fw) // 2, (H - fh) // 2))
    banner.save(banner_path)
    print("splash banner written:", banner_path)
else:
    print("WARN: logo_banner.png not found - splash keeps upstream art",
          file=sys.stderr)

# 4c. jump-effect images (renamed jump_effect/blacklist*.png, 512x512)
if icon_dir is not None:
    from PIL import Image
    je_dir = os.path.join(icon_dir, "jump_effect")
    word = Image.open(os.path.join(brand, "blacklist-wordmark.png")).convert("RGBA")
    icon = Image.open(os.path.join(brand, "blacklist-icon.png")).convert("RGBA")
    for fname, with_icon in (("blacklist.png", False),
                             ("blacklist_with_logo.png", True)):
        p = os.path.join(je_dir, fname)
        if not os.path.exists(p):
            continue
        img = Image.new("RGBA", (512, 512), (0, 0, 0, 0))
        # fit the wordmark inside 80% of the canvas width
        word_w = int(512 * 0.8)
        word_h = max(1, int(word.height * word_w / word.width))
        word_r = word.resize((word_w, word_h), Image.LANCZOS)
        if with_icon:
            icon_h = 200
            icon_w = int(icon.width * icon_h / icon.height)
            icon_r = icon.resize((icon_w, icon_h), Image.LANCZOS)
            block_h = icon_h + 30 + word_h
            y0 = (512 - block_h) // 2
            img.alpha_composite(icon_r, ((512 - icon_w) // 2, y0))
            img.alpha_composite(word_r, ((512 - word_w) // 2, y0 + icon_h + 30))
        else:
            img.alpha_composite(word_r, ((512 - word_w) // 2, (512 - word_h) // 2))
        img.save(p)
        print("jump effect written:", p)
else:
    print("WARN: jump_effect dir not found", file=sys.stderr)

# 4d. themed-menu background (src-theme/public/backgrounds/background.png,
#     shipped as resources/blacklist/themes/blacklist/backgrounds/background.png)
bg_src = os.path.join(brand, "splash_bg_ai.png")
theme_bg = os.path.join(lb, "src-theme", "public", "backgrounds", "background.png")
if os.path.exists(bg_src) and os.path.exists(theme_bg):
    from PIL import Image
    TW, TH = 2560, 1440
    bg = Image.open(bg_src).convert("RGBA")
    bs = max(TW / bg.width, TH / bg.height)
    bg = bg.resize((max(1, int(bg.width * bs + 0.5)),
                    max(1, int(bg.height * bs + 0.5))), Image.LANCZOS)
    bx, by = (bg.width - TW) // 2, (bg.height - TH) // 2
    out = bg.crop((bx, by, bx + TW, by + TH))
    out.alpha_composite(Image.new("RGBA", (TW, TH), (0, 0, 0, 46)))
    out.save(theme_bg)
    print("theme background written:", theme_bg)
    # force the image background (drop the shader entry so our art always shows)
    meta_path = os.path.join(lb, "src-theme", "public", "metadata.json")
    if os.path.exists(meta_path):
        import json
        with open(meta_path, encoding="utf-8") as fh:
            meta = json.load(fh)
        changed_meta = False
        for bg_entry in meta.get("backgrounds", []):
            if "frag" in bg_entry.get("types", []):
                bg_entry["types"] = ["png"]
                changed_meta = True
        if changed_meta:
            with open(meta_path, "w", encoding="utf-8") as fh:
                json.dump(meta, fh, indent=2)
            print("theme metadata: shader background disabled (png only)")
else:
    print("WARN: theme background skipped (art or target missing)", file=sys.stderr)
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
