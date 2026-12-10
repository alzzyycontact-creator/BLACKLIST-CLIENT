#!/usr/bin/env python3
"""Generate the BlackList cape set.

The bundled Blacklist cape was a flat red rectangle with the letters BL and no
alpha channel, which is why it reads as a painted slab next to the Cillops set
(Cillops ships six 512x256 cloth textures with a lit hole, a sheen and a metal
trim). These are built the same way so the library does not look unfinished:

  * 512x256, RGBA, vanilla cape layout (UV island in the top-left 64x32 block)
  * a woven twill weave under everything
  * a dark cloth face with a raised metal-frame "BL" monogram and a rim light
  * a per-cape accent gradient that falls off toward the hem

Every tile keeps its colour identity distinct so the picker reads at a glance.

Usage: python3 tools/build_capes.py
"""
import math
import random
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'src/main/resources/assets/blacklist/textures/capes'

W, H = 512, 256
# Vanilla cape UV island inside a 64x32 texture, scaled to 512x256.
UV = (0, 0, 512, 256)

# (file stem, label, main accent, deep shadow, highlight)
CAPES = [
    ('bl_aurora',  'BL Aurora',  (58, 214, 255),  (6, 42, 66),   (170, 244, 255)),
    ('bl_carbon',  'BL Carbon',  (176, 182, 190), (20, 21, 24),  (232, 236, 240)),
    ('bl_crimson', 'BL Crimson', (232, 46, 74),   (48, 6, 14),   (255, 156, 170)),
    ('bl_ember',   'BL Ember',   (255, 138, 34),  (54, 22, 4),   (255, 208, 132)),
    ('bl_frost',   'BL Frost',   (150, 220, 255), (18, 40, 62),  (226, 246, 255)),
    ('bl_volt',    'BL Volt',    (156, 255, 62),  (22, 54, 8),   (214, 255, 154)),
    ('bl_void',    'BL Void',    (150, 96, 255),  (20, 10, 44),  (206, 176, 255)),
    ('bl_gold',    'BL Gold',    (255, 196, 66),  (46, 32, 4),   (255, 232, 160)),
]

TWILL = 7          # weave period in pixels
LOGO_BOX = (150, 74, 362, 214)


def weave(size, seed):
    """Fine diagonal twill, the texture that makes cloth read as cloth."""
    rnd = random.Random(seed)
    img = Image.new('L', size, 128)
    px = img.load()
    w, h = size
    for y in range(h):
        for x in range(w):
            # two crossing thread directions give a woven rather than striped look
            a = math.sin((x + y) * math.pi / TWILL)
            b = math.sin((x - y) * math.pi / (TWILL * 1.7))
            v = 128 + a * 26 + b * 14 + rnd.uniform(-9, 9)
            px[x, y] = max(0, min(255, int(v)))
    return img


def gradient(size, top, bottom):
    w, h = size
    img = Image.new('RGB', size)
    d = ImageDraw.Draw(img)
    for y in range(h):
        t = y / float(h - 1)
        # ease so the light pools near the shoulders and dies at the hem
        t = t ** 1.35
        c = tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3))
        d.line([(0, y), (w, y)], fill=c)
    return img


def monogram(size, accent, highlight):
    """Rounded metal frame with BL cut out of it, plus a light along the top edge."""
    w, h = size
    img = Image.new('RGBA', size, (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    x0, y0, x1, y1 = LOGO_BOX
    radius = 26

    # outer plate, darker than the cloth so the logo sits proud
    d.rounded_rectangle([x0 - 5, y0 - 5, x1 + 5, y1 + 5], radius,
                        fill=(12, 12, 14, 235))
    # accent bevel
    d.rounded_rectangle([x0, y0, x1, y1], radius,
                        outline=accent + (255,), width=4)
    d.rounded_rectangle([x0 + 8, y0 + 8, x1 - 8, y1 - 8], radius - 8,
                        outline=highlight + (110,), width=2)

    # the letters, drawn large and centred
    face = _font(int((y1 - y0) * 0.62))
    text = 'BL'
    box = d.textbbox((0, 0), text, font=face)
    tw, th = box[2] - box[0], box[3] - box[1]
    tx = (x0 + x1) / 2 - tw / 2 - box[0]
    ty = (y0 + y1) / 2 - th / 2 - box[1]
    # soft glow underneath the letters
    glow = Image.new('RGBA', size, (0, 0, 0, 0))
    ImageDraw.Draw(glow).text((tx, ty), text, font=face, fill=accent + (200,))
    glow = glow.filter(ImageFilter.GaussianBlur(7))
    img = Image.alpha_composite(img, glow)
    d = ImageDraw.Draw(img)
    d.text((tx, ty), text, font=face, fill=(245, 247, 250, 255))
    # a thin accent edge on the letters so they are not pure white
    d.text((tx + 1, ty + 1), text, font=face, fill=accent + (90,))
    return img


_FONTS = [
    '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',
    '/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf',
]


def _font(size):
    for path in _FONTS:
        if Path(path).exists():
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


def build(stem, label, accent, shadow, highlight):
    size = (W, H)

    # 1. cloth face: vertical accent gradient
    base = gradient(size, shadow, tuple(int(c * 0.55) for c in accent)).convert('RGBA')

    # 2. multiply the weave over it
    cloth = weave(size, seed=sum(map(ord, stem)))
    dark = Image.new('RGB', size, (0, 0, 0))
    light = Image.new('RGB', size, (255, 255, 255))
    shade = ImageChops.multiply(dark, Image.merge('RGB', (cloth,) * 3))
    burn = ImageChops.multiply(light, Image.merge('RGB', (cloth,) * 3))
    lit = Image.composite(burn, base.convert('RGB'), cloth.point(lambda v: 255 if v > 140 else 0))
    unused = base  # keep the name meaningful for readers
    woven = Image.blend(base.convert('RGB'), burn, 0.38)
    woven = Image.blend(woven, shade, 0.18)

    # 3. rim light down the left edge and along the hem
    rim = Image.new('RGBA', size, (0, 0, 0, 0))
    rd = ImageDraw.Draw(rim)
    for i in range(0, 14):
        alpha = int(150 * (1 - i / 14.0) ** 2)
        rd.line([(i, 0), (i, H)], fill=highlight + (alpha,))
    rd.line([(0, H - 3), (W, H - 3)], fill=highlight + (70,))
    woven = Image.alpha_composite(woven.convert('RGBA'), rim)

    # 4. monogram
    woven = Image.alpha_composite(woven, monogram(size, accent, highlight))

    # 5. a broad soft sheen sweeping across the chest
    sheen = Image.new('RGBA', size, (0, 0, 0, 0))
    ImageDraw.Draw(sheen).polygon(
        [(60, 0), (250, 0), (120, H), (-40, H)], fill=highlight + (26,))
    sheen = sheen.filter(ImageFilter.GaussianBlur(26))
    woven = Image.alpha_composite(woven, sheen)

    # 6. keep the vanilla cape UV island; everything outside stays transparent
    out = Image.new('RGBA', size, (0, 0, 0, 0))
    out.paste(woven.crop(UV), (UV[0], UV[1]))
    # The weave is noise-heavy; an 8-bit adaptive palette keeps it visually
    # identical at a fraction of the size (1.3 MB for eight capes becomes ~130 KB).
    out = out.quantize(colors=128, method=Image.FASTOCTREE, dither=Image.FLOYDSTEINBERG)
    path = OUT / (stem + '.png')
    out.save(path, optimize=True)
    return path, label


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    total = 0
    for spec in CAPES:
        path, label = build(*spec)
        total += path.stat().st_size
        print('%-22s %-12s %6d B' % (path.name, label, path.stat().st_size))
    print('%d capes, %d B' % (len(CAPES), total))


if __name__ == '__main__':
    main()
