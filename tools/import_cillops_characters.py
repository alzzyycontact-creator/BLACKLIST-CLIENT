#!/usr/bin/env python3
"""Convert user-supplied Cillops skin meshes into the compact Blacklist format.

Usage: python3 tools/import_cillops_characters.py <Cillops.jar> <output-dir>
Only the triangle mesh, two skin weights, bones and texture are copied. Source
animations are not converted; Blacklist applies its own simple walk animation.
"""
import gzip
import hashlib
import json
import math
from pathlib import Path
import struct
import sys
import zipfile

NAMES = ('batman', 'bonnie', 'breckie_hill', 'charizard', 'charlie_kirk',
         'dancing_banana', 'ghost_azrael', 'hitler', 'juri_han', 'meme_duo',
         'meme_kid', 'rico', 'skibidi_toilet', 'spongebob', 'tung_tung_sahur', 'verity')

def main():
    if len(sys.argv) != 3:
        raise SystemExit(__doc__)
    source, output = Path(sys.argv[1]), Path(sys.argv[2])
    output.mkdir(parents=True, exist_ok=True)
    print('Source SHA256:', hashlib.sha256(source.read_bytes()).hexdigest())
    with zipfile.ZipFile(source) as archive:
        for name in NAMES:
            prefix = 'assets/cillops/models/skins/' + name
            mesh = json.loads(archive.read(prefix + '.json'))
            texture = archive.read(prefix + '.png')
            count, bones = mesh['verts'], mesh['bones']
            positions, uv = mesh['pos'], mesh['uv']
            joint, weight = mesh['vbones'], mesh['weight']
            indices = [int(v) for group in mesh['tris'] for v in group]
            assert len(positions) == count * 3 and len(uv) == count * 2
            assert len(joint) == count * 2 and len(weight) == count
            assert count <= 100000 and 0 < len(bones) <= 512 and len(indices) <= 600000 and len(indices) % 3 == 0
            assert all(math.isfinite(v) for v in positions + uv + weight)
            assert all(0 <= i < count for i in indices)
            assert all(0 <= b <= len(bones) for b in joint)
            assert all(0 <= bone['parent'] <= i for i, bone in enumerate(bones))
            raw = bytearray(struct.pack('>4sIII', b'B3D1', len(bones), count, len(indices)))
            for bone in bones:
                encoded = bone['name'].encode('utf-8')
                assert len(encoded) < 1024
                raw.extend(struct.pack('>H', len(encoded)))
                raw.extend(encoded)
                raw.extend(struct.pack('>Hfff', bone['parent'], bone['px'], bone['py'], bone['pz']))
            for i in range(count):
                raw.extend(struct.pack('>fffffHHf', *positions[i*3:i*3+3], *uv[i*2:i*2+2],
                                       *joint[i*2:i*2+2], weight[i]))
            raw.extend(struct.pack('>' + str(len(indices)) + 'I', *indices))
            # Fixed mtime makes the generated binary reproducible.
            with (output / (name + '.b3d.gz')).open('wb') as out:
                with gzip.GzipFile(fileobj=out, mode='wb', mtime=0, filename='') as gz:
                    gz.write(raw)
            (output / (name + '.png')).write_bytes(texture)
            print(name, count, 'vertices,', len(indices) // 3, 'triangles')
        (output / 'hitler-license.txt').write_bytes(archive.read('assets/cillops/models/skins/hitler.LICENSE.txt'))

if __name__ == '__main__':
    main()
