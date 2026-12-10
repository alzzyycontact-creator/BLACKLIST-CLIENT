#!/usr/bin/env python3
"""Convert khairul169's CC0 M9 OBJ into the existing Sword Skins mesh format.

Usage: python tools/import_m9.py /path/to/extracted/m9_knife
Requires Pillow, NumPy and mapbox-earcut. Source: https://opengameart.org/content/m9-knife-pbr
The source OBJ has no rig; this rigid knife uses the existing Bayonet root/arm
animations, not any animation claimed to be included in the CC0 model.
"""
import hashlib
import json
import struct
import sys
from pathlib import Path

import mapbox_earcut
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/blacklist/knives'
source = Path(sys.argv[1])
obj = source / 'm9_knife.obj'
positions, uvs, normals = [], [], []
faces = {'Knife': [], 'Handle': []}
material = None
for line in obj.read_text(encoding='utf-8').splitlines():
    fields = line.split()
    if not fields:
        continue
    kind, values = fields[0], fields[1:]
    if kind == 'v': positions.append(tuple(map(float, values[:3])))
    elif kind == 'vt': uvs.append(tuple(map(float, values[:2])))
    elif kind == 'vn': normals.append(tuple(map(float, values[:3])))
    elif kind == 'usemtl': material = values[0]
    elif kind == 'f':
        if material not in faces: raise ValueError(f'Unexpected material: {material}')
        refs = []
        for value in values:
            parts = value.split('/')
            if len(parts) != 3 or any(not p or int(p) <= 0 for p in parts):
                raise ValueError(f'Unsupported OBJ vertex reference: {value}')
            refs.append(tuple(int(p) - 1 for p in parts))
        faces[material].append(refs)

# One 1024x512 atlas; each half preserves a complete 512x512 albedo map.
atlas = Image.new('RGB', (1024, 512))
for index, mat in enumerate(('Knife', 'Handle')):
    image = Image.open(source / 'Textures' / f'{mat}_albedo.png').convert('RGB')
    atlas.paste(image.resize((512, 512), Image.Resampling.LANCZOS), (index * 512, 0))
atlas.save(ASSETS / 'm9.png', optimize=True)

# The source has a long X axis. Rotate +90° around Z, and move the handle
# centre to the same grip origin as Bayonet (blade toward positive Y).
def xyz(v, normal=False):
    x, y, z = v
    if normal: return (-y, x, z)
    return (-(y - .2) * .1, (x + 3.2) * .1, z * .1)

meshes = []
for index, mat in enumerate(('Knife', 'Handle')):
    out = []
    for refs in faces[mat]:
        pts = np.array([positions[ref[0]] for ref in refs], dtype=np.float64)
        # Project to the plane with greatest area and triangulate concave n-gons.
        face_normal = np.zeros(3)
        for i in range(len(pts)):
            face_normal += np.cross(pts[i], pts[(i + 1) % len(pts)])
        if np.linalg.norm(face_normal) < 1e-10: continue
        drop = int(np.argmax(np.abs(face_normal)))
        projected = np.delete(pts, drop, axis=1)
        triangles = mapbox_earcut.triangulate_float64(projected, np.array([len(pts)], dtype=np.uint32)).reshape(-1, 3)
        for tri in triangles:
            a, b, c = tri.tolist()
            cross = np.cross(pts[b] - pts[a], pts[c] - pts[a])
            if np.linalg.norm(cross) < 1e-10: continue
            if np.dot(cross, face_normal) < 0: b, c = c, b
            # Renderer accepts quads. A repeated final vertex makes a triangle.
            for i in (a, b, c, c):
                vi, ti, ni = refs[i]
                u, v = uvs[ti]
                out.extend((*xyz(positions[vi]), (u + index) / 2, 1 - v, *xyz(normals[ni], True)))
    if not out or len(out) % 32: raise ValueError('Empty or invalid geometry')
    meshes.append(out)

base = (ASSETS / 'bayonet.bin').read_bytes()
length = struct.unpack('>I', base[4:8])[0]
metadata = json.loads(base[8:8 + length])
base_parts = {part['name']: part for part in metadata['parts']}
for name, values in zip(('blade', 'body'), meshes):
    base_parts[name]['vertices'] = len(values)
    base_parts[name]['pivot'] = [0, 0, 0]
metadata['parts'] = [base_parts['blade'], base_parts['body']]
header = json.dumps(metadata, separators=(',', ':'), ensure_ascii=True).encode()
with (ASSETS / 'm9.bin').open('wb') as f:
    f.write(struct.pack('>II', 1263422769, len(header)))
    f.write(header)
    for values in meshes:
        f.write(struct.pack('>' + 'f' * len(values), *values))
print('OBJ sha256:', hashlib.sha256(obj.read_bytes()).hexdigest())
print('Triangles:', [len(m) // 32 for m in meshes])
print('Output sizes:', (ASSETS / 'm9.bin').stat().st_size, (ASSETS / 'm9.png').stat().st_size)
