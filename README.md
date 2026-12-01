# BlackList Client

**Hedef:** Minecraft **1.21.11**, Fabric, Java **21**.
**Durum:** Kaynak onarımı ve Maven → Fabric Loom derleme denemesi; **kurulabilir mod henüz doğrulanmadı.**

Drive'daki `NewBlacklist.zip` içindeki 1.007 Java dosyası ve kaynaklar bu depoya
alındı. Proje, decompile edilmiş kod içeriyor; orijinal derleme projesi arşivde yok.
Derleme engelleri ve teslim sınırları: [BUILD_STATUS.md](BUILD_STATUS.md).

## Kaynak ZIP'i ve build.yml

GitHub'a eklenen 1.21.11 recovered JAR ayrıca incelendi; raporu
`docs/reference-jar.json` dosyasındadır. Bu girdi JAR'ı yeni bir BlackList derlemesi
olarak sunulmaz. Kaynakları Maven ile ZIP'e almak için:

```sh
mvn --batch-mode -Psource-bundle package
# Maven olmadan:
python3 tools/package_sources.py
```

Çıktı: `target/BlackListClient-1.21.11-sources.zip`.
GitHub **Actions → Build readiness and source ZIP → Artifacts** bölümünden de
kaynak ZIP'ini ve ayrı JDK/Maven hata kayıtlarını indirebilirsiniz. Client hazırlık
kontrolü kırmızı olsa bile kaynak ZIP'i ayrı işte hazırlanır. Bu ZIP henüz derlenebilir
proje garantisi değildir. Adımlar: [BUILD_INSTRUCTIONS.md](BUILD_INSTRUCTIONS.md).

## Yapılan dönüşüm

- Java paketleri, sınıf/dosya adları, mod kimliği, mixin ayarları ve erişim genişletici
  BlackList ad alanına taşındı.
- Shader yolları, GLSL uniform/makro adları, dil dosyaları, günlükler ve marka metinleri
  birlikte güncellendi.
- Depodaki iki fotoğraftan saydam BL ikonları ve BLACKLIST yazı logosu üretildi.
- Menü ikonu, yüksek çözünürlüklü ikon, başlangıç yazı atlası ve HUD SDF logo yuvası yenilendi.
- JumpFX ve TargetAura'nın marka modları `BlackList` oldu; dünya üzerinde BL ambleminin
  fotoğraftan çıkarılan sınır çizgilerini kullanırlar.
- Custom Crosshair seçenekleri `BlackList` (BL amblemi), `BlackList Text` (BLACKLIST
  yazı logosu) ve `BlackList Image` (saydam BL resmi) ile yenilendi. Varsayılan,
  hazır profil ve resim yüklenemediğindeki yedek şekil de BL kullanır.
- KillFX tam BL çizgilerini gösterir; altı vücut parçası eski sembol yerine amblemin
  iki yanındaki destek konumlarına yerleşir. Altı parçalık indeks sözleşmesi korundu.
- Şapka işlemesi gerçek BL dolgusunu kullanır. Rune jump shader'ının merkezindeki
  eski şekil BL monogramıyla, eski GUI amblem sprite'ı da BL resmiyle değiştirildi.
- Önceki güncelleme sunucusu, imza kökü ve çalıştırılabilir güncelleyici devreden çıkarıldı.
  Güncelleme ekranı manuel GitHub sürümlerine yönlendirir.
- Eski Discord uygulama kimliği kaldırıldı. BlackList'e ait bir kimlik yapılandırılana
  kadar Rich Presence kapalıdır.

## Yeni parçacıklar ve offline profiller

- **HitFX → Preset:** mevcut Cash korunarak `BlackList`, `BL Emblem` ve
  `BlackList on top` eklendi. Yazılar sağlanan fotoğraftan, saydam olarak üretilir.
- Ana menüde kullanıcı adına tıklayınca offline profil listesi açılır:
  Random, Add, Use, Delete, sayfalama, launcher hesabına dönüş ve mevcut
  Microsoft hesap paneline geçiş.
- Bağlantı kesilmesi ekranının sol altında **Reconnect** ve **Offline profiles**
  bulunur. Reconnect mevcut kimliği kullanır; profil seçmek otomatik bağlanmaz.
- Offline profiller yalnızca singleplayer/offline-mode içindir; Microsoft girişinin
  veya sunucu erişim kurallarının yerine geçmez.

Kullanım, kayıt konumu ve henüz oyun içinde doğrulanmamış noktalar:
[Parçacıklar ve offline profiller](docs/particles-and-offline-profiles.md).

## Kaynak kontrolleri

Python 3.11+ ile, ek bağımlılık olmadan:

```sh
python3 tools/validate_project.py
python3 -m unittest discover -s tests -v
```

Maven kuruluysa aynı kaynak kontrolleri:

```sh
mvn --batch-mode validate
mvn --batch-mode test  # kaynak/araç testleri; tam client derlemesi değil
```

**`mvn validate` ve profilsiz `mvn test` istemciyi derlemez.** Profilsiz
`mvn package` doğrulanmamış JAR üretimini reddeder. Gerçek tüm-kaynak
Fabric/Loom denemesi için **`mvn -Pclient-build package`** kullanılır;
Java/Gradle hatası Maven'i de başarısız yapar.
Testler JDK 21 varsa Minecraft'tan bağımsız AWT logo, offline profil saklama
ve onarılmış `fx` gezinme sınıflarını derleyip kontrol eder; bu, tüm client'ın
derlendiği veya oyunda çalıştığı anlamına gelmez. Pillow yoksa fotoğraf
karşılaştırma testleri atlanır. GitHub Actions bu iki bağımlılığı da kuracak şekilde
ayarlıdır; yeşil sonuç oyun uyumluluğunu göstermez.

## Görselleri yeniden üretme

```sh
python3 -m venv .venv
.venv/bin/pip install -r tools/requirements.txt
.venv/bin/python tools/prepare_brand_assets.py
python3 tools/validate_project.py
```

Girdi fotoğrafları depo kökündeki `1796129042308.jpg` (yazı logosu) ve
`lv_0_20261127153738.jpg` (BL amblemi) dosyalarıdır. Saydam PNG'ler,
SDF logo yuvası, efekt çizgileri ve crosshair/şapka dolgu geometrileri aynı girdilerden üretilir.
Tüm fotoğraf testlerini yerelde çalıştırmak için `.venv/bin/python -m unittest discover -s tests -v`
komutunu kullanabilirsiniz.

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
- `.github/workflows/build.yml`: kaynak ZIP'i ve ayrı client hazırlık/hata kayıtları
- `BUILD_INSTRUCTIONS.md`: yerel Maven ve Actions kullanım adımları

## Güncel Drive girdisi

`blacklistsrc.zip` içe aktarıldı (1.012 Java dosyası). Girdi özeti:
[docs/drive-import.json](docs/drive-import.json). Maven üzerinden tek bağımsız
sınıfın derlemesini ve regresyon testlerini çalıştırmak için
`mvn -Pcompile-probe test` kullanın. Onarılmış `fx` bu kontrolden geçer;
bu işlem tam Fabric derlemesi değildir.

## Kaynak onarımı ve gerçek Fabric derleme denemesi

1.953 boolean cast ifadesi ve `fx.java` metot/tip çakışmaları düzeltildi.
Gerçek tüm-kaynak derleme denemesi: **`mvn -Pclient-build package`**
(JDK 21, Gradle 9.2.1 ve ağ erişimi gerekir). Maven, Fabric Loom'u çağırır;
Gradle başarısızsa Maven de başarısız olur. Bu komut sadece kaynak ZIP'i
hazırlamak veya eski client JAR'ını kopyalamak değildir.

`mvn -Pcompile-probe test` onarılmış bağımsız `fx` sınıfını ve regresyon
testlerini doğrular; tam istemciyle karıştırılmamalıdır. Güncel sınırlamalar
ve önceki denemeler `BUILD_STATUS.md` dosyasındadır.
