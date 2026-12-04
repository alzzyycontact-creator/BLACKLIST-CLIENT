"""Build a compact, original low-poly motorcycle in the existing PropMesh format."""
import math, struct, zlib
from pathlib import Path
from PIL import Image, ImageDraw
out = Path('src/main/resources/assets/blacklist/models/emotes/motorcycle')
out.mkdir(parents=True, exist_ok=True)
# Constant-color UV samples, one per material in the 16x1 palette.
colors = [(40,42,47), (125,24,34), (120,125,130), (14,15,18), (224,219,195)]
img = Image.new('RGBA',(80,16))
d = ImageDraw.Draw(img)
for i,c in enumerate(colors): d.rectangle((i*16,0,i*16+15,15), fill=(*c,255))
img.save(out/'albedo.png')
body_v, body_t = [], []
def box(v,t,x1,y1,z1,x2,y2,z2,mat):
    k=len(v);v.extend([(x1,y1,z1),(x2,y1,z1),(x2,y2,z1),(x1,y2,z1),(x1,y1,z2),(x2,y1,z2),(x2,y2,z2),(x1,y2,z2)])
    for a,b,c,e in [(0,3,2,1),(4,5,6,7),(0,1,5,4),(1,2,6,5),(2,3,7,6),(3,0,4,7)]:
        t.extend([(k+a,k+b,k+c,mat),(k+a,k+c,k+e,mat)])
# long axis z; x width; base at y=0. Rider occupies the seat above y=.75.
for b in [(-.22,.35,-.68,.22,.54,.62,0),(-.24,.62,-.45,.24,.78,.12,3),(-.28,.48,.12,.28,.78,.68,1),(-.24,.34,-.28,.24,.58,.22,2),(-.06,.35,.70,.06,1.05,.82,2),(-.48,1.0,.73,.48,1.07,.81,2),(-.22,.75,.68,.22,.9,.83,4),(-.24,.38,-1.0,.24,.48,-.75,1),(-.11,.18,-.68,.11,.4,.65,2)]: box(body_v,body_t,*b)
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
for i in range(len(colors)): raw+=pack('BBffff',0,0,0,(i+.5)/5,0,.5)
raw+=pack('B',2)+part(body_v,body_t,[(0,0,0)])+part(wheel_v,wheel_t,[(0,.34,-.8),(0,.34,.8)])
(out/'mesh.bin').write_bytes(pack('II',1280331057,len(raw))+zlib.compress(raw,9))
