# Infra — Cloudflare + Railway taslağı

Bu klasör gece çalışmasının çıktısıdır: **hiçbir gerçek anahtar/token içermez.**

- Ana plan: [`docs/GORUSME-2026-12-21-VE-ALTYAPI-PLANI.md`](../docs/GORUSME-2026-12-21-VE-ALTYAPI-PLANI.md)
- **Deploy rehberi (tek komut Cloudflare + Railway): [`docs/DEPLOY-CLOUDFLARE-RAILWAY.md`](../docs/DEPLOY-CLOUDFLARE-RAILWAY.md)** — script: `website/scripts/deploy-cloudflare.mjs`, Railway sunucusu: `website/server.mjs`, GitHub workflow: `.github/workflows/deploy-cloudflare.yml`
- `backend/.env.example` — backend için gerekli environment variable listesi (yer tutucular)
- `railway.toml.example` — Railway build/deploy/healthcheck ayar taslağı (referans)

## Altın kural

API key / token / secret **sohbete ve Git'e yazılmaz.** Değerler yalnızca:

1. Cloudflare Dashboard (Pages/Workers environment variables & secrets),
2. Railway Dashboard (Service > Variables),
3. GitHub Secrets (CI deploy gerekiyorsa)

alanlarına, hesabın sahibi tarafından girilir. Kod tarafında sadece değişken **ismi** reference edilir.

## Hedef mimari (özet)

```
Kullanıcı
  ├─ Tarayıcı ── Cloudflare Pages (site) ──┐
  │                                        ├─ Cloudflare (DNS, SSL, WAF, cache)
  └─ Minecraft Client (Java) ── HTTPS ─────┘        │
                                                    ▼
                                        api.<domain>  (Cloudflare üzerinden)
                                                    │
                                        Railway: Backend API + PostgreSQL
                                                    │
                                        Ödeme sağlayıcı webhook'ları (ileride)
```

- Site: Cloudflare Pages (GitHub bağlantılı, her push'ta preview + production deploy)
- API/Dosya/log: Cloudflare Workers (gerekirse edge cache/rate-limit/gateway) + R2 (JAR/asset dağıtımı, ileride)
- Backend + DB: Railway (GitHub bağlantılı, `/health` healthcheck, `PORT` env'i)
- Client lisans kontrolü: server-side entitlement doğrulama (client içine secret gömülmez)
