#!/usr/bin/env python3
"""Bake a deterministic foil BL sprite from BrandMark's traced logo contours.
Development-only dependencies: Pillow, numpy, scipy. No network/assets downloaded.
Run from the repository root: python tools/build_logo_balloon.py
"""
from pathlib import Path
import re
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
from scipy.ndimage import distance_transform_edt, gaussian_filter

source = Path('src/main/java/com/blacklist/render/BrandMark.java').read_text()
paths = re.findall(r'path\(([\d, ]+)\)', source)[:4]
assert len(paths) == 4
scale = 3
mask = Image.new('L', (512*scale, 256*scale))
draw = ImageDraw.Draw(mask)
for index, coordinates in enumerate(paths):
    values = [int(n) for n in coordinates.split(',')]
    points = [(x*scale, (y-128)*scale) for x,y in zip(values[::2],values[1::2])]
    draw.polygon(points, fill=0 if index in (1,2) else 255)
inside = np.asarray(mask) > 127
distance = distance_transform_edt(inside) / scale
# Rounded tubular cross section: highest in the broad centre of each foil stroke.
bulge = np.sqrt(np.clip(1 - ((np.maximum(0, 18-distance))/18)**2, 0, 1)) * 14
bulge = gaussian_filter(bulge, 1.2*scale)
ny,nx = np.gradient(bulge, 1/scale)
normal = np.stack((-nx,-ny,np.ones_like(nx)),axis=-1)
normal /= np.linalg.norm(normal,axis=-1,keepdims=True)
light = np.array([-.45,-.6,.66]); light /= np.linalg.norm(light)
lambert = np.clip(normal @ light, 0, 1)
half = light + np.array([0,0,1]); half /= np.linalg.norm(half)
spec = np.clip(normal @ half, 0, 1)**24
Y,X = np.indices(distance.shape); u=X/scale; v=Y/scale
# Metallic violet with broad studio reflections and a pinched sealed rim.
reflection = .13*np.sin(v*.11+u*.025) + .1*np.cos(u*.05-v*.035)
base = np.array([137,96,205])
color = base[None,None,:]*(.35+.85*lambert[:,:,None]+reflection[:,:,None])
color += spec[:,:,None]*np.array([180,180,170])
seam = np.exp(-((distance-1.5)/.65)**2)*inside
color += seam[:,:,None]*np.array([75,62,86])
# Fine heat-sealed scallops, only at the edge; fully deterministic.
wrinkle = np.sin(u*1.4+v*.9)*np.exp(-distance/2.7)*inside
color += wrinkle[:,:,None]*13
rgba = np.zeros((*inside.shape,4),dtype=np.uint8)
rgba[:,:,:3] = np.clip(color,0,255).astype(np.uint8)
rgba[:,:,3] = np.asarray(mask)
image = Image.fromarray(rgba).resize((1024,512),Image.Resampling.LANCZOS)
output = Path('src/main/resources/assets/blacklist/textures/gui/logo-balloon.png')
image.save(output,optimize=True)
print(f'{output}: {output.stat().st_size} bytes')
