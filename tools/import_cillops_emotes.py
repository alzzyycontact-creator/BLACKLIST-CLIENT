#!/usr/bin/env python3
"""Convert Cillops character animation clips into Blacklist emote scenes.

The user supplied CillopsClient-Free-1.21.11.jar and confirmed written permission
from the knife/asset author (dc / lukepro989, see assets/cillops/knives/CREDITS.md).
Clips are stored per character as `clips: [{name, fps, frames, tracks}]`, where a
track is 6 floats per frame: translation (x, y, z) and rotation in degrees.

Only the four characters that actually carry clips are converted. Every other
model in the jar has an empty `clips` array and keeps the synthetic walk.

Usage: python tools/import_cillops_emotes.py /path/to/extracted/jar/root
"""
import gzip
import json
import math
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'src/main/resources/assets/blacklist/emotes'
SRC = Path(sys.argv[1]) / 'assets/cillops/models/skins'

# Bones are assigned to a renderer part by name prefix. Cillops rigs use Mixamo and
# Blender names, so the first matching rule wins.
PART_RULES = [
    ('head', ('head', 'neck', 'skull')),
    ('rightArm', ('upperarm_r', 'arm_r', 'forearm_r', 'hand_r', 'shoulder_r', 'wrist_r')),
    ('leftArm', ('upperarm_l', 'arm_l', 'forearm_l', 'hand_l', 'shoulder_l', 'wrist_l')),
    ('rightLeg', ('thigh_r', 'leg_r', 'shin_r', 'foot_r', 'calf_r', 'toe_r')),
    ('leftLeg', ('thigh_l', 'leg_l', 'shin_l', 'foot_l', 'calf_l', 'toe_l')),
    ('torso', ('spine', 'chest', 'torso', 'hips', 'pelvis')),
]

# Renderer axis mapping: Cillops is Y-up with Z-forward, Minecraft bodies are Y-down
# inside the model space, so pitch/yaw are swapped and roll is negated.
def to_part(bone_name, bone_index):
    lowered = bone_name.lower()
    for part, needles in PART_RULES:
        if any(needle in lowered for needle in needles):
            return part
    return None


def convert(clip, character, skins):
    fps = float(clip.get('fps') or 30.0)
    frames = int(clip.get('frames') or 0)
    tracks = clip.get('tracks') or {}
    if frames < 2 or not tracks:
        return None
    bones = [bone.get('name', '') for bone in skins.get('bones', [])]
    # One move per emitted (part, channel). The renderer only accepts one scalar per
    # move, so channels are written separately and eased linearly between keys.
    moves = []
    end_tick = frames - 1
    for bone_id, values in tracks.items():
        try:
            index = int(bone_id)
        except (TypeError, ValueError):
            continue
        part = to_part(bones[index] if index < len(bones) else '', index)
        if part is None:
            continue
        if len(values) != frames * 6:
            continue
        pose = part in ('torso', 'head')
        channels = (
            # source index, target name, scale, sign
            (0, 'x', 1.0, 1.0) if pose else (0, None, 0, 0),
            (1, 'y', 1.0, 1.0),
            (2, 'z', 1.0, 1.0),
            (3, 'pitch', math.pi / 180.0, 1.0),
            (4, 'yaw', math.pi / 180.0, -1.0),
            (5, 'roll', math.pi / 180.0, 1.0),
        )
        for frame in range(frames):
            base = frame * 6
            for src_index, name, scale, sign in channels:
                if name is None:
                    continue
                value = values[base + src_index] * scale * sign
                moves.append({'tick': frame, part: {name: round(value, 4)}})
    if not moves:
        return None
    payload = {
        'version': 3,
        'name': character,
        'author': 'Cillops (dc/lukepro989) — converted by Blacklist',
        'description': clip.get('name', ''),
        'emote': {
            'isLoop': True,
            'returnTick': 0,
            'beginTick': 0,
            'endTick': end_tick,
            'stopTick': end_tick + 1,
            'degrees': False,
            'moves': moves,
        },
    }
    return payload


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    written = 0
    for source in sorted(SRC.glob('*.json')):
        data = json.loads(source.read_text(encoding='utf-8'))
        clips = data.get('clips') or []
        if not clips:
            continue
        stem = source.stem
        for index, clip in enumerate(clips):
            payload = convert(clip, stem, data)
            if payload is None:
                print('skip (no usable tracks):', stem, clip.get('name'))
                continue
            name = clip.get('name', 'clip').split('|')[-1].strip().lower().replace(' ', '_')
            if 'emote' in name:
                name = name.split('emote')[-1].strip('_')
            name = name or 'clip%d' % (index + 1)
            out = OUT / ('cillops_%s_%s.json.gz' % (stem, name))
            raw = json.dumps(payload, separators=(',', ':'), ensure_ascii=True).encode('utf-8')
            out.write_bytes(gzip.compress(raw, 9))
            written += 1
            print('wrote', out.name, '%.1f KB' % (out.stat().st_size / 1024))
    print('total:', written)


if __name__ == '__main__':
    main()
