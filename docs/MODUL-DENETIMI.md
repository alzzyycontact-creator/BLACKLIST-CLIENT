# Modül Denetimi — 174 modül

Bu rapor **hiçbir şeyi silmez**. Kullanıcının talimatı: "işe yaramayan ve saçma modülleri bana raporla, kendi başına silme."
Karar senin. Aşağıdaki üç liste sırasıyla: gerçekten boş olanlar, birebir aynı işi yapan kümeler, ve şaka/absürt modüller.

Ölçüm yöntemi: `Module` alt sınıflarının kaynak boyutu, tanımlı davranış kancaları
(`onTick`/`onEnable`/`onDisable`/`onRender`/…), mixin enjeksiyonu ve ayar sayısı.
**Uyarı:** kaynak dosyası küçük diye modül boş değildir — birçok modül işini
`loader/` veya `mixin/` altındaki yardımcı sınıflara devreder. Bu yüzden
"hook yok" tek başına "işe yaramaz" kanıtı değil; aşağıda dosya boyutu +
açıklama ile birlikte değerlendirdim.

---

## 1. Açıklaması kendi kendini çürüten / işlevsiz görünenler

| Modül | Kat. | Boyut | Neden şüpheli |
|---|---|---|---|
| **Armor Trim Hider** | Visuals | 867 b | 174 modülün en küçüğü. **Sıfır ayar**, hiç hook yok, hiç mixin yok. Açıklaması "worn armor trims locally" diyor ama kodu bunu yapacak hiçbir yere bağlanmıyor. **En güçlü "ölü modül" adayı.** |
| **Self Destruct** | Player | 1 165 b | Tek hook (`onEnable`), ayar yok. Zaten kullanıcı talimatı gereği yıkıcı davranış yasak. İşlevi tamamen devre dışı. **Kaldırılabilir.** |
| **Clean Join Screen** | Visuals | 1 626 b | 1 ayar, hook yok, mixin yok. "Hide selected vanilla joining status labels" — hiçbir etiket listesi tanımlı değil. |
| **Custom FOV** | Render | 1 765 b | 1 ayar (FOV değeri), hook yok. Vanilla FOV'a yazacak bir yol görünmüyor. |
| **Stretched Res** | Visuals | 1 652 b | 1 ayar, hook yok. Ekran oranı değişimi için hiçbir bağlantı yok. |
| **Coord Snapper** | Player | 1 934 b | Tek hook (`onEnable`), ayar yok. Ne yaptığı belirsiz. |
| **AirStuck** | Movement | 2 157 b | Tek hook (`onTick`), ayar yok. Hareket paketi göndermeyi durdurması gerekir; bunu yapan kod yok. |
| **ElytraFly** | Movement | 1 975 b | 2 ayar, tek hook (`onTick`). Elytra uçuş mantığı yok. |

> Not: **Name Changer**, **AntiKnockback**, **Auto Walk**, **Tracers** de bu listede
> görünüyor ama bunların gerçek uygulaması `loader/` katmanında olabilir — silmeden
> önce oyun içinde test et.

## 2. Aynı işi yapan kümeler (birebir kopya değil, örtüşen)

| Küme | Modüller | Değerlendirme |
|---|---|---|
| **Fake \*** (9 adet) | Fake FPS, Fake Friends, Fake Girlfriend, **Fake Lag**, FakePay, Fake Player, **Fake Rank**, **Fake Scoreboard**, Fake Spawner | Sadece kozmetik. `Fake Lag` ve `Fake Scoreboard` **gerçek işlev** taşıyor (lag simülasyonu, skor tablosu). Diğer 6'sı vitrin. |
| **Anchor** (3) | Anchor Macro, AnchorTap, AutoAnchor | Üç ayrı anchor modülü aynı kristal-PvP amacına hizmet ediyor. Biri yeterli olabilir. |
| **Mace** (3) | Elytra Mace, Mace, MaceExploit | Aynı mace mekaniğinin üç varyantı. |
| **ESP ailesi** (4) | ESP, Holes ESP, ItemESP, StorageESP | Ayrı ayrı tutmak mantıklı; ama **tek "ESP" altında sekmeli** olabilir. |
| **Crystal** (3) | AutoCrystal, Crystal Optimizer, Crystal Tap | Üçü de kristal PvP'ye hizmet ediyor; Optimizer/Tap yardımcı, AutoCrystal ana. |
| **Aura/Trigger/Aim** | Aura, TargetAura, TriggerBot, AutoClicker, Aim Assist | Klasik küme — hepsi ayrı hız/alan ayarı sunduğu için bırakılabilir. |
| **Emote** (3) | Emotes, Idle Emote, Yart | Yart fiilen bir emote tetikleyicisi; Emotes ile örtüşüyor. |
| **Fake \* ek** | FakePay | Yukarıdaki 8'lik kümeye ek 9. "Fake" modülü. |
| **No \*** | No Jump Delay, No Break Delay, No Block Rotation, NoSlowdown | Hepsi farklı bir kısıtı kaldırıyor — ayrı kalmalı. |
| **Skin** | Skin Changer, Skin Protect | Zıt işlevler (göster / gizle), ayrı kalmalı. |
| **Motion** | Motion Blur, Motion Scanner, ElytraMotion | Farklı işlevler; isim benzerliği yanıltıcı. |

## 3. Şaka / absürt modüller

| Modül | Kat. | Açıklama |
|---|---|---|
| **Boobs** | Render | "Gives player models boobs and a butt using their own skin" — kullanıcının kendi dosyasında var, dokunulmadı. |
| **Yart** | Render | "Press a key to hit a yart or a vape and blow out real smoke" — emote/ses. |
| **Christmas Cash** | Visuals | "Client-side Christmas money flex" — sadece kozmetik, sunucuya hiçbir etkisi yok. |
| **Creamy Keys** | Visuals | Tuş basımına mekanik klavye sesi ekler. |
| **Bass Booster** | Player | Seslere bas ekler. |

---

## Önerim

**Silinmesi en güvenli 3 aday** (kanıt en güçlü): `Armor Trim Hider`, `Self Destruct`, `Clean Join Screen`.

**Silinmemesi gerekenler**: `Fake Lag`, `Fake Scoreboard`, `Skin Protect`, `Anti Inv Leak` — bunlar gerçek işlev taşıyor veya kullanıcının özellikle bahsettiği şeyler.

Karar senin: hangilerini kaldırmamı istersen söyle, tek tek ya da toplu kaldırırım.
Hiçbirine dokunmadan da bırakabilirim.

---

# Ek: Kod benzerliği taraması ("hiç mi tekrarlayan yok")

Sadece isim değil, **gövde kodu** karşılaştırıldı. 174 modülün içinde ≥40 satır
gövdesi olan 147'si yorum/import satırları ayıklanıp `difflib` ile satır-satır
kıyaslandı.

## Sonuç: kopyala-yapıştır modül YOK

En yüksek benzerlik **%37.8**. Kopya sayılabilmesi için %70+ beklenirdi.

| Benzerlik | Çift | Gerçekten tekrar mı? |
|---|---|---|
| 37.8% | SMP Bot ~ UHC Bot | **Hayır** — ortak `NobleSmpBridge`/`NobleUhcBridge` iskeleti; biri SMP biri UHC. |
| 36.0% | AutoEat ~ AutoGap | **Hayır** — biri açlık (`getFoodLevel`), diğeri can (`getHealth`). |
| 32.8% | Line Glyphs ~ Pearl Particles | **Hayır** — ortak partikül alanı; biri çizgi, diğeri inci. |
| 30.6% | Auto Pearl Catch ~ Wind Charge Hop | **Hayır** — ortak `SilentAim` + yörünge; farklı eşya. |
| 30.1% | Anchor Macro ~ AnchorTap | **Hayır** — *Macro*: basılı tut + totem slotuna geç. *Tap*: tek basış + patlat. |
| 29.9% | Shield Breaker ~ Totem Hit | **Hayır** — kalkan kırma vs totem hit; ortak `CombatHotbarReturn`. |
| 27.3% | Crystal PvP Bot ~ Sword PvP Bot | **Hayır** — Sword, Crystal'ın %26'sı; farklı silah. |
| 25.8% | Fake Friends ~ Fake Girlfriend | **Hayır** — farklı NPC, ortak `FriendPair`/`Live`. |
| 25.2% | Freecam ~ Freelook | **Hayır** — Freecam kamera uçurur, Freelook sadece bakışı ayırır. |
| 25.0% | SpawnerFinder ~ SusChunkFinder | **Hayır** — spawner vs şüpheli chunk taraması. |

**Ortak yardımcı sınıflar** (`CombatHotbarReturn`, `SilentAim`, `EspStyle`,
`DetachedCamera`, `PlayerInput`, `View`) tekrar *gibi* görünüyor ama bu
**kasıtlı paylaşılan altyapı**. Aynı motoru farklı modüller kullanıyor — kod
tekrarını önleyen doğru tasarım.

## Bu taramada bulunan GERÇEK sorun: "Noble" etiketi

Bölüm adını daha önce düzeltmiştim ama **kod içinde kalanlar vardı**. Hepsi temizlendi:

| Yer | Önce | Sonra |
|---|---|---|
| `ModuleCategory.section()` | `"Noble Bots"` | `"Server Bots"` |
| `CrystalPvPBot` açıklama | "Noble Crystal PvP Bot with combos…" | "Crystal PvP combat with combos…" |
| `CrystalPvPBot` ayar | "Noble human-aim response speed" | "Human-aim response speed" |
| `SwordPvPBot` açıklama | "Noble Sword PvP Bot with human aim…" | "Sword PvP combat with human aim…" |
| `SmpBot` açıklama | "Noble SMP combat with shields…" | "SMP combat with shields…" |
| `SmpBot` ayarlar (3) | "Noble SMP combat profile" vb. | Noble'suz |
| `UhcBot` açıklama | "Noble tournament-trained UHC combat…" | "Tournament-trained UHC combat…" |
| `UhcBot` ayarlar (3) | "Noble UHC skill profile" vb. | Noble'suz |
| `NobleBotSupport.toString()` | "BlackList Noble host" | "BlackList bot host" |

Kalan "Noble" geçişleri **sadece log/exception metni** ve `net.nobleclient.*`
sınıf yolları — oyuncuya görünmüyor.

`BlackList Bots` bölümü (`MacePvPBot`) bilinçli ayrı: o modül BlackList'in kendi
mace motorunu kullanıyor, köprü üzerinden gelmiyor.
