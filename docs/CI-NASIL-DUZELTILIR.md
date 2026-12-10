# CI'yı nasıl düzeltirsin — mala anlatır gibi

## Önce: "CI" ne demek?

**CI** = *Continuous Integration*. Bizim projede bu, GitHub'ın **senin kodunu otomatik
derlemesi** demek. Ben kodu yazıyorum ama derleyemiyorum (sandbox'ta Java yok).
GitHub sunucusunda Java var, o derliyor.

- **Derleme başarılı (yeşil ✓)** → kod çalışıyor, JAR hazır
- **Derleme başarısız (kırmızı ✗)** → kodda hata var, JAR yok

Şu an: **kırmızı** — ama **kod yüzünden değil**.

## Sorun ne?

GitHub diyor ki:

> *"The job was not started because recent account payments have failed or your
> spending limit needs to be increased."*

Çevirisi: **"İş hiç başlamadı, çünkü hesabında ödeme başarısız oldu veya harcama
limitini artırman gerekiyor."**

Yani GitHub senin kodunu **hiç derlemedi bile**. Daha ilk adımda durdu.

## Neden para istiyor?

GitHub Actions (otomatik derleme) **özel (private) repolarda ücretsiz değil**.
Ayda bir kota var (genelde 2000 dakika). Kota bitmiş veya ödeme yöntemi reddedilmiş.

**Önemli:** Bu senin bilgisayarında değil, **GitHub hesabında** bir ayar.

## Nasıl düzeltirsin — 6 adım

### 1. Tarayıcıda GitHub'ı aç
`https://github.com` adresine git ve giriş yap.

### 2. Sağ üstteki profil resmine tıkla
En sağ üstte yuvarlak fotoğrafın/avatarın var. **Ona tıkla.**

### 3. Menüden `Settings` seç
Açılan menüde **en altta** "Settings" yazıyor. **Ona tıkla.**

### 4. Sol menüde en alta in, `Billing and plans` bul
Sol tarafta uzun bir liste var (Profile, Appearance, Access...).
**En alta in.** Orada **"Billing and plans"** var. **Ona tıkla.**

### 5. İki şeyden birini yap

**A) Ödeme yöntemini düzelt**
- Sayfada "Payment method" bölümü var
- Kartın süresi dolmuş olabilir → **kartı güncelle**

**B) Harcama limitini artır**
- "Spending limit" bölümüne in
- Şu an **$0** olabilir → **artır** (veya "Remove spending limit" seç)

### 6. Kaydet ve bana söyle
Kaydettikten sonra bana **"düzelttim"** de. Ben kodu yeniden gönderirim,
derleme otomatik başlar.

## Alternatif: Repo'yu herkese açık yap (ücretsiz)

Private repoda Actions paralı. **Public (herkese açık) repoda bedava.**

Ama dikkat: **kod herkes görebilir.** Bu bir hile client'ı olduğu için istemeyebilirsin.
Önermem — sadece bir seçenek olarak söylüyorum.

## Nerede takıldıysan söyle

- "Billing sayfasını bulamadım" → ekran görüntüsü at, tarif ederim
- "Kart eklemek istemiyorum" → o zaman public repo tek yol
- "Hiç uğraşmak istemiyorum" → kod GitHub'da duruyor, sen derleyince çalışır

## Şu an ne durumda?

| Şey | Durum |
|---|---|
| Kod | GitHub'da, güvende (`fa53025`) |
| Yedek | Google Drive'da bundle var |
| Derleme | ❌ Yapılamıyor (fatura) |
| Senin yapacağın | GitHub'da ödeme/limit düzeltmesi |
