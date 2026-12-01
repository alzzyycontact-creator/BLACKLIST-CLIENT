#!/usr/bin/env python3
"""Offline source/branding consistency checks, not a Minecraft launch test."""
import argparse
import io
import json
from pathlib import Path
import re
import struct
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / 'src/main'
OLD = re.compile(b'l' + b'arp', re.IGNORECASE)
LEGACY_EMBLEM_MODE = re.compile(b'Star of ' + b'David', re.IGNORECASE)


def check():
    errors = []
    def require(ok, message):
        if not ok:
            errors.append(message)
    java = SRC / 'java'
    resources = SRC / 'resources'
    mod = json.loads((resources / 'fabric.mod.json').read_text())
    require(mod['id'] == 'blacklist-client', 'Unexpected mod ID')
    require(mod['name'] == 'BlackList Client', 'Unexpected display name')
    require(mod['environment'] == 'client', 'Expected client-only mod')
    require(mod['depends']['minecraft'] == '~1.21.11', 'Expected Minecraft 1.21.11')
    require(mod['depends']['java'] == '>=21', 'Expected Java 21+')
    require((resources / mod['icon']).is_file(), 'Missing Fabric icon')
    require((resources / mod['accessWidener']).is_file(), 'Missing access widener')
    require('intermediary' in (resources / mod['accessWidener']).read_text().splitlines()[0], 'Unexpected mapping namespace')
    for entry in mod['entrypoints']['client']:
        require((java / (entry.replace('.', '/') + '.java')).is_file(), f'Missing entrypoint: {entry}')
    for path in mod['mixins']:
        config = json.loads((resources / path).read_text())
        names = config.get('client', []) + config.get('mixins', [])
        if 'plugin' in config:
            names.append(config['plugin'])
        for name in names:
            full = name if name == config.get('plugin') else config['package'] + '.' + name
            outer = full.split('$')[0]
            require((java / (outer.replace('.', '/') + '.java')).is_file(), f'Missing mixin/plugin source: {full}')
    for jar in mod['jars']:
        require((resources / jar['file']).is_file(), f'Missing bundled dependency: {jar["file"]}')

    def scan_bytes(data, name, depth=0):
        if name.endswith('.jar') and depth < 3:
            with zipfile.ZipFile(io.BytesIO(data)) as archive:
                for item in archive.infolist():
                    require(not OLD.search(item.filename.encode()), f'Old namespace in dependency: {name}!{item.filename}')
                    if not item.is_dir():
                        scan_bytes(archive.read(item), name + '!' + item.filename, depth+1)
        else:
            # Exact read-only aliases required to import existing profiles. No
            # exemption for any other legacy text in these files or resources.
            compatibility_literals = {
                'src/main/java/com/blacklistclient/ProfileShareCode.java': (b'"LARPCLIENT-"', b'"LARP-"'),
                'src/main/java/com/blacklistclient/JsonConfigurationSupport420.java': (b'"larpVersion"',),
            }
            for literal in compatibility_literals.get(name, ()):
                data = data.replace(literal, b'"legacy-input-alias"')
            if not name.startswith('src/main/resources/LICENSE_'):
                require(not OLD.search(data), f'Old brand bytes: {name}')
            require(not LEGACY_EMBLEM_MODE.search(data), f'Legacy emblem mode: {name}')
    for path in sorted(SRC.rglob('*')):
        require(not OLD.search(str(path.relative_to(SRC)).encode()), f'Old brand filename: {path}')
        if path.is_file():
            scan_bytes(path.read_bytes(), str(path.relative_to(ROOT)))
            if path.suffix in ('.json', '.mcmeta'):
                try:
                    json.loads(path.read_text())
                except (ValueError, UnicodeDecodeError) as exc:
                    errors.append(f'Invalid JSON: {path}: {exc}')

    def png_size(path):
        data = path.read_bytes()
        require(data[:8] == b'\x89PNG\r\n\x1a\n', f'Invalid PNG: {path}')
        return struct.unpack('>II', data[16:24])
    base = resources / 'assets/blacklist-client'
    for name, size in {
        'icon.png': (64,64), 'textures/gui/logo.png': (64,64),
        'textures/gui/logo-hd.png': (512,512), 'textures/gui/startup-brand.png': (512,1888), 'textures/gui/startup-logo.png': (64,64),
        'textures/gui/wordmark.png': (1024,256), 'textures/gui/hud_sdf.png': (1024,1172),
        'textures/gui/star.png': (100,100), 'crosshair/crosshair.png': (256,128),
    }.items():
        require(png_size(base / name) == size, f'Unexpected texture size: {name}')
    atlas = json.loads((base / 'textures/gui/hud_sdf.json').read_text())
    require(sum(i['name'] == 'logo' for i in atlas['icons']) == 1, 'Missing/duplicate SDF brand slot')
    jump = (java / 'com/blacklistclient/module/JumpFXModule.java').read_text()
    require('var5 ? BlackListBrandGeometry.EDGES :' in jump, 'JumpFX does not use BL outline')
    require('"BlackList"' in jump, 'Missing JumpFX brand mode')
    geometry = (java / 'com/blacklistclient/BlackListBrandGeometry.java').read_text()
    edges = geometry.count('new WorldOutlineGeometry.e(')
    require(6 < edges <= 512, 'Invalid/unbounded BL geometry')
    require('SharedOutlineGeometry.W' not in jump, 'JumpFX still uses old shared outline')
    crosshair = (java / 'com/blacklistclient/module/CustomCrosshairModule.java').read_text()
    rasterizer = (java / 'com/blacklistclient/CrosshairRasterizer.java').read_text()
    require('"Crosshair geometry", "BlackList"' in crosshair, 'Missing BL crosshair default')
    require('"BlackList Image"' in crosshair and '"BlackList Text"' in rasterizer, 'Missing branded crosshair choices')
    require('R(BlackListBrandShape.emblem(), var1)' in rasterizer, 'Crosshair must draw actual BL shape')
    require('R(BlackListBrandShape.wordmark(), var1)' in rasterizer, 'Text crosshair must draw actual wordmark')
    aura = (java / 'com/blacklistclient/module/TargetAuraModule.java').read_text()
    kill = (java / 'com/blacklistclient/KillEffectRenderer.java').read_text()
    hat = (java / 'com/blacklistclient/HatEmbroideryRenderer.java').read_text()
    require('for (WorldOutlineGeometry.e edge : BlackListBrandGeometry.EDGES)' in aura, 'TargetAura must draw BL edges')
    require('for (WorldOutlineGeometry.e edge : BlackListBrandGeometry.EDGES)' in kill, 'KillFX must draw BL edges')
    require('for (BlackListBrandShape.Run run : BlackListBrandShape.EMBLEM_RUNS)' in hat, 'Hat embroidery must draw BL fill')
    shader = (base / 'shaders/jump/jumpring.fsh').read_text()
    require('sdBlackList(q)' in shader and 'sdTri' not in shader, 'Rune shader still uses legacy emblem')
    update = (java / 'com/blacklistclient/update/UpdateRuntime.java').read_text()
    require('service.initialize(' not in update, 'Automatic updater must be unconfigured')
    require('service.launchInstaller(' not in update, 'Unexpected external installer launch')
    require(not any(base.rglob('*Updater.jar')), 'Bundled legacy installer remains')
    require(not (base / 'updates/root.json').exists(), 'Unconfigured update signing root remains')
    rpc = (java / 'com/blacklistclient/JsonConfigurationSupport797.java').read_text()
    require('var1 = var1 && !W.isBlank();' in rpc, 'Discord must require an owned application ID')
    if errors:
        raise ValueError('\n'.join(errors))
    return len(list(java.rglob('*.java'))), edges


def build_blockers():
    findings = []
    for path in sorted((SRC / 'java').rglob('*.java')):
        for number, line in enumerate(path.read_text().splitlines(), 1):
            if re.search(r'\(boolean\)[01]\b', line):
                findings.append(f'{path.relative_to(ROOT)}:{number}: {line.strip()}')
    return findings


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--require-buildable', action='store_true', help='Reject known decompiler defects before any binary packaging')
    args = parser.parse_args()
    try:
        count, edges = check()
    except (ValueError, KeyError, OSError, zipfile.BadZipFile) as exc:
        print(f'FAIL: {exc}', file=sys.stderr)
        return 1
    print(f'PASS: {count} Java sources; metadata, mixins, dependency archives, branding and {edges} BL JumpFX edges checked.')
    if args.require_buildable:
        blockers = build_blockers()
        if blockers:
            print(f'BLOCKED: {len(blockers)} lines contain illegal numeric-to-boolean casts from the supplied decompiled sources.', file=sys.stderr)
            print('\n'.join(blockers[:8]), file=sys.stderr)
            print('This is a source migration, not a compiled Fabric mod. See BUILD_STATUS.md. No JAR was produced.', file=sys.stderr)
            return 2
        # Removing one defect pattern does not establish that a compiler, game
        # mappings and remapping pipeline have been recovered and verified.
        print('BLOCKED: source checks do not establish client compilation. Run mvn package for real Minecraft/Fabric compiler diagnostics. No JAR was produced.', file=sys.stderr)
        return 2
    print('Source checks only: this command does not compile the client or test Minecraft launch.')
    return 0


if __name__ == '__main__':
    sys.exit(main())
