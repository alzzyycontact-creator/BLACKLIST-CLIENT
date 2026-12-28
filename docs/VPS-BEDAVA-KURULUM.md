# Bedava VPS ile 7/24 kurulum (Cloudflare yerine)

> Karar (23.12.2026): Site + API + lisans sistemi tek Node süreci olarak VPS'te
> çalışacak (`website/vps.mjs`: Worker kodu + SQLite + yerel dosya deposu).
> Docker imajı ARM64 ve x86_64 ile uyumlu; Oracle A1 (ARM) üzerinde de çalışır.

## Bedava VPS seçeneği — dürüst tablo (araştırma: Aralık 2026)

| Sağlayıcı | Bedava kaynak | Süre | Kart ister mi? | Not |
|---|---|---|---|---|
| **Oracle Cloud Always Free** | ARM A1: toplam 2 OCPU / 12 GB RAM + 200 GB disk (Haziran 2026'da yarıya düştü) | **Süresiz** | **Evet** (kimlik doğrulama; bloke konur, çekim yok; ön ödemeli/sanal/PIN'li kart kabul edilmez) | En büyüğü bu. Boşta kalan VM geri alınabilir (7 gün CPU/ağ <%20) — gerçek site trafiği bunu engeller, yine de yedek al |
| Google Cloud Free Tier | 1× e2-micro (1 GB RAM), 30 GB disk | Süresiz | Evet | Yalnız ABD'de 3 bölge; IPv4 ayrı ücretli (~$3.65/ay) |
| AWS Free Plan | $100 + aktivitelerle $100 daha kredi | 6 ay | Çoğu hesapta hayır | Süre bitince hesap kapanır; köprü çözüm |
| Azure for Students | $100 kredi | 12 ay (öğrenci yenilemesi) | Hayır | Yalnız okul e-postası |
| Railway Free | Küçük servisler | Süresiz (kotalı) | Hayır | VPS değil, kota aşımında uyur; yedek katman olarak hazır (`website/server.mjs`) |

**Öneri:** Oracle Always Free (kart doğrulaması sorun değilse en güçlüsü).
Kart hiç yoksa: AWS Free Plan ile başla, süre bitmeden Oracle'a geç.
"Kartı olmayan, süresiz, gerçek VPS" diye bir şey yok — o ilanlar ya deneme
süresi ya da dakikası dolan sunucular; güvenme.

## Oracle kurulum adımları (sahip: ~10 dakika, bir kez)

1. oracle.com/cloud/free → hesap aç. **Home region** seçimi kalıcıdır; kullanıcıya
   en yakın bölgeyi seç (örn. Frankfurt/Madrid) ve sonradan değiştiremeyeceğini bil.
2. Console → Compute → Create instance:
   - Image: Ubuntu 24.04 (ARM64)
   - Shape: VM.Standard.A1.Flex → 2 OCPU / 12 GB (Always Free etiketi)
   - SSH key ekle, instance'ı oluştur, public IP'yi al.
   - "Out of host capacity" hatası alırsan başka availability domain dene / bekle.
3. Networking → Security List: 22, 80, 443 portlarını aç.
   (Instance içi `ufw` de bootstrap scripti açar.)

## Sunucuda çalıştırma (script hazır)

```bash
git clone <repo> && cd BLACKLIST-CLIENT
cp deploy/.env.example deploy/.env   # değerleri doldur (APP_ORIGIN, secretlar)
bash deploy/vps-bootstrap.sh
```

Script: Docker kurar → firewall açar → imajı derler → `app` + Caddy başlatır.
Site `http://<IP>` üzerinden açılır; domain bağlayınca `deploy/Caddyfile` içindeki
HTTPS bloğunu aç, `APP_ORIGIN`'i `https://domain` yap.

## JAR yayınlama (VPS)

```bash
docker compose -f deploy/docker-compose.yml cp ../artifacts/BlackList-0.2.7-preview.2.jar app:/data/
docker compose -f deploy/docker-compose.yml exec app \
  node scripts/publish-release-vps.mjs plus 0.2.7 /data/BlackList-0.2.7-preview.2.jar
```

Hatta imajda script yolu `/app/scripts/` altındadır; komutu buna göre uyarla:
`node scripts/publish-release-vps.mjs` çalışma dizini `/app` olduğu için doğru çalışır.

## Güncelleme ve yedek

- Güncelleme: `git pull && docker compose -f deploy/docker-compose.yml up -d --build`
- Yedek: `blacklist-data` volume'unu kopyala (SQLite + `downloads/`). En azından
  haftada bir volume arşivi al ve sunucu dışında sakla (Drive'a da atabilirsin).
- Loglar: `docker compose logs -f app`

## Güvenlik notları

- `.env` değerleri (özellikle `*_SECRET`, `ADMIN_SECRET`) sohbete/Git'e girmez.
- R2 yerine geçen `downloads/` klasörü public değildir; indirme yine
  oturum + üyelik + lisans kontrolünden geçer (`/api/downloads/file`).
- Caddy otomatikbot koruması: domain bağlayınca HTTPS zorunlu olur.
