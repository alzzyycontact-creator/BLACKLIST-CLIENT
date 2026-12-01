#!/usr/bin/env python3
"""Real intermediary Minecraft/Fabric compilation. Never packages partial javac output.

Network dependencies are cached under target/dependencies, never committed. Sources
already use intermediary names, so no named->intermediary source/mod remap is needed.
"""
import argparse
import hashlib
import json
import os
import re
from collections import Counter
from pathlib import Path
import shutil
import subprocess
import sys
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parents[1]
TARGET = ROOT / 'target'
CACHE = TARGET / 'dependencies'
DIAGNOSTICS = TARGET / 'diagnostics'
MC_VERSION = '1.21.11'
FABRIC = 'https://maven.fabricmc.net/'
CENTRAL = 'https://repo.maven.apache.org/maven2/'


def download(url, destination, sha1=None):
    destination = Path(destination)
    if destination.is_file() and (not sha1 or hashlib.sha1(destination.read_bytes()).hexdigest() == sha1):
        return destination
    destination.parent.mkdir(parents=True, exist_ok=True)
    temporary = destination.with_suffix(destination.suffix + '.download')
    try:
        with urllib.request.urlopen(url, timeout=120) as response, temporary.open('wb') as output:
            shutil.copyfileobj(response, output)
        if sha1 and hashlib.sha1(temporary.read_bytes()).hexdigest() != sha1:
            raise RuntimeError(f'Checksum mismatch: {url}')
        temporary.replace(destination)
    finally:
        temporary.unlink(missing_ok=True)
    return destination


def maven(repository, group, artifact, version, classifier=None):
    filename = f'{artifact}-{version}' + (f'-{classifier}' if classifier else '') + '.jar'
    path = f'{group.replace(".", "/")}/{artifact}/{version}/{filename}'
    return download(repository + path, CACHE / path)


def run(command, name):
    DIAGNOSTICS.mkdir(parents=True, exist_ok=True)
    result = subprocess.run([str(value) for value in command], cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    (DIAGNOSTICS / f'{name}.log').write_text(result.stdout)
    print(result.stdout, end='')
    if result.returncode:
        raise RuntimeError(f'{name} failed with exit code {result.returncode}; see target/diagnostics/{name}.log')
    return result


def extract_nested(jar, destination, seen=None):
    seen = set() if seen is None else seen
    digest = hashlib.sha256(Path(jar).read_bytes()).hexdigest()
    if digest in seen:
        return []
    seen.add(digest)
    result = [Path(jar)]
    with zipfile.ZipFile(jar) as archive:
        for name in archive.namelist():
            if name.startswith('META-INF/jars/') and name.endswith('.jar'):
                content = archive.read(name)
                nested = destination / (hashlib.sha256(content).hexdigest() + '.jar')
                nested.parent.mkdir(parents=True, exist_ok=True)
                nested.write_bytes(content)
                result.extend(extract_nested(nested, destination, seen))
    return result


def prepare_classpath(java, javac):
    manifest = json.loads(download('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json', CACHE / 'version-manifest.json').read_text())
    selected = next(version for version in manifest['versions'] if version['id'] == MC_VERSION)
    version = json.loads(download(selected['url'], CACHE / f'{MC_VERSION}.json', selected['sha1']).read_text())
    client = version['downloads']['client']
    game = download(client['url'], CACHE / 'minecraft-client.jar', client['sha1'])
    libraries = []
    for library in version['libraries']:
        artifact = library.get('downloads', {}).get('artifact')
        # No native binaries are needed for compilation. All Java library jars
        # are harmless on the host even when their runtime platform rule differs.
        if artifact:
            libraries.append(download(artifact['url'], CACHE / 'libraries' / artifact['path'], artifact['sha1']))
    remapper = maven(FABRIC, 'net.fabricmc', 'tiny-remapper', '0.10.4', 'fat')
    intermediary = maven(FABRIC, 'net.fabricmc', 'intermediary', MC_VERSION, 'v2')
    mapping = CACHE / 'intermediary.tiny'
    with zipfile.ZipFile(intermediary) as archive:
        mapping.write_bytes(archive.read('mappings/mappings.tiny'))
    remapped = CACHE / 'minecraft-intermediary.jar'
    if not remapped.is_file():
        try:
            run([java, '-Xmx2G', '-jar', remapper, game, remapped, mapping, 'official', 'intermediary', *libraries], 'remap-minecraft')
        except Exception:
            remapped.unlink(missing_ok=True)
            raise
    dependencies = [
        maven(FABRIC, 'net.fabricmc', 'fabric-loader', '0.19.5'),
        maven(FABRIC, 'net.fabricmc.fabric-api', 'fabric-api', '0.141.6+1.21.11'),
        maven(FABRIC, 'net.fabricmc', 'sponge-mixin', '0.17.4+mixin.0.8.7'),
        maven(CENTRAL, 'io.github.llamalad7', 'mixinextras-fabric', '0.5.5'),
        maven(CENTRAL, 'net.java.dev.jna', 'jna-platform', '5.17.0'),
        maven(CENTRAL, 'org.jspecify', 'jspecify', '1.0.0'),
        remapper, # ASM used by an existing mixin plugin
    ]
    nested = []
    seen = set()
    for dependency in dependencies + sorted((ROOT / 'src/main/resources/META-INF/jars').glob('*.jar')):
        nested.extend(extract_nested(dependency, CACHE / 'nested', seen))
    # Fabric modules can make game internals public through their own AW files.
    # Mirror the complete runtime mod set on the compile classpath as Loom would.
    wideners = [ROOT / 'src/main/resources/blacklistclient.accesswidener']
    for dependency in nested:
        with zipfile.ZipFile(dependency) as archive:
            if 'fabric.mod.json' not in archive.namelist():
                continue
            metadata = json.loads(archive.read('fabric.mod.json'))
            resource = metadata.get('accessWidener')
            if resource:
                content = archive.read(resource)
                file = CACHE / 'wideners' / (hashlib.sha256(content).hexdigest() + '.accesswidener')
                file.parent.mkdir(parents=True, exist_ok=True)
                file.write_bytes(content)
                wideners.append(file)
    widener_digest = hashlib.sha256(b''.join(path.read_bytes() for path in wideners)).hexdigest()
    aw_library = maven(FABRIC, 'net.fabricmc', 'access-widener', '2.1.0')
    aw_tool = TARGET / 'aw-tool'
    aw_tool.mkdir(parents=True, exist_ok=True)
    tool_classpath = os.pathsep.join(map(str, [aw_library, remapper]))
    run([javac, '--release', '21', '-cp', tool_classpath, '-d', aw_tool, ROOT / 'tools/java/ApplyAccessWidener.java'], 'compile-aw-tool')
    widened = CACHE / ('minecraft-intermediary-aw-' + widener_digest[:16] + '.jar')
    if not widened.is_file():
        try:
            run([java, '-cp', str(aw_tool) + os.pathsep + tool_classpath, 'ApplyAccessWidener', remapped, widened, *wideners], 'apply-access-widener')
        except Exception:
            widened.unlink(missing_ok=True)
            raise
    classpath = list(dict.fromkeys([widened, *libraries, *nested]))
    provenance = {str(path.relative_to(ROOT)): hashlib.sha256(path.read_bytes()).hexdigest() for path in classpath}
    (DIAGNOSTICS / 'compile-classpath.json').write_text(json.dumps(provenance, indent=2) + '\n')
    return classpath


def compile_sources(javac, classpath):
    classes = TARGET / 'client-classes'
    if classes.exists():
        shutil.rmtree(classes)
    classes.mkdir(parents=True)
    sources = sorted((ROOT / 'src/main/java').rglob('*.java'))
    # Continue flow analysis after an error to report defects in later sources too.
    # This never turns compiler failure into success; no failed output is packaged.
    arguments = ['-XDshould-stop.ifError=FLOW', '--release', '21', '-encoding', 'UTF-8', '-proc:none', '-Xmaxerrs', '10000', '-Xdiags:verbose',
                 '-cp', os.pathsep.join(map(str, classpath)), '-d', str(classes), *map(str, sources)]
    argfile = TARGET / 'javac.args'
    argfile.write_text('\n'.join('"' + value.replace('\\', '\\\\').replace('"', '\\"') + '"' for value in arguments) + '\n')
    result = subprocess.run([javac, '@' + str(argfile)], cwd=ROOT, capture_output=True, text=True)
    text = result.stdout + result.stderr
    (DIAGNOSTICS / 'client-javac.log').write_text(text)
    errors = [{'file': match[1], 'line': int(match[2]), 'message': match[3]} for match in re.finditer(
        r'^.*?src/main/java/(.*?):(\d+): error: (.*)$', text, re.MULTILINE)]
    (DIAGNOSTICS / 'client-errors.json').write_text(json.dumps({
        'count': len(errors), 'by_file': dict(Counter(error['file'] for error in errors).most_common()),
        'errors': errors,
    }, indent=2) + '\n')
    print(text, end='')
    report = {'status': 'compiled' if result.returncode == 0 else 'compile-errors', 'returncode': result.returncode,
              'scope': 'all recovered Java sources against real Minecraft 1.21.11 intermediary + access widener + Fabric libraries',
              'source_files': len(sources), 'client_compilation_verified': result.returncode == 0,
              'game_launch_tested': False, 'javac': javac, 'release': 21, 'error_count': len(errors)}
    (DIAGNOSTICS / 'client-compile.json').write_text(json.dumps(report, indent=2) + '\n')
    if result.returncode:
        raise RuntimeError('Full client javac failed. No mod JAR was produced. See target/diagnostics/client-javac.log')
    return classes


def package_client(classes, output):
    if not any(classes.rglob('*.class')):
        raise RuntimeError('Cannot package an empty client')
    resources = ROOT / 'src/main/resources'
    temporary = output.with_suffix('.jar.tmp')
    try:
        with zipfile.ZipFile(temporary, 'w', compression=zipfile.ZIP_DEFLATED) as archive:
            for directory in [classes, resources]:
                for path in sorted(directory.rglob('*')):
                    if path.is_file():
                        archive.write(path, path.relative_to(directory).as_posix())
        temporary.replace(output)
    finally:
        temporary.unlink(missing_ok=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--classpath-file', type=Path, help='Existing newline-separated REAL dependency jars, for offline compilation')
    parser.add_argument('--prepare-only', action='store_true')
    args = parser.parse_args()
    TARGET.mkdir(exist_ok=True)
    DIAGNOSTICS.mkdir(exist_ok=True)
    output = TARGET / 'BlackListClient-1.21.11-2.3.1.jar'
    output.unlink(missing_ok=True) # A failed build must not leave a stale artifact claiming success.
    for name in ['client-compile.json', 'client-errors.json', 'client-javac.log']:
        (DIAGNOSTICS / name).unlink(missing_ok=True)
    try:
        java, javac = shutil.which('java'), shutil.which('javac')
        if not java or not javac:
            raise RuntimeError('A full JDK (java and javac) is required; use JDK 21 in CI.')
        classpath = [Path(line) for line in args.classpath_file.read_text().splitlines() if line] if args.classpath_file else prepare_classpath(java, javac)
        (TARGET / 'compile-classpath.txt').write_text('\n'.join(map(str, classpath)) + '\n')
        if args.prepare_only:
            return 0
        classes = compile_sources(javac, classpath)
        package_client(classes, output)
        print(f'Compiled client JAR: {output}. Game launch still requires testing.')
        return 0
    except Exception as error:
        print(str(error), file=sys.stderr)
        (DIAGNOSTICS / 'build-error.log').write_text(str(error) + '\n')
        if not (DIAGNOSTICS / 'client-compile.json').exists():
            (DIAGNOSTICS / 'client-compile.json').write_text(json.dumps({
                'status': 'preparation-failed', 'client_compilation_verified': False,
                'game_launch_tested': False, 'error': str(error),
            }, indent=2) + '\n')
        return 1


if __name__ == '__main__':
    sys.exit(main())
