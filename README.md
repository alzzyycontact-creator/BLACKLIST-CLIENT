# BLACKLIST+ Client

Blacklist client — tek birleştirilmiş jar. LiquidBounce tabanlı kodlar **GPL-3.0** lisanslıdır
(https://github.com/CCBlueX/LiquidBounce); türev çalışma aynı lisansla dağıtılmalıdır.

## Tek client: `blacklist-client.jar`

Üç bileşen (client çekirdeği + cosmetics + temalar) tek jar'da birleştirildi:

| Yol (jar içi) | İçerik |
|---|---|
| `net/blacklist/client/**` | Client çekirdeği (LiquidBounce 26.3 türevi + Blacklist modülleri) |
| `com/blacklist/**` | Cosmetics modülü (client tarafından doğrudan import edilir) |
| `themes/blacklist-menu/**` | Standart menü teması |
| `themes/blacklist-premium-menu/**` | Premium menü teması |
| `resources/blacklist/**` | İkonlar (16/32/64) + logo banner |
| `fabric.mod.json` | Fabric metadata — entrypoint'ler: `net.blacklist.client.Blacklist` + `com.blacklist.BlacklistClient` |

Temalar, client tarafından config klasöründeki `themes/` dizininden yüklenir
(`ThemeManager.themesFolder`).

## Rebrand eşlemesi

| Eski | Yeni |
|---|---|
| `net.ccbluex.liquidbounce` | `net.blacklist.client` |
| `com.larpclient` / `com.larp` | `com.blacklist` |
| `CLIENT_NAME = "LiquidBounce"` | `CLIENT_NAME = "Blacklist"` |
| `Aslera*` sınıfları | `Blacklist*` sınıfları |
| `LarpClient` / `LARPModule` | `BlacklistClient` / `BlacklistModule` |
| `aslera` resource namespace'i | `blacklist` |
| `aslera-menu` / `aslera-premium-menu` | `blacklist-menu` / `blacklist-premium-menu` |
| `larpclient.com` | `blacklistclient.com` |
| Aslera flame/star logosu | BL monogram + BLACKLIST+ wordmark |

## Logo asset'leri (`brand/`)

- `blacklist-icon.png` — BL monogram ikonu (512px, şeffaf)
- `blacklist-star.svg` — yıldız slotu için BL monogram vektörü
- `blacklist-wordmark.png` / `blacklist-wordmark.svg` — BLACKLIST+ yazı logosu

## Notlar

- Kaynaklar CFR ile decompile edilmiştir; çalışan jar derlemek için gradle build
  sistemine ve orijinal mixin configlerine ihtiyaç vardır.
- `blacklistclient.com` yer tutucudur — kendi alan adınızla değiştirin.
- GPL-3 atıfları (SVG başlıkları) lisans gereği korunmuştur.
