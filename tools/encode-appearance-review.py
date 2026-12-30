#!/usr/bin/env python3
"""Validate selected A in real Minecraft framebuffers; encode original timing."""
from pathlib import Path
import subprocess
from PIL import Image, ImageStat, ImageChops
base=Path('run/screenshots/appearance-frames');screens=base.parent
rows=[line.split('\t') for line in (base/'timestamps.tsv').read_text().splitlines()]
while rows and not (base/rows[-1][1]).exists(): rows.pop()
assert len(rows)>100, f'Only {len(rows)} real frames'
with (base/'frames.concat').open('w') as out:
    for i,(stamp,name) in enumerate(rows):
        assert (base/name).exists(),name
        duration=(int(rows[i+1][0])-int(stamp))/1e9 if i+1<len(rows) else .15
        out.write(f"file '{name}'\nduration {duration:.6f}\n")
    out.write(f"file '{rows[-1][1]}'\n")
names=['home','gui','category','png-fill','jpeg-fit','jpeg-stretch','png-dim','corrupt-keeps-last','none','reload','disabled','search','toggle-off','toggle-on','module-settings','slider-drag','drawer-closed','personalize','photo-selected','options-no-photo','home-no-photo','reduced-motion','reduced-drawer']
images={name:Image.open(screens/f'appearance-{name}.png').convert('RGB') for name in names}
for name,im in images.items(): assert max(ImageStat.Stat(im).stddev)>8,f'Blank output: {name}'

def bounds(name):
    x,y,r,b,sw,sh=map(float,(base/f'{name}-bounds.txt').read_text().split(','))
    im=images[name]
    return tuple(round(v*scale) for v,scale in zip((x,y,r,b),(im.width/sw,im.height/sh,im.width/sw,im.height/sh)))
def matches(im,color,rect):
    x,y,r,b=rect
    return sum(max(abs(a-c) for a,c in zip(im.getpixel((xx,yy)),color))<14 for yy in range(y,b,2) for xx in range(x,r,2))

for name,color in [('png-fill',(104,40,184)),('jpeg-fit',(22,140,120)),('jpeg-stretch',(22,140,120)),('reload',(104,40,184))]:
    im=images[name];x,y,r,b=bounds(name)
    inside=matches(im,color,(x+8,y+8,r-8,b-8))
    outside=matches(im,color,(0,0,x,im.height))+matches(im,color,(r,0,im.width,im.height))
    assert inside>150, f'{name}: photo texture not actually presented ({inside})'
    assert outside==0, f'{name}: GUI photo leaked outside workspace ({outside})'
    print(f'PASS GUI-only presented pixels: {name}, inside={inside}, outside={outside}')
for name in ['home-no-photo','options-no-photo']:
    im=images[name]
    for color in [(104,40,184),(22,140,120)]: assert matches(im,color,(0,0,im.width,im.height))<40,f'Photo leaked into {name}'
print('PASS photo absent from home and native Options even while enabled')
# Compare exact-background photo locations instead of text/control pixels.
plain,dim=images['png-fill'],images['png-dim'];x,y,r,b=bounds('png-fill')
samples=[(xx,yy) for yy in range(y+8,b-8,3) for xx in range(x+8,r-8,3) if max(abs(a-c) for a,c in zip(plain.getpixel((xx,yy)),(104,40,184)))<5]
assert len(samples)>100
ratio=sum(sum(dim.getpixel(p)) for p in samples)/sum(sum(plain.getpixel(p)) for p in samples)
assert ratio<.65, f'Photo darkening did not affect actual pixels: {ratio}'
print(f'PASS real photo darkening: brightness ratio {ratio:.3f}')
# Complete BL silhouette must be visibly rendered in the startup framebuffer.
startup=Image.open(screens/'appearance-startup.png').convert('RGB');w,h=startup.size
# CI uses GUI scale 2; StartupPresentation constrains logo to logical min(104,h/5,w/3).
n3=max(12,min(104,(h//2)//5,(w//2)//3));titleW=min(256,w//2-32);titleH=titleW*96//512;gap=max(8,n3//6)
boxY=(h//2-n3-gap-titleH)//2;mw=round(n3*1.8);mh=round(mw*196/506)
lx=(w//2-mw)//2;ly=boxY+(n3-mh)//2
logo=Image.open('src/main/resources/assets/blacklist/textures/gui/brand-mark.png').convert('RGBA').resize((mw*2,mh*2))
# The tiny vertical entrance has settled before capture; tolerate a few pixels.
best=0
for dy in range(-4,5):
    good=total=0
    for yy in range(2,mh*2-2,3):
        for xx in range(2,mw*2-2,3):
            if logo.getpixel((xx,yy))[3]>220:
                total+=1
                if min(startup.getpixel((lx*2+xx,ly*2+yy+dy)))>145:good+=1
    best=max(best,good/max(1,total))
assert best>.8, f'Startup does not show the complete supplied BL mark: {best:.3f}'
print(f'PASS actual startup BL silhouette: {best:.3%} of opaque mark samples visible')
# A module panel must produce a substantial presented change; reduced motion works too.
for before,after in [('drawer-closed','module-settings'),('reduced-motion','reduced-drawer')]:
    diff=ImageChops.difference(images[before],images[after]);assert sum(ImageStat.Stat(diff).mean)>5,(before,after)
print('PASS presented module drawer / close / reduced-motion surfaces')
subprocess.run(['ffmpeg','-hide_banner','-loglevel','warning','-f','concat','-safe','0','-i',str(base/'frames.concat'),'-an','-vf','scale=1280:-2','-fps_mode','vfr','-c:v','libx264','-preset','fast','-crf','23','-pix_fmt','yuv420p','-movflags','+faststart','-y','appearance-review.mp4'],check=True)
print(f'PASS: {len(rows)} actual framebuffer samples, original wall-clock durations, no reconstructed UI or interpolated animation')
