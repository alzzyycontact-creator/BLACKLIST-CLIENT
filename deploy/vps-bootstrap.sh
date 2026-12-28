#!/usr/bin/env bash
# Ubuntu/Debian VPS'te tek seferlik kurulum: Docker + firewall + compose up.
# Kullanım (repo checkout'unun içinden): bash deploy/vps-bootstrap.sh
set -euo pipefail
cd "$(dirname "$0")"

if ! command -v docker >/dev/null 2>&1; then
  echo "Docker kuruluyor..."
  curl -fsSL https://get.docker.com | sh
fi

# Güvenlik duvarı (varsa): SSH + HTTP/HTTPS
if command -v ufw >/dev/null 2>&1; then
  ufw allow OpenSSH || true
  ufw allow 80/tcp || true
  ufw allow 443/tcp || true
  ufw --force enable || true
fi

if [ ! -f .env ]; then
  cp .env.example .env
  echo "UYARI: deploy/.env oluşturuldu — değerleri doldur (özellikle APP_ORIGIN ve secretlar)."
fi

echo "İmaj derlenip servisler başlatılıyor..."
docker compose up -d --build
docker compose ps
echo "Hazır. Site: http://SUNUCU_IP  (APP_ORIGIN'i .env içinde güncelle)"
echo "JAR yayınlamak için: docker compose exec app node scripts/publish-release-vps.mjs plus 0.2.7 /data/xxx.jar"
