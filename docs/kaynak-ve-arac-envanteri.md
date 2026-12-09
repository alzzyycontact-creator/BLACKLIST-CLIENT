# Referans istemciler ve inceleme araçları

## Durum

Bu liste statik incelemedir; çalışan bir taşıma veya birebir eşdeğerlik kanıtı değildir. Referans JAR'lar ve üçüncü taraf araçlar Git'e eklenmez. Mevcut özellikler ancak yerine geçen uygulama ve gerekli bağımlılıklar doğrulandıktan sonra kaldırılmalıdır. Kaynakların lisansı ve dağıtım izinleri doğrudan yeniden kullanım öncesinde ayrıca doğrulanmalıdır.

| Kaynak | Bulgu | Durum |
| --- | --- | --- |
| 67 Client | `67ClientSourceByDexter.zip` indirildi: 1.6.2 olarak etiketli kaynakta `ChunkFinderModule`, `SusChunkFinderModule` ve ilgili renderer/scanner var. Chunk Finder bal dolu kovan sinyaline dayanıyor. Arşivde ChunkFinderV2 veya ayrı oyuncu modeli uygulaması adı bulunmadı. | ZIP statik olarak kurtarılmış kaynak olarak tanımlanıyor; eksiksiz veya çalışır olduğu doğrulanmadı. İstenen V2 ve modellerin bu arşivdeki karşılığı henüz belirlenemedi; başka istemci 67 diye sunulmamalı. |
| Cillops Free 1.21.11 | JAR'da `ChunkFinderV2`, `CustomSkin`, `SkinPickerScreen`, bıçak ve Crystal/Sword/Mace bot isimli sınıflar var. | Sınıf adları tek başına çalışan uygulama kanıtı değil. CrystalPvpBot decompile çıktısında çok sayıda boş metot/sabit dönüş var; gerçek davranış ve bağımlılıkları doğrulanmadı. Cillops ChunkFinderV2, 67 sürümü olarak sunulmamalı. |
| Noble V4.2.10 | İndirilen JAR bir yükleyici; modül uygulamaları doğrudan giriş isimleri olarak görünmüyor. Önceki incelemede payload'da gerçek bot sınıfları ve bağımlılıkları bulundu; kayıtlar `SEMANTIC-PROGRESS.md` ve karşılaştırma belgelerinde. | Cillops kodunun tam olup olmadığı ve birebir taşıma için Noble bağımlılık zinciri ayrıca doğrulanmalı. |

## İnceleme araçları

Aşağıdaki GitHub projeleri `.cache/tools/` altında kaynak olarak indirildi; bu dizin kalıcı Git içeriği değildir. Bunlar çalıştırılabilir şekilde kurulmuş veya bu JAR'ları başarıyla çözmüş sayılmaz:

- [Vineflower](https://github.com/Vineflower/vineflower), Apache-2.0, commit `b8273988af850e8cfb234ca08d129058502b032f`: Java decompiler.
- [java-deobfuscator](https://github.com/java-deobfuscator/deobfuscator), Apache-2.0, commit `e7b6eba9bfc8962968c5eb94c1588f30e309b1e1`: seçilen obfuscator'a özgü bytecode dönüşümleri; evrensel çözüm değil.
- [Recaf](https://github.com/Col-E/Recaf), MIT, commit `5123bf2820fa16754db4a7e9d6037b1eacf32d3c`: bytecode inceleme ve düzenleme aracı.
- CFR JavaScript sürümü `@run-slicer/cfr@0.1.8-0.152`, `.cache/tools/cfr`: bazı sınıflarda çıktı verdi; işlem daha sonra bellek nedeniyle sonlandırıldı. Çıktılar mutlaka bytecode ve bağımlılıklarla doğrulanmalı.
- Projedeki `tools/deobfuscate_mc.py` ve `tools/yarn_convert.py`, Minecraft isim eşleştirmesi için yardımcı araçlardır; özel istemci obfuscation'ını otomatik çözmezler. Girdi dosyalarını değiştirebileceklerinden yalnızca kopyada çalıştırılmalıdır.

Java/JDK bu ortamda bulunmuyor. GitHub release asset indirmeleri izin verilmeyen release-assets hostuna yönlendirildiği için başarısız oldu; Vineflower ikili sürümü kurulmadı. Gradle testleri ve oyun içi doğrulama henüz çalıştırılmadı.

## Cillops panel arayüzü (kısmi uyarlama)

Cillops `PanelGuiScreen` bytecode'unda 118 birimlik sürüklenebilir kategori sütunları, katlanır başlıklar, sol tıkla modül değiştirme, sağ tıkla ayar açma, arama ve yapılandırma düğmesi tespit edildi. Blacklist'te mevcut düzenleri değiştirmeden **Settings → ClickGUI → Menu → Panel Menu** seçeneği altında bu etkileşimlerin bir uyarlaması eklenmiştir. Ayarlar ve HUD/config işlemleri Blacklist'in mevcut sistemlerine bağlıdır. Bu, orijinal sınıfın ve bütün görsel efektlerin/değişik ayar türlerinin birebir taşındığı anlamına gelmez; oyun içi test sonucu ayrıca kontrol edilmelidir. Sütun konumları oturum içindedir, profil dosyasına kaydedilmez.

## Cillops karakter model varlıkları

Cillops Free JAR içinde `assets/cillops/models/skins/` altında 3B model JSON'ları ve PNG dokuları da bulunuyor (örneğin Batman, Bonnie, Charizard, Dancing Banana, SpongeBob ve Tung Tung Sahur). JSON'lar kemikler, ağırlıklar, üçgenler ve UV verileri içeriyor; bunlar normal Minecraft 64×64 oyuncu skin PNG'leri değil. Blacklist'in mevcut `CharacterBody` arayüzü yalnızca mevcut Sahur/Banana yolunu destekliyor. Bu varlıkları dosya adıyla seçime eklemek onları çalışır hâle getirmez: genel iskelet/mesh renderer, animasyon ve el bağlantıları uyarlanmalı, kullanıcı tarafından sağlanan arşiv için dağıtım izinleri doğrulanmalıdır. Bu nedenle henüz taşınmış olarak sayılmıyorlar.
