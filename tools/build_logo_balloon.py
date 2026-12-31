#!/usr/bin/env python3
"""Bake separate, tint-neutral B/L foil sprites from BrandMark's traced contours.
Development-only dependencies: Pillow, numpy, scipy. No network/assets downloaded.
Run from the repository root: python tools/build_logo_balloon.py
The Java BalloonLetter crop/texture dimensions must match these explicit bounds.
"""
from pathlib import Path
import re
import numpy as np
from PIL import Image, ImageDraw
from scipy.ndimage import distance_transform_edt, gaussian_filter

source = Path('src/main/java/com/blacklist/render/BrandMark.java').read_text()
paths = re.findall(r'path\(([\d, ]+)\)', source)[:4]
assert len(paths) == 4
scale = 3
for letter, indices, bounds in [('b', [0,1,2], (4,153,308,359)), ('l', [3], (249,153,512,359))]:
    mask = Image.new('L', (512*scale, 256*scale))
    draw = ImageDraw.Draw(mask)
    for index in indices:
        values = [int(n) for n in paths[index].split(',')]
        points = [(x*scale, (y-128)*scale) for x,y in zip(values[::2],values[1::2])]
        draw.polygon(points, fill=0 if index in (1,2) else 255)
    inside = np.asarray(mask) > 127
    distance = distance_transform_edt(inside) / scale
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
    studio = .13*np.sin(v*.11+u*.025) + .1*np.cos(u*.05-v*.035)
    seam = np.exp(-((distance-1.5)/.65)**2)*inside
    wrinkle = np.sin(u*1.4+v*.9)*np.exp(-distance/2.7)*inside
    # Base is strictly grayscale: every body pixel is tinted by the LIVE client accent.
    diffuse = np.clip(255*(.18+.60*lambert+studio*.6)+seam*35+wrinkle*7,0,255).astype(np.uint8)
    rgba = np.zeros((*inside.shape,4),dtype=np.uint8)
    rgba[:,:,:3] = diffuse[:,:,None]
    rgba[:,:,3] = np.asarray(mask)
    highlights = np.full_like(rgba,255)
    highlights[:,:,3] = (np.clip(spec*.8+seam*.20,0,1)*210*inside).astype(np.uint8)
    left,top,right,bottom=bounds
    crop=(left*scale,(top-128)*scale,right*scale,(bottom-128)*scale)
    size=((right-left)*2,(bottom-top)*2)
    for suffix,pixels in [('',rgba),('-reflection',highlights)]:
        image=Image.fromarray(pixels).crop(crop).resize(size,Image.Resampling.LANCZOS)
        output=Path(f'src/main/resources/assets/blacklist/textures/gui/logo-balloon-{letter}{suffix}.png')
        image.save(output,optimize=True)
        print(f'{output}: {output.stat().st_size} bytes')
