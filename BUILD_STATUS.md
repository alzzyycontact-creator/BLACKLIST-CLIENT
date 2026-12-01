# Derleme durumu — 1 Aralık 2026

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
