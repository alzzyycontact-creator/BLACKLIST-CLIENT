"""Build a compact, original low-poly motorcycle in the existing PropMesh format."""
import math, struct, zlib
from pathlib import Path
from PIL import Image, ImageDraw
out = Path('src/main/resources/assets/blacklist/models/emotes/motorcycle')
out.mkdir(parents=True, exist_ok=True)
# Constant-color UV samples, one per material in the 16x1 palette.
colors = [(33,39,48), (24,30,39), (150,159,166), (12,14,18), (242,232,182), (190,30,32), (76,85,96), (204,211,209)]
img = Image.new('RGBA',(len(colors)*32,64))
# Each material maps body length and height to its own inset atlas strip.
# Brushed metal, soft paint highlights and tire grooves make surfaces visibly textured.
for i,c in enumerate(colors):
    for y in range(64):
        for x in range(32):
            wave = 0.83 + .17 * math.cos((y-15)*math.pi/64)
            stripe = 1.0 + (.17 if i in (0,1,2,6,7) and 14 < y < 18 else 0)
            if i == 3 and (x + y) % 11 < 2: stripe *= .70
            rgb = tuple(min(255, round(channel * wave * stripe)) for channel in c)
            img.putpixel((i*32+x,y), (*rgb,255))
img.save(out/'albedo.png')
body_v, body_t = [], []
def box(v,t,x1,y1,z1,x2,y2,z2,mat):
    k=len(v);v.extend([(x1,y1,z1),(x2,y1,z1),(x2,y2,z1),(x1,y2,z1),(x1,y1,z2),(x2,y1,z2),(x2,y2,z2),(x1,y2,z2)])
    for a,b,c,e in [(0,3,2,1),(4,5,6,7),(0,1,5,4),(1,2,6,5),(2,3,7,6),(3,0,4,7)]:
        t.extend([(k+a,k+b,k+c,mat),(k+a,k+c,k+e,mat)])
# long axis z; x width; base at y=0. Rider occupies the seat above y=.75.
for b in [
 # frame, black stepped saddle, sculpted dark fuel tank and fairing
 (-.18,.34,-.70,.18,.50,.68,0),(-.25,.62,-.57,.25,.75,.10,3),
 (-.23,.72,-.51,.23,.79,-.04,0),(-.28,.50,.08,.28,.78,.54,1),
 (-.22,.76,.18,.22,.86,.49,0),(-.17,.83,.24,.17,.87,.45,6),
 # engine fins, gearbox and chrome exhausts
 (-.23,.30,-.23,.23,.58,.22,6),(-.25,.35,-.19,.25,.37,.20,2),
 (-.25,.42,-.19,.25,.44,.20,2),(-.25,.49,-.19,.25,.51,.20,2),
 (-.31,.23,-.72,-.24,.32,.15,2),(.24,.23,-.72,.31,.32,.15,2),
 # twin fork tubes, handlebars, grips, front lamp and windscreen
 (-.17,.30,.67,-.11,1.02,.78,2),(.11,.30,.67,.17,1.02,.78,2),
 (-.49,.99,.68,.49,1.04,.75,2),(-.50,.98,.66,-.34,1.06,.78,3),(.34,.98,.66,.50,1.06,.78,3),
 (-.19,.74,.72,.19,.90,.84,4),(-.22,.90,.55,.22,1.08,.60,6),
 # fenders and tail lamp
 (-.27,.48,-1.02,.27,.56,-.63,1),(-.27,.50,.62,.27,.59,.99,1),
 (-.17,.57,-1.04,.17,.64,-.97,5),(-.11,.20,-.67,.11,.34,.65,2),
 (-.30,.33,-.55,-.27,.46,-.28,7),(.27,.33,-.55,.30,.46,-.28,7)
]: box(body_v,body_t,*b)
wheel_v,wheel_t=[],[]
def wheel(radius,x1,x2,mat,segments=20):
    k=len(wheel_v)
    for x in (x1,x2):
        for i in range(segments):
            a=i*2*math.pi/segments;wheel_v.append((x,radius*math.cos(a),radius*math.sin(a)))
    for i in range(segments):
        j=(i+1)%segments
        wheel_t.extend([(k+i,k+j,k+segments+j,mat),(k+i,k+segments+j,k+segments+i,mat)])
    # cap each end with triangle fans (center vertex not shared across materials).
    for off,x in ((0,x1),(segments,x2)):
        center=len(wheel_v);wheel_v.append((x,0,0))
        for i in range(segments):
            j=(i+1)%segments
            wheel_t.append((center,k+off+(j if off==0 else i),k+off+(i if off==0 else j),mat))
wheel(.34,-.105,.105,3);wheel(.18,-.112,.112,2);wheel(.07,-.12,.12,0)
pack=lambda fmt,*v: struct.pack('>'+fmt,*v)
def part(vertices, triangles, instances):
    lo=[min(v[i] for v in vertices) for i in range(3)];hi=[max(v[i] for v in vertices) for i in range(3)]
    data=pack('B6fH',0,*lo,*hi,len(vertices))
    for axis in range(3):
        previous=0
        for v in vertices:
            q=round((v[axis]-lo[axis])/(hi[axis]-lo[axis])*65535) if hi[axis]!=lo[axis] else 0
            diff=(q-previous+32768)%65536-32768; data+=pack('h',diff);previous=q
    data+=pack('H',len(triangles));previous=0
    for a,b,c,_ in triangles:
        data+=pack('hhh',a-previous,b-a,c-a);previous=a
    data+=bytes(t[3] for t in triangles)+pack('B',len(instances))
    for x,y,z in instances: data+=pack('fffB',x,y,z,0)
    return data
raw=pack('B',len(colors))
for i in range(len(colors)):
    # kind 1 maps z/y to the selected atlas strip; all vertices lie inside these ranges.
    raw+=pack('BBffff',1,0, 24/(len(colors)*32*2.2), (i*32+16)/(len(colors)*32), 50/(64*1.6), 12/64 + .34*50/(64*1.6))
raw+=pack('B',2)+part(body_v,body_t,[(0,0,0)])+part(wheel_v,wheel_t,[(0,.34,-.8),(0,.34,.8)])
(out/'mesh.bin').write_bytes(pack('II',1280331057,len(raw))+zlib.compress(raw,9))
