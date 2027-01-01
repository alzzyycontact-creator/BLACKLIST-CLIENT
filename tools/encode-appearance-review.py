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
names=['home','balloon-held','balloon-thrown','balloon-returned','balloon-popped','balloon-rising','balloon-replaced','balloon-reopen','l-held','l-thrown','l-returned','l-popped','l-rising','l-replaced','balloon-green','balloon-orange','balloon-theme-restored','gui','category','png-fill','jpeg-fit','jpeg-stretch','png-dim','corrupt-keeps-last','none','reload','disabled','search','toggle-off','toggle-on','module-settings','slider-drag','drawer-closed','personalize','photo-selected','options-no-photo','home-no-photo','reduced-motion','reduced-drawer']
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
# Separate B/L simulations and live accent changes must be visible in real pixels.
def balloon_geometry(name,letter='b'):
    suffix='-balloon.txt' if letter=='b' else '-balloon-l.txt'
    fields=(base/f'{name}{suffix}').read_text().split(',')
    return fields[0],list(map(float,fields[1:]))
def purple(r,g,b): return b>r*1.12 and r>g*1.12 and b>65
def green(r,g,b): return g>r*1.3 and g>b*1.15 and g>50
def orange(r,g,b): return r>g*1.3 and g>b*1.3 and r>70

def foil_count(name,letter='b',predicate=purple):
    # Use the home location, so a burst/replacement cannot pass by moving a solid sprite away.
    _,geometry=balloon_geometry('home',letter)
    cx,cy,bw,bh,sw,sh,_=geometry
    im=images[name]
    x0=max(0,int((cx-bw*.53)*im.width/sw));x1=min(im.width,int((cx+bw*.53)*im.width/sw))
    y0=max(0,int((cy-bh*.60)*im.height/sh));y1=min(im.height,int((cy+bh*.60)*im.height/sh))
    return sum(predicate(*im.getpixel((x,y))) for y in range(y0,y1,2) for x in range(x0,x1,2))

for letter,prefix,other in [('b','balloon-','l'),('l','l-','b')]:
    for tag,expected in [('held','HELD'),('popped','POPPED'),('rising','RISING'),('replaced','FLOATING')]:
        state,geometry=balloon_geometry(prefix+tag,letter)
        assert state==expected,(letter,tag,state)
    home=foil_count('home',letter);popped=foil_count(prefix+'popped',letter);replacement=foil_count(prefix+'replaced',letter)
    assert home>500,(letter,home)
    assert popped<home*.40,(letter,home,popped)
    assert replacement>home*.75,(letter,home,replacement)
    assert foil_count(prefix+'popped',other)>foil_count('home',other)*.75,'Popping one letter removed the other'
    _,start=balloon_geometry('home',letter);_,held=balloon_geometry(prefix+'held',letter);_,returned=balloon_geometry(prefix+'returned',letter)
    assert abs(held[0]-start[0])>20 and abs(held[1]-start[1])>15,'Real drag did not move letter'
    assert abs(returned[0]-start[0])<3 and abs(returned[1]-start[1])<7,'Letter did not return'
    _,other_start=balloon_geometry('home',other)
    for tag in ['held','thrown','popped','rising','replaced']:
        other_state,other_geometry=balloon_geometry(prefix+tag,other)
        assert other_state=='FLOATING'
        assert abs(other_geometry[0]-other_start[0])<2 and abs(other_geometry[1]-other_start[1])<7
    print(f'PASS independent {letter.upper()} foil / popped / replacement pixels: {home}/{popped}/{replacement}')
for letter in ['b','l']:
    _,home=balloon_geometry('home',letter);_,reopened=balloon_geometry('balloon-reopen',letter)
    assert abs(reopened[1]-home[1])<7,'Reopening introduced downward drift'
    for name,predicate,color in [('balloon-green',green,'ff35d995'),('balloon-orange',orange,'ffff8a35')]:
        count=foil_count(name,letter,predicate)
        assert count>500,(name,letter,count)
        assert (base/f'{name}-accent.txt').read_text()==color
        print(f'PASS live theme tint {name}, letter={letter}, pixels={count}')
print('PASS independent letter drag/throw/return/reopen and per-letter pop isolation')
# All six actual button interiors, not just the large primary CTA, must follow the accent.
# Use inset pixels to exclude antialiased corners/rims; text is allowed to remain neutral.
for name, predicate in [('balloon-green', lambda r,g,b: g>r+4 and g>b+2),
                        ('balloon-orange', lambda r,g,b: r>g+4 and g>b+2)]:
    im = images[name]
    button_rows = (base/f'{name}-buttons.txt').read_text().splitlines()
    assert len(button_rows)==6, (name, len(button_rows))
    for index, row in enumerate(button_rows):
        x,y,w,h,sw,sh = map(float,row.split(','))
        x0=int((x+5)*im.width/sw); x1=int((x+w-5)*im.width/sw)
        y0=int((y+5)*im.height/sh); y1=int((y+h-5)*im.height/sh)
        samples=[im.getpixel((xx,yy)) for yy in range(y0,y1,2) for xx in range(x0,x1,2)]
        good=sum(predicate(*rgb) for rgb in samples)
        assert good>len(samples)*.65, (name,'button',index,good,len(samples))
        print(f'PASS live home button accent {name}, button={index}, tinted={good}/{len(samples)}')
for name in ['balloon-green','balloon-orange','balloon-theme-restored']:
    assert (base/f'{name}-buttons.txt').read_text()==(base/'home-buttons.txt').read_text(), 'Accent change moved navigation'
print('PASS live button colors and unchanged home navigation layout')
# Historical background centre is the old near-black base, not the selected-A purple gradient.
r,g,b=images['home'].getpixel((int(images['home'].width*.5),int(images['home'].height*.08)))
assert max(r,g,b)<35 and abs(r-b)<15,(r,g,b)
print('PASS historical dark background, real drag/throw/return and reopen reset')
# A module panel must produce a substantial presented change; reduced motion works too.
for before,after in [('drawer-closed','module-settings'),('reduced-motion','reduced-drawer')]:
    diff=ImageChops.difference(images[before],images[after]);assert sum(ImageStat.Stat(diff).mean)>5,(before,after)
print('PASS presented module drawer / close / reduced-motion surfaces')
subprocess.run(['ffmpeg','-hide_banner','-loglevel','warning','-f','concat','-safe','0','-i',str(base/'frames.concat'),'-an','-vf','scale=1280:-2','-fps_mode','vfr','-c:v','libx264','-preset','fast','-crf','23','-pix_fmt','yuv420p','-movflags','+faststart','-y','appearance-review.mp4'],check=True)
print(f'PASS: {len(rows)} actual framebuffer samples, original wall-clock durations, no reconstructed UI or interpolated animation')
