#!/usr/bin/env python3
"""Android/launcher compatibility patch (runs AFTER rebrand.py).

Problem: kotlinx.coroutines resolves `Dispatchers.Main` through ServiceLoader.
Pojav-family Android launchers (Aerix etc.) load kotlinx-coroutines with the
launcher's classloader, so the mod's MainDispatcherFactory service file is not
visible -> `Dispatchers.Main.isMissing()` == true -> the client's
`check(!Dispatchers.Main.isMissing())` in Blacklist.kt aborts startup with
"Check failed. (IllegalStateException)".

Fix: route every `Dispatchers.Main` usage to the upstream
`MinecraftMainDispatcher.instance` directly (same render-thread dispatcher,
no ServiceLoader involved). Its `isMissing()` always returns false, so the
startup check passes on desktop AND on Android launchers.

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

print(f"patched {changed} files ({occurrences} occurrences): "
      f"Dispatchers.Main -> {QUALIFIED}")
