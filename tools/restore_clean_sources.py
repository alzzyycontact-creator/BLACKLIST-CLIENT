#!/usr/bin/env python3
"""Rebuild Java tree from immutable original input + explicit recovery + semantic map.

No old feature source tree or binary reference is read. The restoration patch
contains reviewed javac/decompiler repairs and requested artwork substitutions.
"""
import hashlib
import json
from pathlib import Path
import re
import shutil
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]

def canonicalize(text):
    for before, after in [('LarpClient', 'BlackListClient'), ('larpclient', 'blacklistclient'),
                          ('larp-client', 'blacklist-client'), ('LARP', 'BLACKLIST'),
                          ('Larp', 'BlackList'), ('larp', 'blacklist')]:
        text = text.replace(before, after)
    return text

def restore():
    manifest = json.loads((ROOT / 'recovery/upstream-manifest.json').read_text())
    upstream = ROOT / 'upstream/java'
    files = sorted(upstream.rglob('*.java'))
    assert len(files) == manifest['java_sources'] == 1007
    mapping = json.loads((ROOT / 'recovery/semantic-names.json').read_text())['classes']
    # Names are sufficiently unique in this source set; regression checks verify
    # all references and entrypoint/resource strings are rewritten consistently.
    tokens = {old.rsplit('.', 1)[-1]: new.rsplit('.', 1)[-1] for old, new in mapping.items()}
    pattern = re.compile(r'\b(' + '|'.join(map(re.escape, tokens)) + r')\b')
    with tempfile.TemporaryDirectory() as directory:
        work = Path(directory)
        for source in files:
            rel = source.relative_to(upstream).as_posix()
            assert hashlib.sha256(source.read_bytes()).hexdigest() == manifest['files'][rel], rel
            out = work / canonicalize(rel)
            out.parent.mkdir(parents=True, exist_ok=True)
            out.write_text(canonicalize(source.read_text()))
        subprocess.run(['patch', '--batch', '--fuzz=0', '-p1', '-i', str(ROOT / 'recovery/source-restoration.patch')], cwd=work, check=True, stdout=subprocess.DEVNULL)
        for source in sorted(work.rglob('*.java')):
            source.write_text(pattern.sub(lambda match: tokens[match[0]], source.read_text()))
            new_name = tokens.get(source.stem)
            if new_name:
                source.rename(source.with_name(new_name + '.java'))
        target = ROOT / 'src/main/java'
        if target.exists():
            shutil.rmtree(target)
        shutil.copytree(work, target)
    return mapping

if __name__ == '__main__':
    restore()
    print('Restored original 1007 Java inputs with explicit repairs and six evidence-based class names.')
