# BlackList kaynak ZIP'i ve GitHub Actions

## Önce durum

**Bu ZIP kurulabilir Minecraft modu değildir; kaynak teslimidir.**
İçinde BlackList'e dönüştürülmüş 1.014 Java kaynak dosyası, varlıklar, `pom.xml`,
testler ve `.github/workflows/build.yml` bulunur. Decompiler çıktısındaki derleme
hataları onarıldı; gerçek Minecraft/Fabric classpath'i üzerinde bütün kaynaklarla
Maven package başarıyla tamamlandı. Oyun içi açılış testi henüz yapılmadı.

Yeni JAR: [BlackListClient-1.21.11-compiled](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46742010986/artifacts/15538846845).
Artifact ZIP'ini açıp `BlackListClient-1.21.11-2.3.1.jar` dosyasını çıkarın.
Minecraft 1.21.11 + Fabric Loader 0.19.5 + uyumlu Fabric API + Java 21 profiliyle
önce temiz bir test ortamında deneyin. Kaynak ZIP'ini `mods` dizinine koymayın.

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
# fx.java artık derlenir; bu tek sınıf tam client derlemesi değildir.
python3 tools/source_compile_probe.py

# Gerçek MC 1.21.11 intermediary + access widener + Fabric classpath ile tüm kaynakları derler.
# İlk çalıştırmada Mojang/Fabric/Maven depolarına internet erişimi gerekir.
# Yalnızca javac tamamen başarılıysa target/BlackListClient-1.21.11-2.3.1.jar oluşur.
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

JDK 21 varsa testler Minecraft'tan bağımsız AWT amblemini, offline profil saklamayı,
builder şerit/katman hesabını ve boolean onarım aracını gerçek derleyiciyle kontrol eder. Bu testin geçmesi bütün client'ın derlendiği anlamına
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
   - `BlackListClient-1.21.11-compiled`: yalnızca tam javac/Maven başarılıysa yeni mod JAR'ı.
5. `client-readiness` işinin Maven ve compiled artifact yükleme adımları yeşil
   olmalıdır. Sonraki bir değişiklik derlemeyi bozarsa ayrı `source-zip` işi yine
   kaynakları teslim eder; bu başarısız derlemeyi başarılı göstermez. Artifact'ler
   süreli saklanır; süresi dolarsa iş akışını yeniden çalıştırın.

**Yeşil kaynak ZIP'i işi = kaynak teslimi başarılı. Çalışan mod üretildi demek değildir.**
`javac-probe.log` dosyası tüm projedeki hataların envanteri değil, Minecraft'a bağımlı
olmayan tek bir sınıftaki gerçek hata örnekleridir. Yeni API/Discord/güncelleme
servislerini ayrıca yapılandırmak ve oyun içi davranışı test etmek gerekir.

## Tam derleyici kayıtları

`target/diagnostics/client-javac.log` tüm kaynakların gerçek javac çıktısıdır.
`client-compile.json` kapsamı ve başarı durumunu, `compile-classpath.json` gerçek
bağımlılıkların SHA-256 özetlerini kaydeder. Bağımlılık önbelleği
`target/dependencies` altındadır ve Git'e/kaynak ZIP'ine eklenmez.
GitHub'daki **Full client compiler diagnostics** check'i log'un sınırlandırılmış
okunabilir kopyasını gösterir. Başarılı derleme olursa ayrıca
`BlackListClient-1.21.11-compiled` artifact'i yüklenir.
