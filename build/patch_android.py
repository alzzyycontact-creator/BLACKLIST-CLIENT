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

# --- 4. Android native-library storage -------------------------------------
# The Android linker namespace ("clns") refuses to dlopen anything from
# /storage/emulated (FUSE): UnsatisfiedLinkError "is not accessible for the
# namespace" killed both the CEF browser (libcef.so) and PyTorch (libc10.so).
# Natives must be unpacked inside app-private storage (/data/data/<pkg>/...).
# The cef addon resolves its libraries folder through env("LB_BROWSER_LIBRARIES",
# "net.blacklist.client.browser.libraries") - the env() helper falls back to
# system properties, so the parent sets that property to an app-private mirror.
# A crash-guard turns backend start failures into the vanilla-screen fallback
# instead of crashing the game.

APPS_PRIVATE_KT = '''package net.blacklist.client.utils.client

import net.blacklist.client.config.ConfigSystem
import java.io.File

/**
 * On Android the linker namespace refuses to load native libraries from
 * /storage/emulated (FUSE), so JCEF/PyTorch natives must live inside
 * app-private storage (/data/data/<package>/...). This resolves a writable
 * mirror of the client folder inside app-private storage, or null on desktop.
 */
object AppPrivateStorage {

    private val logger = clientLogger("AppPrivateStorage")

    val mirror: File? by lazy {
        runCatching {
            val external = ConfigSystem.rootFolder.absolutePath
            val mirrored = external.replaceFirst(Regex("^/storage/emulated/\\\\d+"), "/data/data")
            if (mirrored == external) {
                null
            } else {
                val candidate = File(mirrored).apply { mkdirs() }
                if (candidate.isDirectory && candidate.canWrite()) {
                    logger.info("[DEBUG] App-private storage mirror active: {}", candidate.absolutePath)
                    candidate
                } else {
                    logger.info("[DEBUG] App-private mirror not writable, keeping {}", external)
                    null
                }
            }
        }.onFailure {
            logger.info("[DEBUG] App-private storage probe failed: {}", it.message)
        }.getOrNull()
    }

    /**
     * Resolve [relative] inside the app-private mirror, or null when unavailable.
     */
    fun resolve(relative: String): File? = mirror?.let { File(it, relative) }
}
'''

aps_path = os.path.join(src, "net", "blacklist", "client", "utils", "client",
                        "AppPrivateStorage.kt")
os.makedirs(os.path.dirname(aps_path), exist_ok=True)
with open(aps_path, "w", encoding="utf-8") as fh:
    fh.write(APPS_PRIVATE_KT)
print("[4a] AppPrivateStorage.kt written")

bm = os.path.join(src, "net", "blacklist", "client", "integration", "backend",
                  "BrowserBackendManager.kt")
with open(bm, encoding="utf-8") as fh:
    bm_src = fh.read()
b_edits = 0
if "import net.blacklist.client.utils.client.AppPrivateStorage" not in bm_src:
    if "import net.blacklist.client.utils.client.env" in bm_src:
        bm_src = bm_src.replace(
            "import net.blacklist.client.utils.client.env",
            "import net.blacklist.client.utils.client.AppPrivateStorage\n"
            "import net.blacklist.client.utils.client.env")
        b_edits += 1
    else:
        print("[4b] WARN: env import anchor missing", file=sys.stderr)
INIT_ANCHOR = "    // Chromium comes from the bundled CEF add-on\n    init {"
INIT_INJECT = ('    init {\n'
               '        // Android: point the CEF add-on\'s native-library folder into\n'
               '        // app-private storage (the linker namespace refuses /storage/emulated).\n'
               '        AppPrivateStorage.resolve("mcef/libraries")?.let {\n'
               '            System.setProperty("net.blacklist.client.browser.libraries", it.absolutePath)\n'
               '        }\n'
               '    }\n'
               '\n'
               '    // Chromium comes from the bundled CEF add-on\n'
               '    init {')
if "net.blacklist.client.browser.libraries" not in bm_src and INIT_ANCHOR in bm_src:
    bm_src = bm_src.replace(INIT_ANCHOR, INIT_INJECT)
    b_edits += 1
START_ANCHOR = ("        val browserBackend = backend ?: return\n"
                "        browserBackend.start()\n")
START_INJECT = ("        val browserBackend = backend ?: return\n"
                "        runCatching { browserBackend.start() }.onFailure {\n"
                "            logger.error(\"[DEBUG] Browser backend failed to start, falling back to vanilla screens\", it)\n"
                "            backend = null\n"
                "            isBrowserDisabled = true\n"
                "            return\n"
                "        }\n")
if "Browser backend failed to start" not in bm_src and START_ANCHOR in bm_src:
    bm_src = bm_src.replace(START_ANCHOR, START_INJECT)
    b_edits += 1
with open(bm, "w", encoding="utf-8") as fh:
    fh.write(bm_src)
print(f"[4b] BrowserBackendManager storage-bridge + crash-guard edits: {b_edits}")
if b_edits < 3:
    print("[4b] WARN: some anchors missing", file=sys.stderr)

dl = os.path.join(src, "net", "blacklist", "client", "deeplearn",
                  "DeepLearningEngine.kt")
with open(dl, encoding="utf-8") as fh:
    dl_src = fh.read()
d_edits = 0
if "AppPrivateStorage" not in dl_src:
    if "import net.blacklist.client.utils.client.env" in dl_src:
        dl_src = dl_src.replace(
            "import net.blacklist.client.utils.client.env",
            "import net.blacklist.client.utils.client.AppPrivateStorage\n"
            "import net.blacklist.client.utils.client.env")
    ENG_ANCHOR = '?: deepLearningFolder.resolve("engines")'
    ENG_INJECT = ('?: AppPrivateStorage.resolve("deeplearning/engines")\n'
                  '            ?: deepLearningFolder.resolve("engines")')
    if ENG_ANCHOR in dl_src:
        dl_src = dl_src.replace(ENG_ANCHOR, ENG_INJECT)
        d_edits += 1
    else:
        print("[4c] WARN: engines folder anchor missing", file=sys.stderr)
with open(dl, "w", encoding="utf-8") as fh:
    fh.write(dl_src)
print(f"[4c] DeepLearningEngine private-storage redirect: {d_edits}")

# --- 5. pin the update-check branch to upstream 'master' --------------------
# The branch name of this fork (arena/...) is not a valid branch on the
# upstream API -> GET /version/newest/<branch>/release 404s on every launch.
# 'master' resolves, and its release version (0.4x) compares lower than our
# 1.0.0 so no update prompt ever shows.
bl = os.path.join(src, "net", "blacklist", "client", "Blacklist.kt")
with open(bl, encoding="utf-8") as fh:
    bl_src = fh.read()
BR_ANCHOR = 'val branch = text("Branch", GitInfo.branch())'
if 'val branch = text("Branch", "master")' in bl_src:
    print("[5] client branch already pinned to master")
elif BR_ANCHOR in bl_src:
    bl_src = bl_src.replace(BR_ANCHOR, 'val branch = text("Branch", "master")')
    with open(bl, "w", encoding="utf-8") as fh:
        fh.write(bl_src)
    print("[5] client branch pinned to 'master' (kills update-check 404 spam)")
else:
    print("[5] WARN: branch anchor not found", file=sys.stderr)

# --- 6. fatal-guards around sub-system startup ------------------------------
# Any exception inside initializeClient is caught by .exceptionally and shows
# the fatal error screen. On Android (no CEF natives, possibly no Ktor bind)
# an interop/theme failure must degrade to vanilla screens, not kill the
# client. Wrap the two risky blocks.

interop = os.path.join(src, "net", "blacklist", "client", "integration",
                       "interop", "ClientInteropServer.kt")
with open(interop, encoding="utf-8") as fh:
    i_src = fh.read()
I_ANCHOR = ("        val authCode = AUTH_CODE\n"
            "\n"
            "        this.PORT = startServer(this.PORT, authCode)\n")
I_NEW = ("        val authCode = AUTH_CODE\n"
         "\n"
         "        // Android/launcher guard: a failed interop server must not\n"
         "        // abort the whole client (fatal screen) - degrade instead.\n"
         "        this.PORT = try {\n"
         "            startServer(this.PORT, authCode)\n"
         "        } catch (t: Throwable) {\n"
         "            logger.error(\"Interop server failed to start; continuing without it\", t)\n"
         "            -1\n"
         "        }\n")
if "continuing without it" in i_src:
    print("[6a] ClientInteropServer guard already present")
elif I_ANCHOR in i_src:
    with open(interop, "w", encoding="utf-8") as fh:
        fh.write(i_src.replace(I_ANCHOR, I_NEW))
    print("[6a] ClientInteropServer start guard injected")
else:
    print("[6a] WARN: interop anchor not found", file=sys.stderr)

bl = os.path.join(src, "net", "blacklist", "client", "Blacklist.kt")
with open(bl, encoding="utf-8") as fh:
    b_src = fh.read()
T_ANCHOR = ("        if (!ClientInteropServer.isSkipping) {\n"
            "            ThemeManager.init()\n"
            "            ConfigSystem.load(ThemeManager)\n"
            "            ThemeManager.load()\n"
            "        }\n")
T_NEW = ("        if (!ClientInteropServer.isSkipping) {\n"
         "            // Android/launcher guard: theme failures degrade to the\n"
         "            // vanilla screens instead of the fatal error dialog.\n"
         "            runCatching { ThemeManager.init() }.onFailure { logger.error(\"Theme init failed; fallback rendering\", it) }\n"
         "            runCatching { ConfigSystem.load(ThemeManager) }.onFailure { logger.error(\"Theme config failed\", it) }\n"
         "            runCatching { ThemeManager.load() }.onFailure { logger.error(\"Theme load failed; fallback rendering\", it) }\n"
         "        }\n")
if "fallback rendering" in b_src:
    print("[6b] ThemeManager guard already present")
elif T_ANCHOR in b_src:
    with open(bl, "w", encoding="utf-8") as fh:
        fh.write(b_src.replace(T_ANCHOR, T_NEW))
    print("[6b] ThemeManager init/load guards injected")
else:
    print("[6b] WARN: theme anchor not found", file=sys.stderr)
