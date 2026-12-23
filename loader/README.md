# BlackList Loader

Tek dosyalık, bağımlılıksız Java loader: lisans anahtarını sorar, sunucuda
HWID ile doğrular, VIP paketini indirir (SHA-256 kontrolüyle) ve Minecraft
`mods` klasörüne kurar. Kullanıcı paketi doğrudan almaz; loader çalıştırır.

## Derleme (JDK 17+)

```bash
javac BlackListLoader.java
jar --create --file loader.jar --main-class BlackListLoader BlackListLoader.class
```

## Çalıştırma

```bash
# uretim: API adresini ver
java -jar loader.jar --api https://PER_DOMAIN

# opsiyonlar
--key BL-XXXX-...        interaktif sormadan anahtari ver
--out yol.jar            once bu gecici dosyaya indirir
--mc-dir yol              .minecraft klasoru (varsayilan: otomatik bulur)
--no-install              mods'a kurma, sadece indir
# ortam: BLACKLIST_API, BLACKLIST_MC_DIR
```

## Akış

1. Anahtar `POST /api/loader/validate` ile doğrulanır. İlk kullanımda
   anahtar bu cihaza (HWID) bağlanır ve süre başlar (7/30 gün); lifetime
   anahtarlarda süre işlemez.
2. `POST /api/loader/payload` VIP paketini stream eder. Yanıt başlığındaki
   `X-Checksum-Sha256` ile dosya doğrulanır; uyuşmazsa indirilen silinir.
3. Paket `<minecraft>/mods[/1.21.11]/blacklist-vip.jar` olarak kurulur.
4. Kullanıcı Fabric 1.21.11 profilini launcher'dan başlatır.

## Sahip notları

- Loader'ın kendisi paketten ayrıdır: `loader.jar`'ı derleyip site/dağıtım
  kanalından sun. Anahtarlar panelden üretilir (`POST /api/admin/license-keys`,
  `ADMIN_SECRET`) veya Paddle ödemesinde otomatik üretilir.
- Anahtar tek cihaza bağlıdır. HWID sıfırlama ucu bilerek yok (kötüye
  kullanımı önlemek için); gerekirse DB'den `license_keys.hwid` sıfırlanır.
