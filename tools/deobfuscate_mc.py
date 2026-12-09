#!/usr/bin/env python3
"""Deobfuscate the recovered LarpClient source to Yarn named names.

Pass 1 (vars):   decompiler-generated local/parameter names of the form
                 `<TypeId><n>` (e.g. `class_3102`) are renamed to readable
                 names derived from their declared type.
Pass 2 (types):  intermediary Minecraft class/method/field ids are replaced
                 with Yarn named names (full paths, dot/nested forms, bare
                 tokens, descriptors, mixin strings).
Pass 3 (inner):  decompiler nested-type spelling `Outer.inner` (dot form) is
                 rewritten to `Outer$inner` named form.

Run:  python3 tools/deobfuscate_mc.py [yarn_mappings_root] [target_root]
"""
import os
import re
import sys
from pathlib import Path

YARN_ROOT = Path(sys.argv[1] if len(sys.argv) > 1 else "/tmp/yarn/mappings")
TARGET_ROOT = Path(sys.argv[2] if len(sys.argv) > 2 else "src/main")

CLASS_TOKEN = r"class_\d+(?:\$class_\d+|\$\d+|\$[A-Za-z_][A-Za-z0-9_]*)*"
METHOD_TOKEN = re.compile(r"\bmethod_\d+\b")
FIELD_TOKEN = re.compile(r"\bfield_\d+\b")
COMP_TOKEN = re.compile(r"\bcomp_\d+\b")

# keywords that can precede a type in a declaration but are not types themselves
DECL_SKIP = {
    "instanceof", "return", "new", "else", "throw", "case", "synchronized",
    "assert", "yield", "extends", "implements", "throws", "super", "this",
    "else,", "do", "while", "if", "for", "switch", "try", "catch", "finally",
    "import", "package", "class", "interface", "enum", "record", "default",
}
JAVA_KEYWORDS = {
    "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
    "class", "const", "continue", "default", "do", "double", "else", "enum",
    "extends", "final", "finally", "float", "for", "goto", "if", "implements",
    "import", "instanceof", "int", "interface", "long", "native", "new",
    "package", "private", "protected", "public", "return", "short", "static",
    "strictfp", "super", "switch", "synchronized", "this", "throw", "throws",
    "transient", "try", "void", "volatile", "while", "true", "false", "null",
    "var", "record", "yield",
}
PRIMITIVE_NAMES = {
    "boolean": "bool", "int": "num", "long": "lng", "double": "dbl",
    "float": "flt", "char": "chr", "byte": "byt", "short": "sht", "void": "nil",
}
# frequently seen types where a shorter conventional name reads better
TYPE_ALIASES = {
    "MinecraftClient": "client",
    "ClientPlayerEntity": "clientPlayer",
    "PlayerEntity": "player",
    "LivingEntity": "living",
    "Entity": "entity",
    "World": "world",
    "BlockPos": "pos",
    "BlockState": "state",
    "ItemStack": "stack",
    "MatrixStack": "matrices",
    "Vec3d": "vec",
    "Vec3i": "vec",
    "Text": "text",
    "Screen": "screen",
    "ButtonWidget": "button",
    "KeyBinding": "keybind",
    "Camera": "camera",
    "PlayerInventory": "inventory",
    "Item": "item",
    "Block": "block",
    "SoundInstance": "sound",
    "GameProfile": "profile",
    "Component": "component",
    "Identifier": "id",
    "UUID": "uuid",
}


def parse_yarn(root):
    class_full = {}      # 'net/minecraft/class_310' -> 'net/minecraft/client/MinecraftClient'
    class_simple = {}    # 'class_310' | 'class_630$class_593' -> simple named
    method = {}
    field = {}
    comp = {}
    conflicts = []

    def add(inter, named):
        if inter == named:
            return
        prev = class_full.get(inter)
        if prev and prev != named:
            conflicts.append(("class", inter, prev, named))
        class_full[inter] = named
        isimple = inter.rsplit("/", 1)[-1]  # keeps $ chain, drops package
        nsimple = named.rsplit("/", 1)[-1]
        prevs = class_simple.get(isimple)
        if prevs and prevs != nsimple:
            conflicts.append(("class-simple", isimple, prevs, nsimple))
        class_simple[isimple] = nsimple
        # bare id of nested class (class_593) -> bare named (Quad)
        if "$" in isimple:
            bare = isimple.rsplit("$", 1)[-1]
            if "$" not in bare and re.fullmatch(r"class_\d+", bare):
                prevb = class_simple.get(bare)
                if prevb and prevb != nsimple.rsplit("$", 1)[-1]:
                    conflicts.append(("class-bare-inner", bare, prevb, nsimple))
                else:
                    class_simple.setdefault(bare, nsimple.rsplit("$", 1)[-1])

    for path in root.rglob("*.mapping"):
        try:
            lines = path.read_text(encoding="utf-8").splitlines()
        except UnicodeDecodeError:
            continue
        if not lines or not lines[0].startswith("CLASS "):
            continue
        stack = []  # (indent, inter_full, named_full)

        def handle_class(indent, toks):
            if indent == 0:
                if len(toks) >= 3:
                    inter, named = toks[1], toks[2]
                    stack.append((0, inter, named))
                    add(inter, named)
            else:
                if len(toks) < 3 or not stack:
                    return
                parent = stack[-1]
                inter = parent[1] + "$" + toks[1]
                named = parent[2] + "$" + toks[2]
                stack.append((indent, inter, named))
                add(inter, named)

        for idx, line in enumerate(lines):
            if not line.strip():
                continue
            stripped = line.lstrip("\t")
            indent = len(line) - len(stripped)
            if stripped.startswith("CLASS "):
                while stack and stack[-1][0] >= indent:
                    stack.pop()
                handle_class(indent, stripped.split())
            elif stripped.startswith("FIELD "):
                toks = stripped.split()
                if len(toks) >= 4:  # FIELD <id> <name> <desc>
                    fid, fname = toks[1], toks[2]
                    prev = field.get(fid)
                    if prev and prev != fname:
                        conflicts.append(("field", fid, prev, fname))
                    field[fid] = fname
            elif stripped.startswith("METHOD "):
                toks = stripped.split()
                if len(toks) >= 4 and not toks[2].startswith("("):
                    mid, mname = toks[1], toks[2]
                    prev = method.get(mid)
                    if prev and prev != mname:
                        conflicts.append(("method", mid, prev, mname))
                    method[mid] = mname
            m = re.match(r"\t*METHOD (comp_\d+) (\S+) ", line)
            if m:
                comp[m.group(1)] = m.group(2)
    return class_full, class_simple, method, field, comp, conflicts


def derive_name(type_str, class_simple):
    if type_str is None:
        return "value"
    t = type_str.strip()
    # arrays / varargs
    t = re.sub(r"(\[\])+|\.\.\.$", "", t)
    # generics: keep first type argument for Map<K,V> style, else outer
    gen = re.search(r"<(.+)>", t)
    if gen:
        # use the outer raw type (before <)
        t = t[: gen.start()].strip() or gen.group(1).split(",")[0].strip()
    if not t:
        return "value"
    # primitives
    if t in PRIMITIVE_NAMES:
        return PRIMITIVE_NAMES[t]
    # dotted type (nested in dot form or qualified)
    if "." in t:
        last = t.rsplit(".", 1)[-1]
        if re.fullmatch(r"class_\d+", last):
            full = t.replace(".", "/")
            named = class_simple.get(t.replace(".", "$") if "$" not in t else t)
            # try dot->dollar simple lookup
            parts = t.split(".")
            if all(re.fullmatch(r"class_\d+", p) for p in parts):
                key = "$".join(parts)
                named = class_simple.get(key, last)
                t = named.rsplit("$", 1)[-1]
            else:
                t = last
        else:
            t = last
    if re.fullmatch(r"class_\d+(?:\$class_\d+)*", t):
        named = class_simple.get(t, t)
        t = named.rsplit("$", 1)[-1]
    if "$" in t:
        t = t.rsplit("$", 1)[-1]
    # lower-camel
    name = t[0].lower() + t[1:] if t else "value"
    name = re.sub(r"[^A-Za-z0-9_$]", "", name)
    if not name or name[0].isdigit():
        name = "value" + name
    if name in JAVA_KEYWORDS:
        name = name + "Val"
    # unresolved intermediary type id (yarn has no name): fall back to the
    # enclosing named segment (e.g. VertexFormat.class_5596 -> vertexFormat)
    if re.fullmatch(r"(?:class|method|field|comp)_\d+(?:\$(?:class|method|field|comp)_\d+)*", name):
        segs = [s for s in re.split(r"[.$]", type_str.strip()) if s]
        outer = next((s for s in reversed(segs) if not re.fullmatch(r"(?:class|method|field|comp)_\d+", s)), None)
        if outer:
            name = outer[0].lower() + outer[1:]
            name = re.sub(r"[^A-Za-z0-9_$]", "", name)
            if not name or name[0].isdigit() or name in JAVA_KEYWORDS:
                name = "value"
        else:
            name = "value"
    return name


DECL_RE = re.compile(
    r"(?<![\w.$])([A-Za-z_$][\w.$]*(?:<.*?>)?)\s+(class_\d+)\s*(?:=[^=]|[,);:])"
)
LAMBDA_RE = re.compile(r"(?<![\w.$])(?:\(\s*)?(class_\d+)(?:\s*\))?\s*->")
# multi-param lambda: (class_123, other) ->  /  (a, class_123) ->
LAMBDA_GROUP_RE = re.compile(r"\(([^()<]*class_\d+[^()<]*)\)\s*->")
WORD_RE = re.compile(r"[A-Za-z_$][A-Za-z0-9_$]*")
CLASS_ANY = re.compile(r"class_\d+")


def pass_rename_vars(text, class_simple, global_types, stats):
    decls = {}
    for m in DECL_RE.finditer(text):
        typ, tok = m.group(1), m.group(2)
        if typ.lower() in DECL_SKIP:
            continue
        decls.setdefault(tok, typ)
    for m in LAMBDA_RE.finditer(text):
        tok = m.group(1)
        if tok not in decls:
            decls[tok] = global_types.get(tok)
    for m in LAMBDA_GROUP_RE.finditer(text):
        for tok in CLASS_ANY.findall(m.group(1)):
            if tok not in decls:
                decls[tok] = global_types.get(tok)
    if not decls:
        return text
    taken = set(WORD_RE.findall(text))
    mapping = {}
    for tok in sorted(decls):
        base = derive_name(decls[tok], class_simple)
        name = base
        i = 2
        while name in taken or name in mapping.values():
            name = f"{base}{i}"
            i += 1
        taken.add(name)
        mapping[tok] = name
    for tok, name in mapping.items():
        text = re.sub(r"(?<![\w.$])" + tok + r"(?![\w$])", lambda _m, n=name: n, text)
        stats["vars"] += 1
    return text


def pass_convert_mc(text, class_full, class_simple, method, field, comp, stats, log):
    # 0. nested dot form: class_X.class_Y  ->  Outer$Inner
    def repl_nested(m):
        if m.group(1):
            # package-qualified nested type: resolve through full dict
            inter = m.group(1).replace(".", "/") + m.group(2) + "$" + m.group(3)
            if inter in class_full:
                stats["nested"] += 1
                return class_full[inter].replace("/", ".")
            log.append(f"UNRESOLVED nested (qualified): {m.group(0)}")
            return m.group(0)
        key = m.group(2) + "$" + m.group(3)
        if key in class_simple:
            stats["nested"] += 1
            return class_simple[key]
        log.append(f"UNRESOLVED nested: {m.group(0)}")
        return m.group(0)
    text = re.sub(r"(?<![\w$])((?:[a-z_][a-z0-9_]*\.)*)(class_\d+)\.(class_\d+)(?![\w$])",
                  repl_nested, text)

    # 1. slash-form full class paths (descriptors too)
    def repl_slash(m):
        stats["class_full"] += 1
        return class_full[m.group(0)]
    text = re.sub(r"(?:[a-z_][a-z0-9_]*/)+" + CLASS_TOKEN,
                  lambda m: repl_slash(m) if m.group(0) in class_full else m.group(0), text)

    # 2. dot-form full class paths
    def repl_dot(m):
        stats["class_full"] += 1
        return class_full[m.group(0).replace(".", "/")].replace("/", ".")
    text = re.sub(r"(?<![\w$])(?:[a-z_][a-z0-9_]*\.)*" + CLASS_TOKEN,
                  lambda m: repl_dot(m) if m.group(0).replace(".", "/") in class_full else m.group(0), text)

    # 3. bare class tokens
    def repl_bare(m):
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
    text = re.sub(r"(?<![\w$])" + CLASS_TOKEN, repl_bare, text)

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
    return text


def main():
    class_full, class_simple, method, field, comp, conflicts = parse_yarn(YARN_ROOT)
    print(f"yarn: {len(class_full)} classes, {len(method)} methods, {len(field)} fields, {len(comp)} components")
    if conflicts:
        print(f"WARNING: {len(conflicts)} mapping conflicts (ids used with >1 name):")
        for c in conflicts[:20]:
            print("   ", c)

    # pass 1 prep: global token -> declared type (for lambda params & consistency)
    global_types = {}
    for root, _dirs, files in os.walk(TARGET_ROOT):
        for fn in files:
            if not fn.endswith(".java"):
                continue
            p = Path(root) / fn
            try:
                t = p.read_text(encoding="utf-8")
            except (UnicodeDecodeError, IsADirectoryError):
                continue
            for m in DECL_RE.finditer(t):
                if m.group(1).lower() not in DECL_SKIP:
                    global_types.setdefault(m.group(2), m.group(1))

    stats = {"vars": 0, "nested": 0, "class_full": 0, "class_simple": 0,
             "method": 0, "field": 0, "comp": 0}
    log = []
    changed = 0
    for root, _dirs, files in os.walk(TARGET_ROOT):
        for fn in files:
            if not (fn.endswith(".java") or fn.endswith(".accesswidener") or fn.endswith(".json")
                    or fn.endswith(".properties") or fn.endswith(".marker")):
                continue
            p = Path(root) / fn
            try:
                text = p.read_text(encoding="utf-8")
            except (UnicodeDecodeError, IsADirectoryError):
                continue
            orig = text
            if fn.endswith(".java"):
                text = pass_rename_vars(text, class_simple, global_types, stats)
            if re.search(r"(class_|method_|field_|comp_)\d", text):
                text = pass_convert_mc(text, class_full, class_simple, method, field, comp, stats, log)
            if text != orig:
                p.write_text(text, encoding="utf-8")
                changed += 1
    print(f"changed {changed} files")
    print("replacements:", stats)
    if log:
        print(f"unresolved nested patterns: {len(log)}")
        for line in log[:30]:
            print("   ", line)


if __name__ == "__main__":
    main()
