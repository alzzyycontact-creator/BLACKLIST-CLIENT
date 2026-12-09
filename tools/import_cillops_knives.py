#!/usr/bin/env python3
"""Convert Cillops knife packs (Bedrock cuboid geometry) into Blacklist .bin meshes.

The user supplied CillopsClient-Free-1.21.11.jar and confirmed written permission
from the author (dc / lukepro989, see assets/cillops/knives/CREDITS.md).

Input : assets/cillops/knives/<pack>/geo_models/melee/<knife>_geo.json
        assets/cillops/knives/<pack>/textures/melee/<knife>_uv.png
Output: assets/blacklist/knives/<asset>.bin + <asset>.png

The existing .bin animation blocks (equip / inspect / attack poses) are kept from
the previous mesh, so the new geometry immediately uses the working rig. Cillops'
own animation JSONs are a separate, later port.

Usage: python tools/import_cillops_knives.py /path/to/extracted/jar/root
"""
import json
import math
import struct
import sys
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/blacklist/knives'
SRC = Path(sys.argv[1])

# asset name -> (pack, source file stem). The five slots that used Valve/kairul
# geometry are replaced; the watch, ledger and silicone props stay as they are.
KNIVES = {
    'bayonet': ('classics', 'bayonet'),
    'm9': ('classics', 'm9'),
    'stiletto': ('classics', 'stiletto'),
    'butterfly': ('classics', 'butterfly'),
    'karambit': ('classics', 'karambit'),
}

# Bones that exist only to anchor the model in a hand or a camera; never drawn.
HELPER_BONES = {'camera', 'positioning', 'ground', 'fixed', 'constraint',
                'thirdperson_hand', 'refit_view', 'iron_view', 'idle_view'}

# Bedrock face -> outward normal and the corner order used for the two triangles.
FACES = {
    'north': ((0, 0, -1), lambda s: ((s[0], s[1], s[2]), (s[0] + s[3], s[1], s[2]), (s[0] + s[3], s[1] + s[4], s[2]), (s[0], s[1] + s[4], s[2]))),
    'south': ((0, 0, 1), lambda s: ((s[0] + s[3], s[1], s[2] + s[5]), (s[0], s[1], s[2] + s[5]), (s[0], s[1] + s[4], s[2] + s[5]), (s[0] + s[3], s[1] + s[4], s[2] + s[5]))),
    'east': ((1, 0, 0), lambda s: ((s[0] + s[3], s[1], s[2]), (s[0] + s[3], s[1] + s[4], s[2]), (s[0] + s[3], s[1] + s[4], s[2] + s[5]), (s[0] + s[3], s[1], s[2] + s[5]))),
    'west': ((-1, 0, 0), lambda s: ((s[0], s[1], s[2] + s[5]), (s[0], s[1] + s[4], s[2] + s[5]), (s[0], s[1] + s[4], s[2]), (s[0], s[1], s[2]))),
    'up': ((0, 1, 0), lambda s: ((s[0], s[1] + s[4], s[2]), (s[0], s[1] + s[4], s[2] + s[5]), (s[0] + s[3], s[1] + s[4], s[2] + s[5]), (s[0] + s[3], s[1] + s[4], s[2]))),
    'down': ((0, -1, 0), lambda s: ((s[0], s[1], s[2] + s[5]), (s[0], s[1], s[2]), (s[0] + s[3], s[1], s[2]), (s[0] + s[3], s[1], s[2] + s[5]))),
}


def rot_matrix(degrees):
    """Bedrock applies X, then Y, then Z in the cube's local space."""
    rx, ry, rz = (math.radians(value) for value in degrees)
    cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
    mx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    my = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    mz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return mz @ my @ mx


def bone_transforms(geometry):
    """World matrix per bone: parent chain of pivot/rotation transforms."""
    bones = {bone['name']: bone for bone in geometry['bones']}
    cache = {}

    def world(name):
        if name in cache:
            return cache[name]
        bone = bones.get(name)
        if bone is None:
            cache[name] = np.eye(4)
            return cache[name]
        pivot = np.array(bone.get('pivot', [0, 0, 0]), dtype=float)
        local = np.eye(4)
        local[:3, :3] = rot_matrix(bone.get('rotation', [0, 0, 0]))
        local[:3, 3] = pivot - local[:3, :3] @ pivot
        parent = bone.get('parent')
        result = (world(parent) @ local) if parent else local
        cache[name] = result
        return result

    return bones, world


def cube_vertices(cube):
    """Eight corners of a rotated cuboid, in Bedrock units."""
    origin = np.array(cube['origin'], dtype=float)
    size = np.array(cube['size'], dtype=float)
    pivot = np.array(cube.get('pivot', origin + size / 2), dtype=float)
    rotation = rot_matrix(cube.get('rotation', [0, 0, 0]))
    corners = []
    for index in range(8):
        corner = origin + size * [(index >> 0) & 1, (index >> 1) & 1, (index >> 2) & 1]
        corners.append(rotation @ (corner - pivot) + pivot)
    return corners


def convert(asset, pack, stem):
    geometry = json.loads((SRC / 'assets/cillops/knives' / pack / 'geo_models/melee' / (stem + '_geo.json')).read_text(encoding='utf-8'))
    model = geometry['minecraft:geometry'][0]
    width = model['description']['texture_width']
    height = model['description']['texture_height']
    bones, world = bone_transforms(model)

    quads = []          # (4 points in world space, 4 uvs, normal)
    blade_sum, grip_sum = np.zeros(3), np.zeros(3)
    blade_count, grip_count = 0, 0
    for bone in model['bones']:
        # Bedrock rigs carry invisible helper cubes (righthand_pos / lefthand_pos,
        # camera and view anchors). They are 12 units tall against a ~6 unit knife and
        # exist only to place the model in the hand, so rendering them produced the
        # giant black slab seen in game. Cillops' own KnifeRig uses named blade and
        # handle bones only; do the same.
        if 'hand' in bone['name'] or bone['name'].endswith('_pos') or 'view' in bone['name'] \
                or bone['name'] in HELPER_BONES:
            continue
        matrix = world(bone['name'])
        for cube in bone.get('cubes', []):
            corners = cube_vertices(cube)
            corners = [(matrix @ np.append(point, 1.0))[:3] for point in corners]
            s = cube['origin'] + [0, 0, 0]
            size = cube['size']
            low = np.array(cube['origin'])
            centroid = np.mean(corners, axis=0)
            is_blade = 'blade' in bone['name']
            if is_blade:
                blade_sum += centroid
                blade_count += 1
            elif 'grip' in bone['name'] or 'handle' in bone['name']:
                grip_sum += centroid
                grip_count += 1
            span = [size[0], size[1], size[2]]
            for face, (normal, order) in FACES.items():
                uvs = cube.get('uv', {})
                data = uvs.get(face) if isinstance(uvs, dict) else None
                if data is None:
                    continue
                u0, v0 = data['uv']
                du, dv = data['uv_size']
                if abs(du) < 1e-6 or abs(dv) < 1e-6:
                    continue
                # Corner order per face: (u,v), (+u,v), (+u,+v), (u,+v)
                face_uvs = [
                    (u0 / width, 1 - v0 / height),
                    ((u0 + du) / width, 1 - v0 / height),
                    ((u0 + du) / width, 1 - (v0 + dv) / height),
                    (u0 / width, 1 - (v0 + dv) / height),
                ]
                local = np.array(order([0.0, 0.0, 0.0, size[0], size[1], size[2]]), dtype=float)
                rotation = rot_matrix(cube.get('rotation', [0, 0, 0]))
                pivot = np.array(cube.get('pivot', low + np.array(size) / 2), dtype=float)
                points = [(matrix @ np.append(rotation @ (point - pivot) + pivot, 1.0))[:3] for point in local]
                quads.append((points, face_uvs, np.array(normal, dtype=float), is_blade))
    if not quads:
        raise ValueError('no faces for ' + asset)

    all_points = np.array([point for quad in quads for point in quad[0]])
    low = all_points.min(axis=0)
    high = all_points.max(axis=0)
    centre = (low + high) / 2

    # The blade must point along +Y and the grip must end up at Y=0, matching the
    # reference meshes. Bedrock knives are modelled with the blade aiming DOWN -Y
    # from the hand, so the raw centroid difference points the wrong way; always
    # build the frame so the grip lands at the origin afterwards.
    if blade_count and grip_count:
        direction = (blade_sum / blade_count) - (grip_sum / grip_count)
    else:
        direction = high - low
    axis = int(np.argmax(np.abs(direction)))
    # Blade end goes to +Y: remember which end of the source axis the blade is on.
    blade_tip_high = direction[axis] >= 0
    matrix = np.zeros((3, 3))
    matrix[1, axis] = 1.0 if blade_tip_high else -1.0
    others = [i for i in range(3) if i != axis]
    matrix[0, others[0]] = 1.0
    matrix[2, others[1]] = 1.0
    # Keep the frame right-handed; flipping X mirrors the texture but never the shape.
    if np.linalg.det(matrix) < 0:
        matrix[0, others[0]] = -1.0
    # Fit the knife into roughly the same box as the previous meshes: about 1.15
    # units long with the grip at the origin, which is what the first-person
    # transform in SwordModels expects.
    

    # The grip is the end nearest the rig's own hand anchor; the blade is the far end.
    # Some packs have a bone literally called "blade"; the rest (stiletto, butterfly,
    # karambit) do not, so decide from the mapped geometry after the frame is built.
    # Pivot on the handle end of the blade so the grip sits at the origin, exactly
    # like the reference meshes. The old build centred the whole bounding box, which
    # pushed the handle out of frame once the helper cubes were dropped.
    def to_local(point):
        return matrix @ (point - centre)

    mapped = np.array([to_local(point) for quad in quads for point in quad[0]])
    mapped_low, mapped_high = mapped.min(axis=0), mapped.max(axis=0)
    span_y = mapped_high[1] - mapped_low[1]
    target = 1.149  # longest knife side in the reference meshes
    scale = target / span_y if span_y > 1e-6 else 1.0
    # The loader rejects any coordinate past 4.0 (i.java: "if (Math.abs(f) > 4.0f)
    # throw"). A knife spans at most ~1.15 units along Y, so this only ever clamps
    # the off-axis wobble, never the blade itself.
    MAX = 3.6
    if span_y * scale > 0:
        mapped_abs = np.abs(mapped * scale)
        worst = float(mapped_abs.max())
        if worst > MAX:
            scale *= MAX / worst

    # Two assembles: the blade carries the tinted part, the body the grip. The
    # renderer only accepts these two names for a knife mesh.
    groups = {'blade': [], 'body': []}
    # Decide blade vs body in the final local space: the grip sits at Y=0 (the hand
    # anchor end) and the tip at Y=1.15, so anything past the middle is the blade.
    # This is the only rule; per-bone names were unreliable because only two of the
    # five packs ship a bone called "blade".
    mapped_span = float((mapped * scale)[:, 1].max() - (mapped * scale)[:, 1].min())
    blade_from = float((mapped * scale)[:, 1].min()) + mapped_span * 0.5
    quads = [
        (points, face_uvs, normal,
         float(np.mean([(to_local(point) * scale)[1] for point in points])) >= blade_from)
        for (points, face_uvs, normal, _) in quads
    ]
    global_low_y = float((mapped * scale)[:, 1].min())
    for points, face_uvs, normal, is_blade in quads:
        bucket = groups['blade' if is_blade else 'body']
        mapped_points = [to_local(point) * scale for point in points]
        normal_local = matrix @ normal
        # One shared offset for the whole mesh; per-quad offsets shattered the knife
        # into floating pieces once the source models stopped being a single cube.
        mapped_points = [(point[0], point[1] - global_low_y, point[2]) for point in mapped_points]
        centre_x = sum(point[0] for point in mapped_points) / 4
        centre_z = sum(point[2] for point in mapped_points) / 4
        mapped_points = [(point[0] - centre_x * 0.35, point[1], point[2] - centre_z * 0.35) for point in mapped_points]
        for triangle in ((0, 1, 2), (0, 2, 3)):
            for index in (triangle[0], triangle[1], triangle[2], triangle[2]):
                x, y, z = mapped_points[index]
                u, v = face_uvs[index]
                bucket.extend((x, y, z, u, v, normal_local[0], normal_local[1], normal_local[2]))

    # Stiletto and karambit have no bone literally named "blade", so every face lands in
    # the body group. The loader rejects an empty part, so fold an empty side over.
    if not groups['blade']:
        groups['blade'], groups['body'] = groups['body'], groups['blade']
    if not groups['body']:
        # A mesh with a single visible part still needs a non-empty companion: emit a
        # degenerate quad far outside the view so the animation frame stays valid.
        groups['body'] = [0.0] * 32
    # The M9 slot uses a half-and-half atlas: blade on the left, grip on the right.
    # That is what the existing renderer and its test expect, so remap in place.
    if asset == 'm9':
        def split(values, left):
            for n in range(0, len(values), 8):
                values[n + 3] = values[n + 3] / 2 if left else 0.5 + values[n + 3] / 2

        split(groups['blade'], True)
        split(groups['body'], False)

    base = (ASSETS / (asset + '.bin')).read_bytes()
    header_length = struct.unpack('>I', base[4:8])[0]
    metadata = json.loads(base[8:8 + header_length])
    sections = list(metadata['parts'][:2])
    for section, name in zip(sections, ('blade', 'body')):
        section['name'] = name
        section['vertices'] = len(groups[name])
        section['tint'] = name == 'blade'
        section['pivot'] = [0, 0, 0]
    metadata['parts'] = sections
    header = json.dumps(metadata, separators=(',', ':'), ensure_ascii=True).encode()
    body = b''.join(struct.pack('>f', value) for value in groups['blade'] + groups['body'])
    (ASSETS / (asset + '.bin')).write_bytes(struct.pack('>II', 1263422769, len(header)) + header + body)

    image = Image.open(SRC / 'assets/cillops/knives' / pack / 'textures/melee' / (stem + '_uv.png')).convert('RGBA')
    if asset == 'm9':
        # Upscale to the 1024x512 half-and-half layout the renderer assumes, keeping
        # the blade half on the left and the grip half on the right.
        blade_half = image.resize((512, 512), Image.Resampling.LANCZOS)
        atlas = Image.new('RGBA', (1024, 512))
        atlas.paste(blade_half, (0, 0))
        atlas.paste(blade_half, (512, 0))
        atlas.save(ASSETS / (asset + '.png'), optimize=True)
    else:
        if max(image.size) > 512:
            image = image.resize((512, 512), Image.Resampling.LANCZOS)
        image.save(ASSETS / (asset + '.png'), optimize=True)
    print('%-10s quads=%4d  bin=%6.1f KB  png=%5.1f KB'
          % (asset, (len(groups['blade']) + len(groups['body'])) // 32,
             (ASSETS / (asset + '.bin')).stat().st_size / 1024,
             (ASSETS / (asset + '.png')).stat().st_size / 1024))


def main():
    for asset, (pack, stem) in KNIVES.items():
        convert(asset, pack, stem)


if __name__ == '__main__':
    main()
