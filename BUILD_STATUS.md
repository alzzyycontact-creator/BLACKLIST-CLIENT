# Derleme durumu — 1 Aralık 2026

## Teslim sınırı

**Çalışan Fabric 1.21.11 JAR'ı üretilmedi. Oyun açılışı test edilmedi.**
Bu depo şu an BlackList marka dönüşümü yapılmış bir kaynak ağacıdır.
Maven `validate` yalnızca dosya/metaveri/marka tutarlılığını denetler.
`package` aşamasındaki koruma bilinen engelleri açıkça göstererek çıkar;
Maven için Fabric derleme/remap hattının kurulmuş olduğu iddia edilmez.

## Kaynak arşivinde saptanan engeller

1. `NewBlacklist.zip`, özgün Java projesi değil, decompile edilmiş 1.007 Java
   dosyası içeriyor. Maven/Gradle derleme tanımı ve özgün client bytecode JAR'ı yok.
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
4. Bu çalışma ortamında `java` ve `mvn` komutları kurulu değil. Ağ erişimi de Fabric/
   Mojang/Maven depolarını kapsamıyor. Maven komutu burada çalıştırılmadı;
   POM XML yapısı ve POM'un çağırdığı Python kontrolleri yerel olarak kontrol edildi.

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
