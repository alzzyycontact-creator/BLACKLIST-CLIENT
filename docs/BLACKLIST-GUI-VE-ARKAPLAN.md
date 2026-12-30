# BlackList GUI ve Custom Background

> **Tarihsel / geçersiz tasarım yönü:** dört tema ve ana menü fotoğrafı kullanıcı
> tarafından reddedildi. Yeni seçilen A ve GUI içi fotoğraf kullanımı için
> [SELECTED-A-GUI.md](SELECTED-A-GUI.md) belgesini kullanın. Aşağıdaki eski test
> kaydı, bu tasarımın kullanıcı tarafından kabul edildiği anlamına gelmez.

## Kapsam

Web sitesine dokunulmadı. Mevcut dalın client kaynaklarına önceki Eclipse
arayüzünün kategori ana sayfası ve modül paneli seçilerek uyarlandı; tarihsel
client kaynağı komple bu dalın üzerine kopyalanmadı. Glass/Skies modülleri,
ana menü karakterinin fırlatma/dönüş kodu ve diğer oyun modülleri değiştirilmedi.

- Kullanıcıya açık tek ClickGUI düzeni **BlackList**. Eski Classic/Panel/Eclipse
  profil adları bu düzene geçer. Eski profildeki diğer ayarlar korunur.
- Ana sayfa: gerçek BL logosu, kategoriler, arama, Configs/Settings erişimi.
- Modüle sol tık aç/kapat; sağ tık ayarlar; geri düğmesi kategori ana sayfasına döner.
- Gerçek karakter/cosmetics önizlemesi sağda; sürükleyerek döndürme.
- Settings → GUI Settings → BlackList themes:
  **BlackList Violet**, **Midnight Blue**, **Jade**, **Ember**.
  Bunlar aynı GUI'nin koordine renk paletleridir, ayrı GUI seçenekleri değildir.
- Açık/koyu görünüm ve özel Primary/Secondary renkleri korunur. Açık zemindeki
  BL logosu okunabilir koyu renkle çizilir.

## Kendi arka planını kullanma

1. Visuals → **Custom Background** modülünü aç.
2. Minecraft çalışma dizinindeki `config/blacklist-client/backgrounds/` klasörüne
   PNG/JPG/JPEG dosyanı koy. Client içindeki klasör açma düğmesi de kullanılabilir.
3. **Refresh images** ve ardından **Image** seçimi.
4. **Fill** ekranı doldurur ve kenarlardan kırpar; **Fit** resmin tamamını gösterir
   (oran farklıysa boş şeritler); **Stretch** ekran oranına esnetir.
5. **Dim** karartma yüzdesi; **Show On** yalnızca ana menü veya tüm dünya dışı
   menüler. Bu bir oyun dünyası sky/duvar kâğıdı modülü değildir.
6. **None** veya modülü kapatmak standart arka planı geri getirir.

Geçersiz bir dosya seçilirse hata durumu gösterilir; varsa son geçerli resim
korunur. İlk resim de yüklenememişse standart arka plan kalır. Dosya boyutu en
fazla 64 MiB; tek kenar 8192 px ve toplam 40 MP sınırı vardır.

Bu revizyonda native dosya seçicinin PNG/JPG/JPEG filtreleri ayrı desenlere
ayrıldı. Thumbnail okuması da sınırlandırıldı; gereğinden büyük bir dosya için
önce bütün dosyanın belleğe alınması önlendi. Devre dışı modülün durum metninin
eski resim adında kalması düzeltildi.

## Tekrar üretilebilir kontrol

`.github/workflows/client-appearance.yml`:

1. Java 21 ile `./gradlew build`: bütün JUnit testleri ve remap.
2. Xvfb + Mesa yazılım OpenGL ile gerçek `runClient`.
3. Yalnızca `-Dblacklist.review.appearance=true` verildiğinde otomasyon çalışır.
   Normal kullanıcı oturumunda resim oluşturma, otomatik tıklama, kayıt veya
   otomatik kapatma YOKTUR. Testi kendi kişisel run/config dizininde çalıştırma.
4. `ClientAppearanceReview` PNG/JPEG, Fill/Fit/Stretch, Dim, bozuk dosya,
   None/yeniden yükleme/kapatma ve ekran kapsamı senaryolarını çalıştırır.
   Arama, modül toggle ve sağ tık ayarlar gerçek ekran giriş yolundan geçer.
5. `VisualFrameMixin` gerçek GuiRenderer sonrasındaki framebuffer'ı kaydeder.
   `tools/encode-appearance-review.py` bilinen arka plan renklerini sunulan
   piksellerden kontrol eder; karelerin orijinal zamanlamasıyla MP4 üretir.
   Görüntü HTML maketi veya fotoğraf slayt gösterisi değildir. Kare enterpolasyonu,
   hızlandırma, oyun FPS artışı veya Windows/GPU performansı iddiası yoktur.
6. Final run kimliği, test sayıları ve Drive bağlantısı teslim makbuzunda tutulur.

Bu dalda eski `build.yml` içindeki artık kaldırılmış Classic/Panel seçimlerini
bekleyen GUI smoke turu yerine yeni tek-GUI appearance workflow'u kullanılır.
Eski özel smoke yardımcıları ve private çizim yöntemleri kaynak uyumluluğu için
henüz dosyalarda bulunur; normal kullanıcı için bir düzen seçeneği veya renderer
rotası oluşturmaz. Bu çalışma tüm oyun içi modüllerin yeniden canlı regresyonu
olarak sunulmamalıdır.

## Sınırlar

Linux/Mesa menü testi Windows dosya seçicisini, donanım GPU sürücülerini,
OBS/Discord yakalama davranışını veya genel oyun FPS'sini garanti etmez.
Native dosya seçicinin Windows penceresi otomatik testte açılmadı; klasör üzerinden
PNG/JPEG seçme ve çizme hattı gerçek Minecraft framebuffer'ında doğrulanır.
