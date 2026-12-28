"""Embed navigation and cut Wings from the actual recording; never generate gameplay."""
import json,struct,subprocess,sys,hashlib
from pathlib import Path
import imageio_ffmpeg
ff=imageio_ffmpeg.get_ffmpeg_exe()
video=Path(sys.argv[1]); chapters=json.loads(Path(sys.argv[2]).read_text())
out=Path('release/vamp-original');out.mkdir(parents=True,exist_ok=True)
s=video.read_bytes();h=s.index(b'mvhd')+4
if s[h]==0:scale,ticks=struct.unpack('>II',s[h+12:h+20])
else:scale=struct.unpack('>I',s[h+20:h+24])[0];ticks=struct.unpack('>Q',s[h+24:h+32])[0]
duration=ticks/scale
meta=[';FFMETADATA1','title=Original Vamp - real moving visual showcase','comment=Owner supplied source. Capture-only hooks; original effect code unchanged. Automated disposable local world. Not a BlackList port or gameplay benchmark.']
for i,c in enumerate(chapters):
 end=chapters[i+1]['seconds'] if i+1<len(chapters) else duration
 meta+=['[CHAPTER]','TIMEBASE=1/1000',f"START={round(c['seconds']*1000)}",f'END={round(end*1000)}',f"title={c['title']}"]
m=out/'chapters.ffmeta';m.write_text('\n'.join(meta)+'\n')
full=out/'Vamp-gercek-modul-gosterimi.mp4'
subprocess.run([ff,'-v','error','-y','-i',str(video),'-i',str(m),'-map','0:v','-map_metadata','1','-map_chapters','1','-c','copy','-movflags','+faststart',str(full)],check=True)
start=chapters[1]['seconds'];end=chapters[4]['seconds']
wing=out/'Vamp-Wings-Angel-Demon-Energy.mp4'
subprocess.run([ff,'-v','error','-y','-ss',str(start),'-i',str(video),'-t',str(end-start),'-an','-map_metadata','-1','-fps_mode','vfr','-c:v','libx264','-preset','fast','-crf','22','-pix_fmt','yuv420p','-movflags','+faststart',str(wing)],check=True)
for p in [full,wing]:
 subprocess.run([ff,'-v','error','-i',str(p),'-f','null','-'],check=True)
 print(p,p.stat().st_size,hashlib.sha256(p.read_bytes()).hexdigest(),hashlib.md5(p.read_bytes()).hexdigest())
print('Duration:',duration,'Wings:',end-start)
index=['# Orijinal Vamp — gerçek hareketli gösterim','',
 'Bu video açıklama slaytı değil; çalıştırılan orijinal Vamp kaynaklarının gerçek Minecraft framebuffer kaydıdır. 30 farklı görsel modül, kapalı karşılaştırma ve ek stil örnekleriyle toplam 35 sahne.','',
 'Wings kısa klibi Angel / Demon / Energy stillerini; duruş, çevresinde dönen kamera, yürüme, koşma ve zıplamayı içerir. Tam videoda her seferinde yalnızca bir modül açıktır.','',
 'Boş yerel dünyada otomatik hareket kullanıldı. Orijinal efekt/renderer kodu değiştirilmedi; kamera, giriş ve kayıt için yardımcı hooklar eklendi. Video sessizdir.','',
 '## Bölümler','']
for c in chapters:
 t=int(c['seconds']);index.append(f"- {t//60:02d}:{t%60:02d} — {c['title']}")
index+=['', '## Sınırlar',
 '- Kaynak kodundaki kayıtları açmak, bütün seçeneklerin eksiksiz doğrulandığı anlamına gelmez. Kill Effects için Cards/Frost/Soul örnekleri var; diğer stiller gösterilmedi.',
 '- Target Reticle ve Hit Particles için yerel test domuzu kullanıldı; bütün tetikleme koşullarının veya efektin her karede görünmesinin garantisi yok.',
 '- Glass Hands sahnesi F5 gövde görünümünü gösterir; birinci şahıs el görünümünü bu sahne doğrulamaz.',
 '- Küçük üst bant modül ve hareketi adlandırır. Dünyadaki görüntüler sentetik değil; hızlandırma, ara kare üretimi veya efekt taklidi yok.',
 '- Görünen komut mesajları saat ayarı ve test hayvanı oluşturma/temizlemeye aittir; gerçek sunucu oynanışı değildir.',
 '- Bu görüntüler orijinal Vamp içindir; BlackList’e eklenmiş olduğu anlamına gelmez. Önceki eklenen/eklenmeyen listesi geçerli.',
 '- Kaynakta World Cubes fikrinin BlackList Visual Fusion içindeki kısmi uyarlaması var; videodaki orijinal World Cubes renderer’ı BlackList’e aktarılmadı.']
Path('docs/vamp-audit/ORIGINAL-RUNTIME.md').write_text('\n'.join(index)+'\n')
