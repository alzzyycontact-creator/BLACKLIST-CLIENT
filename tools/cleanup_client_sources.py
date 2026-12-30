#!/usr/bin/env python3
"""Conservative, repeatable source hygiene (not a Java formatter).

Removes generated decompiler diagnostics and redundant/unused explicit imports.
Tokenization protects strings, comments, text blocks and character literals.
Run with --check in CI. No third-party dependencies and no executable-code edits.
"""
from pathlib import Path
import argparse
import json
import re

TOKEN = re.compile(r'"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|//[^\n]*|/\*[\s\S]*?\*/|[A-Za-z_$][\w$]*|.', re.DOTALL)
IMPORT = re.compile(r'^import\s+(static\s+)?([\w.$]+)(\.\*)?;\s*$', re.MULTILINE)
HEADER = re.compile(r'\A/\*\n \* Decompiled with CFR 0\.152\.[\s\S]*?\*/\n')

def code_identifiers(source):
    return {t for t in TOKEN.findall(source) if re.fullmatch(r'[A-Za-z_$][\w$]*', t)}

def clean(source):
    source = HEADER.sub('', source)
    # These diagnostics describe the recovery stage, not the now-compiled source.
    source = re.sub(r'/\*\n \* Duplicate member names - consider using --renamedupmembers true\n \*/\n', '', source)
    imports = list(IMPORT.finditer(source))
    body = IMPORT.sub('', source)
    names = code_identifiers(body)
    package = re.search(r'^package ([\w.]+);', source, re.MULTILINE)
    package = package[1] if package else ''
    seen = set()
    edits = []
    removed = 0
    for match in imports:
        qualified = match[2]
        unused = not match[3] and qualified.rsplit('.',1)[-1] not in names
        redundant = not match[1] and not match[3] and qualified.rsplit('.',1)[0] in (package, 'java.lang')
        key = match.group().strip()
        if unused or redundant or key in seen:
            # Only remove this import line, not surrounding newlines/spacing.
            start, end = match.span()
            line_end = source.find('\n', start)
            edits.append((start, len(source) if line_end<0 else line_end+1))
            removed += 1
        seen.add(key)
    for start,end in reversed(edits): source = source[:start] + source[end:]
    return source, removed

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check',action='store_true')
    args=parser.parse_args()
    changed=[]; removed=0
    for path in sorted(Path('src').rglob('*.java')):
        old=path.read_text();new,count=clean(old)
        if old!=new:
            changed.append(str(path));removed+=count
            if not args.check: path.write_text(new)
    print(json.dumps({'changed_files':len(changed),'imports_removed':removed,'check':args.check},indent=2))
    if args.check and changed:
        for path in changed[:20]: print(path)
        raise SystemExit('Run python3 tools/cleanup_client_sources.py')

if __name__=='__main__': main()
