# BlackList — orijinal ZIP'ten temiz derleme

## Yeni JAR

**Dosya isimlendirmesi sonrası en yeni JAR için bu dalın son başarılı workflow
artifact’ini kullanın. Aşağıdaki sabit bağlantı, isimlendirme öncesi doğrulanmış
temiz başlangıç derlemesidir.**

Bu teslim önceki 1.014 dosyalık feature sürümü değildir. Orijinal
`NewBlacklist.zip` içindeki 1.007 Java girdisinden, açık onarım yaması ve kanıta
dayalı isim eşlemesiyle yeniden üretildi. İki marka geometrisi yardımcısıyla
**1.009 aktif Java kaynağı** bulunur.

[Temiz derlemenin JAR artifact'ini indir](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46748584420/artifacts/15540562879).
Artifact ZIP'ini açın ve içindeki `BlackListClient-1.21.11-2.3.1.jar` dosyasını alın.
Bu workflow'da tam Maven derlemesi **0 javac hatasıyla** tamamlandı; **36 test geçti**.

Minecraft **1.21.11**, Fabric Loader **0.19.5**, uyumlu Fabric API ve **Java 21**
ile önce ayrı, temiz bir test profilinde deneyin. Kaynak ZIP'ini `mods` dizinine
koymayın. Gerçek Minecraft/Aerix/GPU açılışı bu ortamda test edilmedi.

## Kaynaklar ve kapsam

- `upstream/java`: ZIP'ten alınan, SHA-256 ile doğrulanan 1.007 orijinal Java dosyası;
  yalnızca denetim girdisidir, mod JAR'ına girmez.
- `recovery/source-restoration.patch`: derleyici/decompiler onarımları ve istenen
  BlackList geometri değişikliklerini açıkça gösterir.
- `recovery/semantic-names.json`: görevi kanıtlanan altı sınıfın anlamlı adları ve
  gerekçeleri. Ek olarak `recovery/type-names.json`, bütün 1.009 aktif Java
  dosyasını listeler: kalan 826 obfuscate dosya adı değiştirilmiştir. Doğrulanmış
  roller ile geçici API/görev adları ayrıdır; özgün özel adların tümünün çözüldüğü
  iddia edilmez. `type-name-edits.tsv` 27.177 derleyici-doğrulanmış düzenlemeyi
  bayt kontrolüyle yeniden uygular.
- `src/main`: tam derlenen aktif client ve korunmuş kaynaklar.
- `recovery/README.md`: bilinçli servis istisnaları ve kapsam dışı eski eklemeler.

Önceden eklenen Free Character, offline hesap UI'si, manuel bağlantı ekranı,
ek HitFX presetleri ve safe-menu rewrite bu temiz sürüme taşınmadı. Orijinal
Microsoft hesap akışı, parçacık presetleri ve açılış mixin/timeline akışı korunur.
Logo/başlık BlackList'tir. Marka dışı ikili görsel/ses/fontlar hash ile test edilir.
Eski otomatik updater ve bize ait olmayan servis kimlikleri etkinleştirilmedi.

## Gereksinimler

- JDK 21, Maven 3.9+, Python 3.11+
- İlk tam build için Mojang/Fabric/Maven depolarına ağ erişimi
- Görsel testleri için `python3 -m pip install -r tools/requirements.txt`

```sh
# Orijinal girdilerden aktif Java kaynaklarını aynı baytlarla yeniden oluştur.
python3 tools/restore_clean_sources.py

# Kaynak/marka/metaveri, orijinal davranış sözleşmesi ve koruma testleri.
python3 -m pip install -r tools/requirements.txt
python3 -m unittest discover -s tests -v
python3 tools/check_generated_assets.py

# TÜM aktif Java dosyalarını gerçek Minecraft/Fabric classpath'iyle derle.
mvn --batch-mode --no-transfer-progress package

# Sadece kaynak ZIP'i: kurulabilir mod değildir.
mvn --batch-mode --no-transfer-progress -Psource-bundle package
```

Windows'ta Python komutu `python` ise Maven'e `-Dpython.executable=python` ekleyin.
Başarılı tam build çıktısı: `target/BlackListClient-1.21.11-2.3.1.jar`.
Başarısız javac kısmi/eski JAR teslim edemez. Referans client bytecode'u,
stub sınıflar veya kırpılmış modüller kullanılmaz.

## GitHub Actions

`.github/workflows/build.yml` iki ayrı işi çalıştırır:

1. **Compile full client against Minecraft and Fabric**: gerçek `mvn package`;
   yalnızca başarılıysa `BlackListClient-1.21.11-compiled` yüklenir.
2. **Validate and package source ZIP**: testler ve tam kaynak arşivi;
   `BlackListClient-1.21.11-sources` bir mod JAR'ı değildir.

`BlackListClient-build-diagnostics` altında derleyici ve Maven kayıtları bulunur.
`client-compile.json` gerçek derleme kapsamını; `compile-classpath.json` bağımlılık
özetlerini kaydeder. Kaynak işi yeşil diye client build'i başarılı sayılmaz.
Artifacts süreli saklanır; süre dolarsa aynı dalın workflow'unu yeniden çalıştırın.
