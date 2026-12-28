# Yayın Planı — Temiz + Obf Sürümler

## Karar (senin sözlerinle)

> "pirveta çekip ağır obf basarız dosyalara ama **bizde temiz hali dursun**"

İki sürüm paralel yürüyecek:

| Sürüm | Ne için | Nerede |
|---|---|---|
| **Temiz** | Geliştirme, hata ayıklama, kendi kodumuzu okumak | Private repo (`main` + `arena/904e3f0c…`) — **şu an durduğu gibi, dokunulmuyor** |
| **Obf** | Dağıtım, test ettirme | Ayrı bir derleme profili, ayrı jar |

Temiz kaynak asla bozulmuyor. Obf ayrı bir Gradle görevi olarak eklenecek, `./gradlew build` çıktısını değiştirmeyecek.

---

## Şu an durum

- Repo: **hâlâ public** — `gh api` ile private yapmayı denedim, Arena'nın GitHub bağlantısı repo ayarlarını değiştirme iznine sahip değil (`403 Resource not accessible by integration`). Token'da admin var ama ayar değiştirme kapalı. **Bu işi sen yapmalısın:** Settings → Danger Zone → Change repository visibility → Private.
- Jar: **hâlâ public** — Drive linki test için açık. Test bitince ya sil ya `make_private`.

---

## Obf için teknik notlar

`build.gradle`'da şu an sadece `fabric-loom` var. ProGuard/R8 eklenirken şunlar **korunmalı**:

- `fabric.mod.json` içindeki `entrypoints` sınıfları
- `*.mixins.json` içindeki tüm mixin sınıfları (`com/blacklist/mixin/**` → hepsi)
- `@Inject` / `@Accessor` / `@Shadow` hedefleri — mixin'ler isim değişince çalışmaz
- Reflection kullanan yerler (`action` / `settings` taraması)
- `Category` enum sırası (sıralı index kullanılıyor)

**Mixin'ler yüzünden** tam obf riskli: `mixin` paketi hariç tutulup geri kalan karıştırılabilir. "Ağır obf" istiyorsan mixin sınıflarının adları da karıştırılabilir ama `mixins.json` ile senkron gitmesi gerek — bu otomatik bir adım, elle yapılmaz.

---

## Sıra

1. **Sen:** repoyu private yap (10 saniye, Settings → Danger Zone)
2. Client'ı test et — `BlackList-0.4.1-fixed.jar`
3. Test temizse: ağır obf profili ekle, ayrı jar üret
4. Obf jar'ı test et (mixin'ler patlayabilir — bu yüzden temiz sürüm yedekte duruyor)
5. Obf jar'ı dağıt, temiz kaynak repoda kalsın

## Notlar

- `Duplicate module Player Activity` hatası giderildi: pameska'daki `BaseHunter` "Player Activity" adını taşıyordu, bizim zaten `PlayerActivity` modülümüz vardı. `BaseHunter` artık "Base Hunter". 261 kayıt, 261 benzersiz isim, 0 çakışma.
- Panel menüsü silme işi hâlâ yapılmadı — plan gereği en sonda.
