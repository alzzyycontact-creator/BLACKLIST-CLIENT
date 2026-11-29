#!/usr/bin/env python3
"""Port the Aslera-premium fork additions into the upstream source tree.

MUST run BEFORE rebrand.py (both the fork zip and the freshly checked-out
upstream tree are in ORIGINAL net.ccbluex name space; rebrand then renames
everything - paths, contents, Aslera -> Blacklist - in one pass).

  - seed set: every `Aslera*` class + the fork ModuleManager register() list
    (fork-added modules: Aura, Spotify, Cape, EnemyAura, GlassHud, ...)
  - closure: fork-only classes they import or reference from the same package
  - upstream classes (matched by name incl. Kotlin file-classes) are skipped
  - ModuleManager.registerInbuilt() is patched to register the fork modules
    in the fork's original order (rebrand renames the calls afterwards)

Usage: python3 port_aslera.py <lb-root> <fork-src-zip>
"""
import os
import re
import sys
import zipfile

lb = sys.argv[1]
zip_path = sys.argv[2]

z = zipfile.ZipFile(zip_path)
fork_paths = [n for n in z.namelist()
              if n.endswith(".java") and not n.endswith("package-info.java")]
by_base = {}
for n in fork_paths:
    by_base.setdefault(os.path.splitext(os.path.basename(n))[0], []).append(n)

# --- upstream class universe (file names, *Kt file-classes, declared types)
up = set()
for root in ("src/main/kotlin", "src/main/java"):
    base = os.path.join(lb, root)
    for dirpath, _, files in os.walk(base):
        for f in files:
            if f.endswith((".kt", ".java")):
                b = os.path.splitext(f)[0]
                up.add(b)
                up.add(b + "Kt")
for root in ("src/main/kotlin", "src/main/java"):
    base = os.path.join(lb, root)
    for dirpath, _, files in os.walk(base):
        for f in files:
            if not f.endswith(".kt"):
                continue
            with open(os.path.join(dirpath, f), encoding="utf-8") as fh:
                for line in fh:
                    m = re.match(r"\s*(?:@\w+(?:\([^)]*\))?\s+)*"
                                 r"(?:internal |private |public |protected )*"
                                 r"(?:abstract |sealed |open |data |enum |fun |value |inner |annotation )*"
                                 r"(?:class|object|interface) (\w+)", line)
                    if m:
                        up.add(m.group(1))
                        up.add(m.group(1) + "Kt")

# --- seed set
seed = set()
for n in fork_paths:
    b = os.path.splitext(os.path.basename(n))[0]
    if b.startswith("Aslera"):
        seed.add(n)
REGISTER_LIST = [
    "ModuleAura", "ModuleSpotify", "AsleraVisualClient", "AsleraSpaceColours",
    "ModuleCape", "ModuleEnemyAura", "ModuleItemGlint", "ModuleViewModel",
    "AsleraYoru", "ModuleJustHitbox", "ModuleShieldBreaker", "ModuleAutoTotem",
    "ModuleTriggerBot", "ModuleSpin360", "AsleraF5Fix", "ModuleAntiVanish",
    "ModuleCircleStrafe", "ModuleAutoMace", "ModuleBaseTool", "ModuleRelog",
    "Module3DMenu", "ModuleKarambit", "ModuleRenderChecker", "ModuleWetWorld",
    "ModuleGlassLook", "ModuleGlassHud", "ModuleTargetFx",
]
reg_final = []
for name in REGISTER_LIST:
    if name not in by_base:
        print("WARN: register module %s not in fork zip" % name, file=sys.stderr)
        continue
    seed.update(by_base[name])
    reg_final.append(name)

# --- closure over fork-only imports + same-package references
ported = set()

def deps_of(path, src):
    out = set()
    for m in re.finditer(r"import\s+(net\.ccbluex\.liquidbounce\.[\w.]+);", src):
        b = m.group(1).rsplit(".", 1)[-1]
        for cand in by_base.get(b, []):
            out.add(cand)
    dirname = os.path.dirname(path)
    for b, cands in by_base.items():
        if b == "package-info":
            continue
        for cand in cands:
            if os.path.dirname(cand) == dirname and re.search(r"\b" + re.escape(b) + r"\b", src):
                out.add(cand)
    return out

work = list(seed)
while work:
    path = work.pop()
    if path in ported:
        continue
    src = z.read(path).decode("utf-8", "replace")
    ported.add(path)
    for dep in deps_of(path, src):
        if dep not in ported:
            work.append(dep)

final = []
skipped = 0
for path in sorted(ported):
    b = os.path.splitext(os.path.basename(path))[0]
    if b in up:
        skipped += 1
        continue
    final.append(path)

# CFR cannot type Kotlin inline-extension receivers / untyped locals and emits
# illegal `void x;` declarations. Map each known pattern to its real type
# (derived from the upstream extension signatures) in a deterministic order.
VOID_FIXES = [
    (r"\bvoid (\$this\$drawCustomMesh[\w$]*)\s*;", "WorldRenderEnvironment \\1 = null;"),
    (r"\bvoid (\$this\$setPipeline[\w$]*)\s*;", "RenderPass \\1 = null;"),
    (r"\bvoid (\$this\$addVertex[\w$]*)\s*=", "VertexConsumer \\1 ="),
    (r"\bvoid (\$this\$addVertex[\w$]*)\s*;", "VertexConsumer \\1 = null;"),
    (r"\bvoid (read\$iv\$iv)\s*;", "boolean \\1 = false;"),
    (r"\bvoid (pose\d+)\s*;", "PoseStack.Pose \\1 = null;"),
    (r"\bvoid (center)\s*;", "double \\1 = 0.0;"),
    (r"\bvoid (var\d+_\d+)\s*=\s*(\$this\$addVertex[\w$]*)\s*;", "VertexConsumer \\1 = \\2;"),
    (r"\bvoid (var\d+_\d+)\s*=\s*(x\$iv|y\$iv)\s*;", "double \\1 = \\2;"),
    (r"\bvoid (var15_24)\s*;", "int \\1 = 0;"),
    (r"\bvoid ([\w$]+)\s*;", "Object \\1 = null;"),
    (r"\bvoid ([\w$]+)\s*=", "Object \\1 ="),
]
fixed_total = 0

print("seed=%d closure=%d ported=%d upstream-dupes-skipped=%d"
      % (len(seed), len(ported), len(final), skipped))

# --- write ported sources (original names; rebrand renames them later)
out_root = os.path.join(lb, "src", "main", "java")
written = 0
for path in final:
    src = z.read(path).decode("utf-8", "replace")
    # strip the CFR banner (license/attribution headers are absent in the
    # decompile; the GPL notice lives in LICENSE + upstream headers)
    src = re.sub(r"^/\*\*+.*?\*\*/\s*", "", src, count=1, flags=re.S)
    for pat, repl in VOID_FIXES:
        src, n = re.subn(pat, repl, src)
        fixed_total += n
    dst = os.path.join(out_root, path)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    with open(dst, "w", encoding="utf-8") as fh:
        fh.write(src)
    written += 1
print("written %d fork sources into src/main/java (%d void-decl fixes)"
      % (written, fixed_total))

# every registered fork module must have landed on disk
missing_on_disk = []
for name in reg_final:
    hits = [p for p in final if os.path.splitext(os.path.basename(p))[0] == name]
    if not hits:
        missing_on_disk.append(name)
    for h in hits:
        if not os.path.exists(os.path.join(out_root, h)):
            missing_on_disk.append(name + " (not written)")
if missing_on_disk:
    print("ERROR: registered modules missing: %s" % missing_on_disk, file=sys.stderr)
    sys.exit(1)
print("all %d registered fork modules present on disk" % len(reg_final))

# --- register the fork modules in ModuleManager.registerInbuilt()
mm = os.path.join(lb, "src", "main", "kotlin", "net", "ccbluex", "liquidbounce",
                  "features", "module", "ModuleManager.kt")
with open(mm, encoding="utf-8") as fh:
    mm_src = fh.read()
ANCHOR = ("        builtin.forEach { module ->\n"
          "            addModule(module)\n"
          "            module.walkKeyPath()\n"
          "            module.verifyFallbackDescription()\n"
          "        }\n")
if "Fork module registrations" in mm_src:
    print("ModuleManager fork registrations already present")
elif ANCHOR in mm_src:
    lines = ["", "        // Fork module registrations (from the Aslera premium client)"]
    for name in reg_final:
        lines.append("        %s.register()" % name)
    mm_src = mm_src.replace(ANCHOR, ANCHOR + "\n".join(lines) + "\n")
    # explicit imports (upstream uses per-class imports, no wildcards)
    import_lines = []
    for name in reg_final:
        hits = [p for p in final
                if os.path.splitext(os.path.basename(p))[0] == name]
        for h in hits:
            fqn = h[:-len(".java")].replace("/", ".")
            import_lines.append("import %s" % fqn)
    if import_lines:
        mm_lines = mm_src.splitlines(keepends=True)
        last_import = max(i for i, l in enumerate(mm_lines) if l.startswith("import "))
        existing = {l.strip() for l in mm_lines if l.startswith("import ")}
        new_imports = [l + "\n" for l in import_lines if l not in existing]
        mm_lines[last_import + 1:last_import + 1] = new_imports
        mm_src = "".join(mm_lines)
        print("ModuleManager: added %d imports" % len(new_imports))
    with open(mm, "w", encoding="utf-8") as fh:
        fh.write(mm_src)
    print("ModuleManager: registered %d fork modules" % len(reg_final))
else:
    print("WARN: ModuleManager anchor not found", file=sys.stderr)

import collections
pkgs = collections.Counter(os.path.dirname(p) for p in final)
for pkg, cnt in sorted(pkgs.items()):
    print("  %4d  %s" % (cnt, pkg))
