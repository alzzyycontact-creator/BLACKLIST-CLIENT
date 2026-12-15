# Vamp → BlackList: tek tek modül denetimi

**35 kayıt:** 13 çekirdek kayıt + 22 VisualBridge görseli. Vamp+ iç ayardır; Menu ve Configs düğmedir. 35 ayrı aç/kapa efekti denmiyor.
**Birebir aktarılan: 0. Kısmi uyarlama: 3 kayıt (aynı GUI işinin iki ayar kaydı dahil). Aktarılmayan: 32.**
İsim benzerliği bir aktarım kanıtı değildir. Kaynakta açıklanan davranış, orijinal Vamp’ı çalıştırıp doğruladığım anlamına gelmez.
Arşiv: `VampClient-source-nokey-noobf.zip`; SHA-256: `cd7fc3b123776a37c6733845d58cf2c52a60faf36ebd8cd3c3ce3fce03d1cca4`.

## Video nasıl okunmalı?
Her modül için ad/açıklama/durum kartı vardır. Kartlar oynanış değildir; aktarılmayan modüller için efekt taklidi üretilmedi. Gerçek BlackList kaydı ayrı bölümde açıkça etiketlenir. Otomatik yürüyüş/zıplama yalnızca boş yerel test dünyasında gösterimdir.

## Liste

### 01. Vamp+ — KISMİ UYARLAMA
Client temasını, vurgu renklerini ve GUI açılmasını yönetir; kaynakta iç modüldür.

Eclipse menü fikri yeniden yazıldı; Vamp+ modülü veya tema motoru aktarılmadı.
- Vamp kaynak: `src/main/java/vamp/module/modules/client/VampPlusModule.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/gui/ModernGuiController.java` (aktarılmış olduğu anlamına gelmez).

### 02. Menu — KISMİ UYARLAMA
Menü boyutu, sesler, oyuncu önizlemesi ve arka plan bulanıklığı ayarlarıdır.

Eclipse özel ayarları, önizleme ve fare takibi BlackList API ile yazıldı; birebir seçenek eşitliği yok.
- Vamp kaynak: `src/main/java/vamp/module/modules/client/MenuModule.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/gui/SettingsView.java` (aktarılmış olduğu anlamına gelmez).

### 03. Configs — AKTARILMADI
Kurulumları kaydetme ve paylaşma sayfasını açan düğmedir; aç/kapa modülü değildir.

BlackList kendi profil/config sayfasını kullanıyor; Vamp ConfigStore aktarılmadı.
- Vamp kaynak: `src/main/java/vamp/module/modules/client/ConfigsModule.java`

### 04. HUD — AKTARILMADI
Saat, bilgi, oyuncu, koordinat, yön ve açık modülleri HUD üzerinde gösterir.

BlackList HUD korundu; Modern/Nurik/Velka görünümleri Wyvern referanslı, Vamp değil.
- Vamp kaynak: `src/main/java/vamp/module/modules/render/HUDModule.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/HudModule.java` (aktarılmış olduğu anlamına gelmez).

### 05. Target HUD — AKTARILMADI
Hedef oyuncu/canlı bilgisini ekranda gösterir.

BlackList TargetHUD mevcut; aynı isim Vamp aktarımı anlamına gelmiyor.
- Vamp kaynak: `src/main/java/vamp/module/modules/render/TargetHUDModule.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/TargetHUD.java` (aktarılmış olduğu anlamına gelmez).

### 06. World Cubes — KISMİ UYARLAMA
Dünyaya sabit, parlayan üç boyutlu kafes çizgileri oluşturur.

Visual Fusion içindeki Vamp World Lattice: sınırlı yarıçap, geçiş ve yerel bloom. Orijinal renderer aktarılmadı.
- Vamp kaynak: `src/main/java/vamp/module/modules/render/WorldCubes.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/VisualFusion.java` (aktarılmış olduğu anlamına gelmez).

### 07. Fog Blur — AKTARILMADI
Uzak sahneyi mesafeye göre bulanıklaştırır; geçiş, kalite ve renk ayarları vardır.

BlackList Fog bir benzer alan; Vamp mesafe-bulanıklığı GPU zinciri eklenmedi.
- Vamp kaynak: `src/main/java/vamp/module/modules/render/FogBlur.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/DistanceFog.java` (aktarılmış olduğu anlamına gelmez).

### 08. Glass Hands — AKTARILMADI
Ellere ve isteğe bağlı gövdeye buzlu cam, renk ve kenar ışıması uygular.

Hand Chams var; Vamp frosted-glass/GlassBody uygulaması eklenmedi.
- Vamp kaynak: `src/main/java/vamp/module/modules/render/GlassHands.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/HandChams.java` (aktarılmış olduğu anlamına gelmez).

### 09. Shader Skies — AKTARILMADI
Animasyonlu shader gökyüzleri, yıldız, renk ve hız seçenekleri sunar.

BlackList Sky Shader ve CustomSky mevcut; Vamp shader paketi alınmadı.
- Vamp kaynak: `src/main/java/vamp/module/modules/render/ShaderSkies.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/SkyShader.java` (aktarılmış olduğu anlamına gelmez).

### 10. Puddles — AKTARILMADI
Yerde su birikintileri, yansıma ve dalgacık çizer. Sınıf adı ShaderRain olsa da bu sürümde yağmur yağdırmaz.

Vamp yansıma/su birikintisi zinciri yok. Mevcut WetGround/RealisticWater onun aktarımı değil.
- Vamp kaynak: `src/main/java/vamp/module/modules/render/ShaderRain.java`

### 11. Chams — AKTARILMADI
Oyunculara renkli dolgu, desen, kontur ve isteğe bağlı duvar arkası görünüm uygular.

BlackList Chams korundu; Vamp Chams desenleri/renderer aktarılmadı.
- Vamp kaynak: `src/main/java/vamp/module/modules/render/Chams.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/Chams.java` (aktarılmış olduğu anlamına gelmez).

### 12. Swing Speed — AKTARILMADI
Görünen kol sallama animasyonunun süresini değiştirir; saldırı hızı garantisi değildir.

Vamp SwingSpeed veya ilgili mixin BlackList’e eklenmedi.
- Vamp kaynak: `src/main/java/vamp/module/modules/render/SwingSpeed.java`

### 13. Time Changer — AKTARILMADI
Günün görünen saatini yerel olarak değiştirir; sunucu saatini değiştirmez.

BlackList TimeChanger mevcut; Vamp uygulaması aktarılmadı.
- Vamp kaynak: `src/main/java/vamp/module/modules/world/TimeChanger.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/TimeChanger.java` (aktarılmış olduğu anlamına gelmez).

### 14. Mist — AKTARILMADI
Oyuncunun çevresinde mesafeyle yoğunlaşan renkli sis oluşturur.

Vamp Mist görsel sistemi yok; BlackList Fog aynı uygulama değil.
- Vamp kaynak: `src/main/java/vamp/visuals/MistModule.java`

### 15. Shockwave — AKTARILMADI
Zıplama veya yere inişte zeminde yayılan dalga üretir.

Visual Fusion halkaları Wyvern esinli; bunlar Vamp Shockwave aktarımı değil. JumpFX de ayrı.
- Vamp kaynak: `src/main/java/vamp/visuals/Modules.java`

### 16. Fireflies — AKTARILMADI
Çevrede yere yakın süzülen ve yanıp sönen ateşböcekleri çizer.

Ambient Particles gibi mevcut parçacıklar Vamp Fireflies aktarımı sayılmadı.
- Vamp kaynak: `src/main/java/vamp/visuals/FirefliesModule.java`

### 17. Firefly Swarm — AKTARILMADI
Oyuncuları izleyen, çevrelerinde asılı duran ateşböceği sürüsü oluşturur.

Vamp sürü ve takip algoritması eklenmedi.
- Vamp kaynak: `src/main/java/vamp/visuals/FirefliesModule.java`

### 18. Cyber — AKTARILMADI
Yalnızca dik açılı dönüşler yapan parlayan devre çizgileri üretir.

Vamp Cyber efekti eklenmedi.
- Vamp kaynak: `src/main/java/vamp/visuals/CyberModule.java`

### 19. Wings — AKTARILMADI
Oyuncu sırtına melek, şeytan veya enerji kanatları çizer.

BlackList Wings korunuyor; Vamp kanat geometrisi/modları aktarılmadı.
- Vamp kaynak: `src/main/java/vamp/visuals/WingsModule.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/Wings.java` (aktarılmış olduğu anlamına gelmez).

### 20. China Hat — AKTARILMADI
Baş üstünde parlayan, yarı saydam konik şapka çizer.

BlackList China Hat mevcut; Vamp şapka renderer’ı aktarılmadı.
- Vamp kaynak: `src/main/java/vamp/visuals/ChinaHatModule.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/ChinaHat.java` (aktarılmış olduğu anlamına gelmez).

### 21. Halo — AKTARILMADI
Baş üzerinde sallanan ve eğilen ışıklı hale ile kıvılcımlar oluşturur.

Mevcut hale/şapka seçenekleri Vamp Halo aktarımı değil.
- Vamp kaynak: `src/main/java/vamp/visuals/HaloModule.java`

### 22. Shield — AKTARILMADI
Oyuncunun çevresine ışıklı ızgarası ve darbesi olan enerji küresi çizer.

Sadece görseldir; hasar koruması sağlamaz. Vamp Shield eklenmedi.
- Vamp kaynak: `src/main/java/vamp/visuals/ShieldModule.java`

### 23. Constellation — AKTARILMADI
Süzülen yıldızları ince ışıklı çizgilerle birbirine bağlar.

Vamp yıldız ağı eklenmedi.
- Vamp kaynak: `src/main/java/vamp/visuals/ConstellationModule.java`

### 24. Aurora — AKTARILMADI
Gökyüzüne akan kutup ışığı perdeleri ve isteğe bağlı yıldızlar çizer.

Vamp Aurora modülü eklenmedi; mevcut gökyüzü efektleri ayrı.
- Vamp kaynak: `src/main/java/vamp/visuals/AuroraModule.java`

### 25. Petals — AKTARILMADI
Çevrede aşağı süzülen çiçek yaprakları veya ağaç yaprakları oluşturur.

Vamp Petals ve yaprak animasyonları eklenmedi.
- Vamp kaynak: `src/main/java/vamp/visuals/PetalsModule.java`

### 26. Lanterns — AKTARILMADI
Yukarı doğru süzülen ışıklı gök fenerleri oluşturur.

Vamp Lanterns eklenmedi.
- Vamp kaynak: `src/main/java/vamp/visuals/LanternsModule.java`

### 27. Stardust — AKTARILMADI
Çevrede belirip sönen küçük parlayan yıldızlar oluşturur.

Vamp Stardust eklenmedi; genel parçacıklarla aynı sayılmadı.
- Vamp kaynak: `src/main/java/vamp/visuals/StardustModule.java`

### 28. Grid — AKTARILMADI
Araziyi takip eden ışıklı zemin ızgarası ve dışa yayılan darbe dalgası çizer.

World Cubes kafesinden farklıdır. Visual Fusion zemin-topolojisi Grid aktarımı değildir.
- Vamp kaynak: `src/main/java/vamp/visuals/GridModule.java`

### 29. Energy — AKTARILMADI
Oyuncu gövdesinden yukarı yükselen ışık şeritleri çizer.

Vamp Energy eklenmedi.
- Vamp kaynak: `src/main/java/vamp/visuals/Modules.java`

### 30. Block Overlay — AKTARILMADI
Bakılan bloğu renkli/parlayan biçimde vurgular; vanilla konturunu gizleyebilir.

BlackList Block Overlay mevcut; Vamp uygulaması aktarılmadı.
- Vamp kaynak: `src/main/java/vamp/visuals/Modules.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/BlockOverlay.java` (aktarılmış olduğu anlamına gelmez).

### 31. Target Reticle — AKTARILMADI
Bakılan oyuncu üzerinde nişan görselini yumuşakça gösterir ve gizler.

BlackList TargetAura benzer bir alan; Vamp reticle görseli/motoru eklenmedi.
- Vamp kaynak: `src/main/java/vamp/visuals/TargetModule.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/TargetAura.java` (aktarılmış olduğu anlamına gelmez).

### 32. Hit Particles — AKTARILMADI
İsabet konumunda yıldız biçimli parçacık patlaması oluşturur.

BlackList’in mevcut isabet efektleri Vamp Hit Particles aktarımı değil.
- Vamp kaynak: `src/main/java/vamp/visuals/HitParticlesModule.java`

### 33. Kill Effects — AKTARILMADI
Ölüm noktasında kart, buz, ruh, yıldırım, cam kırılması, havai fişek, kara delik, hortum, ateş, büyü çemberi, kalp veya mezartaşı bitiricisi oynatır.

BlackList KillFX mevcut; Vamp’ın bu 12 bitiricisi eklenmedi.
- Vamp kaynak: `src/main/java/vamp/visuals/KillEffectsModule.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/KillFX.java` (aktarılmış olduğu anlamına gelmez).

### 34. Trails — AKTARILMADI
Hareket arkasında ışık perdesi, çizgi veya kıvılcımlı iz bırakır.

BlackList Player Trail mevcut; Visual Fusion küp izi ise Wyvern esinli. Vamp Trails aktarılmadı.
- Vamp kaynak: `src/main/java/vamp/visuals/MotionModules.java`
- BlackList karşılık/uyarlama dosyası: `src/main/java/com/blacklist/module/modules/render/Trails.java` (aktarılmış olduğu anlamına gelmez).

### 35. Footsteps — AKTARILMADI
Yürürken zeminde zamanla kaybolan ışıklı ayak izleri bırakır.

Vamp Footsteps eklenmedi.
- Vamp kaynak: `src/main/java/vamp/visuals/MotionModules.java`

## Kendi yazdığım uyarlamanın sınırı
- Eclipse: ModernGuiController + SettingsView + ClickGuiMotion + PreviewLook. Vamp event/config/font/shader sistemi alınmadı.
- VisualFusion: World Cubes fikrine dayanan sabit kafes; FusionTimeline ile sınırlı geçmiş, yerel Render3D/bloom, dünya değişiminde temizleme.
- Aynı modüldeki Cube Echoes ve Jump Rings Wyvern esinli; Vamp portu diye sayılmadı.
- Emotes / Idle Emote bu arşivde kayıtlı değil; 35’lik listeye uydurma modül eklenmedi.
- Bu denetim yeni modül ekleme talebi değildir; önceki pakette ne olduğunu açıklayan kanıttır.
