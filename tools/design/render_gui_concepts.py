#!/usr/bin/env python3
"""Animated, explicitly labelled design studies. Does not change the client.
Requires Pillow and imageio-ffmpeg. Outputs two original-timing 30 fps MP4s.
The bundled golden-hour artwork stands in for a future user-selected GUI photo.
"""
from PIL import Image, ImageDraw, ImageFont, ImageFilter
from pathlib import Path
from functools import lru_cache
import math, subprocess, json, hashlib
import imageio_ffmpeg

ROOT=Path(__file__).resolve().parents[2]
OUT=ROOT/'deliverables/gui-concepts'; OUT.mkdir(parents=True,exist_ok=True)
W,H,FPS,DURATION=1280,800,30,23
ASSET=ROOT/'src/main/resources/assets/blacklist'
FONT=ASSET/'font/hud_sf_pro.ttf'
BOLD=ASSET/'font/hud_sf_pro.ttf'
ACC=(164,112,255); WHITE=(245,243,251); MUTED=(153,149,170)
@lru_cache(None)
def font(size): return ImageFont.truetype(str(FONT),size)
def text(im,xy,label,size=16,color=WHITE): ImageDraw.Draw(im).text(tuple(map(int,xy)),label,font=font(size),fill=color)
def box(im,rect,color=(24,23,33),radius=14,outline=None):
 r=tuple(map(int,rect)); ImageDraw.Draw(im).rounded_rectangle(r,radius=radius,fill=color,outline=outline,width=1)
def line(im,pts,color=(53,49,67),width=1): ImageDraw.Draw(im).line(pts,fill=color,width=width)
def mix(a,b,p): return a+(b-a)*p
def clamp(x): return max(0,min(1,x))
def smooth(x): x=clamp(x);return x*x*(3-2*x)
def ease(x): return 1-(1-clamp(x))**3
def window(t,a,b): return smooth((t-a)/(b-a))
def show(base,layer,alpha=1,offset=(0,0)):
 if alpha<=0:return
 if alpha<1:layer=layer.copy();layer.putalpha(layer.getchannel('A').point(lambda x:int(x*alpha)))
 base.alpha_composite(layer,(int(offset[0]),int(offset[1])))

logo=Image.open(ASSET/'textures/gui/logo-hd.png').convert('RGBA');logo=logo.crop(logo.getbbox())
photo=Image.open(ASSET/'textures/menu/golden-hour.png').convert('RGBA')
@lru_cache(maxsize=64)
def mark(width): return logo.resize((int(width),int(width*logo.height/logo.width)),Image.Resampling.LANCZOS)
def brand(im,x,y,w=50):im.alpha_composite(mark(w),(int(x),int(y)))
@lru_cache(maxsize=64)
def artwork(w,h):
 scale=max(w/photo.width,h/photo.height);p=photo.resize((math.ceil(photo.width*scale),math.ceil(photo.height*scale)),Image.Resampling.LANCZOS)
 return p.crop(((p.width-w)//2,(p.height-h)//2,(p.width+w)//2,(p.height+h)//2))

# One restrained environment, shared by both layout proposals. Never a theme selector.
base=Image.new('RGBA',(W,H),(9,10,16,255));glow=Image.new('RGBA',(W,H));d=ImageDraw.Draw(glow)
d.ellipse((400,-450,1450,500),fill=(88,49,151,60));d.ellipse((-300,500,650,1050),fill=(48,48,100,35))
base.alpha_composite(glow.filter(ImageFilter.GaussianBlur(100)))
for x in range(60,W,80):line(base,[(x,0),(x,H)],(18,18,29),1)


def icon(im,x,y,kind,color=MUTED,s=18):
 d=ImageDraw.Draw(im);x,y=int(x),int(y);s=int(s)
 if kind=='search':d.ellipse((x,y,x+s-5,y+s-5),outline=color,width=2);d.line((x+s-6,y+s-6,x+s,y+s),fill=color,width=2)
 elif kind=='gear':
  d.ellipse((x+3,y+3,x+s-3,y+s-3),outline=color,width=2);d.ellipse((x+7,y+7,x+s-7,y+s-7),outline=color,width=1)
  for i in range(8):
   a=i*math.pi/4;d.line((x+s/2+math.cos(a)*6,y+s/2+math.sin(a)*6,x+s/2+math.cos(a)*10,y+s/2+math.sin(a)*10),fill=color,width=2)
 elif kind=='grid':
  for a in range(2):
   for b in range(2):d.rounded_rectangle((x+a*10,y+b*10,x+a*10+6,y+b*10+6),radius=2,outline=color,width=1)
 elif kind=='arrow':d.line((x+s,y+s/2,x,y+s/2,x+6,y+2),fill=color,width=2);d.line((x,y+s/2,x+6,y+s-2),fill=color,width=2)
 elif kind=='close':d.line((x+3,y+3,x+s-3,y+s-3),fill=color,width=2);d.line((x+s-3,y+3,x+3,y+s-3),fill=color,width=2)
 elif kind=='check':d.line((x+2,y+9,x+7,y+14,x+17,y+3),fill=color,width=2)
 elif kind=='photo':
  d.rounded_rectangle((x,y,x+s,y+s-2),radius=3,outline=color,width=1);d.ellipse((x+4,y+3,x+8,y+7),fill=color);d.line((x+2,y+s-4,x+8,y+9,x+12,y+13,x+s-2,y+7),fill=color,width=1)
 else:
  d.polygon([(x+s/2,y),(x+s,y+s/2),(x+s/2,y+s),(x,y+s/2)],outline=color)

def pill(im,x,y,w,label,active=False,h=36):
 box(im,(x,y,x+w,y+h),(84,52,135) if active else (31,29,42),10,(130,84,199) if active else (56,51,73));text(im,(x+14,y+(h-18)//2-1),label,15,WHITE if active else MUTED)
def toggle(im,x,y,on=True,phase=1):
 box(im,(x,y,x+40,y+22),ACC if on else (62,59,75),11)
 ImageDraw.Draw(im).ellipse((x+22 if on else x+3,y+3,x+37 if on else x+18,y+18),fill=WHITE)
def slider(im,x,y,w,p):
 box(im,(x,y,x+w,y+5),(61,56,79),2);box(im,(x,y,x+max(2,w*p),y+5),ACC,2)
 ImageDraw.Draw(im).ellipse((int(x+w*p)-5,y-3,int(x+w*p)+5,y+7),fill=WHITE)
def pointer(im,x,y,t,click=None):
 d=ImageDraw.Draw(im);x,y=int(x),int(y)
 d.polygon([(x,y),(x+2,y+24),(x+8,y+17),(x+14,y+27),(x+19,y+24),(x+13,y+14),(x+23,y+13)],fill=(255,255,255),outline=(40,32,61))
 if click is not None:
  p=(t-click)/.45
  if 0<p<1:
   r=int(8+p*20);d.ellipse((x-r,y-r,x+r,y+r),outline=(*ACC,int(220*(1-p))),width=2)

def startup(t,variant):
 im=Image.new('RGBA',(W,H));p=ease(t/1.4);width=160
 # A converging mark; B vertical rise. Both use the real supplied BL asset.
 if variant=='A':
  for sign in [-1,1]:
   part=mark(width);mask=Image.new('L',part.size);ImageDraw.Draw(mask).rectangle((0 if sign<0 else part.width//2,0,part.width//2 if sign<0 else part.width,part.height),fill=255);part.putalpha(Image.composite(part.getchannel('A'),Image.new('L',part.size),mask));im.alpha_composite(part,(int(560+sign*(1-p)*160),int(285)))
 else:brand(im,560,285+(1-p)*45,width)
 fade=window(t,.8,1.6);tx=Image.new('RGBA',(W,H));text(tx,(510,406),'BLACKLIST',42);text(tx,(523,466),'Senin alanın. Senin kontrolün.',16,MUTED);show(im,tx,fade)
 progress=window(t,.2,2.7);box(im,(510,526,770,529),(42,37,55),1);box(im,(510,526,510+max(2,int(260*progress)),529),ACC,1)
 return im

def home(t,variant):
 im=Image.new('RGBA',(W,H));p=ease((t-3)/.8);dx=(1-p)*35
 if variant=='B':
  ring=Image.new('RGBA',(500,440));rd=ImageDraw.Draw(ring)
  for i in range(5):
   r=110+i*27;rd.arc((250-r,220-r,250+r,220+r),int(t*5+i*20),int(t*5+i*20+245),fill=(92+i*14,65+i*7,145+i*15,120-i*15),width=1)
  im.alpha_composite(ring,(390,95))
  brand(im,548,239,184);text(im,(552,345),'BlackList',41)
  text(im,(467,410),'Oyuna gir. Ya da önce alanını düzenle.',18,MUTED)
  for i,(label,active) in enumerate([('Tek oyunculu',False),('Client’ı aç  →',True),('Çok oyunculu',False)]):
   yy=491+(1-ease((t-3.25-i*.1)/.75))*30
   pill(im,265+i*255,yy,240,label,active,59)
  text(im,(497,600),'Oyun ayarları    /    Hesap    /    Çıkış',14,MUTED)
  text(im,(70,100),'BLACKLIST / CLIENT',11,ACC)
  if p<1:
   shifted=Image.new('RGBA',(W,H));show(shifted,im,p,(0,(1-p)*20));im=shifted
  return im
 brand(im,80,98,52);text(im,(146,97),'BlackList',25);text(im,(80,198),'GERİ DÖNMEK GÜZEL',12,ACC)
 text(im,(78,230),'Oyuna kendi',53);text(im,(78,288),'izinle gir.',53)
 text(im,(81,370),'Dikkatini dağıtmayan tek bir başlangıç.',18,MUTED)
 text(im,(81,398),'Dünya, sunucular ve client — hepsi elinin altında.',16,MUTED)
 pill(im,81,466,224,'Client’ı aç   →',True,51)
 for i,label in enumerate(['Tek oyunculu','Çok oyunculu','Oyun ayarları']):pill(im,81+i*155,544,144,label,h=42)
 # Deliberate motion sculpture, not a fake Minecraft character/render.
 r=Image.new('RGBA',(460,460));rd=ImageDraw.Draw(r)
 for i in range(4):
  rad=130+i*25;rd.ellipse((230-rad,230-rad,230+rad,230+rad),outline=(95+i*15,64+i*6,141+i*16,90-i*16),width=1)
 brand(r,132,195,195);r=r.rotate(math.sin(t*.55)*2,Image.Resampling.BICUBIC)
 im.alpha_composite(r,(720,int(190+math.sin(t)*4)))
 text(im,(85,663),'BLACKLIST / CLIENT',11,MUTED)
 # Soft staggered entrance from the startup, then a genuine screen-to-screen transition.
 if p<1:
  shifted=Image.new('RGBA',(W,H));show(shifted,im,p,(dx,0));im=shifted
 return im

def gui_shell(t):
 im=Image.new('RGBA',(W,H));x,y,w,h=68,90,1144,626
 box(im,(x-5,y+12,x+w+5,y+h+16),(4,4,9,130),24)
 shell=artwork(w,h).copy();shell.alpha_composite(Image.new('RGBA',(w,h),(12,12,23,186)))
 mask=Image.new('L',(w,h));ImageDraw.Draw(mask).rounded_rectangle((0,0,w-1,h-1),radius=20,fill=255);shell.putalpha(mask);im.alpha_composite(shell,(x,y))
 box(im,(x,y,x+w,y+h),None,20,(73,65,94))
 # Header is quiet and fixed while content moves.
 brand(im,x+24,y+24,43);text(im,(x+79,y+21),'BlackList',23);text(im,(x+80,y+49),'CLIENT WORKSPACE',10,MUTED)
 box(im,(x+390,y+21,x+770,y+61),(25,23,37,225),11,(66,58,83));icon(im,x+407,y+32,'search',s=16);text(im,(x+435,y+31),'Modül veya ayar ara...',15,MUTED)
 pill(im,x+w-205,y+24,125,'Arayüz',False,34);icon(im,x+w-63,y+31,'gear',ACC);icon(im,x+w-29,y+31,'close')
 line(im,[(x+20,y+82),(x+w-20,y+82)],(68,59,85))
 # Category rail; never a second global settings dashboard.
 for i,label in enumerate(['Genel bakış','Görünüm','Hareket','Oyuncu','Savaş','Diğer']):
  yy=y+112+i*55;active=i==1
  if active:box(im,(x+16,yy-5,x+196,yy+36),(59,41,84,230),10)
  icon(im,x+30,yy+3,'grid' if i==0 else 'diamond',ACC if active else MUTED,16);text(im,(x+60,yy+1),label,15,WHITE if active else MUTED)
 text(im,(x+30,y+h-57),'TEK ARKA PLAN',10,ACC);text(im,(x+30,y+h-37),'Fotoğraf • GUI içinde',12,(191,183,207))
 return im

MODULES=[('Glass','Eller ve vücut için tek sistem'),('Shader Skies','Gökyüzü görünümü'),('China Hat','Şapka ve görünüm'),('Block Overlay','Blok vurgusu'),('Wings','Kanat görünümü'),('Capes','Pelerin görünümü')]
def modules(t,compact=0):
 im=Image.new('RGBA',(W,H));x=294;right=mix(1180,598,compact);cw=(right-x-14)/2
 text(im,(x,192),'Görünüm',29);text(im,(x,234),'Kendi tarzını oluştur.',15,MUTED)
 for i,(title,desc) in enumerate(MODULES):
  xx=x+(i%2)*(cw+14);yy=282+(i//2)*119
  arrive=ease((t-6.5-i*.06)/.55);yy+=(1-arrive)*18
  card=Image.new('RGBA',(W,H));box(card,(xx,yy,xx+cw,yy+101),(24,23,36,238),13,(88,65,118) if i==0 else (57,52,71))
  icon(card,xx+16,yy+18,'diamond',ACC if i==0 else MUTED)
  if compact<.6:
   text(card,(xx+46,yy+17),title,19);text(card,(xx+16,yy+58),desc,13,MUTED);toggle(card,int(xx+cw-58),int(yy+17),i==0)
  else:
   text(card,(xx+15,yy+47),title,15);text(card,(xx+15,yy+72),'Ayarlar →',11,ACC)
  show(im,card,arrive)
 return im

def settings(t,variant):
 im=Image.new('RGBA',(W,H));p=ease((t-10.1)/.85)
 if variant=='A':x=int(mix(1250,625,p));y=190;w=553;h=480
 else:x=310;y=int(mix(280,190,p));w=868;h=480
 box(im,(x,y,x+w,y+h),(23,21,34,251),16,(99,74,135))
 text(im,(x+26,y+22),'GÖRÜNÜM  /  GLASS',10,ACC);text(im,(x+25,y+46),'Glass',32)
 text(im,(x+26,y+91),'Ayarların artık sıkışmıyor.',16,MUTED);toggle(im,x+w-65,y+54,True)
 line(im,[(x+25,y+128),(x+w-25,y+128)],(64,54,82))
 formW=480 if variant=='A' else 460
 pill(im,x+26,y+148,110,'Eller',True,34);pill(im,x+145,y+148,110,'Vücut',False,34)
 text(im,(x+26,y+214),'Cam görünümü',17);text(im,(x+26,y+242),'İnce ayarlar için geniş, okunabilir kontroller.',13,MUTED)
 sp=.46+.24*window(t,12.4,14.3)
 text(im,(x+26,y+291),'Yoğunluk',15);text(im,(x+formW-10,y+291),f'%{int(sp*100)}',14,ACC);slider(im,x+28,y+327,formW-45,sp)
 text(im,(x+26,y+365),'Kontrol alanı',15);text(im,(x+26,y+393),'Tek modül · büyük ayarlar · net odak',13,MUTED)
 pill(im,x+26,y+h-48,152,'Varsayılana dön',False,32)
 if variant=='B':
  bx=x+528;box(im,(bx,y+149,x+w-26,y+h-25),(34,28,48),14)
  # Clearly abstract glass material study, not advertised as the real game shader.
  for i in range(3):box(im,(bx+43+i*17,y+214+i*20,bx+161+i*17,y+332+i*20),(65+i*12,48+i*8,91+i*11,175),14,(176,136,233))
  text(im,(bx+20,y+h-69),'Önizleme alanı',16);text(im,(bx+20,y+h-44),'Yerleşim taslağı',12,MUTED)
 return im,p

def personalization(t,variant):
 im=Image.new('RGBA',(W,H));p=ease((t-16.3)/.8)
 x=625 if variant=='A' else 310;y=190 if variant=='A' else int(mix(330,190,p));w=553 if variant=='A' else 868;h=480
 if variant=='A':x=int(mix(1230,625,p))
 box(im,(x,y,x+w,y+h),(23,21,34,253),16,(99,74,135))
 text(im,(x+26,y+22),'BU GUI’YE ÖZEL',10,ACC);text(im,(x+26,y+45),'Kendi fotoğrafın.',30)
 text(im,(x+26,y+91),'Ana menüyü değiştirmez. Dört tema seçimi yok.',14,MUTED)
 pw=210 if variant=='A' else 350;ph=130 if variant=='A' else 196
 im.alpha_composite(artwork(pw,ph),(x+27,y+136));box(im,(x+27,y+136,x+27+pw,y+136+ph),None,8,(91,75,116))
 xx=x+pw+48;icon(im,xx,y+146,'photo',ACC,22);text(im,(xx,y+181),'GUI arka planı',18)
 text(im,(xx,y+211),'Tek görsel',13,MUTED);pill(im,xx,y+242,160,'Fotoğraf seç…',True,40)
 yy=y+max(ph+160,320)
 text(im,(x+27,yy),'Görsel karartma',15);slider(im,x+28,yy+37,w-60,.68+.08*math.sin((t-17)*.7))
 text(im,(x+27,y+h-52),'Örnek görsel; kendi fotoğrafın daha sonra seçilecek.',12,MUTED)
 return im,p

def frame(t,variant):
 im=base.copy()
 if t<3.7:show(im,startup(t,variant),1-window(t,2.9,3.7),offset=(0,-window(t,2.9,3.7)*14))
 if 3<=t<7:show(im,home(t,variant),window(t,3,3.6)*(1-window(t,6.2,7)),offset=(0,-window(t,6.2,7)*14))
 if t>=6.2:
  opacity=window(t,6.2,7);ui=gui_shell(t)
  focus=window(t,10.1,10.95)
  if variant=='A':show(ui,modules(t,focus))
  else:
   retreat=Image.new('RGBA',(W,H));show(retreat,modules(t),1-.94*focus,offset=(-90*focus,0))
   mask=Image.new('L',(W,H));ImageDraw.Draw(mask).rectangle((285,180,1190,700),fill=255)
   retreat.putalpha(Image.composite(retreat.getchannel('A'),Image.new('L',(W,H)),mask));show(ui,retreat)
  if t>=10.1 and t<16.9:
   layer,p=settings(t,variant);show(ui,layer,p*(1-window(t,16.2,16.9)))
  if t>=16.3:
   layer,p=personalization(t,variant);show(ui,layer,p)
  show(im,ui,opacity,offset=(0,(1-opacity)*22))
  if 8.8<t<10.55:
   p=window(t,8.8,10.2);pointer(im,mix(1010,530,p),mix(540,317,p),t,10.1)
  elif 12.3<t<14.7:
   p=window(t,12.4,14.3);x=(653+435*(.46+.24*p)) if variant=='A' else (338+415*(.46+.24*p));pointer(im,x,517,t,12.4)
  elif 15<t<16.8:
   p=window(t,15,16.3);pointer(im,mix(955,1078,p),mix(500,132,p),t,16.3)
 # Explanatory captions are outside the proposed client window.
 title='A / YANA AÇILAN PANEL' if variant=='A' else 'B / ODAK EKRANI'
 text(im,(70,25),title,13,ACC);text(im,(883,26),'BLACKLIST · HAREKET ÇALIŞMASI',11,MUTED)
 if t<3:head,sub='01   Açılış','Gerçek BL logosu; kısa, kontrollü bir giriş.'
 elif t<6.4:head,sub='02   Ana ekran','Client’a doğrudan giriş; gereksiz kartlar ve tema vitrini yok.'
 elif t<10.2:head,sub='03   ClickGUI','Fotoğraf yalnızca GUI penceresinde. Ana ekran ayrı kalır.'
 elif t<16.4:head,sub='04   Geniş modül ayarları',('Liste sola çekilir; ayarlar sağdan gelir.' if variant=='A' else 'Liste geri çekilir; seçilen modül büyük odak alanına geçer.')
 else:head,sub='05   GUI’ye özel kişiselleştirme','Tek arka plan görseli. Eski ayarlar sayfası ve dört tema seçimi yok.'
 text(im,(70,739),head,16);text(im,(70,766),sub,13,MUTED)
 text(im,(938,741),'TASARIM ÖNİZLEMESİ',11,ACC);text(im,(938,763),'Çalışan client / oyun kaydı değildir.',11,MUTED)
 return im.convert('RGB')


def render(variant):
 path=OUT/f'BlackList-Konsept-{variant}.mp4';ff=imageio_ffmpeg.get_ffmpeg_exe()
 cmd=[ff,'-hide_banner','-loglevel','error','-y','-f','rawvideo','-pixel_format','rgb24','-video_size',f'{W}x{H}','-framerate',str(FPS),'-i','-','-an','-c:v','libx264','-preset','fast','-crf','19','-pix_fmt','yuv420p','-movflags','+faststart',str(path)]
 proc=subprocess.Popen(cmd,stdin=subprocess.PIPE)
 try:
  for n in range(FPS*DURATION):proc.stdin.write(frame(n/FPS,variant).tobytes())
 finally:proc.stdin.close()
 if proc.wait()!=0:raise RuntimeError('Video encoding failed')
 for name,sec in [('ana-ekran',4.9),('gui',9),('modul-ayarlari',14.5),('fotograf',20)]:frame(sec,variant).save(OUT/f'{variant}-{name}.png')
 print(variant,path.stat().st_size,flush=True)
 return {'concept':variant,'file':path.name,'bytes':path.stat().st_size,'sha256':hashlib.sha256(path.read_bytes()).hexdigest(),'seconds':DURATION,'fps':FPS,'dimensions':[W,H]}
if __name__=='__main__':
 import sys
 results=[render(v) for v in (sys.argv[1:] or ['A','B'])]
 (OUT/('render-manifest'+('-'+sys.argv[1] if len(sys.argv)==2 else '')+'.json')).write_text(json.dumps(results,indent=2)+'\n')
