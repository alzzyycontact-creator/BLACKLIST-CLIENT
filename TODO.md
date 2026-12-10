# Bekleyen işler

Sahibinin söylediği, henüz yapılmamış işler. Sırayla ele alınacak.

## 1. Bots — Noble botları bozuk, baştan yazılacak

> "botlar yine bozuk skidlemişsin nobleden"

Bots sayfasındaki beş bot (`SwordPvPBot`, `CrystalPvPBot`, `SmpBot`, `MacePvPBot`,
`UhcBot`) Noble'dan taşınmış kod. Sahibi bunları **skid** olarak görüyor ve
çalışmadıklarını söylüyor. Tek tek yeniden yazılacak:

- `CrystalPvPBot` — crystal aura + anchor + pearl, Noble'ın `NobleSmpBridge`
  ve `NobleCrystal` motoruna bağlı; kendi motorumuz yazılmalı
- `MacePvPBot` — mace combo + elytra, `NobleBotModule` üzerinden çalışıyor
- `SwordPvPBot` — kılıç PvP, aynı sorun
- `SmpBot` — DonutSMP tarım, aynı sorun
- `UhcBot` — UHC, aynı sorun

Yaklaşım: `NobleBotModule` / `NobleBotSupport` / `NobleSmpBridge` /
`NobleUhcBridge` bağımlılığı kesilecek. Her bot kendi durum makinesiyle,
bizim `Module` + `Setting` API'sine yazılacak. `AnchorHunter` zaten bizim ve
`WorldAutomation` üzerinden çalışıyor — referans olarak o kullanılabilir.

## 2. Bots — kategori baştan tasarlanacak

> "botd kısmını BAŞTAN TASARLA DÜTÜNLAR DAHİLİ"

Bots sayfası sıfırdan tasarlanacak. Noble'dan gelen kategori yapısı
kopyalanmayacak; bizim kendi botlarımız için kart düzeni kurulacak.

## 3. Settings ekranı — sütun düzeni

> "sütünlu modülü baştan yap attığım fotoğraf gibi ayarlar modülü sütunlu olacak"

Referans: `/tmp/arena-coding-uploads/Screenshot_20261210_161926_Aerix Launcher.jpg`
(Style / Backdrop / Bloom sütunları, altta CONFIGS · 14 Enabled · Signature ·
Classic · Edit HUD · SAVE CONFIG).

İstenenler:
- Ayarlar ekranı **sütun tarzı** kartlar olacak
- Sütunların içinde **başka sayfaya geçen düğme olmayacak**
- 2. fotoğraftaki `EXIT` (ve üstündeki `GUI Settings` yazısı) **kaldırılacak**
- "Original panel menüye geçince emote olsun" — orijinal panelden çıkınca
  emote/selamlama geçişi; "visual original GUI'den kopup sütunluya dönüşme"
  istenmiyor

Not: `SettingsView.layoutCustomContent()` tek bir override olarak kalmalı;
ikinci bir tanım `ac504d9`'da CI'ı kırmıştı.

## 4. 3D model seçim ekranı — Hats gibi

> "3d seçim ekranı şey player modeli Hats varya bizdeki Hats onun gibi yap"

Player Model seçimi, mevcut `HatCatalogPicture` ekranıyla aynı düzende olacak:
3D önizleme kartları, dönen model, isim etiketi. `MenuPlayerModel` zaten
`PlayerEntityModel` ile 3D çiziyor; eksik olan seçim ekranının kart ızgarası.

## 5. SusChunkFinder — yüzde ve blok tabanlı, bypass'a dayanıklı

> "paleskada 1 mod var ne kadar yüzdelikte base var onu gösteriyo o modülü
> felan yapabilirsin sus chunku vs düzelt"

Pameska'nın `SusChunkFinder`'ı bizimkinden farklı çalışıyor: bloğa bakıp yüzde
üretiyor, bizimki amethist/ışık ipuçlarına bakıyor. Referans ayarlar:

- `Range (chunks)`, `Scan speed (chunks/tick)`, `Rescan delay (ticks)`,
  `Skip scanned chunks`, `Rescan all chunks`
- `Min % to highlight`, `Max highlights`, `Max distance`
- `Flat at world bottom`, `Marker at base height`, `Corner indicator`,
  `Base indicator at %`
- `Hover info`, `Chat alert`, `Alert sound`, `Alert at %`
- `Flag live players`, `Ignore friends`, `Player chat alert`,
  `Player alert sound`, `Player flag time (s)`
- `Ignore structures`, `Region map`, `Map radius (chunks)`, `Map cell size`

İşaretlediği blok türleri: cobweb, rail, yapı blokları, ahşap, çit, oyuncu
bıraktığı bloklar, shipwood, trial core, tuff, copper, dark oak, dark oak çit.

Bypass notu: sahibi ekran görüntülerinde `bypass suschunk` kullanıldığını
söyledi — yani sunucuda bu tarama fark edilmemeli. Pameska `LIVE_RELIABILITY`
ve `FILL_NEAREST` sabitleriyle bunu yapıyor.

## Bitti (preview.7, main `de3b507`)

- Bıçak ölçeği artık **0.4× – 2.5×** (eskiden 0.7–1.3 idi, fark edilmiyordu)
- **Tracers titremesi bitti** — uç artık tick pozisyonuna sabitleniyor
- **Holes ESP silindi**
- **Cave Analyzer düzeltildi** — artık sadece etrafında oyuncu bloğu olan havayı işaretliyor
- **Motion Scanner silindi** — boş yerlere base diyordu
- **Christmas Cash / Make It Rain / Santa's Bag silindi** — client-side sahteydi
- **Light Debug 8 renk ayarı** — ışık bandı başına bir renk
- **Base yüzdesi Base Finder'a taşındı**
- Base finding modülleri artık **Base Finding** sekmesinde
- 26 ESP modülü F3 olmadan çiziliyor

## Sırada

1. **Bots** — Noble botları baştan yazılacak (skid)
2. **Bots kategorisi** baştan tasarım
3. **Settings sütun düzeni**
4. **3D model seçimi** (Hats gibi)
5. **Emote eski panel**
6. **Base yüzdesinin motora bağlanması** — ayarlar Base Finder'da hazır ama `bt.java` henüz okumuyor
