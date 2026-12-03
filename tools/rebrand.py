#!/usr/bin/env python3
"""Blacklist Client rebrand pass.

Idempotent text transformation applied to every text file under src/:
  0. Remove unresolvable *Factory fallback references (classes that exist in
     no shipped artifact; the marker-absent branches they guarded are dead).
  1. Explicit URL / display-string neutralisation (live buttons, dead auth UI).
  2. Package renames (com.larpclient -> com.blacklist, com.larp -> com.blacklist.*,
     com.larpclient.larp.{cosmetic,material,world} flattened, direct larp files
     moved to com.blacklist.appearance).
  3. Resource path / mod-id / marker / shader-path renames.
  4. Class-name renames (Larp* -> Blacklist*, module Larp -> Mimic).
  5. Remaining branding words (Larp/LARP/larp/larpclient) with explicit
     exceptions for content redesigned in later passes.

Run:  python3 tools/rebrand.py
"""
from __future__ import annotations

import os
import re
import sys

ROOT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src")
TEXT_EXT = {".java", ".json", ".properties", ".accesswidener", ".txt", ".md",
            ".lang", ".mcmeta", ".fsh", ".vsh", ".glsl", ".shader", ".wgsl",
            ".csv", ".info", ".cfg", ".yml", ".yaml", ".xml", ".html", ".js"}
TEXT_NAMES = {"fabric.mod.json", "manifest.mf", "MANIFEST.MF"}
MARKER_EXT = {".marker"}

# ---------------------------------------------------------------------------
# Phase 0: unresolvable factory classes (exist in no artifact).
# ---------------------------------------------------------------------------
def collect_missing_factory_imports() -> dict[str, set[str]]:
    """Map missing factory simple name -> set of files importing it."""
    defined: set[str] = set()
    imports: dict[str, set[str]] = {}
    for dirpath, _, files in os.walk(os.path.join(ROOT, "main", "java")):
        for fn in files:
            if not fn.endswith(".java"):
                continue
            path = os.path.join(dirpath, fn)
            rel = path[len(os.path.join(ROOT, "main", "java")) + 1:-5].replace(os.sep, ".")
            defined.add(rel)
            for line in open(path, encoding="utf-8", errors="replace"):
                m = re.match(r"import\s+(com\.larpclient\.loader\.features\.[A-Za-z0-9_.]+Factory)\s*;", line.strip())
                if m:
                    imports.setdefault(m.group(1).rsplit(".", 1)[-1], set()).add(path)
    missing = {}
    for simple, files in imports.items():
        # present in source only if some top-level file defines it
        if not any(rel.endswith("." + simple) for rel in defined):
            missing[simple] = files
    return missing


def fix_factory_refs(text: str, missing: set[str]) -> tuple[str, int, int]:
    removed_imports = 0
    replaced_new = 0
    out_lines = []
    for line in text.splitlines(keepends=True):
        stripped = line.strip()
        m = re.match(r"import\s+com\.larpclient\.loader\.features\.[A-Za-z0-9_.]+\.([A-Za-z0-9_]+Factory)\s*;", stripped)
        if m and m.group(1) in missing:
            removed_imports += 1
            continue
        def _new_repl(mm: re.Match) -> str:
            nonlocal replaced_new
            if mm.group(1) in missing:
                replaced_new += 1
                return "null"
            return mm.group(0)
        line = re.sub(r"new\s+([A-Za-z0-9_]+Factory)\s*\(\s*\)", _new_repl, line)
        out_lines.append(line)
    return "".join(out_lines), removed_imports, replaced_new


# ---------------------------------------------------------------------------
# Phase 1: explicit neutralisations (before generic rules).
# ---------------------------------------------------------------------------
def explicit_rules(text: str) -> str:
    # Live menu actions: stop opening the old downloads page.
    text = text.replace(
        'Util.getOperatingSystem().open(URI.create("https://larpclient.com/download"));',
        'LarpLog.info("Updates", "No download page is configured for this build", new Object[0]);')
    # Dead auth UI strings -> neutral wording (no fake domain shown to users).
    text = text.replace('"Contacting larpclient.com"', '"Contacting authentication service"')
    text = text.replace('"Talking to larpclient.com"', '"Talking to authentication service"')
    text = text.replace('"You can find it on your profile at larpclient.com."',
                        '"You can find it on your profile."')
    # Any remaining old domain (dead protocol constants) -> reserved invalid TLD.
    text = text.replace("https://larpclient.com/larp-logo.png", "https://blacklistclient.invalid/logo.png")
    text = text.replace("https://larpclient.com", "https://blacklistclient.invalid")
    # Playful old copy.
    text = text.replace('"Start larping"', '"Start playing"')
    # Module display names handled before generic LARP rules.
    text = text.replace("LARP Client", "Blacklist Client")
    text = text.replace("Larp Client", "Blacklist Client")
    text = text.replace("Larp client", "Blacklist client")
    text = text.replace('"LARP"', '"Mimic"')          # render.Larp module display name
    text = text.replace("'LARP'", "'Mimic'")
    text = text.replace('"LARP enabled', '"Mimic enabled')
    # ClientVersion constant: LARP -> VERSION (value comes from larpVersion key,
    # renamed to blacklistVersion by resource_rules below).
    text = text.replace("ClientVersion.LARP", "ClientVersion.VERSION")
    text = text.replace("public static final String LARP;", "public static final String VERSION;")
    text = text.replace('LARP = W.getProperty("larpVersion")',
                        'VERSION = W.getProperty("blacklistVersion")')
    # Share-code prefix, vault magic, NPC name.
    text = text.replace("LARP-", "BLACKLIST-")
    text = text.replace("LARPAC02", "BLKLST02")
    text = text.replace("LARPCLIENT_NPC", "BLACKLIST_NPC")
    return text


# ---------------------------------------------------------------------------
# Phase 2: packages.
# ---------------------------------------------------------------------------
def package_rules(text: str) -> str:
    # dot forms (longest first)
    text = text.replace("com.larpclient.larp.cosmetic", "com.blacklist.cosmetic")
    text = text.replace("com.larpclient.larp.material", "com.blacklist.material")
    text = text.replace("com.larpclient.larp.world", "com.blacklist.world")
    text = text.replace("com.larpclient.larp.", "com.blacklist.appearance.")
    text = text.replace("com.larpclient", "com.blacklist")
    text = text.replace("com.larp.protection", "com.blacklist.protection")
    text = text.replace("com.larp.updater", "com.blacklist.updater")
    # slash forms
    text = text.replace("com/larpclient/larp/cosmetic", "com/blacklist/cosmetic")
    text = text.replace("com/larpclient/larp/material", "com/blacklist/material")
    text = text.replace("com/larpclient/larp/world", "com/blacklist/world")
    text = text.replace("com/larpclient/larp/", "com/blacklist/appearance/")
    text = text.replace("com/larpclient", "com/blacklist")
    text = text.replace("com/larp/protection", "com/blacklist/protection")
    text = text.replace("com/larp/updater", "com/blacklist/updater")
    # module render.Larp -> render.Mimic (before generic class rules)
    text = text.replace("com.blacklist.module.modules.render.Larp;", "com.blacklist.module.modules.render.Mimic;")
    text = text.replace("com/blacklist/module/modules/render/Larp;", "com/blacklist/module/modules/render/Mimic;")
    return text


# ---------------------------------------------------------------------------
# Phase 3: resource ids / paths / markers.
# ---------------------------------------------------------------------------
def resource_rules(text: str) -> str:
    ordered = [
        # mixin configs & access widener
        ("larploader-client.mixins.json", "blacklist-client.mixins.json"),
        ("larploader-spawner.mixins.json", "blacklist-spawner.mixins.json"),
        ("larploader.accesswidener", "blacklist.accesswidener"),
        # bundled loader files
        ("/larp-loader-pilot.json", "/blacklist-loader-pilot.json"),
        ("/larp-loader-staging.marker", "/blacklist-loader-staging.marker"),
        ("/larp-loader-test-accounts.marker", "/blacklist-loader-test-accounts.marker"),
        ("/larp-visuals-streamed.marker", "/blacklist-visuals-streamed.marker"),
        ("/larp-time-loader.marker", "/blacklist-time-loader.marker"),
        ("/larp-features/", "/blacklist-features/"),
        ("/larp-version.properties", "/blacklist-version.properties"),
        ("larp-features/groups", "blacklist-features/groups"),
        # texture / shader paths
        ("textures/gui/larp/", "textures/gui/blacklist/"),
        ("sky/larp_noise.png", "sky/blacklist_noise.png"),
        ("pipeline/larp_material/", "pipeline/blacklist_material/"),
        ("shaders/larp_material", "shaders/blacklist_material"),
        ("larp_material/", "blacklist_material/"),
        ("larp_material", "blacklist_material"),
        ("larp_noise", "blacklist_noise"),
        # misc identifiers
        ("larp-client", "blacklist-client"),
        ("larp_proxy", "blacklist_proxy"),
        ("larpPreset", "blacklistPreset"),
        ("larpVersion", "blacklistVersion"),
        ("larp.debug", "blacklist.debug"),
        ("x-larp-", "x-blacklist-"),
        ("larploader", "blacklistloader"),
        ("LarpLoader", "BlacklistLoader"),
        ("larp-visuals-streamed", "blacklist-visuals-streamed"),
        ("larp-time-loader", "blacklist-time-loader"),
        ("larp-loader-pilot", "blacklist-loader-pilot"),
        ("larp-loader-staging", "blacklist-loader-staging"),
        ("larp-loader-test-accounts", "blacklist-loader-test-accounts"),
        ("larp-version", "blacklist-version"),
        ("larp-features", "blacklist-features"),
        # glued command names / scoreboard ids / locale tags
        ("larpprism", "blacklistprism"),
        ("larptime", "blacklisttime"),
        ("larpclient_", "blacklist_"),
        # GLSL uniforms / varyings / attributes shared by shader + Java code
        ("larp_", "blacklist_"),
        ("LARP_", "BLACKLIST_"),
        ("en_LARP", "en_BLACKLIST"),
        # misc glued words
        ("Larping", "Playing Blacklist"),
        ("larp3d", "blacklist3d"),
        ("6.17-larp1", "6.17-bl1"),
    ]
    for old, new in ordered:
        text = text.replace(old, new)
    return text


# ---------------------------------------------------------------------------
# Phase 4: class / identifier renames.
# ---------------------------------------------------------------------------
def class_rules(text: str) -> str:
    # LarpXxx identifiers -> BlacklistXxx (classes, shader uniforms, strings)
    text = re.sub(r"(?<![A-Za-z0-9_])Larp([A-Z][A-Za-z0-9_]*)", r"Blacklist\1", text)
    # mid-word compounds: setLarpPreset, smoothLarpUi, chat tag \u00a7lLarp
    text = re.sub(r"(?<=[a-z])Larp", "Blacklist", text)
    # lowercase camel identifiers: larpXxx -> blacklistXxx
    text = re.sub(r"(?<![A-Za-z0-9_])larp([A-Z][A-Za-z0-9_]*)", r"blacklist\1", text)
    return text


def mimiconly_rules(text: str) -> str:
    """Bare 'Larp' -> 'Mimic' inside the module class file and its importers.

    Applied after class_rules so compound names (LarpLog, LarpHud, ...) are
    already rewritten; remaining bare tokens in these files are the module type.
    """
    return re.sub(r"(?<![A-Za-z0-9_\"'])Larp(?![A-Za-z0-9_])", "Mimic", text)


# ---------------------------------------------------------------------------
# Phase 5: remaining brand words in strings/comments.
# ---------------------------------------------------------------------------
def word_rules(text: str) -> str:
    text = re.sub(r"\bLARP\b", "Blacklist", text)   # remaining shouts (comments/tags)
    text = re.sub(r"\bLarp\b", "Blacklist", text)
    text = re.sub(r"\blarpclient\b", "blacklist", text)
    text = re.sub(r"\blarp\b", "blacklist", text)
    return text


# ---------------------------------------------------------------------------
def is_text(path: str) -> bool:
    _, ext = os.path.splitext(path)
    if ext in TEXT_EXT or ext in MARKER_EXT:
        return True
    return os.path.basename(path) in TEXT_NAMES


def main() -> int:
    missing_map = collect_missing_factory_imports()
    missing = set(missing_map)
    print(f"phase0: {len(missing)} unresolvable factory classes "
          f"in {len({f for fs in missing_map.values() for f in fs})} files")

    # Files that reference the render.Larp module type (its own file included).
    module_files: set[str] = set()
    module_files.add(os.path.join(ROOT, "main", "java", "com", "larpclient",
                                  "module", "modules", "render", "Larp.java"))
    for dirpath, _, files in os.walk(os.path.join(ROOT, "main", "java")):
        for fn in files:
            if not fn.endswith(".java"):
                continue
            path = os.path.join(dirpath, fn)
            try:
                head = open(path, encoding="utf-8", errors="replace").read(4000)
            except OSError:
                continue
            if "import com.larpclient.module.modules.render.Larp;" in head:
                module_files.add(path)

    totals = {"imports": 0, "news": 0, "files": 0}
    for dirpath, _, files in os.walk(ROOT):
        for fn in files:
            path = os.path.join(dirpath, fn)
            if not is_text(path):
                continue
            try:
                text = open(path, encoding="utf-8").read()
            except (UnicodeDecodeError, IsADirectoryError):
                continue
            orig = text
            text, ri, rn = fix_factory_refs(text, missing)
            totals["imports"] += ri
            totals["news"] += rn
            text = explicit_rules(text)
            text = package_rules(text)
            text = resource_rules(text)
            text = class_rules(text)
            if path in module_files:
                text = mimiconly_rules(text)
            text = word_rules(text)
            if text != orig:
                with open(path, "w", encoding="utf-8", newline="") as fh:
                    fh.write(text)
                totals["files"] += 1
    print(f"phase0: removed {totals['imports']} factory imports, "
          f"replaced {totals['news']} factory instantiations")
    print(f"rebrand: rewrote {totals['files']} files")
    return 0


if __name__ == "__main__":
    sys.exit(main())
