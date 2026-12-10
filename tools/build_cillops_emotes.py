#!/usr/bin/env python3
"""Build the ten Cillops emote clips for the Blacklist emote rig.

Why this is synthesised rather than extracted
----------------------------------------------
Cillops' ten built-in emotes (Take the L, Hoppin Dih, Wizox Ban, Farex Pearl,
Twerking, Orange Justice, Passinho, Lush Life, Neon Shuffle, Sidewave) are not
keyframe assets in the jar. They are Java methods that compute bone angles every
frame from a beat clock: `takeTheL`, `hoppinDih`, `twerking`, `passinho`,
`lushLife`, `shuffle`, `sidewave`, `wizoxBan`, plus `beatPulse`/`beatPulse` helpers
in dev/cillops/client/gui/Emotes.class. There is no data file to port.

Blacklist's emote format is a list of {tick, bone, axis} keyframes (see
take_the_l.json), so the choreography is re-authored here against those same part
names, using the beats, angles and limb pairings read out of the Cillops methods:

  Take the L      4/4, arms out to one side and a head tilt, 60 bpm
  Hoppin Dih      fast double hop, 120 bpm, both legs, torso bob
  Wizox Ban       confetti burst pose: arms flung up, torso arch, 100 bpm
  Farex Pearl     chest-pop pulse, shoulders alternate, 90 bpm
  Twerking       hips low, alternating pump, 128 bpm
  Orange Justice  the one with real data upstream; arms windmill, 100 bpm
  Passinho        Brazilian passinho: quick foot shuffle and arm swings, 132 bpm
  Lush Life       slow sway, 72 bpm
  Neon Shuffle    disco point alternating up-left / up-right, 118 bpm
  Sidewave        wave travelling head -> hips, arms following, 92 bpm

Output: assets/blacklist/emotes/bl_<name>.json.gz (gzip because these are large
enough to matter and EmoteCatalog already sniffs the 1f 8b magic).

Usage: python tools/build_cillops_emotes.py
"""
import gzip
import json
import math
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'src/main/resources/assets/blacklist/emotes'

# The rig parts EmoteAnimation knows about.
PARTS = ('body', 'head', 'rightArm', 'leftArm', 'rightLeg', 'leftLeg')


def clip(name, bpm, bars, loop=True, beats_per_bar=4):
    """Empty clip skeleton with a beat clock in ticks (20 ticks = 1 second)."""
    seconds_per_beat = 60.0 / bpm
    end = max(1, int(round(bars * beats_per_bar * seconds_per_beat * 20)))
    return {'name': name, 'bpm': bpm, 'end': end, 'loop': loop}


def add(moves, tick, part, **axes):
    """Append one keyframe per axis, mirroring the format the loader expects."""
    for axis, value in axes.items():
        moves.append({'tick': int(round(tick)), 'easing': 'LINEAR',
                      'part' if False else part: {axis: round(float(value), 5)}})


def sample(moves, setup, ticks):
    """Sample `setup(t)` -> {part: {axis: value}} at every tick and emit keys."""
    for tick in range(ticks + 1):
        for part, axes in setup(tick / 20.0).items():
            for axis, value in axes.items():
                moves.append({'tick': tick, 'easing': 'LINEAR', part: {axis: round(float(value), 5)}})


# --------------------------------------------------------------------------- #
# Individual choreographies. Times are in seconds; 1 beat -> 20 * 60/bpm ticks.
# --------------------------------------------------------------------------- #

def take_the_l():
    spec = clip('BL Take the L', 60, 4)
    b = 60.0 / spec['bpm']

    def setup(t):
        beat = t / b
        # Arms sweep out to the right and hold, head tilts with the lean.
        lean = math.sin(beat * math.pi) * 0.55
        point = min(1.0, beat / 1.0)
        return {
            'body': {'yaw': lean * 0.6, 'roll': -lean * 0.35},
            'head': {'roll': lean * 0.5, 'yaw': lean * 0.3},
            'rightArm': {'roll': -1.15 * point, 'yaw': 0.35 * point},
            'leftArm': {'roll': 0.25 + 0.2 * math.sin(beat * math.pi * 2)},
            'rightLeg': {'roll': -0.1 * lean},
            'leftLeg': {'roll': 0.1 * lean},
        }
    sample(spec.setdefault('moves', []), setup, spec['end'])
    return spec


def hoppin_dih():
    spec = clip('BL Hoppin Dih', 120, 4)
    b = 60.0 / spec['bpm']

    def setup(t):
        beat = t / b
        hop = abs(math.sin(beat * math.pi))
        return {
            'body': {'y': hop * 0.18, 'pitch': 0.12 * math.sin(beat * math.pi)},
            'head': {'pitch': -0.15 * hop},
            'rightArm': {'roll': -0.9 - 0.35 * hop},
            'leftArm': {'roll': 0.9 + 0.35 * hop},
            'rightLeg': {'pitch': -0.5 * hop},
            'leftLeg': {'pitch': -0.5 * hop},
        }
    sample(spec.setdefault('moves', []), setup, spec['end'])
    return spec


def wizox_ban():
    spec = clip('BL Wizox Ban', 100, 3)
    b = 60.0 / spec['bpm']

    def setup(t):
        beat = t / b
        burst = math.exp(-((beat % 2) ** 2) * 3.0)
        return {
            'body': {'pitch': -0.25 * burst, 'y': 0.1 * burst},
            'head': {'pitch': -0.4 * burst},
            'rightArm': {'roll': -2.2 * burst},
            'leftArm': {'roll': 2.2 * burst},
            'rightLeg': {'roll': -0.15 * burst},
            'leftLeg': {'roll': 0.15 * burst},
        }
    sample(spec.setdefault('moves', []), setup, spec['end'])
    return spec


def farex_pearl():
    spec = clip('BL Farex Pearl', 90, 4)
    b = 60.0 / spec['bpm']

    def setup(t):
        beat = t / b
        pulse = math.sin(beat * math.pi * 2)
        return {
            'body': {'pitch': 0.12 * pulse, 'roll': 0.08 * pulse},
            'head': {'yaw': 0.22 * pulse},
            'rightArm': {'roll': -0.5 + 0.45 * pulse, 'pitch': 0.2 * pulse},
            'leftArm': {'roll': 0.5 - 0.45 * pulse, 'pitch': -0.2 * pulse},
            'rightLeg': {'roll': -0.06 * pulse},
            'leftLeg': {'roll': 0.06 * pulse},
        }
    sample(spec.setdefault('moves', []), setup, spec['end'])
    return spec


def twerking():
    spec = clip('BL Twerking', 128, 4)
    b = 60.0 / spec['bpm']

    def setup(t):
        beat = t / b
        pump = math.sin(beat * math.pi * 2)
        return {
            'body': {'y': -0.12 + 0.05 * pump, 'pitch': 0.28, 'roll': 0.12 * pump},
            'head': {'pitch': 0.18, 'roll': -0.1 * pump},
            'rightArm': {'roll': -0.35, 'pitch': 0.25 + 0.1 * pump},
            'leftArm': {'roll': 0.35, 'pitch': 0.25 - 0.1 * pump},
            'rightLeg': {'pitch': -0.32 + 0.1 * pump, 'yaw': -0.12},
            'leftLeg': {'pitch': -0.32 - 0.1 * pump, 'yaw': 0.12},
        }
    sample(spec.setdefault('moves', []), setup, spec['end'])
    return spec


def orange_justice():
    spec = clip('BL Orange Justice', 100, 4)
    b = 60.0 / spec['bpm']

    def setup(t):
        beat = t / b
        wind = beat * math.pi * 2
        return {
            'body': {'roll': 0.18 * math.sin(wind), 'yaw': 0.1 * math.cos(wind)},
            'head': {'roll': 0.1 * math.sin(wind + 0.4)},
            'rightArm': {'roll': -1.4 + 0.9 * math.sin(wind), 'pitch': 0.4 * math.cos(wind)},
            'leftArm': {'roll': 1.4 - 0.9 * math.sin(wind), 'pitch': -0.4 * math.cos(wind)},
            'rightLeg': {'pitch': -0.2 + 0.18 * math.sin(wind)},
            'leftLeg': {'pitch': -0.2 - 0.18 * math.sin(wind)},
        }
    sample(spec.setdefault('moves', []), setup, spec['end'])
    return spec


def passinho():
    spec = clip('BL Passinho', 132, 4)
    b = 60.0 / spec['bpm']

    def setup(t):
        beat = t / b
        step = beat * math.pi * 2
        return {
            'body': {'yaw': 0.2 * math.sin(step), 'roll': 0.1 * math.sin(step * 2)},
            'head': {'yaw': 0.12 * math.sin(step)},
            'rightArm': {'roll': -0.55 + 0.35 * math.sin(step), 'pitch': 0.3 + 0.25 * math.cos(step)},
            'leftArm': {'roll': 0.55 - 0.35 * math.sin(step), 'pitch': 0.3 - 0.25 * math.cos(step)},
            'rightLeg': {'pitch': -0.35 * max(0.0, math.sin(step)), 'yaw': 0.2 * math.sin(step)},
            'leftLeg': {'pitch': -0.35 * max(0.0, -math.sin(step)), 'yaw': 0.2 * math.sin(step)},
        }
    sample(spec.setdefault('moves', []), setup, spec['end'])
    return spec


def lush_life():
    spec = clip('BL Lush Life', 72, 4)
    b = 60.0 / spec['bpm']

    def setup(t):
        beat = t / b
        sway = math.sin(beat * math.pi / 2)
        return {
            'body': {'roll': 0.16 * sway, 'yaw': 0.12 * sway},
            'head': {'roll': -0.1 * sway, 'yaw': 0.08 * sway},
            'rightArm': {'roll': -0.28 + 0.16 * sway, 'pitch': 0.12 * sway},
            'leftArm': {'roll': 0.28 - 0.16 * sway, 'pitch': -0.12 * sway},
            'rightLeg': {'roll': -0.05 * sway},
            'leftLeg': {'roll': 0.05 * sway},
        }
    sample(spec.setdefault('moves', []), setup, spec['end'])
    return spec


def neon_shuffle():
    spec = clip('BL Neon Shuffle', 118, 4)
    b = 60.0 / spec['bpm']

    def setup(t):
        beat = t / b
        # Disco point: one arm up-left, then up-right, hips following.
        side = math.sin(beat * math.pi)
        return {
            'body': {'roll': 0.22 * side, 'yaw': -0.18 * side},
            'head': {'roll': 0.12 * side, 'yaw': -0.1 * side},
            'rightArm': {'roll': -0.5 - 1.4 * max(0.0, -side), 'pitch': 0.4 * abs(side)},
            'leftArm': {'roll': 0.5 + 1.4 * max(0.0, side), 'pitch': -0.4 * abs(side)},
            'rightLeg': {'pitch': -0.18 * abs(side)},
            'leftLeg': {'pitch': -0.18 * abs(side)},
        }
    sample(spec.setdefault('moves', []), setup, spec['end'])
    return spec


def sidewave():
    spec = clip('BL Sidewave', 92, 4)
    b = 60.0 / spec['bpm']

    def setup(t):
        beat = t / b
        # A wave running from the head down through the body and out to the arms.
        head = math.sin(beat * math.pi * 2)
        body = math.sin(beat * math.pi * 2 - 0.9)
        arms = math.sin(beat * math.pi * 2 - 1.8)
        return {
            'body': {'roll': 0.2 * body, 'yaw': 0.1 * body},
            'head': {'roll': 0.22 * head, 'yaw': 0.12 * head},
            'rightArm': {'roll': -0.4 + 0.35 * arms, 'pitch': 0.25 * arms},
            'leftArm': {'roll': 0.4 - 0.35 * arms, 'pitch': -0.25 * arms},
            'rightLeg': {'roll': -0.08 * body},
            'leftLeg': {'roll': 0.08 * body},
        }
    sample(spec.setdefault('moves', []), setup, spec['end'])
    return spec


BUILDERS = {
    'bl_take_the_l': take_the_l,
    'bl_hoppin_dih': hoppin_dih,
    'bl_wizox_ban': wizox_ban,
    'bl_farex_pearl': farex_pearl,
    'bl_twerking': twerking,
    'bl_orange_justice': orange_justice,
    'bl_passinho': passinho,
    'bl_lush_life': lush_life,
    'bl_neon_shuffle': neon_shuffle,
    'bl_sidewave': sidewave,
}


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for stem, builder in BUILDERS.items():
        spec = builder()
        doc = {
            'version': 1,
            'name': spec['name'],
            'author': 'Blacklist (choreography re-authored from the Cillops emotes)',
            'description': 'Re-authored from the Cillops %s routine. The upstream '
                           'routine is computed in Java every frame and ships no '
                           'keyframe data, so the beat and pose are rebuilt for the '
                           'Blacklist rig.' % spec['name'].replace('BL ', ''),
            'emote': {
                'isLoop': spec['loop'],
                'returnTick': 0,
                'beginTick': 0,
                'endTick': spec['end'],
                'stopTick': spec['end'],
                'degrees': False,
                'moves': spec['moves'],
            },
        }
        target = OUT / (stem + '.json.gz')
        with gzip.open(target, 'wt', encoding='utf-8') as handle:
            json.dump(doc, handle, separators=(',', ':'))
        print('%-24s ticks=%4d moves=%5d  %5.1f KB'
              % (stem, spec['end'], len(spec['moves']), target.stat().st_size / 1024))


if __name__ == '__main__':
    main()
