# Seçilen A tasarımı — client uygulaması

Kullanıcı A taslağını seçti. Ek düzeltme: açılışta noktalar/parçalar değil gerçek
BL logosu olsun. Bu belge, önceki dört tema ve ana menü fotoğrafı belgelerinin
kullanım talimatlarının yerini alır. Website değiştirilmedi.

## Uygulanan yön

- Açılış: mevcut BL kaynağının tek parça, tam logosu; küçük yükselme, belirme ve
  ince ilerleme çizgisi. Logonun yerinde partikül/nokta efekti yok. Kaynakların
  gerçekten bitmesini bekleyen mevcut startup yaşam döngüsü korundu.
- Ana ekran: A'nın soldan hizalı düzeni, sağda gerçek BL işareti. Client,
  singleplayer, multiplayer, Minecraft ayarları, yerel hesap ve çıkış düğmeleri
  gerçek Minecraft widget'larıdır. İkinci bir “press to enter” kapısı yok.
- ClickGUI: geniş pencere, kategori rayı ve modül kartları. **Kartı tıklamak** veya
  sağ tıklamak ayarları açar; karttaki küçük anahtar modülü açar/kapatır.
- Modül ayarları 420 ms'de sağdan gelirken liste sola daralır. Liste ve kategori
  seçimi kullanılabilir kalır; tüm pencereyi kilitleyen küçük modal değildir.
  Paneldeki X veya Escape kapatır. Açık popup'lar önce kendi girdilerini alır.
- Dört palet kaldırıldı: Violet tek kimlik. Kaydedilmiş Midnight/Jade/Ember
  adları aynı kimliğe göçer; eski düzen adları hâlâ tek BlackList düzenine gider.
- Reddedilen Interface dashboard'unu oluşturan masonry/grup kodu kaldırıldı.
  Dişli, sağdaki **Photo** paneline gider. HUD/Account/Updates işlevleri korunur;
  eski renk/tema kart sayfası gösterilmez.
- Mevcut ilk/üçüncü şahıs materyal sistemi `SelfVisuals` profil kimliğini korur;
  görünür adı **Glass**, eski adları arama takma adlarıdır. Yeni Glass modülü
  kopyası veya ayrı Hands/Body modülü oluşturulmadı. Materyal render kodu bu GUI
  çalışmasında değiştirilmedi; bu test, dünyada Glass shader doğrulaması değildir.
- Eski ana menü karakteri fırlatma/dönüş geometrisi silinmedi/değiştirilmedi.
  Seçilen A ana ekranında karakter yerine BL işareti var.

## Kendi fotoğrafın

1. GUI'de üstte dişliye tıkla; **Photo → Choose photo…**.
2. PNG/JPG/JPEG seç. Dosya, Minecraft çalışma dizininin
   `config/blacklist-client/backgrounds/` klasörüne kopyalanır.
3. Native dosya seçici kullanılamıyorsa **Open photo folder**, dosyayı koy,
   **Refresh photo list**, **Photo** listesinden seç.
4. Tek seçili görsel GUI penceresinin iç dikdörtgenine çizilir; yuvarlatılmış dış
   çerçeveye ve pencere dışına taşmaz. Ana menüye, Minecraft Options'a veya oyun
   dünyasına duvar kâğıdı uygulanmaz. Eski Show On/Side Waves seçenekleri yok.
5. **Darken photo** okunabilirlik, **Image fit** Fill/Fit/Stretch, **Remove photo**
   standart görünüm içindir. Varsayılan karartma %68'dir. İçe aktarma tamamlanınca
   fotoğraf listesi/önizleme asenkron olarak yenilenir.
6. Aynı ayarlar, mevcut profil kimliği korunmuş **GUI Background** modülünde de
   bulunur; ikinci bir fotoğraf sistemi oluşturulmadı.

Bozuk dosyada son geçerli fotoğraf korunur. Güvenli dosya adı, magic bytes,
64 MiB/8192 px/40 MP sınırları ve asenkron mipmap/texture yaşam döngüsü korundu.
Kullanıcının kendi fotoğrafı henüz verilmedi; test videosundaki renkli test
resimleri kişisel nihai arka plan veya seçilebilir tema değildir.

## Doğrulama yöntemi

`.github/workflows/client-appearance.yml` Java 21 derlemesi ve tüm JUnit
testlerinden sonra gerçek Minecraft 1.21.11'i Xvfb/Mesa'da açar.
`ClientAppearanceReview` sadece `-Dblacklist.review.appearance=true` verilince
çalışır; normal oturumlarda otomatik tıklama veya dosya üretimi yapmaz.

Kontroller: gerçek açılış logosunun piksel maskesi; native ana ekran düğmesi;
kategori, arama, aç/kapat, sağ panel aç/kapat; gerçek dönüştürülmüş fare girdisiyle
slider sürükleme ve Photo popup seçimi; PNG/JPEG Fill/Fit/Stretch; karartma;
bozuk resimde son sağlam dokuyu koruma; None/devre dışı; ana menü/Options ve
pencere dışına fotoğraf sızmaması; azaltılmış hareket.

Kayıt, GuiRenderer sonrasındaki gerçek framebuffer karelerinden özgün zaman
aralıklarıyla oluşturulur; Pillow taslağı değildir. Windows native dosya diyaloğu,
fiziksel GPU/FPS ve tüm dünya/oyun modülü regresyonları bu testin kapsamı dışındadır.
Kesin çalıştırma sonucu ve teslim bağlantısı ayrı test makbuzuna yazılır.

## Son doğrulama ve video

Kaynak `8935fbe`, [çalıştırma 52772902773](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/52772902773):
**SUCCESS**. JUnit 86 test: **85 başarılı / 1 atlandı**, 0 hata/başarısızlık.
23 gerçek-client sahnesi tamamlandı. Açılış BL maskesindeki opak örneklerin %100'ü
framebuffer'da görüldü; test fotoğrafı dış-pencere eşleşmeleri 0. Gerçek fareyle
Dim 0 → 64 sürüklendi ve Photo popup'ından JPEG seçildi.

[Gerçek client test videosu — Drive](https://drive.google.com/file/d/1YaeyHDV_UCt3ktVw9Reo7kvX40dIJD6E/view)
77.96 saniye, 1280×800; 455 gerçek framebuffer örneği, özgün zamanlama.
947,239 byte, MD5 `efdbb8ab5725f5d7e058037a526fd88d`; Drive yüklemesi doğrulandı.
Video tamamen decode edildi. Bu bir yeni JAR teslimi değildir.
Detaylar: [SELECTED-A-TEST-RECEIPT.json](SELECTED-A-TEST-RECEIPT.json).
