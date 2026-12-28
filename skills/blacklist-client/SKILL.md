# BlackList Client — Çalışma Skill'i

Bu skill, BlackList Client reposunda kodlama yapan yapay zekalar içindir.
Tam rehber: kök dizindeki `AI-PROJE-REHBERI.txt`. Çelişki olursa sahibi kuralı kazanır.

## Proje kimliği
- Minecraft 1.21.11 + Fabric Loader 0.19.5 + Fabric API 0.141.6+1.21.11, Java 21, Yarn 1.21.11+build.6 (sabit, değiştirme)
- Repo: github.com/alzzyycontact-creator/BLACKLIST-CLIENT — çalışma branch'i: `arena/95536501-blacklist-client`
- Site: blacklist.gg (Cloudflare Workers adı `blacklist-web`; VPS: `website/vps.mjs`)
- Oyuna giriş: JAR → `.minecraft/mods`, GUI tuşu **Sağ Shift** (344)

## Kritik kurallar
1. **Aynı dosyaya paralel edit YOK.** Atomik python script'i: her replace için `count==1` assert'i + süslü parantez dengesi kontrolü. Sıralı çalış.
2. **Render tuzakları:**
   - `sprite()` büyük glow'da yıldız dokusu çıkar → `softRing` kullan.
   - `wj.F` ve `layeredRibbon` beyaz çekirdek içerir → renkli yarı saydam işlerde doğrudan `ribbon(a,b,w,c1,c2)` kullan.
   - ADDITIVE üst üste binince beyaza doyar; yoğun kümelerde ALPHA + doygun renk.
3. **Finisher = referans videoyla birebir** (faz/renk/hareket/süre): `google_drive/` içindeki 12 video. Dosya: `loader/features/render/FinisherFx.java`.
4. **Parçacık sayıları** `Performance` modülünden ölçeklenir (`perfScale()`/`scaled()`); yeni efektte mutlaka kullan.
5. **Player Model sayfasında şapka YOK.** Şapkalar sadece ayrı Hats (ChinaHat) modülünde.
6. **Kanıt kuralı:** screenshot-slideshow yasak; gerçek framebuffer kaydı / CI artefact zorunlu.
7. **CI:** push workflow'u her zaman tetiklemez → `gh workflow run build.yml --ref arena/95536501-blacklist-client` (aynı şekilde `killfx-showcase.yml`). JAR'ı Evidence blob'larından SHA256 doğrulayarak çek; `build-artifacts` branch'i eskidir, kullanma.
8. **Obf kısıtları:** mixin sınıfları, entrypoint'ler, `@Inject/@Accessor/@Shadow` isimleri korunur (bkz. `YAYIN-PLANI.md`).

## Ana dosyalar
- `loader/features/render/FinisherFx.java` — 12 finisher
- `render/Render3D.java` — ribbon/softRing/blend primitifleri
- `module/modules/render/PlayerModel.java` — 16 karakter (şapkasız)
- `module/modules/player/Performance.java` — kalite/efekt bütçesi
- `gui/KillFxReview.java` — showcase video sürücüsü (gece çekimi)
- `TODO.md` — bekleyen işler (Bots baştan yazımı, Settings sütun düzeni, SusChunkFinder...)
