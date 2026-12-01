#!/usr/bin/env python3
"""Verify every renamed top-level type and every nested mixin in the actual mod JAR."""
import json
from pathlib import Path
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]


def verify(path):
    inventory = json.loads((ROOT / 'recovery/type-names.json').read_text())
    with zipfile.ZipFile(path) as archive:
        names = set(archive.namelist())
        missing, stale = [], []
        for row in inventory['types']:
            new = row['after'].replace('.', '/')
            if new + '.class' not in names:
                missing.append(new + '.class')
            if row['before'] != row['after']:
                old = row['before'].replace('.', '/')
                stale.extend(name for name in names if name == old + '.class' or name.startswith(old + '$'))
        mod = json.loads(archive.read('fabric.mod.json'))
        mixins = 0
        for config_name in mod['mixins']:
            config = json.loads(archive.read(config_name))
            for name in config.get('client', []) + config.get('mixins', []) + config.get('server', []):
                binary = (config['package'] + '.' + name).replace('.', '/') + '.class'
                if binary not in names:
                    missing.append(binary)
                mixins += 1
            if config.get('plugin'):
                binary = config['plugin'].replace('.', '/') + '.class'
                if binary not in names:
                    missing.append(binary)
        if missing or stale:
            raise ValueError(f'Missing named classes/mixins: {missing}\nStale original type names: {stale}')
    print(f'PASS: actual JAR contains all {inventory["source_files"]} named top-level classes and {mixins} registered mixins; no old renamed class entries.')


if __name__ == '__main__':
    verify(Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT / 'target/BlackListClient-1.21.11-2.3.1.jar')
