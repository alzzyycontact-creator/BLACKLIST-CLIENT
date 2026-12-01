# Derleme durumu — 1 Aralık 2026

**Tam istemci derlemesi başarısız. Kurulabilir yeni mod JAR'ı üretilmedi.
Oyun açılışı test edilmedi.** Kaynak doğrulaması ve bağımsız Java testleri başarılı.

## Bu onarımda yapılanlar

- **1.953** decompiler kaynaklı boolean cast ifadesi giderildi:
  - 1.589 adet `(boolean)0/1` → `false/true`;
  - 157 adet açık 0/1 koşullu ifade → boolean koşul;
  - 189 adet yerel tipi `int`/`byte` olarak doğrulanan değişken → `!= 0`;
  - 12 boolean switch, 5 karışık bitwise ifade ve 1 karışık koşullu ifade onarıldı.
- `fx.java`: yalnızca dönüş tipine göre çakışan private `X()` metodu
  `minAlongRow()` olarak ayrıldı. Public `X():fx.o` korundu; boolean/int yön
  karşılaştırması düzeltildi. `FxSmoke` iki eksen/iki başlangıç yönü, satır ve
  katman sınırları, bant-grubu sıralama anahtarları ve koordinat ayrıştırmayı sınar.
  Sıralama anahtarı tek tek blokları değil, aynı genişlik bandındaki blokları
  gruplayan önceliği temsil eder; testler bu sözleşmeyi korur.
- `qi.java`: geçersiz yerel record adı `1t`, kullanım yerleriyle birlikte
  `RankedModule` olarak düzeltildi.
- `EchoHandModule.java`: Java'da geçersiz `<unrepresentable>` cast'i kaldırıldı;
  gerçek setting taban tipi `lo` kullanıldı ve anonim sınıf davranışı korundu.
- Testler artık bozuk kaynakların sayısının sabit kalmasını beklemez; düzeltmelerin
  geri bozulmasını ve iki sözdizimi sorununun tekrar eklenmesini denetler.

## Gerçek derleme hattı

**`mvn -Pclient-build package`**, Gradle **9.2.1** / Fabric Loom **1.15.5**
üzerinden tüm kaynakları derlemeyi ve remap etmeyi dener. Bu profil yalnızca
önceden belirlenmiş bir koruma hatası vermez. GitHub üzerinde Minecraft ve
bağımlılıklar hazırlanmış, gerçek `compileJava` aşamasına ulaşılmıştır.

Hedefler: Minecraft **1.21.11**, Loader **0.19.5**, Fabric API
**0.141.6+1.21.11**, Java **21**. Kaynak intermediary adlarını korumak için aynı
oyun sürümünün mapping dosyasına eşdeğer named sütunu eklenir. Geliştirme AW'si
ayrı hazırlanır; kaynak AW değiştirilmez. Remap sonrası metaveri, entrypoint ve
AW başlığı kontrolü vardır, ancak derleme başarısız olduğu için bu sonraki
paketleme/çalışma zamanı kontrolleri henüz doğrulanamamıştır.

Kök recovered client JAR'ı derleme classpath'ine veya yeni çıktıya alınmaz.
Profilsiz Maven `package` hâlâ doğrulanmamış binary üretimini reddeder.
Komutların tam açıklaması: [BUILD_INSTRUCTIONS.md](BUILD_INSTRUCTIONS.md).

## Son doğrulanan GitHub sonucu

Kaynak kod commit'i: **`da044e3a0ff5dda7355f831e40feb0072733d0cd`**.

- [Maven kaynak doğrulaması, testler ve görsel karşılaştırması](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46711300386): **başarılı**.
- [Maven kaynak ZIP'i, bağımsız Java testleri ve tam Fabric denemesi](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46711300470):
  kaynak ZIP'i **başarılı**; `-Pcompile-probe test` **başarılı**;
  `-Pclient-build package` **başarısız**.
- Tam derleyici hâlâ `CustomSkyModule`, `cp`, `module/lo`, `sz`, `sh`, `bk`,
  `v`, `ys` gibi sınıflarda aynı parametreli/aynı adlı farklı dönüş tipli
  metotları raporluyor. Bu metotların çağrı yerleri de dönüş tipi ve kullanım
  bağlamına göre ayrılmalıdır; yalnızca metot adını değiştirip çağrıları
  bırakmak veya sınıfları derlemeden çıkarmak çözüm değildir.
- Bu liste tam hata envanteri değildir. Derlemenin sonraki aşamalarında generic,
  tip ve API uyumu sorunları da giderilmek zorunda olabilir.

Yerelde 30 test çalıştırıldı: **27 başarılı**, JDK gerektiren **3 test atlandı**.
GitHub JDK 21 / Pillow ortamında Maven test adımları başarılı oldu. Yerelde
JDK/Maven bulunmadığından tam derleme GitHub üzerinde denendi.

## Teslim ve kayıtlar

Actions artefaktları (14 gün saklanır):

- `BlackListClient-1.21.11-sources`: kaynak ZIP'i ve Maven paketleme kaydı.
- `BlackListClient-build-diagnostics`: gerçek `fabric-build.log/json`,
  `javac-probe.log/json` ve `maven-package.log`.
- Client JAR artefaktı **yoktur**; yalnızca tam derleme başarılı olursa yüklenir.

Drive arşivinin boyutu/SHA-256 kaydı: `docs/drive-import.json`.
Mevcut referans binary'nin özeti: `docs/reference-jar.json`. Referans binary,
BlackList kaynaklarından yeni derlenmiş bir mod olarak sunulmaz. Yerel ağ izinleri
Actions indirme sunucularını kapsamadığından artefaktların varlığı ve iş/adım
sonuçları GitHub API üzerinden, derleyici örnekleri check annotations üzerinden
doğrulandı.
