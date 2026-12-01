# BlackList kaynak ZIP'i ve GitHub Actions

## Önce durum

**Bu ZIP kurulabilir Minecraft modu değildir; kaynak teslimidir.**
İçinde BlackList'e dönüştürülmüş 1.012 Java kaynak dosyası, varlıklar, `pom.xml`,
testler ve `.github/workflows/build.yml` bulunur. Kaynak dosyalarının bazıları
geçersiz decompiler çıktısıdır. Tam client için doğrulanmış bir derleyici/remapper
hattı henüz yoktur. Yalnızca dosyaları Maven'e vermek bu sorunları gidermez.

GitHub'a eklenen referans JAR 1.21.11/Fabric sürümündedir. SHA-256 doğrulaması ve
sabit GitHub commit bağlantısı `docs/reference-jar.json` dosyasındadır. Bu dosya
kullanıcının girdi JAR'ıdır; yeni BlackList derlemesi olarak yeniden adlandırılıp
sunulmadı. Kaynak ZIP'ine de bu eski client JAR'ı konulmadı.

## Gereksinimler

- Kaynak araçları için Python 3.11+
- Maven komutları için Maven 3.9+ ve JDK 21
- Görsel testleri için `python3 -m pip install -r tools/requirements.txt`

Windows'ta Python komutu `python` ise Maven'e `-Dpython.executable=python` ekleyin.

## Yerelde denemek

ZIP'i açın ve `pom.xml` dosyasının olduğu dizinde çalışın:

```sh
# Kaynak/metaveri/marka tutarlılığını doğrular; client derlemez.
mvn --batch-mode validate

# Gerçek JDK derleyici çıktısını tek bir bağımsız kurtarılmış sınıftan toplar.
# Bu test şu an kaynak hataları nedeniyle başarısız olur; tam client derlemesi değildir.
mvn --batch-mode -Pcompile-probe test

# Kaynak/araç testleri; tam Fabric derlemesi DEĞİLDİR.
mvn --batch-mode test

# Varsayılan paketleme ön kontrolü. Bilinen kaynak hataları nedeniyle şu an durur.
# Burada oluşmayan bir mod JAR'ını varmış gibi varsaymayın.
mvn --batch-mode package

# Açıkça sadece kaynak ZIP'i oluşturur; bytecode üretmez.
mvn --batch-mode -Psource-bundle package
```

Maven olmadan kaynak ZIP'i üretmek de mümkündür:

```sh
python3 tools/package_sources.py
```

Çıktı: `target/BlackListClient-1.21.11-sources.zip`.
ZIP içindeki `BUNDLE_MANIFEST.json`, dahil edilen dosyaların boyutlarını ve SHA-256
özetlerini listeler. `.git`, yerel ortamlar, önbellekler, hesap ayarları, `.env`
dosyaları, derleme çıktıları ve önceki üretilmiş ZIP'ler arşive alınmaz.
Üç adet mevcut üçüncü taraf bağımlılık JAR'ı kaynakların resource dizininde korunur.

## Testler

```sh
python3 -m pip install -r tools/requirements.txt
python3 -m unittest discover -s tests -v
python3 tools/check_generated_assets.py
```

JDK 21 varsa testler yalnızca yeni ve Minecraft'tan bağımsız AWT amblem sınıfını
ayrıca derleyip kontrol eder. Bu testin geçmesi bütün client'ın derlendiği anlamına
gelmez. PNG üretim kontrolü sıkıştırılmış dosya baytları yerine piksel içeriğini
karşılaştırır; farklı zlib sürümleri anlamsız bir CI hatası üretmez.

## GitHub'da build.yml nasıl kullanılır?

1. Bu kaynakların bulunduğu dalı açın. ZIP'i yeni bir depoya aktarıyorsanız gizli
   `.github` klasörünü de yükleyin.
2. **Actions → Build readiness and source ZIP** iş akışını açın.
3. Dalı push ettiğinizde veya PR güncellendiğinde otomatik çalışır. İş akışı varsayılan
   dala da geldikten sonra **Run workflow** ile ilgili dalı seçerek başlatılabilir.
4. İş akışının **Artifacts** bölümünden:
   - `BlackListClient-1.21.11-sources`: kaynak ZIP'i ve paketleme kaydı;
   - `BlackListClient-build-diagnostics`: JDK derleyici ve Maven hata kayıtları.
5. `client-readiness` işi mevcut engeller nedeniyle **kırmızı olabilir ve şu an kırmızı
   olması beklenir**. Ayrı `source-zip` işi yine kaynak ZIP'ini yükler. Maven veya
   doğrulama başarısız olsa da ZIP için yedek paketleme adımı `always()` ile çalışır.

**Yeşil kaynak ZIP'i işi = kaynak teslimi başarılı. Çalışan mod üretildi demek değildir.**
`javac-probe.log` dosyası tüm projedeki hataların envanteri değil, Minecraft'a bağımlı
olmayan tek bir sınıftaki gerçek hata örnekleridir. Yeni API/Discord/güncelleme
servislerini ayrıca yapılandırmak ve tam Fabric derleme/remap hattını onarmak gerekir.

## 1 Aralık 2026 Drive içe aktarımı

`blacklistsrc.zip` tekrar alındı; arşiv özeti ve dosya sayıları
`docs/drive-import.json` içinde. Arşiv zaten 1.21.11'i hedeflediğinden yalnızca
sürüm etiketi değiştirilmedi. Maven `test` artık Python testlerini ve JDK varsa
bağımsız Java testlerini çalıştırır. `compile-probe` profili gerçek `javac`
denemesini Maven üzerinden yapar; kaynak hatası varsa başarısız olur. Paketleme
koruması testlere izin vermek için `prepare-package` aşamasındadır.
`mvn compile` bu `pom` projesinde Java derlemez; `mvn test` yeşil olsa dahi
Fabric istemcisi derlenmiş sayılmaz.

## Kaynak onarımından sonraki gerçek derleme komutu

JDK 21 ve **Gradle 9.2.1** kurulu olmalıdır. Maven ana giriş noktasıdır;
Fabric işlemlerini **Fabric Loom 1.15.5** yürütür:

```sh
# fx.java ve bağımsız davranış testleri
mvn --batch-mode -Pcompile-probe test

# TÜM kaynaklar için gerçek Fabric derleme/remap DENEMESİ
mvn --batch-mode -Pclient-build package
```

`client-build` profili hazır-olma koruması yerine gerçek Gradle/Loom derlemesini
çalıştırır. Derleyici hatası Maven'i de başarısız yapar. Komutun eklenmesi tüm
kaynakların derlendiği anlamına gelmez. Profilsiz `mvn package` hâlâ doğrulanmamış
JAR üretimini reddeder.

- Hedefler: Minecraft 1.21.11, Loader 0.19.5, Fabric API 0.141.6+1.21.11.
- `tools/build_client.py`, aynı 1.21.11 intermediary eşlemesinden named sütunu
  üretir; kaynakta kullanılan `class_...` / `method_...` adları korunur.
- Geliştirme access widener'ı `target/fabric-inputs/` altında hazırlanır; kaynak
  AW değiştirilmez. Loom başarılı olursa çıktı AW tekrar intermediary olur.
- Kayıtlar: `target/diagnostics/fabric-build.log`, `fabric-build.json`,
  `maven-package.log`. Başarılı çıktı yolu:
  `target/fabric/libs/BlackListClient-1.21.11-2.3.1.jar`.
- Kök recovered JAR ne classpath'e alınır ne çıktı diye kopyalanır.
- Tam derleme başarılı olsa bile oyun açılışı ayrıca test edilmelidir.

Önceki run bağlantıları eski girdinin sonuçlarıdır. Son kaynak onarımında
1.953 boolean cast ifadesi giderildi; `fx` için eksen/yön/katman ve sıralama
testleri eklendi. Diğer sınıflardaki çakışmaların tamamının çözüldüğü henüz
iddia edilmiyor.
