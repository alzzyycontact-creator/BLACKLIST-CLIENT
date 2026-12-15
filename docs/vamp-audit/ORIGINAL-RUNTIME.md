# Orijinal Vamp — gerçek hareketli gösterim

Bu video açıklama slaytı değil; çalıştırılan orijinal Vamp kaynaklarının gerçek Minecraft framebuffer kaydıdır. 30 farklı görsel modül, kapalı karşılaştırma ve ek stil örnekleriyle toplam 35 sahne.

Wings kısa klibi Angel / Demon / Energy stillerini; duruş, çevresinde dönen kamera, yürüme, koşma ve zıplamayı içerir. Tam videoda her seferinde yalnızca bir modül açıktır.

Boş yerel dünyada otomatik hareket kullanıldı. Orijinal efekt/renderer kodu değiştirilmedi; kamera, giriş ve kayıt için yardımcı hooklar eklendi. Video sessizdir.

## Bölümler

- 00:00 — OFF / baseline
- 00:09 — Wings / Angel
- 00:20 — Wings / Demon
- 00:30 — Wings / Energy
- 00:41 — China Hat
- 00:51 — Halo
- 01:02 — Shield
- 01:13 — Energy
- 01:23 — Trails
- 01:34 — Footsteps
- 01:44 — Shockwave
- 01:54 — Grid
- 02:05 — Fireflies
- 02:15 — Firefly Swarm
- 02:26 — Cyber
- 02:36 — Constellation
- 02:47 — Aurora
- 02:57 — Petals
- 03:08 — Lanterns
- 03:19 — Stardust
- 03:29 — Mist
- 03:40 — Block Overlay
- 03:50 — World Cubes
- 04:01 — Shader Skies
- 04:11 — Fog Blur
- 04:22 — Glass Hands
- 04:33 — Chams
- 04:43 — Swing Speed
- 04:53 — Time Changer
- 05:04 — Target Reticle
- 05:14 — Hit Particles
- 05:25 — Kill Effects / Cards
- 05:35 — Kill Effects / Frost
- 05:46 — Kill Effects / Soul
- 05:57 — Puddles

## Sınırlar
- Kaynak kodundaki kayıtları açmak, bütün seçeneklerin eksiksiz doğrulandığı anlamına gelmez. Kill Effects için Cards/Frost/Soul örnekleri var; diğer stiller gösterilmedi.
- Target Reticle ve Hit Particles için yerel test domuzu kullanıldı; bütün tetikleme koşullarının veya efektin her karede görünmesinin garantisi yok.
- Glass Hands sahnesi F5 gövde görünümünü gösterir; birinci şahıs el görünümünü bu sahne doğrulamaz.
- Küçük üst bant modül ve hareketi adlandırır. Dünyadaki görüntüler sentetik değil; hızlandırma, ara kare üretimi veya efekt taklidi yok.
- Görünen komut mesajları saat ayarı ve test hayvanı oluşturma/temizlemeye aittir; gerçek sunucu oynanışı değildir.
- Bu görüntüler orijinal Vamp içindir; BlackList’e eklenmiş olduğu anlamına gelmez. Önceki eklenen/eklenmeyen listesi geçerli.
- Kaynakta World Cubes fikrinin BlackList Visual Fusion içindeki kısmi uyarlaması var; videodaki orijinal World Cubes renderer’ı BlackList’e aktarılmadı.

## Videolar
- [Wings kısa gösterim — 32 saniye](https://drive.google.com/file/d/1LLw6uUyxPxc_d_JS5bVp6IpA32FgXjMz/view)
- [Tam gerçek modül gösterimi — 6:08](https://drive.google.com/file/d/1roqbhw1rPUPseePy5IDXgb2ozexjWcXN/view)

## Teknik doğrulama
- Kayıt kaynak commit: `35b8f0190ebb47de79f18eee9d09e48d20dbc4ad`.
- CI run `49624812711`: build, runtime ve encode başarılı; log `VAMP_SHOWCASE_PASS scenes=35` ile tamamlandı. İşin toplam sonucu yalnızca büyük ekran görüntüsü arşivinin 45 MB Git-blob sınırını aşması nedeniyle başarısız; video ve log blobları öncesinde başarıyla saklandı. Sonraki workflow bu arşivi Actions artifact içinde tutup Git-blob adımını atlar.
- Runtime log blob: `91d78eb247a399961df4c2401e80a438bf1def75`.
- Ham video blob: `aac863a916a7aeaec4087bfedae1ad1eaf3e82ad`.
- Bölümler blob: `9b3b7a9d9083b46ce8968b433492c0e9866cc42f`.
- Orijinal dosyaların hash doğrulaması: `87e1237cbf618690affa51f1d45fbb8321a4dc30`; özgün kaynaklardan yalnızca fabric.mod.json'a kayıt mixin listesi eklenmiş.
- Tam video: 960×540, H.264, 367.96 saniye, 27,477,264 bayt. SHA256 `90f164b578794002b8c376ef11cf0867433d7c9ae9b07d93036542d510c39f3d`.
- Wings klibi: 3,286,035 bayt. SHA256 `5ba6326e604360476ad9e8e7c1e90ad0a632b9e9a80be33f3e5b3b9099fa163d`.
- Her iki dosyanın baştan sona FFmpeg decode kontrolü hatasız. Drive yüklemelerinin MD5 değerleri yerel dosyalarla eşleşiyor.
- Kare incelemesi Wings'in üç stilini, ön/arka açıları, yürüyüşü, Halo/Shield/Trails/Aurora/Puddles ve Kill Effects Cards görüntüsünü doğruladı. Bütün modüllerin bütün ayarları için tam görsel doğrulama iddiası değildir.
