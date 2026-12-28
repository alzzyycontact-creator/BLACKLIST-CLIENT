# Deploy — Cloudflare (production) + Railway (yedek/önizleme)

> Amaç: sahibin işini en aza indirmek. Kod, config, build, D1/R2 hazırlığı,
> migration ve deploy komutu repo'da hazır (`website/scripts/deploy-cloudflare.mjs`).
> Sahibe düşen tek şey: **kendi hesaplarıyla giriş yapmak ve kendi gizli
> değerlerini kendi paneline yazmak.** Şifre/token sohbete yazılmaz, Git'e girmez.

## Mimari (kanıtlanmış, çalışır hâldeki seçim)

```
Tarayıcı / loader ──► Cloudflare Worker (site + API + Paddle webhook + lisans)
                        ├─ D1        (kullanıcı/oturum/lisans tabloları)
                        └─ R2        (JAR indirmeleri, kapalı bucket)
Railway  ──► aynı dist/ statik sunumu + /health; /api/* isteklerini
             CLOUDFLARE_ORIGIN üzerinden Worker'a vekiller (yedek katman)
```

Railway tarafı backend değildir (backend Worker'dır); Railway site yedeği ve
hızlı önizleme için durur. İki katman da aynı `website/dist` çıktısını kullanır.

## A) Cloudflare — production (sahip: ~5 dakika, bir kez)

### Seçenek 1 — Kendi makinen (önerilen, tek komut)

```bash
cd website
npm ci
npx wrangler login        # tarayıcı açılır, kendi Cloudflare hesabınla onayla
node scripts/deploy-cloudflare.mjs --set-secrets
```

Script sırayla: siteyi derler → D1'i bulur/yaratır ve `database_id`'yi
`wrangler.jsonc`'ye yazar → R2 bucket'ını hazırlar → remote migration uygular →
eksik secret'ları tek tek sorar (değer terminale yazılır, sohbete/Git'e girmez) →
`wrangler deploy` eder ve canlı adresi basar.

Sonraki deploy'lar: `node scripts/deploy-cloudflare.mjs` (tek komut).

### Seçenek 2 — GitHub Actions (main'e her push'ta otomatik)

1. Cloudflare'da API token: *My Profile → API Tokens → Create Token → Workers
   Scripts Edit* şablonu. Hesap kimliği (Account ID): Workers & Pages sayfasında.
2. GitHub repo → *Settings → Secrets and variables → Actions*:
   - `CLOUDFLARE_API_TOKEN`
   - `CLOUDFLARE_ACCOUNT_ID`
3. `main` dalına `website/**` değişikliği push'lanınca
   `.github/workflows/deploy-cloudflare.yml` devreye girer.
   Secret'lar tanımlı değilse iş kendini atlar (kırmızı hata üretmez).

### Girilmesi gereken secret değerleri (değerler HESAP SAHİBİNİN panelinden)

| Secret | Nereden |
|---|---|
| `DISCORD_CLIENT_SECRET` | Discord Developer Portal → uygulama → OAuth2 |
| `DISCORD_BOT_TOKEN` | Discord Developer Portal → Bot |
| `BOT_EVENT_SECRET` | Sahibin üreteceği rastgele uzun değer (bot tarafıyla aynı olmalı) |
| `PADDLE_API_KEY` | Paddle → Developer Tools → API keys |
| `PADDLE_WEBHOOK_SECRET` | Paddle → Developer Tools → Webhooks kaydederken verdiği değer |
| `PADDLE_PRICE_7D` / `PADDLE_PRICE_30D` / `PADDLE_PRICE_LIFETIME` | Paddle katalog fiyat kimlikleri |
| `ADMIN_SECRET` | Sahibin üreteceği rastgele uzun değer (lisans anahtarı üretimi için) |

Tanımsız secret varken site açılır; Discord girişi/kullanıcı akışları ve ödeme
503 ile kapalı kalır (tasarım gereği fail-closed). `wrangler.jsonc` içindeki
`APP_ORIGIN` ve Discord alanlarını canlı adres/domain ile doldur.

## B) Railway — yedek/önizleme sunucusu (sahip: ~3 dakika, bir kez)

1. railway.app hesabınla giriş yap → *New Project → Deploy from GitHub repo* →
   bu repoyu seç.
2. Servis ayarları: **Root Directory** = `website`.
   (Build/start/healthcheck hazır: `website/railway.json` —
   `npm ci && npm run build`, `node server.mjs`, `/health`.)
3. *Variables* sekmesine ekle:
   - `CLOUDFLARE_ORIGIN` = A adımındaki canlı Worker adresi
     (örn. `https://blacklist-web.<hesap>.workers.dev` veya özel domain).
4. *Settings → Networking → Generate Domain* ile adres üret.
5. Servis *Variables* ekranında `PORT`'u elle yazma — Railway verir, sunucu okur.

Not: `/api/*` vekilliği çalışır ama Discord oturum çerezleri (`__Host-`)
yalnız Worker adresinde geçerlidir; giriş/indirme gibi akışlarda canonical
adres her zaman Cloudflare adresidir. Railway'in rolü: site yedeği, hızlı
önizleme ve `/health` üzerinden izleme.

### Railway config-as-code uyarısı

`railway.toml`/`railway.json` yeni servislerde artık desteklenmeyebilir
(Railway 2026 dokümanı); `website/railway.json` referans olarak durur.
Asıl ayarlar dashboard'da yukarıdaki gibi yapılır — 3 adımlık iş budur.

## C) Doğrulama checklist'i (deploy sonrası)

- [ ] `https://<worker-adresi>/` ana sayfa açılıyor
- [ ] `GET /api/catalog` → `checkoutEnabled:false` (secret yoksa beklenen)
- [ ] Railway adresi `/` ve `/health` → 200
- [ ] Paddle secret'ları girilince catalog'da 3 fiyat görünüyor
- [ ] Discord OAuth bilgileri girilince giriş akışı çalışıyor

## D) Drive kuralı (kalıcı)

Agent'ın ürettiği her test videosu, kontrol görseli ve başarılı build JAR'ı
Google Drive'daki **BlackList Builds** klasörüne yüklenir:
<https://drive.google.com/drive/folders/1QDN3n3AnlVpS-_YWclubX0QW51or8EDY>

İlk yüklemeler: `BlackList-0.2.7-preview.2.jar` (GitHub run 51077506898,
SHA256 doğrulandı), `blacklist-tanitim-2026-12-21.mp4` (Director skill'iyle
render), aynı filmin HTML sürümü ve kontrol sheet'i.
