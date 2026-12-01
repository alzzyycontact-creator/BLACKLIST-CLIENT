#!/usr/bin/env python3
"""Rebuild bundled brand textures and JumpFX outline from the repository photos.

Requires Pillow (tools/requirements.txt). Does not download any artwork.
"""
from pathlib import Path
import json
import math
from PIL import Image, ImageChops, ImageDraw, ImageFont, ImageOps

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/blacklist-client'
GUI = ASSETS / 'textures/gui'
JAVA = ROOT / 'src/main/java/com/blacklistclient'


def artwork(filename):
    gray = ImageOps.grayscale(Image.open(ROOT / filename))
    bounds = gray.point(lambda p: 255 if p > 96 else 0).getbbox()
    gray = gray.crop(bounds)
    # JPEG noise becomes transparent, not a black rectangle in the game.
    alpha = gray.point(lambda p: max(0, min(255, round((p - 24) * 255 / 207))))
    white = Image.new('RGBA', gray.size, 'white')
    white.putalpha(alpha)
    return white


def fit(image, size, padding=0):
    tile = Image.new('RGBA', size)
    small = ImageOps.contain(image, (size[0] - padding * 2, size[1] - padding * 2), Image.Resampling.LANCZOS)
    tile.alpha_composite(small, ((size[0] - small.width) // 2, (size[1] - small.height) // 2))
    return tile


def sdf(mask, spread):
    """Signed Euclidean distance in RGB; opaque alpha for the existing SDF shader."""
    w, h = mask.size
    inside = [v > 127 for v in mask.getdata()]
    boundary = []
    for y in range(h):
        for x in range(w):
            v = inside[y * w + x]
            if any(0 <= nx < w and 0 <= ny < h and inside[ny * w + nx] != v
                   for nx, ny in ((x-1,y),(x+1,y),(x,y-1),(x,y+1))):
                boundary.append((x, y))
    pixels = []
    for y in range(h):
        for x in range(w):
            distance = min(math.hypot(x - bx, y - by) for bx, by in boundary) + 0.5
            signed = distance if inside[y*w+x] else -distance
            value = round(max(0, min(255, 127.5 + signed * 255 / spread)))
            pixels.append((value, value, value, 255))
    image = Image.new('RGBA', (w, h))
    image.putdata(pixels)
    return image


def outline_segments(mask):
    """Pixel boundary runs, merged collinearly to bound world-render work."""
    w, h = mask.size
    p = mask.load()
    def on(x, y):
        return 0 <= x < w and 0 <= y < h and p[x, y] > 127
    horizontal, vertical = {}, {}
    for y in range(h):
        for x in range(w):
            if not on(x, y):
                continue
            if not on(x, y-1): horizontal.setdefault(y, []).append(x)
            if not on(x, y+1): horizontal.setdefault(y+1, []).append(x)
            if not on(x-1, y): vertical.setdefault(x, []).append(y)
            if not on(x+1, y): vertical.setdefault(x+1, []).append(y)
    edges = []
    for horizontal_axis, groups in ((True, horizontal), (False, vertical)):
        for fixed, values in sorted(groups.items()):
            start = previous = values[0]
            for value in values[1:] + [values[-1] + 2]:
                if value != previous + 1:
                    a, b = (start, fixed), (previous+1, fixed)
                    if not horizontal_axis: a, b = a[::-1], b[::-1]
                    edges.append((a, b))
                    start = value
                previous = value
    def world(point):
        return ((point[0] / w - 0.5) * 1.8, (point[1] / h - 0.5) * 1.8 * h/w)
    return [(world(a), world(b)) for a, b in edges]


def main():
    emblem = artwork('lv_0_20261127153738.jpg')
    wordmark = artwork('1796129042308.jpg')
    fit(emblem, (64, 64), 3).save(ASSETS / 'icon.png')
    fit(emblem, (64, 64), 3).save(GUI / 'logo.png')
    fit(emblem, (512, 512), 24).save(GUI / 'logo-hd.png')
    fit(wordmark, (1024, 256), 16).save(GUI / 'wordmark.png')
    # Preserve the original startup atlas layout: eleven 96px text rows,
    # left baseline origin (88,120), followed by the original white disc slot.
    startup = Image.new('RGBA', (512, 1408))
    draw = ImageDraw.Draw(startup)
    font = ImageFont.truetype(str(ASSETS / 'font/semibold.ttf'), 48)
    for index in range(11):
        text = 'BlackList Client'[:round((index + 1) * 16 / 11)]
        draw.text((40, 120 + index * 96), text, font=font, fill='white')
    draw.ellipse((0, 1152, 255, 1407), fill='white')
    startup.save(GUI / 'startup-brand.png')

    metadata = json.loads((GUI / 'hud_sdf.json').read_text())
    logo = next(icon for icon in metadata['icons'] if icon['name'] == 'logo')
    x, y, w, h = logo['atlas']
    mask = fit(emblem, (w, h), 5).getchannel('A')
    atlas = Image.open(GUI / 'hud_sdf.png').convert('RGBA')
    atlas.paste(sdf(mask, metadata['atlas']['distanceRange']), (x, y))
    atlas.save(GUI / 'hud_sdf.png')

    # Separate outline: yy.W is also used by a six-body-part KillFX effect.
    # Replacing that shared list would break its fixed six-index contract.
    mask = fit(emblem, (72, 30), 2).getchannel('A')
    segments = outline_segments(mask)
    lines = []
    for (x1,z1),(x2,z2) in segments:
        lines.append(f'      new e6.e(new class_243({x1:.6f}, 0.0, {z1:.6f}), new class_243({x2:.6f}, 0.0, {z2:.6f}), 0.5)')
    java = '''package com.blacklistclient;

import java.util.List;
import net.minecraft.class_243;

/** BL photo-derived outline for JumpFX. Generated by tools/prepare_brand_assets.py. */
public final class BlackListBrandGeometry {
   private BlackListBrandGeometry() {}
   public static final List<e6.e> EDGES = List.of(
''' + ',\n'.join(lines) + '\n   );\n}\n'
    (JAVA / 'BlackListBrandGeometry.java').write_text(java)
    print(f'Rebuilt icons, wordmark, startup atlas, HUD SDF and {len(segments)} JumpFX outline segments.')


if __name__ == '__main__':
    main()
