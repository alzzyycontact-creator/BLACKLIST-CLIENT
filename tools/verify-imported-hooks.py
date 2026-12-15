#!/usr/bin/env python3
"""Check hook descriptors in a real named Minecraft JAR, not runtime mixin application.
Usage: python3 tools/verify-imported-hooks.py /path/to/named-minecraft.jar
"""
import json
from pathlib import Path
import re
import struct
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]

def members(data):
    pos = 8
    def u1():
        nonlocal pos
        result = data[pos]; pos += 1
        return result
    def u2():
        nonlocal pos
        result = struct.unpack_from('>H', data, pos)[0]; pos += 2
        return result
    def u4():
        nonlocal pos
        result = struct.unpack_from('>I', data, pos)[0]; pos += 4
        return result
    pool = [None] * u2()
    i = 1
    while i < len(pool):
        tag = u1()
        if tag == 1:
            length = u2(); pool[i] = data[pos:pos + length].decode('utf-8', errors='replace'); pos += length
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18): pos += 4
        elif tag in (5, 6): pos += 8; i += 1
        elif tag in (7, 8, 16, 19, 20): pos += 2
        elif tag == 15: pos += 3
        else: raise ValueError(f'Unknown constant pool tag {tag}')
        i += 1
    pos += 6
    interfaces = u2(); pos += 2 * interfaces
    groups = []
    for _ in range(2):  # fields then methods
        result = set()
        for _ in range(u2()):
            u2(); name, desc = pool[u2()], pool[u2()]
            result.add((name, desc))
            for _ in range(u2()):
                u2(); length = u4(); pos += length
        groups.append(result)
    return groups

def main():
    registry = json.loads((ROOT / 'src/main/resources/blacklist-client.mixins.json').read_text())
    mixins = registry['client']
    assert not any('Roblox' in name for name in mixins)
    assert not (ROOT / 'src/main/java/com/blacklist/render/roblox/RobloxAvatar.java').exists()
    assert not (ROOT / 'src/main/java/com/blacklist/module/modules/render/HeadlessKorblox.java').exists()
    hats = ROOT / 'src/main/resources/assets/blacklist/models/hats'
    assert {p.name for p in hats.iterdir()} == {'notice.txt', 'shakespeare.bin', 'shakespeare.png'}
    with zipfile.ZipFile(sys.argv[1]) as jar:
        for suffix, target in [
            ('Item', 'net/minecraft/client/render/entity/ItemEntityRenderer'),
            ('Particle', 'net/minecraft/client/particle/ParticleManager'),
            ('Sound', 'net/minecraft/client/sound/SoundSystem'),
        ]:
            name = f'AntiFarmLag{suffix}Mixin'
            assert name in mixins, name
            source = (ROOT / f'src/main/java/com/blacklist/mixin/{name}.java').read_text()
            injection = re.search(r'@Inject\(method = "([^"]+)"', source).group(1)
            method, rest = injection.split('(', 1)
            assert (method, '(' + rest) in members(jar.read(target + '.class'))[1], injection
            print(f'PASS: real target descriptor {target}.{injection}')
    print('PASS: hook registrations + retired avatar asset/mixin removal')
    print('NOTE: static descriptor checks do not prove runtime mixin application.')

if __name__ == '__main__':
    main()
