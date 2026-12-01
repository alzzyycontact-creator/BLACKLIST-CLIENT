# Derleme durumu — 1 Aralık 2026

**Tam kaynak Maven derlemesi başarılı; yeni BlackList JAR'ı üretildi.**
**Minecraft/Fabric içinde oyun açılışı ve modüllerin çalışma davranışı henüz test edilmedi.**

## Doğrulanmış sonuç

- Minecraft **1.21.11**, Fabric Loader **0.19.5**, Fabric API **0.141.6+1.21.11**, JDK **21**.
- Komut: `mvn --batch-mode --no-transfer-progress package`.
- Kapsam: **1.014 Java kaynak dosyasının tamamı**, gerçek Minecraft intermediary + access widener + Fabric classpath'i.
- İlk başarılı kaynak commit'i: `259e3a9b1b2d7f9f2adc8b18ab97b8deaa30aa13`.
- Son açılış/menü düzeltmelerinin kaynak commit'i: `ae27db75ee5ea2eb357ba7b6508c1070f031b559`.
- Maven/derleyici ve JAR artifact'i: https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46742010986
- Çıktı: `target/BlackListClient-1.21.11-2.3.1.jar`.
- GitHub Actions artifact adı: **BlackListClient-1.21.11-compiled**.
- Yerel regresyon paketi: **37 test başarılı**; kaynak/marka/varlık doğrulaması başarılı.

GitHub Actions sayfasının **Artifacts** bölümündeki compiled artifact'ini indirip
ZIP içindeki JAR'ı çıkarın. `sources` artifact'i farklıdır; kaynak ZIP'i kurulabilir
mod değildir. Artifact'ler GitHub'ın saklama süresine tabidir; süresi dolarsa aynı
dal üzerinde iş akışını yeniden çalıştırın.

## Açılış ekranı düzeltmeleri

Kullanıcının önceki JAR ile bildirdiği bozuk açılış/takılma incelendi. Fotoğraf
başlık atlası yerine font glyph'leri, doğru satır/UV ölçüleri ve saydam BL monogramı
kullanılıyor. Intro Minecraft'ın yükleme renderer'ını artık iptal etmiyor; yükleme,
hata işleme ve overlay kaldırma vanilla tarafından yürütülüyor. Özel menüde bir
runtime hatası oluşursa oturumluk normal menü yedeği açılıyor.

Free Character modülü ve BL config önek uyumluluğu eklendi. Detaylar ve eski bulut
servisi sınırları: `docs/menu-and-config-recovery.md`. Maven + 37 test + yeniden
üretilen görsel kontrolleri başarılı; bu düzeltmelerin kullanıcının cihazında oyun
başlatma testi yapılmış gibi sunulmuyor.

## Kurtarma ve hata geçmişi

Gerçek tam javac hata sayısı, ardışık kaynak düzeltmeleriyle
**3.882 → 3.798 → 3.538 → 1.118 → 587 → 261 → 207 → 143 → 28 → 1 → 1 → 4 → 1 → 0** oldu.
Bu sayılar kaynak taraması değil, gerçek Minecraft/Fabric classpath'i üzerindeki
derleyici çıktılarıdır. Başarılı sonuçtan önceki denemeler yeni mod JAR'ı üretmedi.

Düzeltmeler; boolean/sayı dönüşümleri, yalnızca dönüş tipiyle ayrılmış yöntemlerin
adlandırılması, iç tip/alan adı çakışmaları, generic koleksiyon ve callback tipleri,
bridge/override imzaları, lambda değişken kapsamları ve kayıp synthetic string
başlatıcılarını kapsar. Emotes/Animations başlatıcıları ayrı gerçek Java derleme ve
çalıştırma testleriyle kontrol edilir. Onarım araçlarının varsayılanı analizdir;
generic kurtarma önerileri CI derleme girdilerini kendiliğinden değiştirmez.

Modüller veya varlıklar silinerek derleme geçirilmedi. Eski referans client'ın
bytecode'u yeni JAR'a kopyalanmadı; tüm client sınıfları kaynaklardan üretildi.
Mevcut fotoğraf, şapka, parçacık ve üçüncü taraf bağımlılık varlıkları korundu.

## Maven hattı

`mvn package`, `tools/build_client.py` aracılığıyla:

1. Resmî Minecraft 1.21.11 metadata/client/kütüphanelerini indirir; Mojang SHA-1
   özetlerini doğrular.
2. Fabric intermediary mapping ve Tiny Remapper ile oyun derleme JAR'ını eşler.
3. Projenin ve Fabric modüllerinin access widener'larını derleme classpath'ine uygular.
4. Sabit sürümlü Fabric Loader/API/Mixin/MixinExtras ve gömülü bağımlılıkları ekler;
   SHA-256 özetlerini `compile-classpath.json` içinde kaydeder.
5. Bütün Java kaynaklarını `javac --release 21 -proc:none` ile derler.
6. Yalnızca javac başarılıysa sınıflar ve resource'larla yeni client JAR'ını paketler.
   Başarısız denemede eski çıktı silinir; kısmi bytecode paketlenmez.

Kaynaklar intermediary adlarını kullandığından tekrar named → intermediary mod
remap'i gerekmez. Aynı nedenle Mixin annotation processor çalıştırılmaz.
`client-compile.json`, `client-errors.json`, `client-javac.log` ve `maven-package.log`
**BlackListClient-build-diagnostics** artifact'indedir.

## Sınırlar ve oyun testi

Başarılı Maven/javac, oyunun açıldığını veya her modülün doğru çalıştığını kanıtlamaz.
Temiz Minecraft 1.21.11 + Fabric Loader 0.19.5 + uyumlu Fabric API + Java 21 profiliyle
Mixin/access widener yüklemesi, ana menü, HUD, offline hesaplar, parçacıklar ve
resource reload test edilmelidir. Offline profiller yalnızca singleplayer veya
izin verilen offline-mode sunucular içindir; Microsoft kimlik doğrulamasının yerine
geçmez. Yapılandırılmamış eski güncelleme/Discord hizmetleri devre dışıdır.

Arena ortamının ağ izinleri Mojang/Fabric/Maven depolarını kapsamadığı için tam
Maven derlemesi GitHub Actions'ın gerçek JDK 21 ortamında doğrulandı. Yerel testler
ayrı edinilen derleyiciyle çalıştırıldı; bu testler tam derlemenin yerine sunulmaz.

## Kaynak teslimi

`mvn -Psource-bundle package` yalnızca `target/BlackListClient-1.21.11-sources.zip`
üretir. Bu ZIP ve içindeki manifest kaynak teslimidir, JAR değildir.
Kullanıcının analiz için verdiği eski JAR kaynak ZIP'ine alınmaz; provenans
`docs/reference-jar.json` içindedir. Ayrıntılar: `BUILD_INSTRUCTIONS.md`.
