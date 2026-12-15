#!/usr/bin/env python3
"""Audit the supplied source without running it. No source archive is committed.
Usage: python tools/build-vamp-audit.py SOURCE_ROOT ARCHIVE_ZIP
"""
import hashlib, json, re, sys
from pathlib import Path
root, archive = Path(sys.argv[1]), Path(sys.argv[2])
rows = [
('Vamp+', 'Client temasını, vurgu renklerini ve GUI açılmasını yönetir; kaynakta iç modüldür.', 'KISMİ UYARLAMA', 'Eclipse menü fikri yeniden yazıldı; Vamp+ modülü veya tema motoru aktarılmadı.', 'gui/ModernGuiController.java'),
('Menu', 'Menü boyutu, sesler, oyuncu önizlemesi ve arka plan bulanıklığı ayarlarıdır.', 'KISMİ UYARLAMA', 'Eclipse özel ayarları, önizleme ve fare takibi BlackList API ile yazıldı; birebir seçenek eşitliği yok.', 'gui/SettingsView.java'),
('Configs', 'Kurulumları kaydetme ve paylaşma sayfasını açan düğmedir; aç/kapa modülü değildir.', 'AKTARILMADI', 'BlackList kendi profil/config sayfasını kullanıyor; Vamp ConfigStore aktarılmadı.', ''),
('HUD', 'Saat, bilgi, oyuncu, koordinat, yön ve açık modülleri HUD üzerinde gösterir.', 'AKTARILMADI', 'BlackList HUD korundu; Modern/Nurik/Velka görünümleri Wyvern referanslı, Vamp değil.', 'module/modules/render/HudModule.java'),
('Target HUD', 'Hedef oyuncu/canlı bilgisini ekranda gösterir.', 'AKTARILMADI', 'BlackList TargetHUD mevcut; aynı isim Vamp aktarımı anlamına gelmiyor.', 'module/modules/render/TargetHUD.java'),
('World Cubes', 'Dünyaya sabit, parlayan üç boyutlu kafes çizgileri oluşturur.', 'KISMİ UYARLAMA', 'Visual Fusion içindeki Vamp World Lattice: sınırlı yarıçap, geçiş ve yerel bloom. Orijinal renderer aktarılmadı.', 'module/modules/render/VisualFusion.java'),
('Fog Blur', 'Uzak sahneyi mesafeye göre bulanıklaştırır; geçiş, kalite ve renk ayarları vardır.', 'AKTARILMADI', 'BlackList Fog bir benzer alan; Vamp mesafe-bulanıklığı GPU zinciri eklenmedi.', 'module/modules/render/DistanceFog.java'),
('Glass Hands', 'Ellere ve isteğe bağlı gövdeye buzlu cam, renk ve kenar ışıması uygular.', 'AKTARILMADI', 'Hand Chams var; Vamp frosted-glass/GlassBody uygulaması eklenmedi.', 'module/modules/render/HandChams.java'),
('Shader Skies', 'Animasyonlu shader gökyüzleri, yıldız, renk ve hız seçenekleri sunar.', 'AKTARILMADI', 'BlackList Sky Shader ve CustomSky mevcut; Vamp shader paketi alınmadı.', 'module/modules/render/SkyShader.java'),
('Puddles', 'Yerde su birikintileri, yansıma ve dalgacık çizer. Sınıf adı ShaderRain olsa da bu sürümde yağmur yağdırmaz.', 'AKTARILMADI', 'Vamp yansıma/su birikintisi zinciri yok. Mevcut WetGround/RealisticWater onun aktarımı değil.', ''),
('Chams', 'Oyunculara renkli dolgu, desen, kontur ve isteğe bağlı duvar arkası görünüm uygular.', 'AKTARILMADI', 'BlackList Chams korundu; Vamp Chams desenleri/renderer aktarılmadı.', 'module/modules/render/Chams.java'),
('Swing Speed', 'Görünen kol sallama animasyonunun süresini değiştirir; saldırı hızı garantisi değildir.', 'AKTARILMADI', 'Vamp SwingSpeed veya ilgili mixin BlackList’e eklenmedi.', ''),
('Time Changer', 'Günün görünen saatini yerel olarak değiştirir; sunucu saatini değiştirmez.', 'AKTARILMADI', 'BlackList TimeChanger mevcut; Vamp uygulaması aktarılmadı.', 'module/modules/render/TimeChanger.java'),
('Mist', 'Oyuncunun çevresinde mesafeyle yoğunlaşan renkli sis oluşturur.', 'AKTARILMADI', 'Vamp Mist görsel sistemi yok; BlackList Fog aynı uygulama değil.', ''),
('Shockwave', 'Zıplama veya yere inişte zeminde yayılan dalga üretir.', 'AKTARILMADI', 'Visual Fusion halkaları Wyvern esinli; bunlar Vamp Shockwave aktarımı değil. JumpFX de ayrı.', ''),
('Fireflies', 'Çevrede yere yakın süzülen ve yanıp sönen ateşböcekleri çizer.', 'AKTARILMADI', 'Ambient Particles gibi mevcut parçacıklar Vamp Fireflies aktarımı sayılmadı.', ''),
('Firefly Swarm', 'Oyuncuları izleyen, çevrelerinde asılı duran ateşböceği sürüsü oluşturur.', 'AKTARILMADI', 'Vamp sürü ve takip algoritması eklenmedi.', ''),
('Cyber', 'Yalnızca dik açılı dönüşler yapan parlayan devre çizgileri üretir.', 'AKTARILMADI', 'Vamp Cyber efekti eklenmedi.', ''),
('Wings', 'Oyuncu sırtına melek, şeytan veya enerji kanatları çizer.', 'AKTARILMADI', 'BlackList Wings korunuyor; Vamp kanat geometrisi/modları aktarılmadı.', 'module/modules/render/Wings.java'),
('China Hat', 'Baş üstünde parlayan, yarı saydam konik şapka çizer.', 'AKTARILMADI', 'BlackList China Hat mevcut; Vamp şapka renderer’ı aktarılmadı.', 'module/modules/render/ChinaHat.java'),
('Halo', 'Baş üzerinde sallanan ve eğilen ışıklı hale ile kıvılcımlar oluşturur.', 'AKTARILMADI', 'Mevcut hale/şapka seçenekleri Vamp Halo aktarımı değil.', ''),
('Shield', 'Oyuncunun çevresine ışıklı ızgarası ve darbesi olan enerji küresi çizer.', 'AKTARILMADI', 'Sadece görseldir; hasar koruması sağlamaz. Vamp Shield eklenmedi.', ''),
('Constellation', 'Süzülen yıldızları ince ışıklı çizgilerle birbirine bağlar.', 'AKTARILMADI', 'Vamp yıldız ağı eklenmedi.', ''),
('Aurora', 'Gökyüzüne akan kutup ışığı perdeleri ve isteğe bağlı yıldızlar çizer.', 'AKTARILMADI', 'Vamp Aurora modülü eklenmedi; mevcut gökyüzü efektleri ayrı.', ''),
('Petals', 'Çevrede aşağı süzülen çiçek yaprakları veya ağaç yaprakları oluşturur.', 'AKTARILMADI', 'Vamp Petals ve yaprak animasyonları eklenmedi.', ''),
('Lanterns', 'Yukarı doğru süzülen ışıklı gök fenerleri oluşturur.', 'AKTARILMADI', 'Vamp Lanterns eklenmedi.', ''),
('Stardust', 'Çevrede belirip sönen küçük parlayan yıldızlar oluşturur.', 'AKTARILMADI', 'Vamp Stardust eklenmedi; genel parçacıklarla aynı sayılmadı.', ''),
('Grid', 'Araziyi takip eden ışıklı zemin ızgarası ve dışa yayılan darbe dalgası çizer.', 'AKTARILMADI', 'World Cubes kafesinden farklıdır. Visual Fusion zemin-topolojisi Grid aktarımı değildir.', ''),
('Energy', 'Oyuncu gövdesinden yukarı yükselen ışık şeritleri çizer.', 'AKTARILMADI', 'Vamp Energy eklenmedi.', ''),
('Block Overlay', 'Bakılan bloğu renkli/parlayan biçimde vurgular; vanilla konturunu gizleyebilir.', 'AKTARILMADI', 'BlackList Block Overlay mevcut; Vamp uygulaması aktarılmadı.', 'module/modules/render/BlockOverlay.java'),
('Target Reticle', 'Bakılan oyuncu üzerinde nişan görselini yumuşakça gösterir ve gizler.', 'AKTARILMADI', 'BlackList TargetAura benzer bir alan; Vamp reticle görseli/motoru eklenmedi.', 'module/modules/render/TargetAura.java'),
('Hit Particles', 'İsabet konumunda yıldız biçimli parçacık patlaması oluşturur.', 'AKTARILMADI', 'BlackList’in mevcut isabet efektleri Vamp Hit Particles aktarımı değil.', ''),
('Kill Effects', 'Ölüm noktasında kart, buz, ruh, yıldırım, cam kırılması, havai fişek, kara delik, hortum, ateş, büyü çemberi, kalp veya mezartaşı bitiricisi oynatır.', 'AKTARILMADI', 'BlackList KillFX mevcut; Vamp’ın bu 12 bitiricisi eklenmedi.', 'module/modules/render/KillFX.java'),
('Trails', 'Hareket arkasında ışık perdesi, çizgi veya kıvılcımlı iz bırakır.', 'AKTARILMADI', 'BlackList Player Trail mevcut; Visual Fusion küp izi ise Wyvern esinli. Vamp Trails aktarılmadı.', 'module/modules/render/Trails.java'),
('Footsteps', 'Yürürken zeminde zamanla kaybolan ışıklı ayak izleri bırakır.', 'AKTARILMADI', 'Vamp Footsteps eklenmedi.', ''),
]
# Resolve constructor names to exact source files, then verify every registered entry.
constructors = {}
for p in (root/'src/main/java/vamp').rglob('*.java'):
    text = p.read_text()
    for m in re.finditer(r'super\(\s*(?:TextValue\.of\()?"([^"\n]+)"', text):
        constructors[m[1]] = str(p.relative_to(root))
registry = (root/'src/main/java/vamp/module/ModuleRegistry.java').read_text()
core = re.findall(r'this\.register\(new\s+(?:[\w]+\.)*(\w+)\(', registry)
visual = re.findall(r'ALL\.add\(new\s+(\w+)\(', (root/'src/main/java/vamp/visuals/Modules.java').read_text())
assert len(core) == 13 and len(visual) == 22
assert len(rows) == 35 and len({r[0] for r in rows}) == 35
out=[]
for i,(name,description,status,note,blacklist) in enumerate(rows,1):
    source=constructors[name]
    if blacklist: assert (Path('src/main/java/com/blacklist')/blacklist).is_file()
    out.append(dict(number=i,name=name,description=description,status=status,note=note,source=source,
                    source_sha256=hashlib.sha256((root/source).read_bytes()).hexdigest(),blacklist_source=blacklist))
data={'archive':archive.name,'archive_sha256':hashlib.sha256(archive.read_bytes()).hexdigest(),
      'scope':'13 core registry entries (including internal Vamp+ and Menu/Configs buttons) + 22 VisualBridge entries; source inspection, not original-client runtime verification',
      'source_root':'vamp','exact_ports':0,'partial_adaptations':3,'not_ported':32,'modules':out}
p=Path('docs/vamp-audit');p.mkdir(parents=True,exist_ok=True)
(p/'modules.json').write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n')
lines=['# Vamp → BlackList: tek tek modül denetimi','',
       '**35 kayıt:** 13 çekirdek kayıt + 22 VisualBridge görseli. Vamp+ iç ayardır; Menu ve Configs düğmedir. 35 ayrı aç/kapa efekti denmiyor.',
       '**Birebir aktarılan: 0. Kısmi uyarlama: 3 kayıt (aynı GUI işinin iki ayar kaydı dahil). Aktarılmayan: 32.**',
       'İsim benzerliği bir aktarım kanıtı değildir. Kaynakta açıklanan davranış, orijinal Vamp’ı çalıştırıp doğruladığım anlamına gelmez.',
       f"Arşiv: `{archive.name}`; SHA-256: `{data['archive_sha256']}`.",'',
       '## Video nasıl okunmalı?',
       'Her modül için ad/açıklama/durum kartı vardır. Kartlar oynanış değildir; aktarılmayan modüller için efekt taklidi üretilmedi. Gerçek BlackList kaydı ayrı bölümde açıkça etiketlenir. Otomatik yürüyüş/zıplama yalnızca boş yerel test dünyasında gösterimdir.', '',
       '## Liste','']
for r in out:
    lines += [f"### {r['number']:02d}. {r['name']} — {r['status']}",r['description'], '',r['note'],f"- Vamp kaynak: `{r['source']}`"]
    if r['blacklist_source']:lines += [f"- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/{r['blacklist_source']}` (aktarılmış olduğu anlamına gelmez)."]
    lines += ['']
lines += ['## Kendi yazdığım uyarlamanın sınırı',
          '- Eclipse: ModernGuiController + SettingsView + ClickGuiMotion + PreviewLook. Vamp event/config/font/shader sistemi alınmadı.',
          '- VisualFusion: World Cubes fikrine dayanan sabit kafes; FusionTimeline ile sınırlı geçmiş, yerel Render3D/bloom, dünya değişiminde temizleme.',
          '- Aynı modüldeki Cube Echoes ve Jump Rings Wyvern esinli; Vamp portu diye sayılmadı.',
          '- Emotes / Idle Emote bu arşivde kayıtlı değil; 35’lik listeye uydurma modül eklenmedi.',
          '- Bu denetim yeni modül ekleme talebi değildir; önceki pakette ne olduğunu açıklayan kanıttır.']
(p/'README.md').write_text('\n'.join(lines)+'\n')
print('PASS: 13 core + 22 visuals; 35 source-resolved entries; 3 partial, 32 not ported')
