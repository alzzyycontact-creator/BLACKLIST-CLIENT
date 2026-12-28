"""Five reproducible 1080p/60 brand animations, using the repository's real alpha logo.
No generated replacement logo, third-party footage, music or watermarks.
DejaVu font is used under its redistributable license.
Run: PYTHONPATH=.cache/video-tools python3 tools/render-brand-intros.py
"""
from pathlib import Path
import math,random,subprocess,wave,json,hashlib
import numpy as np
from PIL import Image,ImageDraw,ImageFont,ImageFilter
import imageio_ffmpeg
W,H,FPS,DURATION=1920,1080,60,5
ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'release/BlackList-intro-pack';OUT.mkdir(parents=True,exist_ok=True)
FF=imageio_ffmpeg.get_ffmpeg_exe()
SOURCE=ROOT/'src/main/resources/assets/blacklist-client/textures/gui/bl_logo.png'
original=Image.open(SOURCE).convert('RGBA');original=original.crop(original.getchannel('A').getbbox())
original.save(OUT/'BlackList-logo-transparent.png')
logo=original.resize((660,round(660*original.height/original.width)),Image.Resampling.LANCZOS)
mask=logo.getchannel('A')
font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',22)
random.seed(482)
stars=[(random.randrange(W),random.randrange(H),random.random(),random.uniform(.3,1.)) for _ in range(100)]
particles=[(random.uniform(0,math.tau),random.uniform(130,620),random.uniform(.6,1.3)) for _ in range(100)]
def clamp(x):return max(0.,min(1.,x))
def smooth(x):x=clamp(x);return x*x*(3-2*x)
def ease(x):return 1-(1-clamp(x))**3
def alpha(im,a):
 out=im.copy();out.putalpha(im.getchannel('A').point(lambda v:int(v*clamp(a))));return out
def tint(color):
 im=Image.new('RGBA',logo.size,color+(0,));im.putalpha(mask);return im
violet=tint((180,130,255));white=tint((245,247,255));cyan=tint((100,225,255))
# Static blurred mats are reused rather than applying expensive full-frame blur per frame.
def halo(color):
 im=Image.new('RGBA',(W,H));d=ImageDraw.Draw(im)
 d.ellipse((480,270,1440,810),fill=color+(95,));return im.filter(ImageFilter.GaussianBlur(140))
glows={c:halo(c) for c in [(135,55,255),(35,130,230),(180,180,210)]}
def place(frame,im,x,y,a=1):frame.alpha_composite(alpha(im,a) if a<1 else im,(round(x),round(y)))
def brand(frame,a):
 if a<=0:return
 # Intentionally plain brand wordmark only: the emblem always comes from the actual asset.
 text='B L A C K L I S T';d=ImageDraw.Draw(frame)
 d.text((W/2,770),text,font=font,anchor='mm',fill=(218,218,236,int(230*a)))
def sound(index,path):
 sr=48000;t=np.arange(sr*DURATION)/sr;rng=np.random.default_rng(100+index)
 noise=rng.standard_normal(t.size);noise=np.convolve(noise,np.ones(9)/9,mode='same')
 hit=[1.0,1.5,1.05,1.8,1.3][index]
 whoosh=np.exp(-((t-(hit-.16))/.22)**2)
 dt=np.maximum(0,t-hit);impact=np.exp(-dt*7)*(t>=hit)
 sig=.17*noise*whoosh+.32*np.sin(2*np.pi*(60*dt-16*dt*dt))*impact
 sig+=.08*np.sin(2*np.pi*132*dt)*np.exp(-dt*3)*(t>=hit)
 if index==2:
  for moment in [.42,.65,.88]:sig+=.09*noise*np.exp(-((t-moment)/.018)**2)
 fade=np.minimum(1,(DURATION-t)*5)*np.minimum(1,t*10);sig*=fade
 stereo=np.stack([sig,np.roll(sig,120)],axis=1);pcm=(np.clip(stereo,-1,1)*26000).astype('<i2')
 with wave.open(str(path),'wb') as f:f.setnchannels(2);f.setsampwidth(2);f.setframerate(sr);f.writeframes(pcm.tobytes())
def render(style,t):
 f=Image.new('RGBA',(W,H),(3,3,8,255));d=ImageDraw.Draw(f)
 end=1-smooth((t-4.45)/.55)
 x=(W-logo.width)//2;y=(H-logo.height)//2-25
 if style==0:
  # Split genuine emblem converges, then expands an original sonic ring.
  reveal=ease((t-.2)/.8);visibility=smooth(t/.25)
  f.alpha_composite(alpha(glows[(135,55,255)],smooth((t-.6)/.6)*.8))
  for angle,dist,speed in particles:
   radius=dist*(1-reveal)+240
   px=960+math.cos(angle)*radius;py=520+math.sin(angle)*radius*.65
   ImageDraw.Draw(f).ellipse((px-1,py-1,px+2,py+2),fill=(157,111,247,int(150*visibility)))
  mid=logo.width//2
  place(f,white.crop((0,0,mid,logo.height)),x-(1-reveal)*700,y,visibility)
  place(f,white.crop((mid,0,logo.width,logo.height)),x+mid+(1-reveal)*700,y,visibility)
  dt=t-1
  if dt>0:
   r=80+dt*900;op=int(230*math.exp(-dt*2.5));dr=ImageDraw.Draw(f)
   dr.ellipse((960-r,520-r*.6,960+r,520+r*.6),outline=(170,105,255,op),width=5)
  brand(f,smooth((t-1.1)/.6))
 elif style==1:
  # Orbit eclipse: orbital paths collapse into a clean logo reveal.
  f.alpha_composite(alpha(glows[(35,130,230)],.6))
  for sx,sy,k,br in stars:
   a=int((.4+.3*math.sin(t*1.4+k*6))*120*br);ImageDraw.Draw(f).point((sx,sy),fill=(130,180,230,a))
  show=smooth((t-.9)/.85);dr=ImageDraw.Draw(f)
  for j in range(3):
   r=300+j*24;rot=t*65+j*120
   dr.arc((960-r,510-r*.63,960+r,510+r*.63),rot,rot+230,fill=(65+j*40,145,235,int(180*(1-.7*show))),width=2)
  sweep=clamp(t/1.4);dr.ellipse((702,252,1218,768),fill=(9,13,30,255),outline=(120,190,255,int(220*(1-show))),width=3)
  place(f,white,x,y,show);brand(f,smooth((t-1.6)/.65))
 elif style==2:
  # Deterministic RGB strip displacements resolve into the unchanged emblem.
  strength=(1-smooth((t-.6)/1.1))*smooth(t/.15)
  rng=random.Random(int(t*18)+90);base=alpha(white,smooth(t/.2))
  for row in range(0,logo.height,13):
   shift=int(rng.uniform(-100,100)*strength) if rng.random()<.6 else 0
   band=base.crop((0,row,logo.width,min(row+13,logo.height)))
   place(f,band,x+shift,y+row)
  if strength>.01:
   for color,sign in [(cyan,-1),(violet,1)]:
    band=color.crop((0,50,logo.width,80));place(f,band,x+int(sign*80*strength),y+50,.65*strength)
  dr=ImageDraw.Draw(f)
  for i in range(9):
   yy=210+i*78;dr.line((350,yy,1570,yy),fill=(120,80,190,int(35*strength)),width=1)
  brand(f,smooth((t-1.6)/.7))
 elif style==3:
  # Silver light sweep: matte dark emblem, then a shaped highlight crosses it.
  f.alpha_composite(alpha(glows[(180,180,210)],.35))
  show=smooth((t-.25)/1.3);tone=Image.new('RGBA',logo.size)
  xx=np.arange(logo.width)[None,:];yy=np.arange(logo.height)[:,None]
  sweep=-300+t*420
  lum=np.clip(35+150*show+100*np.exp(-((xx+yy*.55-sweep)/85)**2),0,255).astype(np.uint8)
  rgb=np.stack([lum,lum,np.minimum(lum.astype(float)+10,255).astype(np.uint8)],axis=2)
  tone=Image.fromarray(rgb,'RGB').convert('RGBA');tone.putalpha(mask)
  scale=1.12-.12*ease(t/2.2);tone=tone.resize((int(logo.width*scale),int(logo.height*scale)),Image.Resampling.LANCZOS)
  place(f,tone,(W-tone.width)/2,(H-tone.height)/2-25,smooth(t/.6));brand(f,smooth((t-1.8)/.8))
 else:
  # Violet portal: converging energy lines, no replacement mark or text-card sequence.
  f.alpha_composite(alpha(glows[(135,55,255)],.9*smooth(t/.4)))
  dr=ImageDraw.Draw(f);open_=ease((t-.15)/1.15)
  for j in range(6):
   rad=290+j*14+math.sin(t*2+j)*5;rot=t*(30+j*5)+j*53
   dr.arc((960-rad,510-rad*.63,960+rad,510+rad*.63),rot,rot+75+open_*100,fill=(130+j*12,70+j*10,245,int((1-.75*smooth((t-1.3)/1.2))*180)),width=2)
  for angle,dist,sp in particles:
   a=angle+t*.2;r=180+(dist+320-t*200)%660
   px=960+math.cos(a)*r;py=510+math.sin(a)*r*.62
   dr.line((px,py,px+math.cos(a)*9,py+math.sin(a)*6),fill=(180,130,255,int(130*(1-.7*open_))),width=2)
  show=smooth((t-.65)/.8);scale=.8+.2*ease((t-.65)/.8)
  lo=white.resize((int(logo.width*scale),int(logo.height*scale)),Image.Resampling.LANCZOS)
  place(f,lo,(W-lo.width)/2,(H-lo.height)/2-25,show);brand(f,smooth((t-1.4)/.7))
 # Composite all semitransparent geometry correctly onto opaque black, then fade.
 bg=Image.new('RGBA',(W,H),(0,0,0,255));bg.alpha_composite(f)
 if end<1:bg=Image.blend(Image.new('RGBA',(W,H),(0,0,0,255)),bg,end)
 return bg.convert('RGB')
names=['01-Sonic-Collision','02-Orbital-Eclipse','03-Digital-Glitch','04-Silver-Sweep','05-Violet-Portal']
results=[]
for i,name in enumerate(names):
 audio=OUT/(name+'-SFX.wav');sound(i,audio)
 silent=OUT/(name+'-silent.mp4')
 cmd=[FF,'-v','error','-y','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-','-an','-c:v','libx264','-preset','fast','-crf','17','-pix_fmt','yuv420p','-movflags','+faststart',str(silent)]
 process=subprocess.Popen(cmd,stdin=subprocess.PIPE)
 for n in range(FPS*DURATION):
  im=render(i,n/FPS);process.stdin.write(im.tobytes())
  if n==150:im.save(OUT/(name+'-preview.jpg'),quality=94)
 process.stdin.close()
 if process.wait():raise RuntimeError(name)
 final=OUT/(name+'.mp4')
 subprocess.run([FF,'-v','error','-y','-i',str(silent),'-i',str(audio),'-c:v','copy','-c:a','aac','-b:a','256k','-shortest','-movflags','+faststart',str(final)],check=True)
 subprocess.run([FF,'-v','error','-i',str(final),'-f','null','-'],check=True)
 results.append({'file':final.name,'width':W,'height':H,'fps':FPS,'frames':FPS*DURATION,'seconds':DURATION,'bytes':final.stat().st_size,'sha256':hashlib.sha256(final.read_bytes()).hexdigest()})
 print('DONE',name,flush=True)
(OUT/'manifest.json').write_text(json.dumps({'logo_source':str(SOURCE.relative_to(ROOT)),'logo_sha256':hashlib.sha256(SOURCE.read_bytes()).hexdigest(),'videos':results},indent=2))
(OUT/'KULLANIM.txt').write_text('BLACKLIST — EDIT INTRO PACK\n\n5 intro, her biri 1920x1080 / gerçek 60 FPS / 5 saniye.\nGerçek proje logosu kullanıldı; yabancı logo veya stok görüntü yok.\n\n.mp4: özgün sentezlenmiş geçiş/impact sesiyle.\n-silent.mp4: sessiz, kendi müziğin için.\n-SFX.wav: ayrı özgün ses efekti.\nPNG: şeffaf orijinal amblem; MP4 videoları şeffaf değildir.\nSiyah arka planı Screen/Add karışım moduyla kendi videon üzerine koyabilirsin; koyu kenarlar için Luma Key kullan.\nİçinde üçüncü taraf müzik yok. Önizleme JPG dosyaları pakette.\n')
import zipfile,shutil
shutil.copy2('/usr/share/doc/fonts-dejavu-core/copyright',OUT/'DejaVu-font-license.txt')
with zipfile.ZipFile(OUT.parent/'BlackList-5-intro-1080p60.zip','w',zipfile.ZIP_DEFLATED,compresslevel=3) as z:
 for p in sorted(OUT.iterdir()):z.write(p,arcname='BlackList-intro-pack/'+p.name)
print('PACK COMPLETE',flush=True)
