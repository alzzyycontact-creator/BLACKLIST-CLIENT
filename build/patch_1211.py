#!/usr/bin/env python3
"""Blacklist armor patches for the native Minecraft 1.21.11 tree.

Runs AFTER rebrand.py on the LiquidBounce base pinned at
0a3d2a25bcc4d01676d3c269cb95f27597920163 (MC 1.21.11, Java 21).

1. Theme guard: theme init/load failures degrade to vanilla rendering
   instead of ErrorHandler.fatal (Android launchers have no browser).
2. Vanilla-screen fallback: without an initialized browser backend the
   vanilla screens are kept (no blank browser-backed menus).
3. Browser start crash-guard: a failing backend start is logged and the
   backend released instead of crashing initialization.
4. Brand leftovers: ad strings pointing at liquidbounce.net, " Nextgen".
5. Version pins: mod_version=1.0.0, archives_base_name=blacklist-client.

Usage: python3 patch_1211.py <lb-root>
"""
import os
import sys

lb = sys.argv[1]
src = os.path.join(lb, "src", "main", "kotlin")

# --- 1. theme guard ---------------------------------------------------------
bl = os.path.join(src, "net", "blacklist", "client", "Blacklist.kt")
with open(bl, encoding="utf-8") as fh:
    b_src = fh.read()

T_ANCHOR = ("        if (!ClientInteropServer.isSkipping) {\n"
            "            ThemeManager.init()\n"
            "            // Preload marketplace items\n"
            "            ConfigSystem.load(MarketplaceManager)\n"
            "            ConfigSystem.load(ThemeManager)\n"
            "            ThemeManager.load()\n"
            "        }\n")
T_NEW = ("        if (!ClientInteropServer.isSkipping) {\n"
         "            // Launcher guard: theme failures must degrade to the\n"
         "            // vanilla screens instead of the fatal error dialog.\n"
         "            runCatching { ThemeManager.init() }.onFailure { logger.error(\"Theme init failed; fallback rendering\", it) }\n"
         "            // Preload marketplace items\n"
         "            runCatching { ConfigSystem.load(MarketplaceManager) }.onFailure { logger.error(\"Marketplace preload failed\", it) }\n"
         "            runCatching { ConfigSystem.load(ThemeManager) }.onFailure { logger.error(\"Theme config failed\", it) }\n"
         "            runCatching { ThemeManager.load() }.onFailure { logger.error(\"Theme load failed; fallback rendering\", it) }\n"
         "        }\n")
if "fallback rendering" in b_src:
    print("[1] theme guard already present")
elif T_ANCHOR in b_src:
    with open(bl, "w", encoding="utf-8") as fh:
        fh.write(b_src.replace(T_ANCHOR, T_NEW))
    print("[1] ThemeManager init/load guards injected")
else:
    print("[1] WARN: theme anchor not found", file=sys.stderr)

# --- 2. vanilla-screen fallback ---------------------------------------------
sm = os.path.join(src, "net", "blacklist", "client", "integration", "screen",
                  "ScreenManager.kt")
with open(sm, encoding="utf-8") as fh:
    sm_src = fh.read()

S_ANCHOR = ("    private fun handleCurrentMinecraftScreen(minecraftScreen: Screen): Boolean {\n"
            "        val customScreenType = CustomScreenType.recognize(minecraftScreen)\n")
S_NEW = ("    private fun handleCurrentMinecraftScreen(minecraftScreen: Screen): Boolean {\n"
         "        // No browser available (e.g. Android launchers): keep the\n"
         "        // vanilla screen instead of a blank browser-backed one.\n"
         "        if (BrowserBackendManager.backend?.isInitialized != true) {\n"
         "            return false\n"
         "        }\n"
         "        val customScreenType = CustomScreenType.recognize(minecraftScreen)\n")
if "keeping the" in sm_src and "BrowserBackendManager.backend?.isInitialized" in sm_src:
    print("[2] vanilla-screen fallback already present")
elif S_ANCHOR in sm_src:
    sm_src = sm_src.replace(S_ANCHOR, S_NEW)
    if "import net.blacklist.client.integration.backend.BrowserBackendManager" not in sm_src:
        sm_src = sm_src.replace("import net.blacklist.client.integration.backend.BrowserBackend",
                                "import net.blacklist.client.integration.backend.BrowserBackendManager\n"
                                "import net.blacklist.client.integration.backend.BrowserBackend")
    with open(sm, "w", encoding="utf-8") as fh:
        fh.write(sm_src)
    print("[2] vanilla-screen fallback injected")
else:
    print("[2] WARN: ScreenManager anchor not found", file=sys.stderr)

# --- 3. browser start crash-guard -------------------------------------------
bm = os.path.join(src, "net", "blacklist", "client", "integration", "backend",
                  "BrowserBackendManager.kt")
with open(bm, encoding="utf-8") as fh:
    bm_src = fh.read()

B_ANCHOR = ("        val browserBackend = backend ?: return\n"
            "        browserBackend.start()\n")
B_NEW = ("        val browserBackend = backend ?: return\n"
         "        runCatching { browserBackend.start() }.onFailure {\n"
         "            logger.error(\"Browser backend failed to start, falling back to vanilla screens\", it)\n"
         "            backend = null\n"
         "            isSkipping = true\n"
         "        }\n")
if "falling back to vanilla screens" in bm_src:
    print("[3] browser start guard already present")
elif B_ANCHOR in bm_src:
    with open(bm, "w", encoding="utf-8") as fh:
        fh.write(bm_src.replace(B_ANCHOR, B_NEW))
    print("[3] browser start crash-guard injected")
else:
    print("[3] WARN: browser start anchor not found", file=sys.stderr)

# --- 4. brand leftovers ------------------------------------------------------
n_url = 0
for dirpath, _, files in os.walk(src):
    for f in files:
        if not f.endswith((".kt", ".java")):
            continue
        p = os.path.join(dirpath, f)
        with open(p, encoding="utf-8") as fh:
            s = fh.read()
        if "at liquidbounce.net" not in s:
            continue
        s = s.replace("at liquidbounce.net",
                      "at github.com/alzzyycontact-creator/BLACKLIST-CLIENT")
        with open(p, "w", encoding="utf-8") as fh:
            fh.write(s)
        n_url += 1
print(f"[4a] liquidbounce.net ad strings patched in {n_url} files")

n_ng = 0
for dirpath, _, files in os.walk(src):
    for f in files:
        if not f.endswith(".kt"):
            continue
        p = os.path.join(dirpath, f)
        with open(p, encoding="utf-8") as fh:
            s = fh.read()
        if " Nextgen" not in s:
            continue
        s = s.replace(" Nextgen", "")
        with open(p, "w", encoding="utf-8") as fh:
            fh.write(s)
        n_ng += 1
print(f"[4b] removed ' Nextgen' suffix in {n_ng} files")

# --- 5. version pins ---------------------------------------------------------
gp = os.path.join(lb, "gradle.properties")
with open(gp, encoding="utf-8") as fh:
    props = fh.read()
import re
props = re.sub(r"(?m)^mod_version=.*$", "mod_version=1.0.0", props)
# archives_base_name MUST stay exactly "blacklist": Kotlin 2.3 (<2.4) derives
# the internal-accessor suffix (e.g. getInteractionRange$blacklist) from this
# base name, and the rebranded Java mixin sources reference $blacklist.
props = re.sub(r"(?m)^archives_base_name=.*$", "archives_base_name=blacklist", props)
with open(gp, "w", encoding="utf-8") as fh:
    fh.write(props)
print("[5] gradle.properties: mod_version=1.0.0, archives_base_name=blacklist")
