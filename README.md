# BlackList Client

**Hedef:** Minecraft **1.21.11**, Fabric, Java **21**.
**Durum:** Marka/kaynak dönüşümü; **henüz derlenebilir veya kurulabilir bir mod değildir.**

Drive'daki `NewBlacklist.zip` içindeki 1.007 Java dosyası ve kaynaklar bu depoya
alındı. Proje, decompile edilmiş kod içeriyor; orijinal derleme projesi arşivde yok.
Derleme engelleri ve teslim sınırları: [BUILD_STATUS.md](BUILD_STATUS.md).

## Yapılan dönüşüm

- Java paketleri, sınıf/dosya adları, mod kimliği, mixin ayarları ve erişim genişletici
  BlackList ad alanına taşındı.
- Shader yolları, GLSL uniform/makro adları, dil dosyaları, günlükler ve marka metinleri
  birlikte güncellendi.
- Depodaki iki fotoğraftan saydam BL ikonları ve BLACKLIST yazı logosu üretildi.
- Menü ikonu, yüksek çözünürlüklü ikon, başlangıç yazı atlası ve HUD SDF logo yuvası yenilendi.
- JumpFX'in marka modu `BlackList` oldu; dünya üzerinde BL ambleminin sınır çizgilerini kullanır.
  Altı parça bekleyen ayrı KillFX geometrisi bozulmasın diye ortak geometri değiştirilmedi.
- Önceki güncelleme sunucusu, imza kökü ve çalıştırılabilir güncelleyici devreden çıkarıldı.
  Güncelleme ekranı manuel GitHub sürümlerine yönlendirir.
- Eski Discord uygulama kimliği kaldırıldı. BlackList'e ait bir kimlik yapılandırılana
  kadar Rich Presence kapalıdır.

## Kaynak kontrolleri

Python 3.11+ ile, ek bağımlılık olmadan:

```sh
python3 tools/validate_project.py
python3 -m unittest discover -s tests -v
```

Maven kuruluysa aynı kaynak kontrolleri:

```sh
mvn --batch-mode validate
```

**Bu komutlar Java derlemesi yapmaz.** `mvn package` bilinen kaynak hatalarını
raporlayarak başarısız olur; kaynakları eksik bir JAR'a koyup çalışan mod gibi sunmaz.
POM şu an yalnızca kaynak doğrulama projesidir, Fabric derleyicisi/remapper değildir.
GitHub Actions iş akışının yeşil olması da yalnızca kaynak kontrollerini ifade eder.

## Görselleri yeniden üretme

```sh
python3 -m venv .venv
.venv/bin/pip install -r tools/requirements.txt
.venv/bin/python tools/prepare_brand_assets.py
python3 tools/validate_project.py
```

Girdi fotoğrafları depo kökündeki `1796129042308.jpg` (yazı logosu) ve
`lv_0_20261127153738.jpg` (BL amblemi) dosyalarıdır. Saydam PNG'ler,
SDF logo yuvası ve JumpFX çizgileri aynı girdilerden üretilir.

## Entegrasyonlar ve veri uyumluluğu

- Sahipliği/yapılandırması verilmemiş bir alan adı uydurulmadı. Bulut profil/paylaşım
  API adresleri ayrılmış `blacklist.invalid` alanına taşındı; bu özellikler yeni bir
  BlackList sunucusu olmadan çalışmaz. GitHub bu API'nin yerine geçmez.
- Mod kimliği ve ayar dizini değişti; önceki profil/ayarlar otomatik taşınmaz.
  Hesap kasasının biçim imzası da değişti; eski kasaları yeni kasanın üzerine kopyalamayın.
  Şifrelenmiş hesap dosyalarının otomatik dönüşümü yapılmadı.
- Üçüncü taraf bağımlılıkları ve varlık lisansları korundu. Kök lisans belgesi ve
  paketlenen istemci lisansı BlackList markasıyla bulunur; bkz. [NOTICE.md](NOTICE.md).

## Dizinler

- `src/main/java/`: alınan Java kaynakları ve BL JumpFX geometrisi
- `src/main/resources/`: Fabric metaverisi, shader/görsel/ses varlıkları, gömülü bağımlılıklar
- `tools/`: çevrimdışı denetim ve logo üretim araçları
- `docs/source-status.json`: girdinin SHA-256 özeti ve doğrulanmamış derleme durumu
- `.github/workflows/source-validation.yml`: Maven ile **yalnızca kaynak** doğrulaması
