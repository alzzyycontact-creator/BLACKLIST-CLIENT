# Referans client modülleri — seçim ve inceleme listesi

Bu liste 67 Client, Tenacity ve Hypergamy dosyalarının statik incelenmesine dayanır; **oyunda çalıştırılarak doğrulanmış özellikler listesi değildir**. Hypergamy JAR'ı çalıştırılmadan 401 sınıfı Java'ya geri çıkarıldı; sınıf adları, ayarlar ve kayıtlar incelendi. Çıktı asıl yazılmış kaynak kodun birebir kopyası değildir. Larp 2.3.2 de kontrol edildi; Blacklist'le aynı adlı birçok kaynak var, ancak aynı ad aynı davranış garantisi değildir.

**İşaretler:** `Yeni aday` = Blacklist'te aynı adlı bağımsız modül bulunamadı; başka bir özellik içinde benzeri olabilir. `Benzer var` = Blacklist'te ilgili özellik/modül var, ancak aynı seçenekleri veya kaliteyi sunduğu kanıtlanmadı. `Kontrol` = davranış kapsamı yeterince doğrulanmadı. Bir özelliği seçmek için numarasını yazman yeterli. Hiçbiri henüz bu listeden eklenmedi.

## Önce istenmiş işler

- **İ1 — Anti Inv Leak:** Hypergamy No Inventory Leak, gerçek item yerine seçilen sahte itemleri hotbar, birinci şahıs eller ve isteğe bağlı envanter ekranlarında gösterebilir. Eldeki item adını gizleme ve sayıyı maskeleme seçenekleri de var. Sunucuya giden envanter bilgisini gizlemez; bütün ekranların gizlendiği de test edilmeden garanti edilemez. `Yeni aday`
- **İ2 — Legit Mode açılmıyor:** Blacklist'te açılabilir modu koruyup giriş yolunu ve tuş olaylarını incelemek, sorunu yeniden üretip düzeltmek gerekiyor. Şu an varsayılan tuş `/`, üç ardışık basışın her biri 400 ms içinde olmalı. `/` sohbetle çakışabilir; bu tek başına arızanın kanıtlanmış nedeni değil. `Hata`
- **İ3 — CS bıçak/skin:** Tenacity'de CS bıçakları, elde tutuş, çekiş/vuruş ve inspect animasyonu açıklanıyor. Blacklist'te Bayonet, Stiletto, Butterfly, Karambit ve beş finish var. Ek model/kaplamalar ve animasyonlar ayrı ayrı seçilip test edilmeli. `Benzer var`
- **İ4 — BL logo crosshair:** Blacklist'te Custom Crosshair var ama hazır BL logosu seçeneği yok; gerçek logo esas alınabilir. `Yeni seçenek`
- **İ5 — GUI ve ana menü tasarım önerisi:** 67 kategori panelleri ve Tenacity liquid-glass görünümü için iki ayrı seçilebilir tasarım, uygulamadan önce sunulacak. `Tasarım aşaması`

## 67 Client — inceleme listesi

### Ayrı özellik olarak adaylar ve karşılaştırılması gerekenler

- **67-01 — ChatMacro:** Kısayolla önceden tanımlanmış sohbet mesajı/komutu gönderir. `Kontrol`
- **67-02 — Inv Totem:** Envanter açıkken tıklamalarla totemi taşır. Blacklist AutoTotem/HoverTotem var; davranış aynı olmayabilir. `Benzer var`
- **67-03 — Double Anchor:** İki kez hızlı anchor şarj/patlatma dizisi. Blacklist'te Auto Anchor ve Anchor Macro var. `Benzer var`
- **67-04 — Mace Bomber:** Düşerken tam şarjlı mace vuruşunu zamanlar. Blacklist'te Mace/Elytra Mace var; aynı davranış kesin değil. `Benzer var`
- **67-05 — Mace Swap:** Saldırırken mace'e geçer. Blacklist'te mace ile ilgili modüller mevcut. `Benzer var`
- **67-06 — ArmorTrimHider:** Zırh desenlerini gizler veya değiştirir. `Yeni aday`
- **67-07 — AutoTPA:** Seçilen kişiye belirli aralıkla `/tpa` veya `/tpahere` gönderir; kaynakta tekrarlı istek olarak tanımlı. Sunucu kurallarına dikkat. `Yeni aday`
- **67-08 — AutoWalk:** Karakteri otomatik ileri yürütür. `Yeni aday`
- **67-09 — CoordSnapper:** Baktığın bloğun veya oyuncunun koordinatını kısayolla panoya kopyalar. `Yeni aday`
- **67-10 — CustomGlint:** Büyü parıltısının rengini veya tarzını değiştirir. `Yeni aday`
- **67-11 — FakeRoles:** Kendi görünen rol etiketini sahte olarak değiştirir; Blacklist Fake Rank mevcut. `Benzer var`
- **67-12 — FakeStats:** Görsel olarak sahte bakiye ve sıralama gösterir; gerçek bakiyeyi değiştirmez. `Kontrol`
- **67-13 — GambleRigger:** Dispenser/dropper içeriğini otomatik taşıyan bir kumar arayüzü aracı; gerçek ödül sonucu kontrolünü garanti etmez. Blacklist'teki casino özellikleri ayrıca karşılaştırılmalı. `Kontrol`
- **67-14 — NameProtect:** Görüntülerde oyuncu adlarını gizler/değiştirir. `Yeni aday`
- **67-15 — SkinProtect:** Kaynakta skinleri görüntüde değiştirerek kimliği gizleme olarak tanımlı. `Yeni aday`
- **67-16 — SpawnerProtect:** Yabancı yaklaşınca spawner toplamayı, saklamayı ve çıkmayı amaçlar; yanlış tetiklenme ve eşya kaybı riski nedeniyle çok dikkatli test gerektirir. `Yeni aday`
- **67-17 — WeatherNotifier:** Hava durumu değişince bildirim gösterir. `Yeni aday`
- **67-18 — BlockEntityESP:** İstemciye ulaşan block entity verilerine göre nesneleri işaretler. Blacklist StorageESP/ESP ile kapsamı karşılaştırılmalı. `Benzer var`
- **67-19 — BlockESP:** Seçilen blokları duvar arkasından işaretler. Blacklist XRay ve başka bulma modülleri var. `Benzer var`
- **67-20 — MobESP:** Mobları işaretler. Blacklist ESP ile ayarlar karşılaştırılmalı. `Benzer var`
- **67-21 — PlayerESP:** Oyuncuları işaretler. Blacklist ESP mevcut. `Benzer var`
- **67-22 — RegionMap:** DonutSMP bölge haritasını HUD'da gösterir; sunucuya özel. `Yeni aday`
- **67-23 — SpawnerNametags:** Spawner türünü ve etkinleşme mesafesini gösterir. `Kontrol`
- **67-24 — CustomBlockOutline:** Bakılan bloğa animasyonlu/parlak çerçeve ekler. Blacklist Block Overlay mevcut. `Benzer var`
- **67-25 — CustomAccessories:** Pelerin, iz, aura ve taç gibi kozmetikler. Blacklist'te ilgili kozmetiklerin bir kısmı var. `Benzer var`
- **67-26 — 67JumpCircles:** Zıplayınca zemine 67 işaretli efekt basar; BL logosuyla uyarlanabilir. `Benzer var`
- **67-27 — HitParticles:** İsabette tema parçacıkları çıkarır. `Benzer var`
- **67-28 — Media/StaffNames/Icons:** Kodda sadece placeholder kayıt olarak görünüyor; çalıştığı kanıtlanmadı. `Yer tutucu`
- **67-29 — ConfigShare:** Kaynakta sadece placeholder kayıt; Blacklist'teki yerel profil dışa/içe aktarma ile aynı değildir. `Yer tutucu`

### 67'de olan ve bizde de benzer modül bulunanlar

- **67-30 — AimAssist:** Hedefe yumuşak nişan desteği.
- **67-31 — Anchor Macro:** Anchor yerleştirme/şarj/patlatma otomasyonu.
- **67-32 — Auto Crystal:** Kristal yerleştirme ve kırma.
- **67-33 — Auto Totem:** Totemi ele yerleştirme.
- **67-34 — Elytra Swap:** Elytra ve göğüslük değiştirme.
- **67-35 — HitBox:** Hedef hitbox ayarları; sunucunun gerçek hitbox'ını büyüttüğü varsayılmamalı.
- **67-36 — Hover Totem:** Üzerine gelinen totemi kuşanma.
- **67-37 — Shield Breaker:** Kalkan tutan hedefe balta seçme.
- **67-38 — Triggerbot:** Nişangâhtaki hedefe otomatik saldırı.
- **67-39 — AutoClicker:** Otomatik tıklama.
- **67-40 — CustomCrosshair:** Nişangâh şekillerini değiştirme.
- **67-41 — CustomFOV:** Görüş açısını değiştirme.
- **67-42 — FakePay:** Görsel/yerel sahte ödeme gösterimi.
- **67-43 — FastUse:** Eşya kullanım gecikmelerini azaltma.
- **67-44 — FreeLook:** Oyuncuyu döndürmeden kamera etrafına bakma.
- **67-45 — Freecam:** Kamerayı karakterden ayırma.
- **67-46 — NameTags:** Özel isim etiketleri.
- **67-47 — StaffList:** Yetkili listesi gösterme; tespit yöntemleri farklı olabilir.
- **67-48 — Zoom:** Tuşla yakınlaştırma.
- **67-49 — Chunk Finder:** Belirli chunk sinyallerini işaretleme.
- **67-50 — DebugHoleESP:** Güvenli PvP deliklerini gösterme.
- **67-51 — FullBright:** Karanlıkta daha parlak görünüm.
- **67-52 — StorageESP:** Sandık, varil ve shulker gibi depoları işaretleme.
- **67-53 — SusChunkFinder:** Chunk aktivite ipuçlarını gösterme; metotlar farklı olabilir.
- **67-54 — MotionBlur:** Kamera hareketinde bulanıklık.
- **67-55 — HUD:** Taşınabilir HUD öğeleri.
- **67-56 — SpotifyHUD:** Şarkı bilgisini HUD'da gösterme; oynatıcı/kontrol desteği farklı olabilir.
- **67-57 — SwingSpeed:** El/eşya sallanma hızını değiştirme.
- **67-58 — ClickGUI:** Client modül menüsünü açma.

## Hypergamy — yeni veya farklı olabilecekler

- **H-01 — No Inventory Leak:** İ1'de ayrıntılı anlatılan sahte eşya gösterimi. `Yeni aday`
- **H-02 — Glass:** Oyuncuyu renkli/yarı saydam, parlayan kenarlı cam gibi gösterir; GUI cam efekti değil. `Yeni aday`
- **H-03 — Custom Glint:** Eşya üzerine animasyonlu holografik parıltı. `Yeni aday`
- **H-04 — Item Outline:** Eldeki eşyanın etrafına neon çizgi. `Yeni aday`
- **H-05 — Custom Tools:** 3D veya hayalet görünümlü alet modelleri ve görsel efektler. `Yeni aday`
- **H-06 — Custom Totem:** Animasyonlu görünümlü totem modelleri. `Kontrol`
- **H-07 — Rocket Skins:** Havai fişek roketlerine yerel görünümler. `Yeni aday`
- **H-08 — Pearl Trajectory:** Ender pearl uçuş yolunu ve tahmini düşüş noktasını çizer. `Kontrol`
- **H-09 — Spawner Notifier:** Yakındaki spawner için bildirim ve ışık işareti gösterir. `Benzer var`
- **H-10 — Block Notifier:** Seçilen bloklar görüldüğünde bildirim verir. `Kontrol`
- **H-11 — BlockEntity ESP:** Yakındaki block entity'leri çerçeveler. `Benzer var`
- **H-12 — Block ESP:** Seçilen blokları işaretler, bitişikleri birleştirebilir. `Benzer var`
- **H-13 — Sus Chunk V3:** Ametist büyümesi yoğunluğunu olası chunk sinyali olarak gösterir; kesin üs tespiti değildir. `Benzer var`
- **H-14 — Clear Water:** Su altı sisini azaltarak görüşü açar. `Kontrol`
- **H-15 — Clean Join Screen:** Dünyaya girişte varsayılan yazıyı gizler. `Yeni aday`
- **H-16 — 3D Character:** Arayüzde ayrıntılı karakter ve isteğe bağlı dönen logo gösterimi. `Benzer var`
- **H-17 — Hand Aura:** El ve eldeki eşyaya parlak aura/çizgi ekler. `Benzer var`
- **H-18 — Block Break FX:** Kırılan blok için parçalar, çatlak parıltısı ve patlama efekti. `Yeni aday`
- **H-19 — Rain Visual:** Gerçek hava durumunu değiştirmeden görsel 3D yağmur ekler. `Kontrol`
- **H-20 — Circuit Lines:** Oyuncu çevresinde parlayan devre çizgileri. `Yeni aday`
- **H-21 — Halo:** Kafa üzerinde parlayan halka. `Kontrol`
- **H-22 — Block Trail:** Üzerinden geçilen blokların aydınlanıp sönmesi. `Yeni aday`
- **H-23 — Landing Ring:** Yere inince logo taşıyan halka. `Benzer var`
- **H-24 — Skybox:** Resim tabanlı nebula, galaksi ve fırtına gibi gökyüzleri. `Benzer var`
- **H-25 — Lyrics Sky:** Şarkı sözlerini büyük biçimde gökyüzünde gösterir. Blacklist WorldLyrics mevcut; sunum farklı. `Benzer var`
- **H-26 — Weapon Inspector:** Kılıç/kazma modelleri, inspect ve çekiş animasyonları, kaplamalar. `Benzer var`
- **H-27 — Name Protect:** İsimleri yerel olarak değiştirir. `Yeni aday`
- **H-28 — Skin Protect:** Skin, pelerin ve elytra dokularını yerel değiştirir. `Yeni aday`
- **H-29 — Car:** Görsel araç modelleri. Kullanıcının önceki talebi gereği **motorsiklet eklenmeyecek**. `Kapsam dışı araçlar olabilir`
- **H-30 — HUD Keystrokes:** Hareket tuşları ve fare tıklamalarını gösterir. `Kontrol`
- **H-31 — HUD CPS Counter:** Saniyedeki tıklama sayısını ve grafiğini gösterir. `Kontrol`
- **H-32 — HUD Reach Display:** Son vuruş mesafesini gösterir. `Kontrol`
- **H-33 — HUD Combo Counter:** Art arda yapılan vuruşları sayar. `Kontrol`
- **H-34 — HUD Armor:** Zırh ve eşya dayanıklılığını gösterir. `Kontrol`
- **H-35 — Auto Relog:** Belirlenen can değerinde çıkıp son sunucuya yeniden bağlanmayı amaçlar; Blacklist AutoReconnect/AutoDisconnect var. `Benzer var`
- **H-36 — Donut:** Kaynak açıklaması 'coming soon'; uygulanmış özellik olarak sayılmamalı. `Yer tutucu`

Hypergamy'de ayrıca Custom Skys, Block Overlay, Wings, Custom Crosshair, Fullbright, Stretched Res, Target HUD, Hitbox, Spotify HUD, Time Changer, Emotes, Capes, Discord Presence, Mob ESP, Storage ESP, Chunk Scanner, Motion Scanner, Motion Blur, Freecam, Freelook, Staff List, Auto Tool, Light Debug, Sus Chunks, Anchor Macro ve Auto Crystal kayıtları var; Blacklist'te aynı adlı veya benzer özellikler zaten mevcut. İlgili seçeneklerin aynı olup olmadığı ayrı inceleme gerektirir. Hypergamy'deki Double Anchor için 67-03'e bak.

## Tenacity — işlevsel ve görsel adaylar

### Kullanım, hareket, dünya ve kozmetik

- **T-01 — Snap Tap:** Zıt hareket tuşları basılıyken en son basılan yönü öne çıkarır. `Yeni aday`
- **T-02 — Jump Reset:** Geri tepme alınca zıplamayı tetiklemeyi amaçlar. `Yeni aday`
- **T-03 — Move Fix:** Hareket yönünü belirli açılara oturtur. `Kontrol`
- **T-04 — Water Speed:** Su içinde hareketi hızlandırmayı amaçlar. `Yeni aday`
- **T-05 — Anti Vanish:** Yakında görünür oyuncu yokken gelen etkileşim sesi/efektlerinden uyarı üretir; sunucu bilgi göndermiyorsa kesin tespit yapamaz. `Yeni aday`
- **T-06 — Auto Sell Axe:** Hotbar'da balta seçip sol tıklamayı basılı tutmayı amaçlar. `Kontrol`
- **T-07 — Creamy Keys:** Tuş basışlarında mekanik klavye sesleri çalar. `Yeni aday`
- **T-08 — Music Visualiser:** Müziğe tepki veren dalga, eşitleyici ve halka görselleri sunmayı amaçlar; medya erişimi test edilmeli. `Yeni aday`
- **T-09 — Crystal Shader:** End Crystal için cam, neon ve hologram gibi stiller. `Kontrol`
- **T-10 — Name Scrambler:** İsimleri sürekli değişen karakterlere dönüştürür. `Yeni aday`
- **T-11 — Death Waypoint:** Son ölüm yerini işaretler. `Yeni aday`
- **T-12 — Compass:** Ekranda yön göstergesi. `Kontrol`
- **T-13 — Player Transparency:** Oyuncu ve zırhı buzlu cam gibi gösterir; Hypergamy H-02'ye benzer. `Yeni aday`
- **T-14 — Skeleton ESP:** Oyuncuların içinde iskelet çizgileri gösterir. `Kontrol`
- **T-15 — Crosshair Halo:** Nişangâhta hedef/soğuma durumuna tepki veren halka. `Kontrol`
- **T-16 — World Style:** Dünyaya Frost, Cyber, Anime gibi görsel stiller ve yansıma uygular. `Benzer var`
- **T-17 — Seasonal Hand:** Mevsimlik el shader/görünümleri. `Kontrol`
- **T-18 — Seasonal Sky:** Mevsimlik gökyüzleri. `Benzer var`
- **T-19 — Sky Visuals:** Bulut, güneş, ay ve takımyıldızlı gökyüzü. `Benzer var`
- **T-20 — Name Protect:** Ekran yazıları ve etiketlerde isim değiştirme. `Yeni aday`
- **T-21 — Skin Protect:** Skinleri yerel varsayılan skinle değiştirir. `Yeni aday`
- **T-22 — Auto Relog:** Kod açıklamasına göre Y -5 altına düşünce yeniden bağlanmayı amaçlar; H-35'ten farklı tetikleyici. `Benzer var`
- **T-23 — Auto Tpahere:** Hedefe tekrarlı teleport isteği gönderir; 67-07'ye benzer. `Yeni aday`
- **T-24 — Spawner Protect:** Spawner kurtarma/saklama ve çıkış otomasyonu; 67-16 ile aynı güvenlik uyarısı geçerli. `Yeni aday`
- **T-25 — Knifes:** CS2 bıçak modelleri ve çekiş, vuruş, inspect animasyonları. Blacklist Sword Skins ile aynı seçenekler garanti değil. `Benzer var`

### Dünya ve karakter görselleri

- **T-26 — Afterimages:** Koşarken silinen holografik kopyalar.
- **T-27 — Butterflies:** Çevrende parlayan kelebekler.
- **T-28 — Constellation:** Yakındaki oyuncuları yıldız çizgileriyle bağlar.
- **T-29 — Crown:** Oyuncu başlarında parlayan taç.
- **T-30 — 3D Damage Pops:** Vurulan kişiden çıkan hareketli 3D hasar rakamları.
- **T-31 — Devil Horns:** Kafayı takip eden parlayan şeytan boynuzları.
- **T-32 — Dragon Tail:** Sallanan dikenli ejderha kuyruğu.
- **T-33 — Electric Arcs:** Koşarken beden ve zemin arasında elektrik arkları.
- **T-34 — Energy Shield:** Hasar alınan noktada altıgen kalkan efekti.
- **T-35 — Hit Hearts:** Vurulan hedeften kalp parçacıkları.
- **T-36 — Jetpack Flames:** Elytra uçuşunda sırtta jet alevleri.
- **T-37 — Jump Bubbles:** Zıplamada ayak altında kabarcık halkası.
- **T-38 — Floating Name Ring:** İsimlerin oyuncu başı çevresinde dönmesi.
- **T-39 — Pet Orb:** Gözlü, oyuncuyu takip eden küçük küre.
- **T-40 — Rainbow Road:** Ayak altında açılan gökkuşağı yolu.
- **T-41 — Sakura Petals:** Çevrede dönen ve düşen kiraz çiçeği yaprakları.
- **T-42 — Sword Glint:** Bıçak üstünden geçen yıldız parıltısı.
- **T-43 — Cape Glow:** Sırtta akışkan ışıklı pelerin görünümü.
- **T-44 — Crit Sparks:** Kritik vuruşta kıvılcım patlaması.
- **T-45 — Footprints:** Yürüyen oyuncuların ardında parlayan ayak izleri.
- **T-46 — Ground Rings:** Ayak altından dışarı doğru yayılan halkalar.
- **T-47 — Hit Ripple:** Vurulan hedeften şok dalgaları.
- **T-48 — Hit Vignette:** Hasarda ekran kenarlarının titreşmesi.
- **T-49 — Holo Ring:** Hedefin çevresinde holografik işaret halkaları.
- **T-50 — Land Impact:** Düşüş sonrası yere inince toz ve dalga efekti.
- **T-51 — Light Pillar:** Uzak oyuncular üzerinde ışık sütunları.
- **T-52 — Low HP Frost:** Can azalınca ekran kenarlarında buzlanma.
- **T-53 — Orbit Orbs:** Çevrende eğik yörüngelerde dönen parlak küreler.
- **T-54 — Shield Bubble:** Hasarda parlayan enerji küresi.
- **T-55 — Slash Trails:** Vurulan hedefte hilal biçimli kılıç izi.
- **T-56 — Soul Burst:** Öldürmede ışık sütunu ve yükselen ruhlar; Blacklist KillFX ile karşılaştırılmalı.
- **T-57 — Speed Lines:** Hızlı harekette ekran kenarında çizgiler.
- **T-58 — Spirit Aura:** Oyuncu etrafında dönen büyülü ışıklar.
- **T-59 — Totem Pop:** Totem patlayınca altın renkli kabuk ve kıvılcım.
- **T-60 — Screen Bokeh:** Ekranda bulanık ışık küreleri.
- **T-61 — Cinematic Bars:** Sinematik siyah ekran şeritleri.
- **T-62 — Galaxy Ring:** Ayak altında dönen yıldızlı galaksi halkası.
- **T-63 — Ghost Trail:** Hareket eden oyuncu ardında silinen hayalet kopyalar.
- **T-64 — Hex Wings:** Parlayan altıgen panellerden oluşan kanatlar.
- **T-65 — Holo Grid:** Çevrende tarama ışıklı holografik zemin.
- **T-66 — Ice Crown:** Baş üstünde buz kristali taç.
- **T-67 — Lanterns:** Oyuncuyu takip eden uçan fenerler.
- **T-68 — Mana Aura:** Beden etrafında mana tabakası ve kıvılcımlar.
- **T-69 — Rune Orbit:** Çevrende dönen parlayan rünler.
- **T-70 — Hit Shockwave:** Vuruşta renkli kırılmalı şok dalgası.
- **T-71 — Silk Ribbons:** Oyuncu etrafında uçuşan ipek kurdeleler.
- **T-72 — Star Dust:** Yürürken çıkan yıldız tozu.
- **T-73 — Black Hole:** Omuz yanında yüzen küçük kara delik.
- **T-74 — Comet Halo:** Kafa üstünde dolanan kuyruklu yıldızlar.
- **T-75 — Floating Katana:** Oyuncu yanında yüzen hayalet katana.
- **T-76 — Glitch Aura:** Piksel bozulması ve RGB ayrışma efekti.
- **T-77 — Kitsune Tails:** Hareket eden ruh ateşi tilki kuyrukları.
- **T-78 — Lightning Aura:** Beden çevresinde yıldırımlar.
- **T-79 — Petal Vortex:** Oyuncu etrafında yükselen çiçek girdabı.
- **T-80 — Phoenix Wings:** Hafifçe çırpan alevli kanatlar.
- **T-81 — Starfall:** Çevrede düşen kayan yıldızlar.
- **T-82 — Water Ripples:** Adımlarda su dalgası görünümü.
- **T-83 — Arrows:** Oyuncuları nişangâh çevresindeki oklarla gösterir.
- **T-84 — Fireflies:** Oyuncu çevresinde ateşböcekleri.
- **T-85 — Step Tiles:** Üzerine basılan blokları aydınlatıp söndürür; H-22'ye benzer.

T-26–T-85 için not: Bunlar kaynak açıklamalarına göre ayrı görsel fikirlerdir. Blacklist HitFX, KillFX, JumpFX, Trails, Wings, Ambient Particles, SelfVisuals ve kozmetiklerde benzer efektler olabilir; birebir aynı olup olmadıkları görsel test edilmedi.

### Mevsimlik / eğlence görselleri

- **T-86 — Reindeer Antlers:** Geyik boynuzları, kulaklar ve kırmızı burun.
- **T-87 — Candy Cane Trail:** Arkanda kırmızı-beyaz şeker kamışı şeridi.
- **T-88 — Festive Kill Effect:** Öldürmede kar taneleri ve buz halkası.
- **T-89 — Frosty Breath:** Ağızdan soğuk nefes buharı.
- **T-90 — Gift Burst:** Vurulan yerden hediye kutuları ve konfeti.
- **T-91 — Gingerbread Steps:** Yürürken kurabiye şeklinde ayak izleri.
- **T-92 — Holly Wreath:** Baş üstünde süslü yeşil çelenk.
- **T-93 — Jingle Sparkles:** Hareket ederken zil ve altın parıltılar.
- **T-94 — Mistletoe:** Yakındaki oyuncunun üstünde ökse otu süsü.
- **T-95 — Northern Star:** Baş üstünde ışınlı yıldız.
- **T-96 — Ornament Orbit:** Çevrende dönen parlak yılbaşı topları.
- **T-97 — Santa Hat:** Sallanan Noel şapkası.
- **T-98 — Snow Globe:** Oyuncuyu çevreleyen karlı cam küre.
- **T-99 — Snowfall:** Görsel 3D kar yağışı ve birikme.
- **T-100 — Christmas Lights:** Oyuncuya veya bakılan bloğa dolanan ışıklar.
- **T-101 — Bat Swarm:** Çevrende uçan yarasalar.
- **T-102 — Floating Candles:** Baş üstünde yüzen mumlar.
- **T-103 — Ghost Companions:** Oyuncu çevresinde küçük hayaletler.
- **T-104 — Haunted Trail:** Arkada mor-yeşil hayalet izi.
- **T-105 — Pumpkin Head:** Işıklı oyulmuş kabak kafası.
- **T-106 — Skull Kill Effect:** Öldürmede duman içinden yükselen kafatası.
- **T-107 — Soul Flames:** Beden çevresinde mavi ruh alevleri.
- **T-108 — Spider Web:** Ekran kenarlarında örümcek ağı ve örümcek.
- **T-109 — Spooky Fog:** Ayak çevresinde yoğun sis.
- **T-110 — Witch Hat:** Eğri cadı şapkası.
- **T-111 — Snowfall FX:** Rüzgâr, kar birikimi ve ayak iziyle katmanlı kar efekti.

Tenacity'de ayrıca Aim Assist, Anchor Macro, Auto Crystal, Auto Totem, Auto Sell, Home Macro, Freecam, Jump Circles, Elytra Motion, Fly, Inventory Move, Jesus, No Jump Delay, No Slow, Speed, Target ESP, Ambient Particles, Aura, Wings, Freelook, Sprint, Auto Eat, Auto Respawn, Auto Tool, Aspect Ratio, Block Highlight, Crosshair, Custom FOV, Damage Numbers, ESP, Fullbright, Item ESP, Kill Effects, Nametags, No Fire, No Weather, Swing Animations, Time Changer, Tracers, View Model, Zoom, China Hat, Motion Blur, Storage ESP, Trails ve Sus Chunk Finder gibi bizde aynı adlı/benzerleri bulunanlar da var. **WorldModules.java içinde Anti AFK, Base Finder, Spawner ESP ve Staff Alert sınıfları da var, fakat baktığım ana modül kayıt listesinde doğrudan çağrılmıyorlar; menüde etkin oldukları doğrulanmadı.**

## Kaynakları kurtarma ve güvenlik notları

- Hypergamy JAR'ı kaynak olarak değil, derlenmiş sınıflar olarak geldi. Decompiler 401 Java sınıfı üretti; gerçek kaynak isimleri, yorumlar ve proje düzeni kaybolabilir. Minecraft isimleri `class_...` gibi eşleme gerektirebilir; '0 decompile hatası' = 'sorunsuz derlenir' demek değildir.
- 67 kaynaklarında 39 dosyaya yayılan 49 adet `return temp` veya `StringConcatFactory.makeConcatWithConstants<...>` gibi tespit edilmiş decompile kalıntısı var. Bu yalnızca aranan iki örüntünün sayımıdır; tüm hataların sayısı değildir. `ClickGuiScreen.state()` örneğinde tanımsız `temp` dönüyor. Onarılabilir ama build ve oyun testleri gerekir.
- Tenacity ve 67 metadata'sı lisansı `All-Rights-Reserved` olarak gösteriyor; Hypergamy metadata'sı da aynı lisansı belirtiyor. Birebir kod/model/doku kullanmadan önce kullanım izni/lisansı doğrulanmalı; aksi durumda davranışı referans alarak özgün uygulama hazırlanabilir.
- İncelenen referans JAR/ZIP dosyaları çalıştırılmadı ve otomatik güvenlik taraması yapılmadı. Kötü amaçlı olmadıkları söylenemez. Kullanıcı verisi veya üçüncü taraf URL'leri kaynaklardan client'a taşınmamalı.
- Şu ana kadar liste ve decompile analizi dışında client koduna değişiklik yapılmadı; yeni JAR yüklenmedi ve Drive'dan dosya silinmedi.
