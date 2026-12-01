#!/usr/bin/env python3
"""Ask JDK 21 to compile one self-contained recovered source and save diagnostics.

This deliberately uses a Minecraft-independent class to separate genuine Java
source defects from missing game dependencies. It is NOT a full client build.
"""
import argparse
import json
from pathlib import Path
import shutil
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]


def run_probe(output, javac=None):
    output = Path(output)
    output.mkdir(parents=True, exist_ok=True)
    javac = javac or shutil.which('javac')
    source = ROOT / 'src/main/java/com/blacklistclient/fx.java'
    report = {
        'scope': 'one Minecraft-independent recovered Java class, NOT the full client',
        'source': str(source.relative_to(ROOT)),
        'target_release': 21,
        'client_compilation_verified': False,
    }
    if not javac:
        text = 'JDK 21 javac is not installed. A JRE alone cannot compile sources.\n'
        report.update(status='compiler-unavailable', returncode=2)
    else:
        classes = output / 'probe-classes'
        classes.mkdir(exist_ok=True)
        command = [javac, '--release', '21', '-encoding', 'UTF-8', '-Xmaxerrs', '50', '-d', str(classes), str(source)]
        result = subprocess.run(command, cwd=ROOT, capture_output=True, text=True)
        text = result.stdout + result.stderr
        if result.returncode == 0:
            text += 'PASS: repaired fx.java compiled with --release 21 (not the full Fabric client).\n'
        report.update(status='compiled' if result.returncode == 0 else 'compile-errors', returncode=result.returncode)
    (output / 'javac-probe.log').write_text(text)
    (output / 'javac-probe.json').write_text(json.dumps(report, indent=2) + '\n')
    print(text, end='')
    print(f'Diagnostics: {output / "javac-probe.json"}')
    return report['returncode']


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--output-dir', type=Path, default=ROOT / 'target/diagnostics')
    args = parser.parse_args()
    return run_probe(args.output_dir)


if __name__ == '__main__':
    sys.exit(main())
