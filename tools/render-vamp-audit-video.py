#!/usr/bin/env python3
"""Create explicitly labelled explanatory cards + unmodified-timing real client footage.
Needs Pillow and imageio-ffmpeg (or FFMPEG env); output stays in ignored release/.
No generated effects are passed off as gameplay. Silent, Turkish text captions.
"""
import hashlib, json, os, struct, subprocess, sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import imageio_ffmpeg
ffmpeg=os.environ.get('FFMPEG') or imageio_ffmpeg.get_ffmpeg_exe()
out=Path('release/vamp-audit');out.mkdir(parents=True,exist_ok=True)
work=Path('.cache/vamp-video');work.mkdir(parents=True,exist_ok=True)
data=json.loads(Path('docs/vamp-audit/modules.json').read_text())
regular='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'
bold='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
mono='/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf'
fonts={k:ImageFont.truetype(p,n) for k,p,n in [('title',bold,46),('body',regular,28),('small',regular,20),('tag',bold,22),('code',mono,20)]}
chapters=[];clips=[];elapsed=0

def wrapped(draw,text,x,y,maxw,font,fill,spacing=11):
    for paragraph in text.split('\n'):
        line=''
        for word in paragraph.split():
            candidate=(line+' '+word).strip()
            if draw.textlength(candidate,font=font)>maxw and line:
                draw.text((x,y),line,font=font,fill=fill);y+=font.size+spacing;line=word
            else:line=candidate
        draw.text((x,y),line,font=font,fill=fill);y+=font.size+spacing
    return y

def card(title,tag,description,note,source,duration=12,code=None):
    global elapsed
    idx=len(clips);im=Image.new('RGB',(1280,720),'#101116');d=ImageDraw.Draw(im)
    d.rectangle((0,0,13,720),fill='#ae84ff')
    d.text((48,26),'BLACKLIST  /  VAMP KAYNAK DENETİMİ',font=fonts['small'],fill='#aaa5b7')
    d.text((48,65),title,font=fonts['title'],fill='#f5f2ff')
    color='#d5b7ff' if 'UYARLAMA' in tag else '#f4c578'
    d.rounded_rectangle((48,135,1232,178),radius=9,fill='#252331')
    d.text((64,142),tag,font=fonts['tag'],fill=color)
    if code:
        y=206
        for line in code.splitlines():
            # Excerpts are genuine current BlackList source, not reconstructed pseudocode.
            d.text((52,y),line[:98],font=fonts['code'],fill='#dad2ee');y+=29
        wrapped(d,note,48,548,1180,fonts['small'],'#c8c2d2')
    else:
        y=wrapped(d,description,48,204,1170,fonts['body'],'#eee9f6')
        y=max(y+23,340)
        d.text((48,y),'BLACKLIST’TE DURUMU',font=fonts['tag'],fill='#b694ef')
        y=wrapped(d,note,48,y+38,1170,fonts['body'],'#ddd7e7')
        assert y < 620, (title,y)
    wrapped(d,source,48,625,1180,fonts['small'],'#908b9c',4)
    d.text((48,687),'AÇIKLAMA / KAYNAK KARTI — OYUN İÇİ EFEKT GÖSTERİMİ DEĞİL',font=fonts['small'],fill='#aaa5b7')
    png=work/f'{idx:02}.png';im.save(png)
    clip=work/f'{idx:02}.mp4'
    subprocess.run([ffmpeg,'-hide_banner','-loglevel','error','-y','-loop','1','-i',str(png),'-t',str(duration),'-r','25','-an','-c:v','libx264','-preset','fast','-tune','stillimage','-crf','24','-pix_fmt','yuv420p',str(clip)],check=True)
    chapters.append({'seconds':elapsed,'title':title,'type':'source_card'})
    elapsed+=duration;clips.append(clip)

card('Vamp → BlackList', '35 KAYIT • 0 BİREBİR PORT • 3 KISMİ UYARLAMA',
     'Her kaydın adı, ne işe yaradığı ve son BlackList paketindeki durumu tek tek açıklanıyor.',
     '32 kayıt aktarılmadı. 3 kısmi kayıt: Vamp+, Menu ve World Cubes. İlk ikisi aynı GUI uyarlamasının ayar girişleri; üç bağımsız yeni efekt değil.',
     '13 çekirdek kayıt + 22 VisualBridge kaydı. Vamp+ iç ayar; Menu ve Configs düğme.',16)
card('Kanıtı nasıl okumalı?', 'ORİJİNAL VAMP ÇALIŞTIRILMADI • KAYNAK İNCELENDİ',
     'Bu kartlar Vamp kaynak kodundaki davranışı anlatır. Aktarılmayan efektler için sahte oynanış üretilmedi.',
     'Gerçek BlackList çekimi sonda ayrı bölümde. Yazdığım recode kaynaklarını da gösteriyorum. Otomatik yürüyüş/zıplama yalnızca boş yerel test dünyasında.',
     'Mevcut benzer modül ≠ Vamp portu. Video sessizdir; Türkçe açıklamalar ekrandadır.',15)
for row in data['modules']:
    card(f"{row['number']:02d} / 35   {row['name']}",row['status'],row['description'],row['note'],row['source'],15 if row['name']=='Kill Effects' else 12)

path='src/main/java/com/blacklist/gui/ClickGuiMotion.java'
s=Path(path).read_text();start=s.index('        if (string.equals("Eclipse"))');end=s.index('        if (string.equals("Slide"))',start)
card('RECODE 01 / Eclipse geçişi', 'GERÇEK BLACKLIST KAYNAK KODU', '',
     'Cubic-out kayma + %96’dan %100’e ölçek. Classic’ten ayrı süre ve animasyon ayarları; global reduced motion korunur.',path,18,s[start:end].strip())
path='src/main/java/com/blacklist/gui/menu/PreviewLook.java'
s=Path(path).read_text();start=s.index('    public static float yaw');end=s.rfind('\n}')
card('RECODE 02 / Fareyi doğru takip', 'GERÇEK BLACKLIST KAYNAK KODU', '',
     'Gövde yaw açısını telafi ederek ekranın sağına/soluna doğru baş dönüşü. Testler ve gerçek karşıt-imleç kareleriyle kontrol edildi.',path,18,s[start:end].strip())
path='src/main/java/com/blacklist/module/modules/render/VisualFusion.java'
s=Path(path).read_text();start=s.index('        if (lattice.getValue()) {');end=s.index('        if (cubes.getValue())',start)
card('RECODE 03 / Dünya kafesi', 'VAMP WORLD CUBES FİKRİ • NATIVE BLACKLIST RENDER', '',
     'World Cubes fikri, BlackList Render3D/bloom ve sınırlı efekt bütçesiyle yeniden yazıldı. Orijinal Vamp shader dosyaları alınmadı.',path,18,s[start:end].strip())
card('Şimdi gerçek istemci kaydı', 'GERÇEK MINECRAFT FRAMEBUFFER • SENTETİK OYNANIŞ YOK',
     'Ana menü, Eclipse ve özel ayarlar; ardından yerel dünyada kafes, küp izleri ve zıplama halkaları ayrı ayrı gösteriliyor.',
     'Yalnızca kafes Vamp World Cubes fikrinin uyarlaması. Küp izleri ve çift halkalar Wyvern esinli; Vamp Trails/Shockwave aktarımı değiller.',
     'CI / CPU yazılımsal render. Düşük kare hızı performans testi değildir. Görüntü zamanlaması korunur.',16)
# Add a separate, permanent caption bar without covering or synthesizing the actual framebuffer.
real=Path(sys.argv[1]).resolve()
assert real.is_file()
bar=Image.new('RGB',(1280,70),'#18151f');d=ImageDraw.Draw(bar)
d.text((20,8),'GERÇEK BLACKLIST  |  BOŞ YEREL DÜNYA / OTOMATİK TEST',font=fonts['tag'],fill='#e5d8ff')
d.text((20,40),'Kafes: Vamp fikri uyarlaması  •  Küp izleri + çift halkalar: Wyvern esinli',font=fonts['small'],fill='#c9c2d6')
bar.save(work/'bar.png');realclip=work/'real.mp4'
subprocess.run([ffmpeg,'-hide_banner','-loglevel','error','-y','-i',str(real),'-i',str(work/'bar.png'),'-filter_complex','[0:v]scale=1280:650:force_original_aspect_ratio=decrease,pad=1280:650:(ow-iw)/2:(oh-ih)/2:black[game];[game]pad=1280:720:0:70:black[canvas];[canvas][1:v]overlay=0:0[out]','-map','[out]','-an','-fps_mode','vfr','-c:v','libx264','-preset','fast','-crf','23','-pix_fmt','yuv420p',str(realclip)],check=True)
chapters.append({'seconds':elapsed,'title':'Gerçek BlackList: GUI + izole efektler','type':'actual_client'})
clips.append(realclip)
concat=work/'concat.txt';concat.write_text(''.join(f"file '{p.resolve()}'\n" for p in clips))
target=out/'Vamp-BlackList-modul-denetimi.mp4'
# Normalize timestamps and container timescale only. No optical flow, fabricated frames or speed-up.
subprocess.run([ffmpeg,'-hide_banner','-loglevel','error','-y','-f','concat','-safe','0','-i',str(concat),'-c','copy','-movflags','+faststart',str(target)],check=True)
(out/'chapters.json').write_text(json.dumps(chapters,ensure_ascii=False,indent=2)+'\n')
# Embed the same chapter list in the MP4, rather than only an external index.
raw=target.read_bytes(); h=raw.index(b'mvhd')+4
if raw[h] == 0:
    scale,ticks=struct.unpack('>II',raw[h+12:h+20])
else:
    scale=struct.unpack('>I',raw[h+20:h+24])[0];ticks=struct.unpack('>Q',raw[h+24:h+32])[0]
metadata=[';FFMETADATA1','title=Vamp → BlackList: 35 kayıt / kaynak denetimi + gerçek istemci',
          'comment=Kaynak kartları oynanış değildir. Orijinal Vamp çalıştırılmadı. Gerçek BlackList çekimi ayrı bölümdedir.']
for i,c in enumerate(chapters):
    end=round(chapters[i+1]['seconds']*1000) if i+1<len(chapters) else round(ticks/scale*1000)
    metadata+=['[CHAPTER]','TIMEBASE=1/1000',f"START={round(c['seconds']*1000)}",f'END={end}',f"title={c['title']}"]
f=work/'chapters.ffmeta';f.write_text('\n'.join(metadata)+'\n')
new=target.with_name('chaptered.mp4')
subprocess.run([ffmpeg,'-hide_banner','-loglevel','error','-y','-i',str(target),'-i',str(f),'-map','0:v','-map_metadata','1','-map_chapters','1','-c','copy','-movflags','+faststart',str(new)],check=True)
new.replace(target)

Path('docs/vamp-audit/video-chapters.md').write_text('# Video bölümleri\n\n'+'\n'.join(f"- {int(c['seconds'])//60:02d}:{int(c['seconds'])%60:02d} — {c['title']}" for c in chapters)+'\n')
print(target, target.stat().st_size, hashlib.sha256(target.read_bytes()).hexdigest(),flush=True)
