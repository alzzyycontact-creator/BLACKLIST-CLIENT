#!/usr/bin/env python3
"""Convert intermediary Minecraft references in the source tree to Yarn named names.

Parses FabricMC/yarn .mapping files (namespace: intermediary -> named) and rewrites:
  - full class paths in slash form   net/minecraft/class_310 -> net/minecraft/client/MinecraftClient
  - full class paths in dot form     net.minecraft.class_310 -> net.minecraft.client.MinecraftClient
  - bare class tokens                class_310 / class_631$class_3681 -> MinecraftClient / BlockState$X
  - method ids                       method_1548 -> tick (only where yarn provides a name)
  - field ids                        field_5000  -> someField (only where yarn provides a name)

Unmapped ids (yarn leaves them nameless) are intentionally left untouched; they keep
the same identifier in both intermediary and named namespaces.
"""
import os
import re
import sys
from pathlib import Path

YARN_ROOT = Path(sys.argv[1] if len(sys.argv) > 1 else "/tmp/yarn/mappings")
TARGET_ROOT = Path(sys.argv[2] if len(sys.argv) > 2 else "src/main")

CLASS_TOKEN = re.compile(r"class_\d+(?:\$class_\d+|\$\d+|\$[A-Za-z_][A-Za-z0-9_]*)*")
METHOD_TOKEN = re.compile(r"\bmethod_\d+\b")
FIELD_TOKEN = re.compile(r"\bfield_\d+\b")
COMP_TOKEN = re.compile(r"\bcomp_\d+\b")


def parse_mappings():
    class_full = {}     # 'net/minecraft/class_310' -> 'net/minecraft/client/MinecraftClient'
    class_simple = {}   # 'class_310' / 'class_631$class_3681' -> simple named name
    method = {}         # 'method_1548' -> 'tick'
    field = {}          # 'field_5000' -> 'someField'
    comp = {}           # 'comp_5228' -> 'namedComponent'
    conflicts = []

    def add_class(inter, named):
        if inter == named:
            return
        prev = class_full.get(inter)
        if prev and prev != named:
            conflicts.append(("class", inter, prev, named))
        class_full[inter] = named
        isimple = inter.rsplit("/", 1)[-1]
        nsimple = named.rsplit("/", 1)[-1]
        prevs = class_simple.get(isimple)
        if prevs and prevs != nsimple:
            conflicts.append(("class-simple", isimple, prevs, nsimple))
        class_simple[isimple] = nsimple

    for path in YARN_ROOT.rglob("*.mapping"):
        try:
            lines = path.read_text(encoding="utf-8").splitlines()
        except UnicodeDecodeError:
            continue
        if not lines or not lines[0].startswith("CLASS "):
            continue
        parts = lines[0].split()
        if len(parts) >= 3:
            add_class(parts[1], parts[2])
        for line in lines[1:]:
            if not line.startswith("\t"):
                continue
            body = line[1:]
            if body.startswith("FIELD "):
                toks = body.split()
                # FIELD <id> <name> <desc>   or   FIELD <id> <desc>   (unmapped)
                if len(toks) >= 4:
                    fid, fname = toks[1], toks[2]
                    prev = field.get(fid)
                    if prev and prev != fname:
                        conflicts.append(("field", fid, prev, fname))
                    field[fid] = fname
            elif body.startswith("METHOD "):
                toks = body.split()
                if len(toks) >= 4 and not toks[2].startswith("("):
                    mid, mname = toks[1], toks[2]
                    prev = method.get(mid)
                    if prev and prev != mname:
                        conflicts.append(("method", mid, prev, mname))
                    method[mid] = mname
            elif body.startswith("COMPONENT ") or body.startswith("ARG "):
                pass
        # record component accessors appear as METHOD comp_xxx ... or dedicated lines
        for line in lines:
            m = re.match(r"\tMETHOD (comp_\d+) (\S+) ", line)
            if m:
                comp[m.group(1)] = m.group(2)
    return class_full, class_simple, method, field, comp, conflicts


def convert_text(text, class_full, class_simple, method, field, comp):
    stats = {"class_full": 0, "class_simple": 0, "method": 0, "field": 0, "comp": 0}

    # 1. slash-form full class paths (also covers descriptors like Lnet/minecraft/class_310;)
    def repl_slash(m):
        stats["class_full"] += 1
        return class_full[m.group(0)]
    text = re.sub(r"(?:[a-z_][a-z0-9_]*/)+class_\d+(?:\$class_\d+|\$\d+|\$[A-Za-z_][A-Za-z0-9_]*)*",
                  lambda m: repl_slash(m) if m.group(0) in class_full else m.group(0), text)

    # 2. dot-form full class paths
    def repl_dot(m):
        stats["class_full"] += 1
        return class_full[m.group(0).replace(".", "/")].replace("/", ".")
    text = re.sub(r"(?<![\w$])(?:[a-z_][a-z0-9_]*\.)*class_\d+(?:\$class_\d+|\$\d+|\$[A-Za-z_][A-Za-z0-9_]*)*",
                  lambda m: repl_dot(m) if m.group(0).replace(".", "/") in class_full else m.group(0), text)

    # 3. bare class tokens (with optional inner suffix)
    def repl_bare_class(m):
        tok = m.group(0)
        if tok in class_simple:
            stats["class_simple"] += 1
            return class_simple[tok]
        if "$" in tok:
            base, rest = tok.split("$", 1)
            if base in class_simple:
                stats["class_simple"] += 1
                return class_simple[base] + "$" + rest
        return tok
    text = re.sub(r"(?<![\w$])" + CLASS_TOKEN.pattern, repl_bare_class, text)

    # 4. method / field / record component ids
    def repl_method(m):
        name = method.get(m.group(0))
        if name:
            stats["method"] += 1
            return name
        return m.group(0)
    text = METHOD_TOKEN.sub(repl_method, text)

    def repl_field(m):
        name = field.get(m.group(0))
        if name:
            stats["field"] += 1
            return name
        return m.group(0)
    text = FIELD_TOKEN.sub(repl_field, text)

    def repl_comp(m):
        name = comp.get(m.group(0))
        if name:
            stats["comp"] += 1
            return name
        return m.group(0)
    text = COMP_TOKEN.sub(repl_comp, text)

    return text, stats


def main():
    class_full, class_simple, method, field, comp, conflicts = parse_mappings()
    print(f"parsed: {len(class_full)} classes, {len(method)} methods, {len(field)} fields, {len(comp)} components")
    if conflicts:
        print(f"WARNING: {len(conflicts)} mapping conflicts:")
        for c in conflicts[:20]:
            print("   ", c)

    total = {"class_full": 0, "class_simple": 0, "method": 0, "field": 0, "comp": 0}
    changed = 0
    for root, dirs, files in os.walk(TARGET_ROOT):
        for fn in files:
            if not (fn.endswith(".java") or fn.endswith(".accesswidener") or fn.endswith(".json")
                    or fn.endswith(".properties") or fn.endswith(".marker")):
                continue
            p = Path(root) / fn
            try:
                text = p.read_text(encoding="utf-8")
            except (UnicodeDecodeError, IsADirectoryError):
                continue
            if not re.search(r"(class_|method_|field_|comp_)\d", text):
                continue
            new, stats = convert_text(text, class_full, class_simple, method, field, comp)
            if new != text:
                p.write_text(new, encoding="utf-8")
                changed += 1
                for k in total:
                    total[k] += stats[k]
    print(f"changed {changed} files")
    print("replacements:", total)


if __name__ == "__main__":
    main()
