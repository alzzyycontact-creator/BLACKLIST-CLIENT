#!/usr/bin/env python3
"""Produce an inspectable generic-type recovery patch without changing build inputs."""
import difflib
import os
from pathlib import Path
import shutil
import subprocess

ROOT = Path(__file__).resolve().parents[1]


def main():
    target = ROOT / 'target'
    diagnostics = target / 'diagnostics'
    diagnostics.mkdir(parents=True, exist_ok=True)
    patch = diagnostics / 'source-recovery.patch'
    patch.unlink(missing_ok=True)
    classpath_file = target / 'compile-classpath.txt'
    if not classpath_file.exists():
        print('No prepared classpath; no type-recovery proposal.')
        return
    classes = target / 'generic-recovery-tool'
    proposed = target / 'proposed-java'
    shutil.rmtree(proposed, ignore_errors=True)
    classes.mkdir(parents=True, exist_ok=True)
    subprocess.run(['javac', '--release', '21', '-d', str(classes),
                    str(ROOT / 'tools/java/RecoverGenericLocals.java')], check=True)
    classpath = os.pathsep.join(classpath_file.read_text().splitlines())
    result = subprocess.run(['java', '-Xmx3G', '-cp', str(classes), 'RecoverGenericLocals',
                             str(ROOT / 'src/main/java'), classpath, str(proposed)],
                            capture_output=True, text=True)
    (diagnostics / 'generic-recovery.log').write_text(result.stdout + result.stderr)
    print(result.stdout + result.stderr)
    result.check_returncode()
    parts = []
    for candidate in sorted(proposed.rglob('*.java')):
        relative = candidate.relative_to(proposed)
        original = ROOT / 'src/main/java' / relative
        name = f'src/main/java/{relative.as_posix()}'
        parts.extend(difflib.unified_diff(original.read_text().splitlines(True),
                                         candidate.read_text().splitlines(True),
                                         fromfile='a/' + name, tofile='b/' + name))
    patch.write_text(''.join(parts))
    print(f'Proposal only: {patch.stat().st_size} patch bytes; source files unchanged.')


if __name__ == '__main__':
    main()
