# BlackList Client

**Hedef:** Minecraft **1.21.11**, Fabric, Java **21**.
**Durum:** Tam kaynak Maven derlemesi başarılı (**1.014 Java dosyası, 0 derleme hatası**).
**Oyun içi açılış testi henüz yapılmadı.**

## Derlenmiş JAR

[Yeni JAR artifact’ini indir](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46742010986/artifacts/15538846845)
— ZIP içinden `BlackListClient-1.21.11-2.3.1.jar` dosyasını çıkarın.
[Başarılı Maven çalışması](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46742010986).

Yerelde yeniden derlemek için JDK 21, Maven 3.9+ ve Python 3.11+ ile:

```sh
mvn --batch-mode package
```

Çıktı: `target/BlackListClient-1.21.11-2.3.1.jar`. Minecraft 1.21.11, Fabric Loader
0.19.5 ve uyumlu Fabric API gerektirir. İlk oyun testini temiz bir profilde yapın.

Drive'daki `NewBlacklist.zip` içindeki 1.007 Java dosyası ve kaynaklar bu depoya
alındı. Proje, decompile edilmiş kod içeriyor; orijinal derleme projesi arşivde yok.
Doğrulanmış derleme sonucu ve oyun testi sınırları: [BUILD_STATUS.md](BUILD_STATUS.md).

## Açılış düzeltmesi ve Free Character

- Açılışta fotoğraf yazısı yerine fonttan çizilmiş **BlackList Client** typewriter
  animasyonu, saydam BL monogramı ve yumuşak parlama kullanılır. Atlas satırları
  yeni yazının uzunluğuyla eşleşir.
- Özel intro artık Minecraft'ın yükleme renderer'ını veya tamamlanma akışını iptal
  etmez. Özel menü hata verirse normal Minecraft menüsüne geçer.
- **Client → Render → Free Character:** sol fareyle tut/sürükle/bırak-fırlat,
  ekran sınırları, **Hide Name** ve **Show Character** ayarları.
- Config önekleri `BL-…` olarak standartlaşır; eski önekler yalnızca içe aktarma
  uyumluluğu için okunur. Eski bulut servisi olmadan koddan veri indirilemez.
- **37 regresyon testi**, tam kaynak Maven ve yeniden üretilen varlık kontrolleri
  başarılı. Bu sürümün Aerix/Android üzerinde oyun içi açılışı henüz doğrulanmadı.

[Kullanım, güvenli menü ve eski config sınırları](docs/menu-and-config-recovery.md).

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
kontrolü başarısız olsa bile kaynak ZIP'i ayrı işte hazırlanır. Kaynak ZIP'i kendi
başına derleme doğrulaması değildir; yukarıdaki compiled artifact'inden farklıdır. Adımlar: [BUILD_INSTRUCTIONS.md](BUILD_INSTRUCTIONS.md).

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
```

**`mvn validate` istemciyi derlemez.** `mvn package` artık resmî Minecraft/Fabric
bağımlılıklarını hazırlar, oyunu intermediary mapping ile eşler, access widener
uygular ve tüm kaynaklarda gerçek `javac --release 21` çalıştırır. Yalnızca derleyici
başarılıysa JAR oluşturur; hatalı/kısmi bytecode paketlemez. İlk çalıştırma internet
erişimi gerektirir. Hatalar `target/diagnostics/client-javac.log` içindedir.
Testler JDK 21 varsa Minecraft'tan bağımsız AWT, offline profiller, builder
şerit/katman hesabı, capture durumları, sayısal ayarlar ve kaynak onarım aracını
derleyip kontrol eder; bu, tam client derlemesi veya oyun testi değildir. Pillow yoksa fotoğraf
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
