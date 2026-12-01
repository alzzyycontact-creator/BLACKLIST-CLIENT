#!/usr/bin/env python3
"""Finalize attributed rename metadata/resources and adapt path-based build tooling."""
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]


def update_resources(root=ROOT):
    rows = json.loads((root / 'recovery/type-names.json').read_text())['types']
    mapping = {row['before']: row['after'] for row in rows if row['before'] != row['after']}
    def binary_name(name):
        outer, separator, nested = name.partition('$')
        return mapping.get(outer, outer) + (separator + nested if separator else '')

    resources = root / 'src/main/resources'
    for path in resources.rglob('*'):
        if not path.is_file() or path.suffix not in ('.json', '.accesswidener', '.properties', '.mcmeta', '.txt'):
            continue
        text = path.read_text()
        if path.name.endswith('mixins.json'):
            config = json.loads(text)
            package = config['package']
            for key in ('client', 'mixins', 'server'):
                if key in config:
                    config[key] = [binary_name(package + '.' + name)[len(package) + 1:] for name in config[key]]
            if 'plugin' in config:
                config['plugin'] = binary_name(config['plugin'])
            text = json.dumps(config, indent=2) + '\n'
        for before, after in mapping.items():
            text = re.sub(re.escape(before) + r'(?=$|[.$;"\s])', lambda _: after, text)
            text = re.sub(re.escape(before.replace('.', '/')) + r'(?=$|[$;\s])', lambda _: after.replace('.', '/'), text)
        path.write_text(text)


def adapt_tool_paths():
    rows = json.loads((ROOT / 'recovery/type-names.json').read_text())['types']
    mapping = {row['before']: row['after'] for row in rows if row['before'] != row['after']}
    # Specific active-source spellings used by compiler smoke tests and the asset
    # generator. Not a global word replacement (a/b are also fixture variables).
    referenced = ['fx', 'gp', 'l9', 'wc', 'h7', 'e6', 'f6', 'jb', 'c', 'yy', 'ti', 'gd', 'f1', 'q8']
    for path in [*sorted((ROOT / 'tests').glob('*.py')), ROOT / 'tools/validate_project.py',
                 ROOT / 'tools/source_compile_probe.py', ROOT / 'tools/prepare_brand_assets.py']:
        if path.name == 'test_type_naming.py':
            continue  # Independent same-spelling regression fixture, not client source.
        text = path.read_text()
        # Full source paths, including duplicate short names in the module package.
        for before, after in mapping.items():
            text = text.replace(before.replace('.', '/') + '.java', after.replace('.', '/') + '.java')
            text = text.replace(before + '.', after + '.')
        for before, after in mapping.items():
            package, short = before.rsplit('.', 1)
            new = after.rsplit('.', 1)[1]
            if package == 'com.blacklistclient':
                text = text.replace("'" + short + '.java' + "'", "'" + new + '.java' + "'")
            if package == 'com.blacklistclient.module':
                text = text.replace('module/' + short + '.java', 'module/' + new + '.java')
        for short in referenced:
            old = 'com.blacklistclient.' + short
            if old in mapping:
                new = mapping[old].rsplit('.', 1)[1]
                text = re.sub(r'(?<![\w.])' + re.escape(short) + r'(?=[.:])', new, text)
        path.write_text(text)


if __name__ == '__main__':
    update_resources()
    adapt_tool_paths()
    print('Updated mixin class registrations, JVM resource names and active-source tooling references.')
