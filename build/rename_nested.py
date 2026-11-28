#!/usr/bin/env python3
"""Relink the nested (jar-in-jar) cef addon to the rebranded parent client.

The nested liquidbounce-cef jar ships as an upstream binary artifact, so the
source-tree rebrand (rebrand.py) never touches it. Left unpatched it cannot
load at all:
  - its classes reference the OLD parent names (net.ccbluex.liquidbounce.*)
    -> NoClassDefFoundError when Fabric instantiates the entrypoint
  - its fabric.mod.json exposes/depends on the OLD mod id "liquidbounce"
    while the rebranded parent now exposes "blacklist"
  - its mixins json still points at the old package + old file name

This post-processor rewrites, INSIDE the built jar:
  * every nested class: constant-pool Utf8 entries (struct-aware, correct u2
    length prefixes -- never a naive byte replace, that corrupts the pool) and
    blank SourceDebugExtension (SMAP) attribute content when it embeds stale
    inlined-source paths (SMAP is raw attribute bytes OUTSIDE the pool, so a
    pool rewrite alone cannot catch it)
  * nested fabric.mod.json: entrypoints/depends keys liquidbounce -> blacklist
    (other dependency keys preserved), brand strings incl. custom/modmenu
  * nested mixins json: package + file name rename
  * stale META-INF/*.kotlin_module entries: dropped (compile-time metadata)
  * entry paths under the old package tree
  * parent fabric.mod.json jars[] entry kept in sync with the renamed file

Functional endpoint strings (ccbluex.net, liquidbounce.net, third-party lib
packages) are masked during the rewrite so runtime features keep working.

The rewrite is idempotent. Usage: python3 rename_nested.py <built-jar>
"""
import io
import json
import os
import struct
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from rebrand import CONTENT_RULES  # keep the brand map in lock-step with the source rebrand

# Endpoint / third-party-package strings that MUST survive inside the addon
# (same spirit as rebrand.py PROTECTED -- they are functional, not branding).
MASKS = [
    "ccbluex.net",             # covers maven./forums./api? no: api.liquidbounce.net below
    "liquidbounce.net",        # covers api.liquidbounce.net as substring
    "net.ccbluex.fastutil",    # third-party lib package
    "net.ccbluex.discordipc",  # third-party lib package
    "com.github.CCBlueX",      # jitpack coordinate string
]
GUARD = "\x00P%d\x00"

# "Lb(?=[A-Z])" is intentionally NOT applied: unlike source text, constant-pool
# bytes include opaque data (tokens, base64) where a camel-case heuristic can
# do real damage, and no parent class referenced by the addon needs it.

ENTRYPOINT_KEYS = ("entrypoints", "depends", "suggests", "recommends",
                   "breaks", "conflicts")


def remap_text(s: str) -> str:
    for i, m in enumerate(MASKS):
        s = s.replace(m, GUARD % i)
    for old, new in CONTENT_RULES:
        s = s.replace(old, new)
    for i, m in enumerate(MASKS):
        s = s.replace(GUARD % i, m)
    return s


def remap_path(p: str) -> str:
    return remap_text(p)


# ---------------------------------------------------------------------------
# class-file rewrite
# ---------------------------------------------------------------------------

def walk_class(raw: bytes):
    """Strictly walk a class file. Returns (utf8: dict idx->bytes,
    class_attr_offset, smap_slots: list[(abs_off_of_content, length)]).
    Raises on any structural inconsistency (used as a validity check)."""
    if len(raw) < 10 or raw[:4] != b"\xca\xfe\xba\xbe":
        raise ValueError("not a class file")
    count = struct.unpack_from(">H", raw, 8)[0]
    pos = 10
    utf8 = {}
    i = 1
    while i < count:
        if pos >= len(raw):
            raise ValueError("truncated constant pool")
        tag = raw[pos]
        pos += 1
        if tag == 1:
            ln = struct.unpack_from(">H", raw, pos)[0]
            pos += 2
            utf8[i] = raw[pos:pos + ln]
            pos += ln
        elif tag in (7, 8, 16, 19, 20):
            pos += 2
        elif tag == 15:
            pos += 3
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            pos += 4
        elif tag in (5, 6):
            pos += 8
            i += 1  # takes two constant-pool slots
        else:
            raise ValueError("bad constant-pool tag %d" % tag)
        i += 1
    if i != count:
        raise ValueError("constant pool count mismatch")

    def one_attr(off, out):
        name_idx = struct.unpack_from(">H", raw, off)[0]
        ln = struct.unpack_from(">I", raw, off + 2)[0]
        content_off = off + 6
        if name_idx not in utf8:
            raise ValueError("attribute name index %d unresolved" % name_idx)
        if content_off + ln > len(raw):
            raise ValueError("attribute overruns file")
        if utf8[name_idx] == b"SourceDebugExtension":
            out.append((content_off, ln))
        return content_off + ln

    o = pos + 6  # access, this, super
    ifc_n = struct.unpack_from(">H", raw, o)[0]
    o += 2 + 2 * ifc_n
    for _ in range(2):  # fields, methods
        n = struct.unpack_from(">H", raw, o)[0]
        o += 2
        for _ in range(n):
            o += 6  # access, name, descriptor
            ac = struct.unpack_from(">H", raw, o)[0]
            o += 2
            for _ in range(ac):
                o = one_attr(o, [])
    smap = []
    n = struct.unpack_from(">H", raw, o)[0]
    o += 2
    for _ in range(n):
        o = one_attr(o, smap)
    if o != len(raw):
        raise ValueError("trailing bytes after class attributes")
    return utf8, pos, smap


def rewrite_class(raw: bytes):
    """Return (new_bytes, n_utf8_patched, n_smap_blanked). Raises if the
    rewritten file no longer parses (so corruption can never ship)."""
    utf8, pool_end, smap = walk_class(raw)
    count = struct.unpack_from(">H", raw, 8)[0]
    patched = 0
    out = bytearray(raw[:8])
    out += struct.pack(">H", count)
    pos = 10
    i = 1
    new_utf8 = {}
    while i < count:
        tag = raw[pos]
        start = pos
        pos += 1
        if tag == 1:
            ln = struct.unpack_from(">H", raw, pos)[0]
            pos += 2
            content = raw[pos:pos + ln]
            pos += ln
            s = content.decode("latin-1")
            ns = remap_text(s)
            new_utf8[i] = ns.encode("latin-1")
            if ns != s:
                patched += 1
                nb = new_utf8[i]
                out += struct.pack(">BH", tag, len(nb)) + nb
            else:
                out += raw[start:pos]
        elif tag in (5, 6):
            pos += 8
            out += raw[start:pos]
            i += 1
        else:
            end = start + {7: 3, 8: 3, 16: 3, 19: 3, 20: 3, 15: 4,
                           3: 5, 4: 5, 9: 5, 10: 5, 11: 5, 12: 5,
                           17: 5, 18: 5}[tag]
            out += raw[start:end]
            pos = end
        i += 1

    rest = raw[pool_end:]
    blanked = 0
    if smap:
        # rebuild the post-pool segment, blanking SMAP content that still
        # embeds stale source paths (attribute length kept identical).
        # smap offsets are absolute -> convert to rest-relative.
        pieces = []
        cursor = 0
        for content_off, ln in smap:
            rel = content_off - pool_end
            tail = rel + ln
            pieces.append(rest[cursor:rel])
            content = rest[rel:tail]
            if b"ccbluex" in content or b"liquidbounce" in content:
                pieces.append(b"\x20" * ln)  # spaces keep the length intact
                blanked += 1
            else:
                pieces.append(content)
            cursor = tail
        pieces.append(rest[cursor:])
        rest = b"".join(pieces)
    out += rest

    nb = bytes(out)
    walk_class(nb)  # must still parse, byte-exact
    return nb, patched, blanked


# ---------------------------------------------------------------------------
# nested-jar rewrite
# ---------------------------------------------------------------------------

def transform_fmj(text: str):
    j = json.loads(text)
    for key in ENTRYPOINT_KEYS:
        sec = j.get(key)
        if isinstance(sec, dict) and "liquidbounce" in sec:
            sec["blacklist"] = sec.pop("liquidbounce")
    return remap_text(json.dumps(j)).encode("utf-8"), j


def rewrite_nested(nested_bytes: bytes):
    stats = {"classes": 0, "patched": 0, "smap": 0, "paths": 0, "dropped": 0}
    src = zipfile.ZipFile(io.BytesIO(nested_bytes))
    buf = io.BytesIO()
    with zipfile.ZipFile(buf, "w", zipfile.ZIP_DEFLATED) as w:
        for info in src.infolist():
            name = info.filename
            if name.endswith("/"):
                continue  # drop explicit directory entries (zip spec implies them)
            data = src.read(name)
            new_name = remap_path(name)
            if new_name != name:
                stats["paths"] += 1
            if name.endswith(".kotlin_module") and "ccbluex" in name:
                stats["dropped"] += 1
                continue
            if name.endswith(".class"):
                data, p, s = rewrite_class(data)
                stats["classes"] += 1
                stats["patched"] += p
                stats["smap"] += s
            elif name == "fabric.mod.json":
                data, _ = transform_fmj(data.decode("utf-8"))
            elif name.endswith(".json"):
                data = remap_text(data.decode("utf-8")).encode("utf-8")
            w.writestr(new_name, data)
    return buf.getvalue(), stats


def main():
    if len(sys.argv) != 2:
        print("usage: rename_nested.py <built-jar>", file=sys.stderr)
        sys.exit(2)
    jar_path = sys.argv[1]

    with zipfile.ZipFile(jar_path) as z:
        infos = z.infolist()
        data = {i.filename: z.read(i.filename) for i in infos}

    nested_old = None
    for n in data:
        if n.startswith("META-INF/jars/") and n.endswith(".jar") and "cef" in n.lower():
            nested_old = n
            break
    if nested_old is None:
        print("no nested cef jar found; nothing to do")
        sys.exit(0)
    nested_new = remap_path(nested_old)

    new_bytes, stats = rewrite_nested(data[nested_old])
    data[nested_new] = new_bytes
    if nested_new != nested_old:
        del data[nested_old]

    # keep the parent fabric.mod.json jars[] entry in sync
    fmj = json.loads(data["fabric.mod.json"].decode("utf-8"))
    synced = 0
    for entry in fmj.get("jars", []):
        f = entry.get("file", "")
        nf = remap_path(f)
        if nf != f and nf in data:
            entry["file"] = nf
            synced += 1
    missing = [e["file"] for e in fmj.get("jars", []) if e.get("file") not in data]
    if missing:
        print("ERROR: parent jars[] entries missing from the jar: %s" % missing,
              file=sys.stderr)
        sys.exit(1)
    data["fabric.mod.json"] = json.dumps(fmj, indent=2).encode("utf-8")

    with zipfile.ZipFile(jar_path, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as w:
        for n, b in data.items():
            w.writestr(n, b)

    # final in-place verification
    with zipfile.ZipFile(jar_path) as z:
        nz = zipfile.ZipFile(io.BytesIO(z.read(nested_new)))
        stale_paths = [n for n in nz.namelist()
                       if "net/ccbluex" in n or "liquidbounce" in n.lower()]
        stale_bytes = 0
        fmj2 = json.loads(nz.read("fabric.mod.json").decode("utf-8"))
        for n in nz.namelist():
            if n.endswith(".class"):
                if (b"net/ccbluex/liquidbounce" in nz.read(n)
                        or b"net.ccbluex.liquidbounce" in nz.read(n)):
                    stale_bytes += 1
        eps = fmj2.get("entrypoints", {})
        deps = fmj2.get("depends", {})
        ok = (not stale_paths and not stale_bytes
              and "liquidbounce" not in eps and "blacklist" in eps
              and "liquidbounce" not in deps and "blacklist" in deps
              and nz.testzip() is None)
        print("nested jar : %s -> %s" % (nested_old, nested_new))
        print("classes    : %d scanned, %d utf8-patched, %d smap-blanked" %
              (stats["classes"], stats["patched"], stats["smap"]))
        print("paths      : %d renamed, %d kotlin_module dropped" %
              (stats["paths"], stats["dropped"]))
        print("parent jars[] entries synced: %d" % synced)
        print("entrypoints: %s | depends has blacklist: %s" %
              (json.dumps(eps), "blacklist" in deps))
        print("stale paths: %d | stale class refs: %d" %
              (len(stale_paths), stale_bytes))
        if not ok:
            print("VERIFY=FAIL", file=sys.stderr)
            sys.exit(1)
        print("VERIFY=ok")


if __name__ == "__main__":
    main()
