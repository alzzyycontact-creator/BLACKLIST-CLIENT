# GUI tasarım önizlemeleri — tarihsel A/B incelemesi

> Güncel durum: kullanıcı **A** tasarımını seçti; açılıştaki noktalar yerine gerçek
> BL logosu istedi. Uygulama ve yeni kullanım: [SELECTED-A-GUI.md](SELECTED-A-GUI.md).
> Aşağıdaki metin, seçim öncesi iki taslağın tarihsel teslim kaydıdır.

Bu not, önceki `BLACKLIST-GUI-VE-ARKAPLAN.md` belgesindeki tasarım yönünü düzeltir.
Önceki derleme/test makbuzu tarihsel teknik kanıttır; kullanıcının tasarım onayı
değildir. Kullanıcı dört renk temasını ve eski GUI Settings kart sayfasını reddetti.

## Güncel kapsam

- Fotoğraf **ClickGUI penceresinin içine** uygulanmalı; Custom Background'ı ana
  menü duvar kâğıdı olarak yapmak talebin yanlış yorumuydu.
- Tek ana arka plan; dört tema/model seçimi istemiyor.
- Gönderdiği mevcut ayarlar dashboard'u tekrar kullanılmayacak. Eclipse/BlackList
  GUI'ye özel bir kişiselleştirme akışı tasarlanacak.
- Açılış, ana ekran ve ClickGUI fazla sade bulundu.
- Modül ayarları dar alana sıkışmayacak; geniş panel, yana kayma veya ayrı bir
  odak alanı gibi geçişler öncelikli.
- **Önce animasyonlu tasarım videosu, sonra kullanıcı seçimi, sonra uygulama.**
- Kullanıcı diğer beğenmediği noktaları da iletecek. A/B'nin tamamını birden
  uygulama veya iki ayrı GUI seçeneği yaratma; parçalarını birleştirebilir.
- Siteye dokunulmaması talimatı devam ediyor.

## Hazırlanan iki tasarım çalışması

Bunlar çalışan Minecraft kaydı DEĞİL; Pillow ile kare kare çizilmiş, hareketli
arayüz/motion taslakları. Videoların tamamında bu ayrım belirtiliyor.
Client Java kaynakları, aktif dört tema veya çalışan arka plan sistemi bu turda
henüz değiştirilmedi. Kullanıcı seçimi olmadan yeni arayüzü uygulamaya geçirme.

**A — Yana açılan panel**
- BL işareti birleşerek açılıyor; soldan hizalı bir ana ekran.
- GUI fotoğrafı yalnızca pencerenin içinde.
- Modül kartları sola sıkışarak yer açıyor; sağdan geniş bir ayar paneli geliyor.
- Aynı panel bölgesinde sade, GUI'ye özel fotoğraf kişiselleştirme akışı.

**B — Odak ekranı**
- BL işareti yükselerek geliyor; ortalanmış logo ve alt eylem şeridi.
- Modüller geri çekiliyor; seçilen modül geniş ayar/önizleme alanında öne geliyor.
- Kişiselleştirme alanı aşağıdan yükseliyor.

Her video 23 saniye, 1280×800, 30 fps, sessiz H.264 MP4.
Akış: 0–3 açılış, 3–6 ana ekran, 6–10 GUI, 10–16 büyük modül ayarları,
16–23 GUI fotoğraf kişiselleştirme.

Görsel kaynakları: mevcut gerçek `logo-hd.png`; örnek fotoğraf alanı için depodaki
`textures/menu/golden-hour.png`. Bu örnek kullanıcının seçtiği nihai fotoğraf
DEĞİLDİR; ayrı bir tema olarak sunulmaz. Glass önizlemesindeki geometriler yalnızca
alan/yerleşim anlatımıdır, gerçek Minecraft Glass renderer'ı değildir. Taslak
kontrol isimleri ve değerleri çalışan modül API'si/uygulanmış özellik sayılmaz.

## Teslimat

- [A videosu](https://drive.google.com/file/d/1XwBtEwRk1s1vQklRCAhN3sxxv_4iCvLu/view)
  - 1,118,247 bytes; MD5 `1ce1e5bc0c4e02c6cc38846d5a3146c6`
- [B videosu](https://drive.google.com/file/d/1W6Tk1VDFsXP-IFuEQ1gjdcwAk5zu6T_W/view)
  - 1,172,934 bytes; MD5 `0eec1216fd421eb680aa5713108b339f`

Drive byte sayıları/MD5'ler yerel dosyalarla doğrulandı. Genel erişim izni eklenmedi.
İki MP4 de tamamen decode edildi; ara karelerde gerçekten değişen panel geçişleri
kontrol edildi; önemli ekran kareleri görsel olarak incelendi.

Üretim kaynağı: `tools/design/render_gui_concepts.py`.
Bağımlılıklar: Pillow, imageio-ffmpeg. Video/PNG çıktıları
`deliverables/gui-concepts/` altında, Git'e eklenmez.
