#!/usr/bin/env python3
"""Encode actual Minecraft framebuffer samples with their original timing."""
from pathlib import Path
import subprocess
from PIL import Image, ImageStat

base = Path('run/screenshots/appearance-frames')
rows = [line.split('\t') for line in (base/'timestamps.tsv').read_text().splitlines()]
while rows and not (base/rows[-1][1]).exists(): rows.pop()
assert len(rows) > 80, f'Only {len(rows)} actual frames'
with (base/'frames.concat').open('w') as out:
    for i, (stamp,name) in enumerate(rows):
        assert (base/name).exists(), name
        duration=(int(rows[i+1][0])-int(stamp))/1e9 if i+1<len(rows) else .2
        out.write(f"file '{name}'\nduration {duration:.6f}\n")
    out.write(f"file '{rows[-1][1]}'\n")

screens=Path('run/screenshots')
# Pixel proof in the image's wide left-hand band (outside the menu navigation).
# Fit mode has letterboxing but the vertical midpoint is still artwork.
for scene,color in [('png-fill',(104,40,184)),('jpeg-fit',(22,140,120)),('jpeg-stretch',(22,140,120)),('all-menus',(104,40,184)),('back-to-main',(104,40,184))]:
    image=Image.open(screens/f'appearance-{scene}.png').convert('RGB')
    w,h=image.size
    # Ignore the very edge and sample an interior background band.
    matches=sum(max(abs(a-b) for a,b in zip(image.getpixel((int(w*.035),y)),color))<16 for y in range(int(h*.2),int(h*.8)))
    assert matches > h*.2, f'{scene}: actual wallpaper pixels missing ({matches})'
    print(f'PASS framebuffer pixels: {scene} ({matches} matching samples)')
plain=Image.open(screens/'appearance-png-fill.png').convert('RGB')
dim=Image.open(screens/'appearance-png-dim.png').convert('RGB')
x=int(plain.width*.035); y=int(plain.height*.5)
assert sum(dim.getpixel((x,y))) < sum(plain.getpixel((x,y)))*.65, 'Dim setting did not darken actual texture'
for name in ['standard','png-fill','jpeg-fit','jpeg-stretch','png-dim','corrupt-keeps-last','none','reload','disabled','blacklist-violet','category','search','toggle-off','toggle-on','module-settings','midnight','jade','ember','light','settings','settings-theme-input','all-menus','main-menu-only-gate','back-to-main']:
    image=Image.open(screens/f'appearance-{name}.png').convert('RGB')
    assert max(ImageStat.Stat(image).stddev)>8, f'Blank output: {name}'
# Compare an actual empty window-surface pixel, not the animated character/hash.
for name, expected in [('blacklist-violet',(24,19,34)),('midnight',(16,25,35)),('jade',(16,30,27)),('ember',(36,24,19)),('light',(243,241,248))]:
    image=Image.open(screens/f'appearance-{name}.png').convert('RGB')
    actual=image.getpixel((int(image.width*.085),int(image.height*.75)))
    assert max(abs(a-b) for a,b in zip(actual,expected))<5, f'{name}: actual window palette {actual} != {expected}'
    print(f'PASS presented theme surface: {name} = {actual}')
gate=Image.open(screens/'appearance-main-menu-only-gate.png').convert('RGB')
assert max(abs(a-b) for a,b in zip(gate.getpixel((int(gate.width*.035),gate.height//2)),(104,40,184)))>30, 'Main menu only gate leaked wallpaper into Options'
subprocess.run(['ffmpeg','-hide_banner','-loglevel','warning','-f','concat','-safe','0','-i',str(base/'frames.concat'),'-an','-vf','scale=1280:-2','-fps_mode','vfr','-c:v','libx264','-preset','fast','-crf','23','-pix_fmt','yuv420p','-movflags','+faststart','-y','appearance-review.mp4'],check=True)
print(f'PASS: {len(rows)} actual framebuffer samples, original wall-clock durations, no interpolated animation or reconstructed UI')
