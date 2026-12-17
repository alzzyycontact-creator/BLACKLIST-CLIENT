#!/usr/bin/env python3
"""Validate actual framebuffer/overlay separation; not an OBS capture test."""
import json
from pathlib import Path
from PIL import Image

root = Path('run/screenshots')
def count(name):
    image = Image.open(root / name).convert('RGBA')
    return sum(1 for r, g, b, a in image.getdata()
               if r > 180 and g < 80 and b > 180 and a > 80)

names = {
    'visible': 'review-streamproof-visible.png',
    'hidden': 'review-streamproof-hidden.png',
    'keep': 'review-streamproof-keep.png',
    'restored': 'review-streamproof-restored.png',
    'hidden_overlay': 'streamproof-overlay-finding-hidden.png',
    'keep_overlay': 'streamproof-overlay-finding-keep.png',
}
counts = {key: count(name) for key, name in names.items()}
for key in ['visible', 'keep', 'restored', 'hidden_overlay']:
    assert counts[key] > 100, (key, counts)
for key in ['hidden', 'keep_overlay']:
    assert counts[key] < 10, (key, counts)
report = {
    'scope': 'actual Linux OpenGL framebuffer vs composited X11 overlay; NOT Windows/OBS/display-capture exclusion',
    'magentaProbePixels': counts,
    'result': 'PASS',
}
Path('run/streamproof-pixel-check.json').write_text(json.dumps(report, indent=2) + '\n')
print('PASS: actual BaseModule/WorldGfx marker isolated from main framebuffer in Hide Everything, visible in Keep Visuals and restored after disable', counts)
