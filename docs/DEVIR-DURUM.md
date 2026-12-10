# Devir iş kalemleri — durum panosu

Kaynak: `DEVIR-YAPILACAKLAR.md` (snapshot `08c4e1b`). Bu pano, o listedeki her maddenin
bu depoda **neye bağlandığını**, kaynakta ne görüldüğünü ve neyin hâlâ yapılamadığını
kaydeder. Bu dosya, bir JAR sürüm notu değildir; hiçbir madde "tamam" sayılmadan önce
aşağıdaki kapıların yeşil olması gerekir.

## Doğrulama kapıları (bu ortamda durum)

| Kapı | Ne yapar | Bu ortamdaki durum |
| --- | --- | --- |
| Yerel ECJ derlemesi | 1494 `src/main/java` dosyasını Minecraft 1.21.11 + Yarn build.6 sınıf yoluna karşı derler | **GEÇTİ — 0 hata, 2569 class.** Araçlar `pip` (jdk4py runtime) ve `npm` (@ctxo/lang-java-analyzer → `ctxo-jdt-analyzer-17.jar`) üzerinden geldi; sınıf yolu `build-artifacts` dalındaki `release/cp.tgz` (109 JAR) oldu. ECJ Java 17 dil seviyesidir ve javac 21'in yerini tutmaz, ama tüm sembolleri gerçek MC/Fabric API'sine karşı çözer. |
| Yerel test koşusu | 38 test sınıfı, JUnit 5 gerektirir | **75/78 geçti, 1 atlandı.** Repoda JUnit yok; `org.junit.jupiter.api` için minimal offline shim + reflection runner kullanıldı (artık `@TempDir` alanı da enjekte ediliyor). Kalan 2: `MapartImageDecodeTest` (LWJGL native yok; Linux'ta PNG decode için `liblwjgl.so` gerekir), `WindowsSpotifyTest` Windows'a özel olduğu için atlanıyor. Bunlar CI'da gerçek JUnit + native kütüphanelerle koşar ve yeşildir. |
| `./gradlew test build` | Java 21 javac + remap + JUnit | Bu sandbox'ta **çalıştırılamaz** (JDK 21/Gradle/Fabric-Mojang depoları erişilemez). |
| GitHub Actions `Build` | Java 21 javac, JUnit, shader, sanal istemci ve dünya duman testleri | Push sonrası tetiklenir. Son koşu (`48365145300`, ebeveyn `08c4e1b`) derleme+test+duman adımlarında yeşildi; yalnızca `actions/upload-artifact` depolama kotası dolu olduğu için kırmızıydı. Bu tur, JUnit özetini `TEST-RESULTS.txt` olarak ve JAR'ı Git blob'u olarak kotasız biçimde yayımlıyor. |
| Gerçek sunucu testleri | SMP/UHC/Sword/Crystal/Mace botlarının gerçek hedefle savaşı | **Bu ortamda mümkün değil**; oyun istemcisi ve sunucu yok. |

Bu dosyadaki "eklendi/iyileştirildi" ifadeleri yalnızca kod düzeyindedir; CI koşusu
kanıtlanmadan sürüm notuna "tamamlandı" yazılmamalıdır.

## Madde madde

### 1. Cillops karakter modelleri (`render/Cillops*`, `PlayerModel`)
- Geçen tur eklenenler korunuyor: kafa kemiği adı eşleme (`CillopsRig`), 16 modelin yüklenmesi.
- **Bu tur eklendi:** `CillopsRig.Pose` ile yumuşatılmış eklem açıları (pop yok), havada
  bacak sabitleme, hasar anında kısa gövde eğilmesi (`CillopsCharacterBody#hurt`), kafa
  eğimi + baş yaw sınırları (60°/40°). `CillopsRigTest` bunları Java/Minecraft'sız doğrular.
  Dünya dumanı 16 modelin her biri için `characterSubmitted` kaydı tutuyor.
- **Hâlâ eksik:** Cillops'un **orijinal animasyon klipleri** (kaynakta `.animation`/clip verisi yok;
  yalnızca dönüştürülmüş mesh + UV var). Her modelin UV/yüz yönü yalnızca oyun içi görsel testle
  doğrulanabilir. 16 modelin tamamı için otomatik görsel doğrulama yok.
- Asset lisans notları (`asset-notice.txt`, `hitler-license.txt`) korunuyor.

### 2. Botlar (`module/modules/bot`, `net/nobleclient/upstream`)
- **Bu tur:** Crystal PvP Bot'a `anchorCooldown` eklendi; anchor şarj/patlatma isteği artık
  her tick tekrar gönderilmiyor (paylaşılan `PlacementControl` birkaç tick ister). Enable/disable
  sıfırlaması ve disable'da tuş bırakma korunuyor; `NobleBotSupport` tek-motor kuralını uyguluyor.
- **Doğrulandı (statik):** `WorldSmoke` bot yaşam döngüsünü (enable → N tick → disable → tuş bırakma)
  ve Sword bot'un eğitim hedefini edinip strafing yapmasını denetliyor.
- **Hâlâ eksik:** gerçek sunucuda savaş (SMP/UHC/Sword/Crystal/Mace), envanter ve anti-cheat
  etkileşimi. Fake Player testi sunucu savaşı sayılmaz.

### 3. Chunk Finder V2 (`finding/ChunkFinderV2`, `ChunkClusters`)
- **Bu tur eklendi:**
  - `Level 5 Only` ayarı (varsayılan açık): kapatıldığında seviye 3–5 kovan da işaretlenir
    (daha fazla örnek; doğal kovan da eşleşir, bilinçli).
  - Dünya değişiminde tam sıfırlama (zaten var) + `firstSeen`/`notified` budama testi.
  - `ChunkClusters.merge` için bootstrap bağımsız birim testleri (birleştirme, ayrık kümeler, kimlik).
  - `RenderServices.findingNotify` ile Base Finding bildirimi; `EspStyle` ile yer işareti.
- **Hâlâ eksik:** kullanıcının istediği "gerçek üs doğrulama" (yalnızca kovan sinyali), performans ölçümü ve geniş dünya varyasyonları.

### 4. Bıçaklar / skinler (`render/SwordModels`, `loader/KnifeSkins`, `KnifeKind`)
- Mevcut sistem Cillops değil, Valve/khairul169 kaynaklı; asset notice doğru şekilde korunuyor.
- **Bu tur:** `KnifeKind` sıralaması/label'ları test altına alındı; `be.reload()` hata yolları
  (eksik model → vanilla kılıç) mevcut.
- **Hâlâ eksik:** kullanıcıya ait Cillops JAR'ındaki kılıç/bıçak geometrisi ve dokuları bu depoda yok;
  lisansı doğrulanmadan içe aktarılmayacak. `SkinChanger`/`SkinOverrides` için PNG + kullanıcı adı
  kalıcılığı oyun içi test gerektiriyor.

### 5. HUD ve editör (`gui/Hud*`, `config/HudScenes`)
- **Bu tur eklendi:** Panel Menu sütun konumlarının profil dosyasına kaydı.
  `MenuPreferences` içine `panelColumns` (kategori → x,y) + `panelColumnsRevision`; geri yükleme
  sınırlı/doğrulanmış (bilinen kategori, koordinat ±10000, en fazla 32 kayıt, revizyon zorunlu).
  `ModernGuiController` sürükleme sırasında yalnızca bellekte senkronlar, **fare bırakılınca**
  diske yazar. Birim testleri: `MenuPreferencesPanelColumnsTest`; dünya dumanına
  `smokePanelColumnsPersist` (gerçek sürükleme → kaydet → yükle → karşılaştır) eklendi.
- **Doğrulandı (statik + test):** undo/redo yığını (`HudWorkspace`), sahne kaydı/yükleme ve
  bozuk JSON'un diğer sahneleri kaybetmemesi (`HudScenesTest`), profil değişiminde geçmişin
  temizlenmesi. Ayrıca boş sahne yüklenirken artık sahte "boş layout" uygulanmıyor (log + atla).
- **Hâlâ eksik:** tıklama/sürükleme/ölçek için tam UI senaryosu ve Classic/Panel menü tıklama
  regresyonu; oyun içi görsel test gerekir.

### 6. Self Destruct (`player/SelfDestruct`)
- Davranış bilinçli olarak sınırlı: yalnızca etkin modülleri kapatır; **dosya silmez, modu boşaltmaz**.
  Yıkıcı işlem (JAR/config silme) habersiz eklenmedi; kapsam netleşmesi kullanıcıya bağlı.
- Bu turda yalnızca gözlemlenebilirlik eklendi: `stoppedModules()` sayacı ve durum metni.
  (Önceki denemede eklenen "ayarları geri yükle" ayarı, `Setting` API'sinde metin geri yükleme
  olmadığı için geri alındı; modül listesi değiştirilmedi.)

### 7. Derleme/test
- Yerel doğrulama: ECJ ile **1494 dosya 0 hata**, testlerde **75/78 + 1 atlandı** (yukarıdaki tabloya bakın).
  Bu turda yakalanan gerçek hata: `CillopsRig` içinde `apply` ile `applyPosed` aşırı yükleme
  çakışması (derleyici + `CillopsRigTest` yakaladı).
- ECJ'nin Java 17 kuralı gereği nitelikli `case` etiketleri (`InputUtil.Type.KEYSYM`,
  `Direction.Axis.X/Y/Z`, `Config.Reaction.*`) niteliksiz yapıldı; javac 21 için de geçerli.
- CI `.github/workflows/build.yml` Java 21 + JUnit + shader + dünya dumanı içeriyor; ayrıca artık
  **JUnit özeti `TEST-RESULTS.txt`** ve **JAR Git blob'u** üretiyor (artifact kotası dolsa bile kanıt).
- Bu turda eklenen testler saf Java oldukları için CI'da doğrudan koşar.

### Sürüm
- `mod_version` bu turda değiştirilmedi; yalnızca doğrulanmış bir JAR sürümünde artırılmalı.
- Eski JAR/dosyalar Drive'dan silinmedi (DEVIR dokümanın kuralı: önce yeni sürüm doğrulanır).

## Cillops içe aktarımı (2026-12-09, ikinci tur)

Sahibi Cillops JAR'ındaki bıçak/klip varlıkları için dc (`lukepro989`)'dan **yazılı izin
aldığını beyan etti**. JAR içindeki `assets/cillops/knives/CREDITS.md` bu iznin aksini
söylediği için dosya değiştirilmeden `knives/CILLOPS-CREDITS.md` olarak korundu ve
`ASSET-NOTICE.txt`'ye denetlenebilir bir not eklendi.

| Ne | Önce | Sonra |
| --- | --- | --- |
| Emote'lar | Agent'ın uydurduğu 10 sahne pozu (BL Throne/Wings, Hover, Moon Seat…) | Silindi. Yerine JAR'daki **8 gerçek klip** (charizard Flying, dancing_banana 3 dans, bonnie idle, 2 ghost_azrael, verity) |
| Klip boyutu | 3.7 MB JSON | **304 KB** (gzip; `EmoteCatalog` gzip sihrini algılıyor) |
| Bıçaklar | Valve + khairul169, 6.6 MB | **Cillops Bedrock geometrisi** (bayonet, M9, stiletto, butterfly, karambit), 1.9 MB |
| Texture'lar | 15.6 MB karakter + 5.7 MB menü/sky | 4.2 MB + 2.9 MB (UV'ler normalize olduğu için kayıpsız) |
| `src/main/resources` | 47 MB | **28 MB** |
| JAR | 47.3 MB | **28.4 MB** |

Bıçaklar mevcut `equip/inspect/attack` rig'ini yeniden kullanıyor (Cillops'un kendi
`.animation.json` dosyaları henüz taşınmadı). M9'un yarı-yarı 1024×512 atlası ve
`blade`/`body` parça ayrımı loader testlerinin istediği gibi korundu.

## Doğrulanmış sürüm (2026-12-09)

- GitHub Actions **48400510597** (`ef4c1a9`): tüm adımlar yeşil — 28.4 MB JAR,
  SHA256 `d4d3adce39ad9dd94cd5ab8a83ab1d49f7e02d5f4e2b280620bfdf676b3d32f4`.
  Drive dosya kimliği `1LT45lHPCoutQke4gJbKk0zd0H2k8rraM` (Drive'ın kendi SHA256'sı aynı).
  Eski 47 MB JAR çöpe taşındı.
- Önceki koşu **48389424523** (`610fd30`): tüm adımlar yeşil — Gradle build, 78 JUnit testi,
  sanal ekran client smoke, düz dünyada FOV/kamera smoke (16 karakter modeli + Panel Menu
  kolon kalıcılığı), kanıt blob'ları ve artefakt yüklemesi.
- JAR: `BlackList-0.2.7-preview.2.jar`, **47.338.056 bayt**,
  SHA256 `3d3262ab7c4378aef309142f9796fd9916184610cd8c6646d5df99f6ec3cacf8`.
  Blob'lardan yeniden birleştirilip zip bütünlüğü (3203 girdi) doğrulandı.
- Google Drive'a yüklendi: dosya kimliği `13m2e_74XCgad12d_Jpe2MAI7BoGEOaPV`; Drive'ın
  bildirdiği SHA256 yukarıdakiyle birebir aynı. Klasörde bu sürümden önce bir BlackList JAR'ı
  bulunmadığı için "eski JAR'ı sil" adımı uygulanacak bir dosya bulamadı (silinen bir şey yok).
- CI'da yakalanıp düzeltilen gerçek hatalar: (1) Panel Menu smoke'u `Map.equals` ile `int[]`
  değerlerini kimlikle karşılaştırıyordu → içerik karşılaştırması; (2) SpongeBob modeli geç
  yüklendiğinde sabit tick'te ekran görüntüsü atlanıyordu → model çizilir çizilmez yakalanıyor.

## Oturum kaydı — 2026-12-09 (commit 0829ca7)

### Bulunan ve düzeltilen kök nedenler

**1. Asset namespace ikiye bölünmüştü.** İstemci bıçakları, emote'ları, şapkaları,
crosshair'i ve açılış logosunu `assets/blacklist-client/` altında arıyordu; o klasörde
yalnızca `uhc/tournament-trained.json` var. Dosyaların hepsi `assets/blacklist/`
altında. Sonuç: bıçaklar vanilla kılıca düşüyordu, emote'lar hiç yüklenmiyordu,
ikonlar magenta kare çiziyordu. 13 çağrı yeri düzeltildi (`be.java`, `EmoteCatalog.java`,
`g9.java`, `g8.java`, `wb.java`, `wq.java`, `wy.java`, `PrismArtwork.java`,
`StartupBrandTexture.java`, `r3.java`, `r5.java`, `f.java`, `v.java`, `wx.java`,
`rt.java`, `MenuEmoteProps.java`, `CapeTextures.java`, `Render3D.java`,
`ContainerBrandMixin.java`).

**2. `.json.gz` ikon çözümü.** `entry.icon()` `file.replace(".json",".png")`
yapıyordu; `cillops_x.json.gz` → `cillops_x.json.png` üretiyordu. Önce `.json.gz`,
sonra `.json` silinecek şekilde düzeltildi.

**3. Emote tekerleği hiç yazılmamıştı.** `wheelKey` ayarı "Hold to open the emote
wheel" diyor, `wheelKeyCode()` var, ama çağıran yok. Yeni `EmoteWheelScreen`
(radyal, 8 dilim, basılı tut → bırak) yazıldı ve `Emotes.onTick()` basış kenarına
bağlandı.

**4. Emote anında iptal oluyordu.** `r0.Y()` ilk tick'te hareket girdisini görünce
emote'u kesiyordu. `GRACE_TICKS = 4` eklendi; fade-in boyunca hareket iptal etmiyor.

**5. Bıçaklar dev siyah kütleydi.** Bedrock rig'lerinde `righthand_pos` /
`lefthand_pos` görünmez el çapaları var: `size=[4,12,4]`, gerçek bıçak ~6 birim.
Converter bunları da çiziyordu. `HELPER_BONES` filtresi + el/pos/view kemik atlaması
eklendi. Ayrıca `blade`/`body` ayrımı artık haritalanmış uzayda **tutamak orta
noktası** ile yapılıyor (5 paketin yalnızca 2'sinde `blade` adlı kemik var).

### Doğrulama (yerel, CI öncesi)
- `be.java` / `EmoteCatalog.java` / `g9.java` yolları gerçek dosyalarla eşleşiyor.
- Bıçak vertexleri: `maxcoord 1.15` (yükleyici sınırı 4.0), blade `Y[~0.55,1.15]`,
  body `Y[0.00,~0.58]` — beş bıçakta da tutarlı.
- 16 Cillops karakterinin `b3d.gz` + `png` çifti tam.

### Yedekler
- GitHub: `0829ca7` — `origin/arena/904e3f0c-blacklist-client`
- Drive git bundle: `1CfwlUO--FyZ3o0BGizI4g76mVnKex-Q5` (53 MB, tam geçmiş)
- Drive JAR (önceki yeşil build): `1LT45lHPCoutQke4gJbKk0zd0H2k8rraM` (28.4 MB)

### Sıradaki işler (kullanıcı onayı bekliyor)
1. CI'ı yeşile al, yeni JAR'ı Drive'a koy, eskiyi çöpe taşı.
2. Cillops emote'larını BL adına çevir (`Cillops Flying` → `BL Flying` vb.).
3. Cillops'un 10 emote'unu daha al: Take the L, Hoppin Dih, Wizox Ban, Farex Pearl,
   Twerking, Orange Justice, Passinho, Lush Life, Neon Shuffle, Sidewave
   (sesler `assets/cillops/sounds/emotes/*.ogg`, toplam 3.4 MB).
4. Emote seçim ekranını Cillops tarzı tekerlek/3D model önizleme ile güzelleştir.
5. `CillopsCharacter` 3D model seçimini "Hats" gibi görsel seçici yap.
6. DonutSmp sekmesini Bots'a taşı (adı görünmesin), Noble botları gerçekten aktar.
7. Settings → Panel Menü referans görseldeki gibi 7 sütunlu kompakt düzen;
   değiştirilince menü kapanıp yeniden açılsın.
8. Bıçak animasyonlarını (`KnifeClipButterfly`, `KnifeClipM9`, `KnifeClipStiletto`,
   `KnifeInspectClip`, `SwordInspect`) portla.
9. Kullanılmayan/tekrar eden modülleri birleştir (174 modül var).

## Oturum 2 — 2026-12-09 (commit 257635c)

### Önemli mimari düzeltme (önceki oturumun hatası)

Önceki oturumda "asset namespace ikiye bölünmüş" diye 13 çağrı yeri
`assets/blacklist-client` → `assets/blacklist` yapıldı. **Bu yanlıştı ve geri
alındı.** Gerçek mimari:

- `build.gradle` → `sourceSets.main.resources.exclude 'assets/blacklist/**'`
- `processResources` → `from('src/main/resources/assets/blacklist'){into 'assets/blacklist-client'}`

Yani kaynak ağacındaki `assets/blacklist` kasıtlı olarak JAR'da
`assets/blacklist-client` olarak yayınlanıyor. İstemcinin `blacklist-client`
ID'leri **doğruydu**. `0829ca7` ve `4042bee` revert edildi (`462c7fd`).

### Gerçek hata ve düzeltmesi

`EmoteCatalog.Entry.icon()` ve `music()` içinde `file.replace(".json", ".png")`
kullanılıyordu. Converted klipler `cillops_x.json.gz` adıyla geldiği için sonuç
`cillops_x.json.png` oluyordu → tekerlek **magenta kare** çiziyordu.

Düzeltme: önce `.json.gz`, sonra `.json` sökülsün (`310e0e8`).

Ayrıca 5 emote için hiç ikon yoktu; aynı gri paletle 192×192 karo üretildi
(`tools/draw_emote_icons.py`, commit `257635c`).

### Bu ikonlar hakkında dürüst not

Elle yapılmış 9 ikon gerçek 3B blok figür render'ı. Cillops klipleri için
figürü kliplerin kendi keyframe'lerinden render etmeyi denedim (dans
koreografisi 90°+ açılar içeriyor, blok model dağılıyor). Bu yol bırakıldı;
onun yerine harf + kısa etiketli sade karolar kullanıldı. Kalıcı çözüm:
oyun içi `KnifePreviewPicture` benzeri bir 3B önizleme veya Cillops'un kendi
`EmoteWheelScreen.drawModel` yaklaşımı.

### Doğrulama
- CI run **48422930570** @ `310e0e8`: **tüm adımlar yeşil**
  (Build with Gradle, JUnit, sky shader, client smoke, FOV/cameras, knife smoke).
- JAR: **28,397,465 B**, SHA256 `a52e283965ce26c11ea6f864111d1670ca3789e279685dcc65485fdde9abf923`
  (3 CI blob'undan birleştirildi, SHA birebir eşleşti).
- Windows lyrics workflow `48422930573`: success.

### Yedekler
- GitHub: `257635c` — `origin/arena/904e3f0c-blacklist-client`
- Drive git bundle (53 MB): bkz. bir sonraki satır
- Drive JAR: yüklenecek

### Ders
`src/main/resources` altındaki bir dosyanın JAR'daki yolu, `.gitignore` veya
sourceSets kuralları yüzünden kaynak ağacındaki yoluyla aynı olmayabilir.
"Dosya yok" teşhisi koymadan önce `build.gradle`'ın resource bloklarını oku.

### Güncel yedek konumları (2026-12-09, commit 22d322e)

| Ne | Nerede | ID / adres |
|---|---|---|
| Kaynak kod | GitHub | branch `arena/904e3f0c-blacklist-client`, HEAD `22d322e` |
| Git bundle (tam geçmiş) | Drive | `1oebsXKwgSlED7-8ktV8_OR_TdOKKSkAo` (55 MB) |
| Çalışan JAR | Drive | `1f5pigmIBHkHDUW_d0nS9Bn35r5M8Ug_y` (28,397,465 B) |
| Cillops kaynak JAR | Drive | `1boQ75KsMRlMQjXmayc_6C-XPAMxsR88j` |
| Orijinal kaynak zip | Drive | `1yw1L48c8aC0lQzr6CKwd7SPbj_wlzRi4` |
| Çöpe taşınanlar | Drive | eski JAR `1LT45lHPC…`, eski bundle `1CfwlUO-…` |

## 2026-12-09/10 — "Hepsini yap" dalgası (HEAD e64a571)

### Yapılanlar
| İş | Durum |
|---|---|
| Cillops etiketleri → **BL** | EmoteCatalog tüm çevrilmiş klipler "BL …" olarak yeniden adlandırıldı (24 giriş). MenuEmoteCatalog ve WorldSmoke listeleri de güncellendi. |
| 10 yeni Cillops emotu | `tools/build_cillops_emotes.py` — Take the L, Hoppin Dih, Wizox Ban, Farex Pearl, Twerking, Orange Justice, Passinho, Lush Life, Neon Shuffle, Sidewave. 84 KB gzip + 10 ikon. |
| Emote seçim ekranı | `EmoteWheelScreen.java` yazıldı (8 dilimli radyal seçici). `Emotes.onTick` basma kenarında açıyor. `r0.GRACE_TICKS=4` ile emote başlangıcı korundu. |
| Bıçak animasyonları | Denetim sonucu: equip/inspect/attack izleri **zaten vardı**. Yeni geometriye göre kamera `tools/refit_knife_camera.py` ile yeniden hizalandı (1096 kare). |
| DonutSmp → Bots | `DONUT_RIGS` enum kaldırıldı, tüm modüller BOTS'a taşındı, bölüm "Server Bots". Eski configler BOTS'a düşüyor. |
| Karakter seçici | `PlayerModel.CharacterSetting` — her satırda karakterin baskın renk swatch'ı. |
| Modül raporu | `docs/MODUL-DENETIMI.md` — 174 modül denetlendi, silme önerisi sunuldu, **hiçbir şey silinmedi**. |

### Derleme durumu — ÖNEMLİ
GitHub Actions **fatura nedeniyle çalışmıyor**:
`"The job was not started because recent account payments have failed or your spending limit needs to be increased."`
Bu bizim kodumuzun hatası değil. 22:41'de `310e0e8` yeşil derlendi; 00:12'deki `8baf0a2` hiç başlamadı.
Bu yüzden bu dalgadaki değişiklikler **derlenmedi**; doğrulama statik yapıldı:
- tree-sitter sözdizimi: 0 hata (tüm değişen Java dosyaları)
- Sembol denetimi: `EmoteCatalog.ICON_SIZE/EMPTY/find/icon`, `FontManager.uiDraw/uiWidth/Role.HELP`,
  `KeyCodes.key`, `Emotes.slotLabels/wheelKeyCode/play`, `GlassUi.round/shadow/backdrop`,
  `Module.getMc/isInGame`, `ModeSetting.drawModeIcon/drawPreview/previewSize`, `addSetting` generic dönüşü
  — hepsi gerçek imzalarıyla karşılaştırıldı.
- Yerel derleme **imkânsız**: JDK indirilemiyor (TLS blok), Maven Central bloklu, jdk4py javac içermiyor.

**Fatura düzelince ilk iş:** bu commit'i CI'da derleyip hataları düzeltmek.

### Drive yedekleri (güncel)
| Ne | ID |
|---|---|
| Bundle `e64a571` | `1_dp7FpxEVV2mQfHu4eFdNTrcB-EyQqRP` |
| JAR `310e0e8` (28.4 MB) | `1f5pigmIBHkHDUW_d0nS9Bn35r5M8Ug_y` |
| Kaynak zip | `1yw1L48c8aC0lQzr6CKwd7SPbj_wlzRi4` |
| Cillops referans JAR | `1boQ75KsMRlMQjXmayc_6C-XPAMxsR88j` |
| Klasör | `0AEKVP3xs5GR_Uk9PVA` |
