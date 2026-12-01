# BlackList — Maven, Fabric 1.21.11 ve GitHub Actions

## Gereksinimler

- JDK **21**, Maven **3.9+**, Python **3.11+**
- Gerçek Fabric derlemesi için ayrıca **Gradle 9.2.1**
- Görsel testleri: `python3 -m pip install -r tools/requirements.txt`
- Fabric/Mojang/Maven depolarına ağ erişimi. GitHub Actions gerekli araçları kurar.

Windows'ta Python komutu `python` ise Maven'e `-Dpython.executable=python` ekleyin.
Gradle komutu PATH üzerinde bulunmalıdır.

## Komutlar ve ne yaptıkları

```sh
# Yalnızca kaynak/metaveri/marka doğrulaması
mvn --batch-mode validate

# Araç, varlık ve JDK varsa bağımsız Java davranış testleri
mvn --batch-mode test

# Aynı testler + onarılmış fx.java sınıfını gerçek javac ile derler
mvn --batch-mode -Pcompile-probe test

# Tüm Java kaynaklarıyla GERÇEK Fabric derleme/remap denemesi
mvn --batch-mode -Pclient-build package

# SADECE kaynak ZIP'i; kurulabilir mod değildir
mvn --batch-mode -Psource-bundle package
```

Profilsiz `mvn compile`, bu `pom` projesinde istemci derlemez. Profilsiz
`mvn package` doğrulanmamış JAR üretimini açıkça reddeder. Gerçek derleme için
**`client-build`** profilini kullanın; bu profil koruma yerine gerçek derleyiciyi
çalıştırır. Java/Gradle hatası Maven'i de başarısız yapar.

## Gerçek Fabric hattı

Maven, `tools/build_client.py` üzerinden **Fabric Loom 1.15.5** çağırır:

1. Minecraft **1.21.11** intermediary eşlemesi indirilir. Kaynaktaki
   `class_...`, `method_...` ve `field_...` adlarını koruyan aynı-değerli named
   sütunu eklenir; başka Minecraft sürümünün sınıfları kullanılmaz.
2. Derleme access widener'ı `target/fabric-inputs/` altında named başlığıyla
   hazırlanır. Kaynak intermediary AW değiştirilmez.
3. Loom, Minecraft'ı, **Fabric Loader 0.19.5** ve
   **Fabric API 0.141.6+1.21.11** bağımlılıklarını hazırlayıp tüm kaynakları derler.
4. Derleme geçerse `remapJar` çalışır. Çıktı metaverisi, client entrypoint
   sınıfları ve AW intermediary başlığı ayrıca kontrol edilir.

Başarılı çıktı yolu: `target/fabric/libs/BlackListClient-1.21.11-2.3.1.jar`.
**Bu yolun tanımlı olması JAR'ın üretildiği anlamına gelmez.** Güncel sonuç
`BUILD_STATUS.md` dosyasındadır. Kök recovered client JAR'ı ne classpath'e alınır
ne yeni çıktı diye kopyalanır. Oyun açılışı ayrıca test edilmelidir.

## GitHub Actions

`.github/workflows/build.yml` iki bağımsız iş çalıştırır:

- **Validate and package source ZIP:** Maven testleri ve kaynak ZIP'i.
- **Compile Java regressions and attempt full Fabric build:** bağımsız Java
  testleri, ardından Maven → Loom üzerinden tam derleme/remap denemesi.

**Artifacts** bölümündeki çıktılar:

- `BlackListClient-1.21.11-sources`: kaynak ZIP'i ve paketleme kaydı.
- `BlackListClient-build-diagnostics`: `javac-probe.log/json`,
  `fabric-build.log/json`, `maven-package.log`.
- `BlackListClient-1.21.11-client`: **yalnızca derleme başarılıysa** yüklenir.

Kaynak işi yeşilken tam client işi kırmızı olabilir. Başarısızlık durumunda
hata kayıtları ve kaynak ZIP'i yedek adımı yine yüklenir. Saklama süresi 14 gündür.
`.github/workflows/source-validation.yml` ayrıca kaynak testlerini ve görsel
üretiminin tutarlılığını doğrular; bu tek başına client derlemesi değildir.

## Maven olmadan kaynak teslimi ve testler

```sh
python3 tools/validate_project.py
python3 -m unittest discover -s tests -v
python3 tools/check_generated_assets.py
python3 tools/package_sources.py
```

Kaynak çıktısı: `target/BlackListClient-1.21.11-sources.zip`.
İçindeki `BUNDLE_MANIFEST.json` dosya boyutlarını/SHA-256 özetlerini içerir.
Üçüncü taraf üç gömülü bağımlılık JAR'ı korunur. `.git`, önbellekler, hesap
ayarları, `.env`, recovered client JAR'ı ve eski derleme çıktıları dahil edilmez.
Kaynak ZIP'i için Gradle kurulması gerekmez. Tam client derlemesi ise hâlâ
kalan decompiler sorunlarının giderilmesine bağlıdır.
