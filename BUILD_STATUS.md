# Derleme durumu — 1 Aralık 2026

**Tam BlackList client derlemesi henüz doğrulanmadı. Oyun açılışı test edilmedi.**
Kaynak ZIP'i bir mod JAR'ı değildir. Referans alınan eski client bytecode'u yeni
client'a kopyalanmaz; üçüncü taraf lisansları ve mevcut kaynaklar korunur.

## Bu kurtarma adımında düzeltilenler

- Java parser'ı kullanılarak **269 dosyada 1.746** geçersiz boolean sabit/koşullu
  dönüşümü düzeltildi. String/yorumlar ve koşulun yan etkileri korunur.
  Araç: `tools/java/RepairBooleanCasts.java`; varsayılanı salt analizdir.
- `EchoHandModule` içindeki Java olmayan `<unrepresentable>` tip kaldırıldı.
- `qi` içindeki geçersiz yerel record adı `RankedModule` olarak düzeltildi.
- `fx` içindeki yalnızca dönüş tipiyle ayrılan özel `X()` yöntemi `rowMinimum()`
  oldu; public bounds API'si değişmedi. Boolean/int karşılaştırması düzeltildi.
  Gerçek `javac --release 21` artık bu sınıfı derliyor. Her iki eksen, dört köşe,
  şerit kalınlıkları ve katmanlar için ayrı davranış regresyon testi eklendi.
- Bütün Java kaynakları parser'dan geçiyor. Bu, tip kontrolü/tam derleme değildir.

## Artık Maven gerçek derleyiciyi çalıştırıyor

`mvn package`, eski sabit ret koruması yerine `tools/build_client.py` çalıştırır:

1. Resmî Minecraft 1.21.11 metadata/client/kütüphanelerini indirir; metadata ve
   Mojang dosyalarının SHA-1 özetlerini doğrular.
2. Fabric intermediary 1.21.11 mapping'i ve Tiny Remapper ile oyun derleme JAR'ını
   intermediary adlarına taşır. Projedeki kaynaklar zaten bu adları kullandığından
   client bytecode'unun named → intermediary olarak tekrar eşlenmesi gerekmez.
3. Projenin access widener'ını yalnızca oyun derleme classpath'ine uygular.
4. Sabit sürümlü Fabric Loader/API/Mixin/MixinExtras ve mevcut gömülü bağımlılıkları
   gerçek classpath'e ekler. Özetler `compile-classpath.json` içinde kaydedilir.
5. **Tüm Java kaynaklarını** `javac --release 21 -proc:none` ile derler.
6. Yalnızca javac başarılıysa sınıflar ve resource'lar yeni client JAR'ına girer.
   Başarısız denemede önceki çıktı silinir; kısmi sınıflar paketlenmez.

Yeni hat gerçek GitHub Actions JDK 21 çalışmasında bağımlılık/mapping/AW
hazırlığını tamamlayıp 1.012 Java kaynağında javac aşamasına ulaştı. Hata
varsa `target/diagnostics/client-javac.log` gerçek tam compiler çıktısını verir;
hiç compiler log'u yoksa bağımlılık/mapping hazırlığı daha önce durmuştur.
Mixin'ler zaten intermediary hedef adları kullandığından annotation processor
çalıştırılmaz. Mixin/AW yüklemesi ve kaynak çalışma davranışı oyun testi gerektirir.


## Doğrulanmış tam derleme sonucu

- İlk gerçek tam derleme (`723ed60`) **3.882 javac hatası** raporladı.
- İkinci deneme (`5eeff96`) **3.798**; en son kaynak denemesi (`e8d64df`)
  **3.538** hata raporladı.
- Son deneme: https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46679089770
- Okunabilir compiler check: https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/runs/142755876017
- Bu son denemede hesap paketinden veya HitFX'ten compiler hatası raporlanmadı;
  bu, bunların oyun içinde doğru çalıştığı veya tüm client'ın derlendiği anlamına
  gelmez. Toplam 3.538 hata yüzünden yeni mod JAR'ı oluşturulmadı.

Ek düzeltmeler: sayısal ayarın boolean biçim bayrağı ile slider oranı ayrıldı;
render capture durumunun çakışan yöntemleri ve çağıran kodları adlandırıldı;
parçacık enum'larının alanlarla çakışan adları `SpawnShape/Blend/Atlas/Collision`
oldu; `gd.Shape` ve GUI render tipleri ayrıldı. HitFX getter/settings/açıklama
yöntemleri ayrıldı; Microsoft callback ve macOS Keychain generic tipleri onarıldı.
Fabric modüllerinin kendi access widener'ları da gerçek compile classpath'ine
uygulanır. Bu özellikleri veya modülleri silerek hata sayısı düşürülmedi.

Parser tabanlı envanterde hâlâ **357** aynı sınıf içinde yöntem imzası çakışması
ve **205** olası nested-type/field adı çakışması bulunuyor. Bunlar javac toplamı
ile aynı metrik değildir; aynı kök sorun birden çok compiler hatasına yol açabilir.
Envanter araçları `tools/java/FindMethodCollisions.java` ve
`tools/java/FindTypeFieldCollisions.java` dosyalarıdır; otomatik isim tahmini yapmazlar.

## Sınırlar ve kalan işler

Basit sabit dönüşümlerin düzelmesi bütün tip hatalarının giderildiğini göstermez.
Kaynaklarda hâlâ sayı/boolean değişkenleri, ham generic tipler ve yalnızca dönüş
tipiyle çakışan başka yöntemler bulunabilir. Gerçek bağımlılıklarla derleyici
çıktısına göre bu hatalar giderilmelidir. Başarılı javac'dan sonra temiz Fabric
profiliyle açılış, menü, offline hesaplar, HUD, parçacıklar ve reload testi gerekir.

Bu çalışma ortamının ağ erişimi Mojang/Fabric/Maven depolarını kapsamıyor; tam
bağımlılık hazırlığı GitHub Actions'ta denenir. Yerelde ayrı edinilen derleyiciyle
`--release 21` ve Java 21 çalışma zamanı üzerinde bağımsız testler çalıştırıldı;
CI tam JDK 21 kullanır. Kaynak kontrolleri ile gerçek derleme sonucu ayrı tutulur.

## Girdi ve teslim

Kullanıcının referans JAR'ı Minecraft `~1.21.11`, Fabric Loader `>=0.19.5`, Java
`>=21` gerektirir ve 1.842 sınıf içerir. SHA-256/provenans:
`docs/reference-jar.json`. Eski JAR'ın geçerli olması yeni kaynakların derlendiği
anlamına gelmez.

`mvn -Psource-bundle package` yalnızca kaynak ZIP'i üretir. Bağımsız `source-zip`
işi, tam compile işi başarısız olsa da kaynakları teslim eder. Derleme/test kullanım
adımları `BUILD_INSTRUCTIONS.md` dosyasındadır.
