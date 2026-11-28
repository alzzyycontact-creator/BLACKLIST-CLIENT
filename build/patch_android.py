#!/usr/bin/env python3
"""Android/launcher compatibility patch (runs AFTER rebrand.py).

1. Dispatchers.Main: kotlinx resolves it through ServiceLoader. Pojav-family
   Android launchers (Aerix etc.) load kotlinx-coroutines with the launcher's
   classloader, so the mod's MainDispatcherFactory service file is not visible
   -> `Dispatchers.Main.isMissing()` == true -> the client's
   `check(!Dispatchers.Main.isMissing())` aborts startup with
   "Check failed. (IllegalStateException)".
   Fix: route every `Dispatchers.Main` usage to the upstream
   `MinecraftMainDispatcher.instance` directly (same render-thread dispatcher,
   no ServiceLoader involved).

2. Vanilla screen fallback: all client menus are rendered by the embedded
   Chromium browser, whose natives are desktop-only (the cef addon downloads
   linux/windows/mac builds - no Android). Without a browser the mod replaces
   the vanilla title screen with a blank browser-backed screen: no buttons.
   Fix: keep the VANILLA screen whenever the browser backend is not
   initialized (Android) - buttons come back, client modules still run.

3. " Nextgen" brand suffix removal (ErrorHandler title etc.).

Usage: python3 patch_android.py <lb-root>
"""
import os
import sys

lb = sys.argv[1]
src = os.path.join(lb, "src", "main", "kotlin")
QUALIFIED = "net.blacklist.client.utils.kotlin.MinecraftMainDispatcher.instance"

changed = 0
occurrences = 0
for dirpath, _, files in os.walk(src):
    for f in files:
        if not f.endswith(".kt"):
            continue
        p = os.path.join(dirpath, f)
        with open(p, encoding="utf-8") as fh:
            s = fh.read()
        n = s.count("Dispatchers.Main")
        if n == 0:
            continue
        s = s.replace("Dispatchers.Main", QUALIFIED)
        with open(p, "w", encoding="utf-8") as fh:
            fh.write(s)
        changed += 1
        occurrences += n

print(f"[1] patched {changed} files ({occurrences} occurrences): "
      f"Dispatchers.Main -> {QUALIFIED}")

# --- 2. vanilla screen fallback in ScreenManager ---
sm = os.path.join(src, "net", "blacklist", "client", "integration", "screen",
                  "ScreenManager.kt")
with open(sm, encoding="utf-8") as fh:
    sm_src = fh.read()

ANCHOR = ("    private fun handleCurrentMinecraftScreen(minecraftScreen: Screen): Boolean {\n"
          "        val basicMode = ThemeManager.isBasicMode")
FALLBACK = ("    private fun handleCurrentMinecraftScreen(minecraftScreen: Screen): Boolean {\n"
            "        // No embedded browser available (e.g. Android launchers):\n"
            "        // keep the vanilla screen instead of a blank browser-backed one.\n"
            "        if (isBrowserSkipped || !BrowserBackendManager.isInitialized) {\n"
            "            logger.info(\"[DEBUG] Browser backend unavailable, keeping vanilla screen: \" + minecraftScreen.javaClass.simpleName)\n"
            "            return false\n"
            "        }\n"
            "        val basicMode = ThemeManager.isBasicMode")
if "isBrowserSkipped || !BrowserBackendManager.isInitialized" in sm_src:
    print("[2] ScreenManager fallback already present")
elif ANCHOR in sm_src:
    sm_src = sm_src.replace(ANCHOR, FALLBACK)
    if "import net.blacklist.client.integration.backend.isBrowserSkipped" not in sm_src:
        sm_src = sm_src.replace(
            "import net.blacklist.client.integration.backend.BrowserBackendManager",
            "import net.blacklist.client.integration.backend.BrowserBackendManager\n"
            "import net.blacklist.client.integration.backend.isBrowserSkipped")
    with open(sm, "w", encoding="utf-8") as fh:
        fh.write(sm_src)
    print("[2] ScreenManager vanilla fallback injected")
else:
    print("[2] WARN: ScreenManager anchor not found - fallback NOT applied",
          file=sys.stderr)

# --- 2b. DEBUG: log registered browser backends ---
bm = os.path.join(src, "net", "blacklist", "client", "integration", "backend",
                  "BrowserBackendManager.kt")
with open(bm, encoding="utf-8") as fh:
    bm_src = fh.read()
if "Browser backends registered" in bm_src:
    print("[2b] BrowserBackendManager debug log already present")
elif "GlobalBrowserSettings.createBackendChoice(selectableBackends)" in bm_src:
    bm_src = bm_src.replace(
        "GlobalBrowserSettings.createBackendChoice(selectableBackends)",
        'logger.info("[DEBUG] Browser backends registered: " + providers.keys.joinToString())\n'
        "        GlobalBrowserSettings.createBackendChoice(selectableBackends)")
    with open(bm, "w", encoding="utf-8") as fh:
        fh.write(bm_src)
    print("[2b] BrowserBackendManager debug log injected")
else:
    print("[2b] WARN: BrowserBackendManager anchor not found", file=sys.stderr)

# --- 3. drop the " Nextgen" product suffix (user-visible) ---
n_files = 0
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
        n_files += 1
print(f"[3] removed ' Nextgen' suffix in {n_files} files")
