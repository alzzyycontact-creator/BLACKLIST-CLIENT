#!/usr/bin/env python3
"""Renames the nested (jar-in-jar) liquidbounce-cef library inside the built jar.

Rewrites:
  - META-INF/jars/liquidbounce-cef-<v>.jar     -> META-INF/jars/blacklist-cef-<v>.jar
  - nested fabric.mod.json id/name             -> blacklist-cef / Blacklist CEF
  - parent fabric.mod.json "jars" file paths   -> renamed entry

Usage: python3 rename_nested.py <built-jar>
"""
import io
import json
import sys
import zipfile

jar_path = sys.argv[1]

with zipfile.ZipFile(jar_path) as z:
    infos = z.infolist()
    data = {i.filename: z.read(i.filename) for i in infos}

nested_old = nested_new = None
for n in list(data):
    if n.startswith("META-INF/jars/") and "liquidbounce-cef" in n:
        nested_old = n
        nested_new = n.replace("liquidbounce-cef", "blacklist-cef")
        break

if nested_old is None:
    print("no nested liquidbounce-cef jar found; nothing to do")
    sys.exit(0)

# patch nested fabric.mod.json
nz = zipfile.ZipFile(io.BytesIO(data[nested_old]))
out = io.BytesIO()
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as w:
    for i in nz.infolist():
        b = nz.read(i.filename)
        if i.filename == "fabric.mod.json":
            j = json.loads(b.decode("utf-8"))
            j["id"] = "blacklist-cef"
            j["name"] = "Blacklist CEF"
            contact = j.get("contact") or {}
            for k in contact:
                if isinstance(contact[k], str) and "liquidbounce" in contact[k].lower():
                    contact[k] = "https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT"
            b = json.dumps(j, indent=2).encode("utf-8")
        w.writestr(i, b)
data[nested_new] = out.getvalue()
del data[nested_old]

# patch parent fabric.mod.json jars[] entry
fmj = json.loads(data["fabric.mod.json"].decode("utf-8"))
patched = 0
for jar in fmj.get("jars", []):
    if "liquidbounce-cef" in jar.get("file", ""):
        jar["file"] = jar["file"].replace("liquidbounce-cef", "blacklist-cef")
        patched += 1
data["fabric.mod.json"] = json.dumps(fmj, indent=2).encode("utf-8")

with zipfile.ZipFile(jar_path, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as w:
    for n, b in data.items():
        w.writestr(n, b)

print(f"renamed {nested_old} -> {nested_new}; patched {patched} parent jars[] entries")
