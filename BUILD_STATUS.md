# Derleme durumu — 1 Aralık 2026

## Son kaynak onarımı (önceki raporların yerini alır)

1.953 sayısal/karışık boolean cast ifadesi giderildi. `fx.java` içindeki
çakışan private `X()` metodu `minAlongRow()` olarak ayrıldı; public `X():fx.o`
arayüzü korundu. Yön hesabındaki boolean/int karşılaştırması düzeltildi.
`FxSmoke`, her iki eksen ve başlangıç yönünde katmanları, satırları, benzersiz
gezinme anahtarlarını ve koordinat ayrıştırmayı sınar.

Gerçek Fabric derleme denemesi için `mvn -Pclient-build package` eklendi.
Bu profil yalnızca sabit bir koruma hatası vermez: Gradle 9.2.1 / Loom 1.15.5
ile tüm kaynakları derlemeyi ve remap etmeyi dener. Hatalar Maven'e yansır;
eski recovered JAR çıktı diye kopyalanmaz. Tüm kaynakların onarıldığı veya
oyunun açıldığı henüz doğrulanmış değildir. Aşağıdaki eski başarısızlıklar
onarım öncesindeki commit ve kaynak sayılarını anlatır.

## Güncel Drive içe aktarımı ve bu daldaki GitHub denemesi

`blacklistsrc.zip` içindeki 1.012 Java dosyası alındı; arşiv SHA-256 ve boyut
kaydı `docs/drive-import.json` içindedir. Aşağıdaki sonuçlar `fe6775f` commit'ine aittir:

- [Maven kaynak doğrulaması, testler ve yeniden üretilen görseller](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46707569075): **başarılı**.
- [Kaynak ZIP'i ve istemci hazırlık denemesi](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46707569107):
  kaynak paketleme işi **başarılı**, istemci hazırlık işi **başarısız**.
- Gerçek JDK 21 denemesi `fx.java:53` içinde çakışan `X()` metotlarını,
  `:20–21` içinde int → boolean dönüşümlerini, `:89` içinde boolean/int
  karşılaştırmasını ve `:101` içinde geçersiz çıkarma işlemini raporladı.
- Actions çıktıları: `BlackListClient-1.21.11-sources` ve
  `BlackListClient-build-diagnostics`. Bunlar kaynak ZIP'i/hata kayıtlarıdır;
  **yeni derlenmiş mod JAR'ı değildir**. Artefakt saklama süresi 14 gündür.
- Yerelde Pillow kurularak 23 test çalıştırıldı: 21 geçti, JDK gerektiren 2 test
  atlandı. GitHub JDK 21 ortamında Maven test işi başarılı oldu.
- Maven'e `test` aşaması ve `-Pcompile-probe test` tanı profili eklendi.
  Paketleme koruması artık `prepare-package` aşamasındadır. `pom` paketleme
  türünde `mvn compile` tam Java/Fabric derlemesi yapmaz.

Bu ortamda Maven/JDK yok; bu komutlar GitHub üzerinde çalıştırıldı. Actions
artefaktlarının varlığı API üzerinden doğrulandı; indirme sunucuları yerel ağ izin
listesi dışında olduğundan kayıtlar yerelde indirilemedi. Sonuçlar GitHub iş/adım
ve derleyici açıklamalarından doğrulandı. Aşağıdaki eski girdi bilgileri geçmiş
kaynak kurtarma bağlamını korur; yeni arşivin özeti `drive-import.json` içindedir.

## Teslim sınırı

**Çalışan Fabric 1.21.11 JAR'ı üretilmedi. Oyun açılışı test edilmedi.**
Bu depo şu an BlackList marka dönüşümü yapılmış bir kaynak ağacıdır.
Maven `validate` yalnızca dosya/metaveri/marka tutarlılığını denetler.
`package` aşamasındaki koruma bilinen engelleri açıkça göstererek çıkar;
Maven için Fabric derleme/remap hattının kurulmuş olduğu iddia edilmez.

## Yeni referans JAR ve kaynak teslimi

GitHub'a yüklenen `LarpClient-1.21.11-2.3.1-recovered.jar` incelendi:
Minecraft `~1.21.11`, Fabric Loader `>=0.19.5`, Java `>=21`, **1.842 sınıf**;
ZIP bütünlük kontrolü geçti. SHA-256 özeti, verilen kaynak arşivindeki recovered
JAR özetiyle aynı. Bu nedenle yeni dosya doğru referanstır, ancak kaynak projenin
geçersiz Java tiplerini veya eksik derleme tanımlarını kendiliğinden düzeltmez.
Metaveri ve sabit GitHub bağlantısı: `docs/reference-jar.json`.

`mvn -Psource-bundle package` artık açıkça **kaynak ZIP'i** üretir.
`.github/workflows/build.yml`, kaynak teslimini ve client hazırlık kontrolünü ayrı
işlerde çalıştırır. Client kontrolü başarısız olsa da ZIP ve hata kayıtları yüklenir.
`tools/source_compile_probe.py`, JDK 21 bulunduğunda Minecraft'a bağımlı olmayan
tek bir decompile sınıfını gerçek `javac` ile deneyip hata kaydı çıkarır; tam client
inşası yaptığı iddia edilmez. Komutlar: `BUILD_INSTRUCTIONS.md`.

[GitHub Actions JDK 21 kontrolünde](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46666542957)
Maven `source-bundle` paketlemesi, kaynak ZIP'i yüklemesi ve bağımsız AWT testleri
başarıyla çalıştı. Gerçek `javac` denemesi `fx.java` içinde dönüş tipi dışında aynı
imzaya sahip `X()` yöntemlerini, `int` → `boolean` dönüşümlerini ve karşılaştırma/
aritmetik tip hatalarını raporladı. Bu nedenle engel yalnızca Fabric bağımlılığı
veya Maven kurulumu değildir; verilen Java kaynaklarının da onarılması gerekir.

## Kaynak arşivinde saptanan engeller

1. `NewBlacklist.zip`, özgün Java projesi değil, decompile edilmiş 1.007 Java
   dosyası içeriyor. O arşivde Maven/Gradle derleme tanımı ve client bytecode JAR'ı
   yoktu. Sonradan GitHub'a eklenen recovered JAR yukarıda ayrıca incelendi.
2. **259 dosyada 1.591 adet** Java'nın kabul etmediği sayısal→boolean dönüşümü var.
   Örnek: `src/main/java/com/blacklistclient/BlackListClient.java:45`:

   ```java
   public static boolean q = (boolean)0;
   ```

   Bunlar marka değişiminden önce verilen kaynaklarda da vardı. Bazı basit örnekleri
   `false/true` yapmak tek başına yeterli değildir: kaynaklarda ayrıca değişken ve
   ifadeler üzerinden dönüşümler, ham generic tipler ve decompiler kaynaklı tip
   sorunları var. Kalan hataların tam sayısı derleyiciyle belirlenmedi.
3. Minecraft sınıfları `net.minecraft.class_...` intermediary adlarıyla geliyor.
   Derleme için **1.21.11 ile eşleşen oyun sınıfları, Fabric API ve doğru mapping/
   access-widener işlemleri** gerekir. Sıradan bir Maven `javac` çağrısı veya
   metaveride sürüm numarasını değiştirmek çalışan Fabric mod üretmez.
4. Yerel çalışma ortamında JDK 21'in `javac` derleyicisi ve Maven yok. Yalnızca JRE
   edinilebildi; JRE kaynak derleyemez. Ağ erişimi Fabric/Mojang/Maven depolarını
   kapsamıyor. Maven yerelde çalıştırılmadı; GitHub Actions JDK 21 ve Maven ile bu
   komutları çalıştırır. POM XML'i ve çağırdığı Python araçları yerelde kontrol edildi.

## Sonraki adım için gerekenler

Tercihen **decompile edilmemiş, derlenebilir orijinal kaynak proje** ve ona ait
kilitlenmiş derleme dosyaları/bağımlılık sürümleri gerekir. Bu yoksa:

- Derlemeye esas orijinal 1.21.11 client JAR'ı ve yeniden üretilebilir mapping/
  bağımlılık listesiyle kaynak kurtarma çalışması yapılmalı.
- Java tip hataları giderilmeli; hedef oyun ve Fabric API ile tam derleme çalışmalı.
- Fabric için access widener, mixin işleme ve intermediary remap hattı doğrulanmalı.
  Fabric Loom kullanılırsa Maven üst giriş noktası üzerinden çağrılabilir;
  bunun şu anda kurulmuş olduğu iddia edilmiyor.
- Ancak bundan sonra paketleme koruması gerçek derleme/remap görevleriyle
  değiştirilip `mvn package` ile JAR üretimi etkinleştirilmeli.
- Temiz Fabric profiliyle açılış, menü, HUD, JumpFX ve kaynak yeniden yükleme
  testleri yapılmalı; yeni marka için API/Discord/güncelleme hizmetleri ayrıca kurulmalı.

Arşivin içindeki geçmiş doğrulama raporu, bu değiştirilmiş kaynakların derleme veya
oyun testiymiş gibi kullanılmadı. Kaynağın SHA-256 özeti ve güncel sınırlı durum
`docs/source-status.json` dosyasındadır.
