#!/usr/bin/env python3
"""Rebrand the LiquidBounce source tree (pinned commit) to Blacklist.

Applies path + content rules. Protected strings (external service endpoints,
dependency coordinates, license attribution URLs) are temporarily masked so
the build keeps resolving dependencies and runtime features keep working.

Usage: python3 rebrand.py <tree-root>
"""
import os
import re
import sys

TEXT_EXT = {".kt", ".java", ".json", ".properties", ".xml", ".html", ".js",
            ".cjs", ".mjs",
            ".css", ".svg", ".gradle", ".kts", ".toml", ".txt", ".md",
            ".yml", ".yaml", ".ts", ".tsx", ".jsx", ".svelte"}

# External endpoints / coordinates that MUST stay (functionality + GPL attribution).
PROTECTED = [
    "net.ccbluex:",                      # combined maven coordinates (net.ccbluex:artifact)
    'group = "net.ccbluex"',             # split maven coordinates in version catalogs
    "net.ccbluex.liquidbounce.authlib",  # bundled lib package (mc-authlib jar)
    "net.ccbluex.liquidbounce.mcef",     # bundled lib package (mcef jar)
    "net.ccbluex.fastutil",              # third-party lib package (fastutil4k jar)
    "net.ccbluex.discordipc",            # third-party lib package (jitpack discord-ipc jar)
    "com.github.CCBlueX",                # jitpack coordinate for discord-ipc
    "ccbluex.net",                       # functional endpoints (api/paste) + author emails
    "liquidbounce-cef",                  # third-party artifact / version-catalog key
    "libs.liquidbounce.cef",             # version-catalog accessor in build scripts
    "CCBlueX/LiquidBounce-Addon-CEF",
    "CCBlueX/LiquidBounce",
    "maven.ccbluex.net",
    "api.liquidbounce.net",
    "forums.ccbluex.net",
    "liquidbounce.net",
]
GUARD = "\u0000PROT%d\u0000"

# Full relative-path rules (applied to relative paths, not basenames!).
PATH_RULES = [
    ("net/ccbluex/liquidbounce", "net/blacklist/client"),
    ("ccbluex", "blacklist"),
    ("com/larpclient", "com/blacklist"),
    # content rules turn "PremiumLarp" into "PremiumBlacklist" (the bare
    # ("Larp", "Blacklist") content rule fires inside the name); mirror that
    # here so file names and class names stay in sync
    ("PremiumLarp", "PremiumBlacklist"),
    ("LiquidBounce", "Blacklist"),
    ("liquidbounce", "blacklist"),
    ("LiquidInstruction", "BlacklistInstruction"),
    ("lb-logo", "blacklist-logo"),
    ("aslera-flame", "blacklist-icon"),
    ("aslera-star", "blacklist-star"),
    ("Aslera", "Blacklist"),
]

# Ordered content rules — longest / most specific first.
CONTENT_RULES = [
    ("net.ccbluex.liquidbounce", "net.blacklist.client"),
    ("net/ccbluex/liquidbounce", "net/blacklist/client"),
    ("net.ccbluex", "net.blacklist"),
    ("CCBlueX", "Blacklist"),
    ("CCBLUEX", "BLACKLIST"),
    ("com.larpclient", "com.blacklist"),
    ("com/larpclient", "com/blacklist"),
    ("com.larp.", "com.blacklist."),
    ("com/larp/", "com/blacklist/"),
    ("Liquid Bounce", "Blacklist"),
    ("LiquidInstruction", "BlacklistInstruction"),
    ("LiquidBounce", "Blacklist"),
    ("LIQUIDBOUNCE", "BLACKLIST"),
    ("Liquidbounce", "Blacklist"),
    ("liquidBounce", "blacklist"),
    ("liquidbounce", "blacklist"),
    ("lb-logo", "blacklist-logo"),
    ("larpclient.com", "blacklistclient.com"),
    ("LarpClient", "BlacklistClient"),
    ("larpclient", "blacklistclient"),
    ("larp-client", "blacklist-client"),
    ("LARP", "BLACKLIST"),
    ("Larp", "Blacklist"),
    ("larp", "blacklist"),
    ("Aslera", "Blacklist"),
    ("ASLERA", "BLACKLIST"),
    ("aslera", "blacklist"),
    ('"LB-', '"BL-'),
]
LB_RE = re.compile(r"Lb(?=[A-Z])")


def map_rel(rel: str) -> str:
    out = rel
    for old, new in PATH_RULES:
        out = out.replace(old, new)
    return LB_RE.sub("Bl", out)


def mask(text: str):
    for i, s in enumerate(PROTECTED):
        text = text.replace(s, GUARD % i)
    return text


def unmask(text: str):
    for i, s in enumerate(PROTECTED):
        text = text.replace(GUARD % i, s)
    return text


def collect_renames(root: str):
    renames = []
    for dirpath, dirnames, filenames in os.walk(root):
        for name in dirnames + filenames:
            rel = os.path.relpath(os.path.join(dirpath, name), root)
            new_rel = map_rel(rel)
            if new_rel != rel:
                renames.append((rel, new_rel))
    # deepest first so nested renames still resolve
    renames.sort(key=lambda r: -r[0].count("/"))
    return renames


def apply_renames(root: str, renames):
    for old_rel, new_rel in renames:
        src = os.path.join(root, old_rel)
        dst = os.path.join(root, new_rel)
        if not os.path.exists(src):
            continue  # already moved by a parent rename
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        if os.path.exists(dst) and os.path.isfile(dst) and os.path.isfile(src):
            print(f"COLLISION {old_rel} -> {new_rel}", file=sys.stderr)
            sys.exit(1)
        os.rename(src, dst)
        # prune empty old dirs
        old_dir = os.path.dirname(src)
        try:
            while old_dir and os.path.join(root, "") != old_dir + os.sep:
                os.rmdir(old_dir)
                old_dir = os.path.dirname(old_dir)
        except OSError:
            pass
    return len(renames)


def rewrite_file(path: str) -> bool:
    ext = os.path.splitext(path)[1].lower()
    if ext not in TEXT_EXT:
        return False
    with open(path, encoding="utf-8", errors="surrogateescape") as fh:
        data = fh.read()
    orig = data
    data = mask(data)
    for old, new in CONTENT_RULES:
        data = data.replace(old, new)
    data = LB_RE.sub("Bl", data)
    data = unmask(data)
    if data != orig:
        with open(path, "w", encoding="utf-8", errors="surrogateescape") as fh:
            fh.write(data)
        return True
    return False


def main():
    root = sys.argv[1]
    renames = collect_renames(root)
    n = apply_renames(root, renames)
    print(f"renamed {n} paths")

    # remove committed refmaps (Loom regenerates them)
    refmaps = 0
    for dirpath, _, files in os.walk(root):
        for f in files:
            if f.endswith(".refmap.json"):
                os.remove(os.path.join(dirpath, f))
                refmaps += 1
    print(f"removed {refmaps} committed refmaps")

    changed = 0
    for dirpath, dirnames, filenames in os.walk(root):
        if "/.git" in dirpath.replace(os.sep, "/"):
            dirnames[:] = [d for d in dirnames if d != ".git"]
            continue
        for f in filenames:
            if f.startswith("LICENSE"):
                continue  # keep GPL attribution untouched
            if rewrite_file(os.path.join(dirpath, f)):
                changed += 1
    print(f"content-updated {changed} files")

    # rename the two problematic leftover class-name artifacts if present
    for dirpath, _, files in os.walk(root):
        for f in files:
            if f == "BlacklistPremiumBlacklist.kt":
                os.rename(os.path.join(dirpath, f),
                          os.path.join(dirpath, "BlacklistPremiumCore.kt"))


if __name__ == "__main__":
    main()
