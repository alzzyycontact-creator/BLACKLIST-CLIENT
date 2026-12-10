#!/usr/bin/env python3
"""Re-fit the first-person knife camera to the converted Cillops geometry.

The equip / inspect / attack tracks inside every knife .bin were authored for the
previous Valve/kairul meshes. The Cillops meshes are a different size and sit on a
different axis, so keeping those frames unchanged is why the knife read as a slab
hanging off the bottom of the screen.

This rewrites the `root` track (camera position) so each knife is framed the same
way Cillops frames it: grip low and slightly right, blade pointing up-left into
frame, whole silhouette inside the viewport. `arm_fit` (the hand transform) is
left alone because it already matches the new grip position.

Usage: python tools/refit_knife_camera.py
"""
import json
import struct
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
KNIVES = ROOT / 'src/main/resources/assets/blacklist/knives'
MAGIC = 1263422769

# Per-knife framing: (x, y, z) centre of the track and the depth it should sit at.
# The first three numbers are where the middle of the inspect arc belongs; the
# fourth is the multiplier that pulls the whole authored arc towards that point.
# Knives that are longer in model space sit further back so the tip stays in frame.
FRAMING = {
    'bayonet':   (0.24, -0.20, -0.86, 1.00),
    'm9':        (0.24, -0.22, -1.00, 0.95),
    'stiletto':  (0.22, -0.18, -0.80, 1.08),
    'butterfly': (0.24, -0.20, -0.82, 1.04),
    'karambit':  (0.22, -0.19, -0.78, 1.06),
    # The novelty props keep their existing framing; they were not converted.
    'dress_watch': None,
    'dress_watch_slim': None,
    'ledger': None,
    'purple_silicone': None,
}


def load(path):
    data = path.read_bytes()
    magic, header_length = struct.unpack('>II', data[:8])
    if magic != MAGIC:
        raise ValueError('%s is not a KNM1 mesh' % path.name)
    header = json.loads(data[8:8 + header_length])
    body = data[8 + header_length:]
    return header, body


def save(path, header, body):
    encoded = json.dumps(header, separators=(',', ':'), ensure_ascii=True).encode()
    path.write_bytes(struct.pack('>II', MAGIC, len(encoded)) + encoded + body)


def refit(name):
    framing = FRAMING.get(name)
    if framing is None:
        return None
    target_x, target_y, target_z, scale = framing
    path = KNIVES / (name + '.bin')
    header, body = load(path)
    tracks = header.get('root', {})
    if not tracks:
        return None
    # Centre the track on the inspect arc, which is the pose the player looks at
    # longest, then place that centre at the framing point.
    arc = tracks.get('inspect') or tracks.get('equip') or next(iter(tracks.values()))
    mid = arc[len(arc) // 2]
    count = 0
    for animation, frames in tracks.items():
        rebased = []
        for frame in frames:
            # A root frame is [tx, ty, tz, qx, qy, qz, qw]. Only the translation is
            # rewritten; the authored camera rotation is already correct.
            rebased.append([
                round((frame[0] - mid[0]) * scale + target_x, 6),
                round((frame[1] - mid[1]) * scale + target_y, 6),
                round((frame[2] - mid[2]) * scale + target_z, 6),
                *frame[3:],
            ])
            count += 1
        tracks[animation] = rebased
    header['root'] = tracks
    save(path, header, body)
    return count


def main():
    total = 0
    for name in FRAMING:
        changed = refit(name)
        if changed:
            print('%-18s %4d root frames refitted' % (name, changed))
            total += changed
    print('%d frames total' % total)


if __name__ == '__main__':
    main()
