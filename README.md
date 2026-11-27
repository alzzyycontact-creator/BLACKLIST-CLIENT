# BLACKLIST+ Client

Blacklist client kaynak paketleri. LiquidBounce tabanlı kodlar **GPL-3.0** lisanslıdır
(https://github.com/CCBlueX/LiquidBounce); türev çalışma aynı lisansla dağıtılmalıdır.

## İçerik

| Dosya | Açıklama |
|---|---|
| `blacklist-client-src.jar` | Client kaynak kodu (`net.blacklist.client`), decompile edilmiş LiquidBounce 26.3 + Blacklist modülleri |
| `blacklist-cosmetics-src.jar` | Cosmetics kaynak kodu (`com.blacklist` + `com.blacklistclient`) |
| `blacklist-theme.jar` | Menü temaları: `blacklist-menu`, `blacklist-premium-menu` |
| `brand/` | Logo asset'leri: BL monogram ikonu, BLACKLIST+ wordmark (PNG + SVG) |

## Rebrand eşlemesi

| Eski | Yeni |
|---|---|
| `net.ccbluex.liquidbounce` | `net.blacklist.client` |
| `com.larpclient` / `com.larp` | `com.blacklist` (+ `com.blacklistclient` yardımcı paket) |
| `CLIENT_NAME = "LiquidBounce"` | `CLIENT_NAME = "Blacklist"` |
| `Aslera*` sınıfları | `Blacklist*` sınıfları |
| `LarpClient` / `LARPModule` | `BlacklistClient` / `BlacklistModule` |
| `aslera` resource namespace'i | `blacklist` |
| `aslera-menu` / `aslera-premium-menu` | `blacklist-menu` / `blacklist-premium-menu` |
| `larpclient.com` | `blacklistclient.com` |
| Aslera flame/star logosu | BL monogram + BLACKLIST+ wordmark |

Lisans: client çekirdeği GPL-3.0. 
