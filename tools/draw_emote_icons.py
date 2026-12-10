#!/usr/bin/env python3
"""Draw wheel icons for the converted Cillops emotes.

The nine original icons are 192x192 grey block-figure renders from the recovery
snapshot. The converted clips arrived with animation data but no art at all, so
the wheel drew the missing-texture square for every one of them. This draws a
compact tile in the same grey palette: rounded plate, bold initial, short cue.
Legible at the 34 px the wheel actually uses.

Note: this file lives under assets/blacklist, which build.gradle excludes from
the plain resource set and republishes under assets/blacklist-client. Run
`git add -f` for the generated PNGs or they will not be committed.

Usage: python tools/draw_emote_icons.py
"""
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'src/main/resources/assets/blacklist/textures/gui/emotes'
SIZE = 192
SS = 4

EDGE = (72, 71, 69, 255)
TILE = (150, 148, 144, 255)
TILE_TOP = (196, 194, 189, 255)
TEXT = (40, 40, 39, 255)

# output stem -> (initial, short cue). Stems must match the .json.gz names in
# assets/blacklist/emotes so Entry.icon() finds them.
ICONS = {
    'cillops_charizard_flying': ('F', 'FLY'),
    'cillops_dancing_banana_acrobatic_superhero': ('A', 'ACRO'),
    'cillops_dancing_banana_afrohouse': ('H', 'HOUSE'),
    'cillops_dancing_banana_boogie_down': ('B', 'BOOGIE'),
    'cillops_bonnie_idle': ('I', 'IDLE'),
    # Ten routines re-authored from the Cillops emotes.
    'bl_take_the_l': ('L', 'TAKE L'),
    'bl_hoppin_dih': ('H', 'HOP'),
    'bl_wizox_ban': ('W', 'WIZOX'),
    'bl_farex_pearl': ('P', 'PEARL'),
    'bl_twerking': ('T', 'TWERK'),
    'bl_orange_justice': ('O', 'JUSTICE'),
    'bl_passinho': ('P', 'PASSINHO'),
    'bl_lush_life': ('L', 'LUSH'),
    'bl_neon_shuffle': ('N', 'NEON'),
    'bl_sidewave': ('S', 'SIDEWAVE'),
}


def find_font(size):
    for candidate in (
        '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',
        '/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf',
    ):
        try:
            return ImageFont.truetype(candidate, size)
        except OSError:
            continue
    return ImageFont.load_default()


def draw(initial, cue):
    canvas = Image.new('RGBA', (SIZE * SS, SIZE * SS), (0, 0, 0, 0))
    d = ImageDraw.Draw(canvas)
    pad = 14 * SS
    d.rounded_rectangle([pad, pad, SIZE * SS - pad, SIZE * SS - pad],
                        radius=26 * SS, fill=TILE, outline=EDGE, width=4 * SS)
    d.rounded_rectangle([pad + 4 * SS, pad + 4 * SS, SIZE * SS - pad - 4 * SS, 70 * SS],
                        radius=20 * SS, fill=TILE_TOP)
    big, small = find_font(96 * SS), find_font(30 * SS)
    box = d.textbbox((0, 0), initial, font=big)
    d.text(((SIZE * SS - (box[2] - box[0])) / 2 - box[0], 52 * SS - box[1]),
           initial, font=big, fill=TEXT)
    box = d.textbbox((0, 0), cue, font=small)
    d.text(((SIZE * SS - (box[2] - box[0])) / 2 - box[0], 142 * SS - box[1]),
           cue, font=small, fill=TEXT)
    return canvas.resize((SIZE, SIZE), Image.Resampling.LANCZOS)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for stem, (initial, cue) in ICONS.items():
        draw(initial, cue).save(OUT / (stem + '.png'), optimize=True)
        print('%-46s %s / %s' % (stem + '.png', initial, cue))


if __name__ == '__main__':
    main()
