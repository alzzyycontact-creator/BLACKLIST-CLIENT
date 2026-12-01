#!/usr/bin/env python3
"""Attempt an actual Fabric 1.21.11 compile/remap from Maven via Fabric Loom.

Requires JDK 21, Gradle 9.2.1 and network access to Fabric/Mojang/Maven. Never
uses the root recovered client JAR as a classpath or as a build output.
"""
import io
import json
from pathlib import Path
import shutil
import subprocess
import sys
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parents[1]
MINECRAFT = '1.21.11'
MAPPINGS_URL = f'https://maven.fabricmc.net/net/fabricmc/intermediary/{MINECRAFT}/intermediary-{MINECRAFT}-v2.jar'


def identity_named_mapping(tiny):
    """Add a named namespace equal to intermediary, retaining official names."""
    lines = tiny.decode('utf-8').splitlines()
    if not lines or lines[0] != 'tiny\t2\t0\tofficial\tintermediary':
        raise ValueError('Expected the official/intermediary Tiny v2 mapping for 1.21.11')
    result = [lines[0] + '\tnamed']
    for line in lines[1:]:
        fields = line.lstrip('\t').split('\t')
        if fields[0] in ('c', 'f', 'm'):
            expected = 3 if fields[0] == 'c' else 4
            if len(fields) != expected:
                raise ValueError(f'Unexpected Tiny mapping record: {line}')
            line += '\t' + fields[-1]
        elif fields[0] not in ('', 'escaped-names'):
            # This intermediary artifact has no argument/local mappings. Refuse
            # unfamiliar records rather than silently corrupting a descriptor.
            raise ValueError(f'Unsupported Tiny mapping record: {line}')
        result.append(line)
    return ('\n'.join(result) + '\n').encode('utf-8')


def development_access_widener(content):
    lines = content.splitlines()
    if not lines or lines[0].split() != ['accessWidener', 'v2', 'intermediary']:
        raise ValueError('Expected an intermediary v2 access widener')
    lines[0] = 'accessWidener\tv2\tnamed'
    return '\n'.join(lines) + '\n'


def prepare_inputs(root):
    directory = root / 'target/fabric-inputs'
    directory.mkdir(parents=True, exist_ok=True)
    # No arbitrary URL or command from user content is executed here.
    with urllib.request.urlopen(MAPPINGS_URL, timeout=120) as response:
        data = response.read(16 * 1024 * 1024 + 1)
    if len(data) > 16 * 1024 * 1024:
        raise ValueError('Intermediary mapping archive exceeds 16 MiB')
    with zipfile.ZipFile(io.BytesIO(data)) as original:
        mapped = identity_named_mapping(original.read('mappings/mappings.tiny'))
    with zipfile.ZipFile(directory / 'intermediary-named.jar', 'w', zipfile.ZIP_DEFLATED) as output:
        output.writestr('mappings/mappings.tiny', mapped)
    source = root / 'src/main/resources/blacklistclient.accesswidener'
    (directory / source.name).write_text(development_access_widener(source.read_text()), encoding='utf-8')


def main():
    diagnostics = ROOT / 'target/diagnostics'
    diagnostics.mkdir(parents=True, exist_ok=True)
    report = {'minecraft': MINECRAFT, 'scope': 'full Fabric source compile and remap attempt',
              'compiled': False, 'remapped': False, 'game_launch_tested': False}
    code = 2
    try:
        gradle = shutil.which('gradle')
        if not gradle:
            raise RuntimeError('Gradle 9.2.1 not found. Install it or run the GitHub Actions build job.')
        prepare_inputs(ROOT)
        command = [gradle, '--no-daemon', '--console=plain', '-Dorg.gradle.jvmargs=-Xmx3G', 'clean', 'remapJar']
        report['command'] = command
        # Remove stale output before trying: a failed compile must not expose an old JAR.
        shutil.rmtree(ROOT / 'target/fabric/libs', ignore_errors=True)
        with (diagnostics / 'fabric-build.log').open('w', encoding='utf-8') as log:
            with subprocess.Popen(command, cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True) as process:
                for line in process.stdout:
                    print(line, end='', flush=True)
                    log.write(line)
                code = process.wait()
        if code == 0:
            expected = ROOT / 'target/fabric/libs/BlackListClient-1.21.11-2.3.1.jar'
            with zipfile.ZipFile(expected) as archive:
                if archive.testzip() is not None:
                    raise ValueError('Built JAR has a corrupt ZIP member')
                mod = json.loads(archive.read('fabric.mod.json'))
                if mod['id'] != 'blacklist-client' or mod['depends']['minecraft'] != '~1.21.11':
                    raise ValueError('Unexpected built mod metadata')
                for entry in mod['entrypoints']['client']:
                    archive.getinfo(entry.replace('.', '/') + '.class')
                if archive.read(mod['accessWidener']).splitlines()[0].split()[-1] != b'intermediary':
                    raise ValueError('Built access widener was not remapped to intermediary')
            report.update(compiled=True, remapped=True, output=str(expected.relative_to(ROOT)))
    except (OSError, ValueError, KeyError, RuntimeError, zipfile.BadZipFile) as exc:
        print(f'Fabric build failed: {exc}', file=sys.stderr)
        report['error'] = str(exc)
        code = 2
    if code != 0:
        log_path = diagnostics / 'fabric-build.log'
        tail = '\n'.join(log_path.read_text(encoding='utf-8', errors='replace').splitlines()[-160:]) if log_path.exists() else report.get('error', 'Fabric build failed')
        # Surface compiler/configuration errors through the checks API as well as
        # downloadable logs. Escape workflow-command characters, keep one bounded annotation.
        annotation = tail[-50000:].replace('%', '%25').replace('\r', '%0D').replace('\n', '%0A')
        print(f'::notice title=Fabric build diagnostics::{annotation}', flush=True)
    report['returncode'] = code
    (diagnostics / 'fabric-build.json').write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    return code


if __name__ == '__main__':
    sys.exit(main())
