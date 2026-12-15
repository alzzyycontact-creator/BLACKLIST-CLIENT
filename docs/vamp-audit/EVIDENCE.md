# Vamp modül videosu — kanıt ve sınırlar

## Teslim

- Video: https://drive.google.com/file/d/1fTQYbtItXo2coplQCBl4c-uLL6W2GHFd/view
- Tek tek açıklama listesi: https://drive.google.com/file/d/1PHW2Ks3i1sRv8n0aDd5TEu7Ub-iguFY3/view
- Video dosyası: `Vamp-BlackList-modul-denetimi.mp4`, 6,385,811 bayt, 1280×720 H.264, yaklaşık 09:44.
- SHA-256: `13228d153b45bb1e0d2b87fb754645dd1820627366ff3290afa328cfb9925b7a`.
- Drive/local MD5 eşleşmesi: `e6ed115cf90991499df36e3dfbfd6d50`.
- Video tamamı FFmpeg ile hata vermeden decode edildi.
- 00:31’den itibaren 35 kaydın her biri ayrı Türkçe açıklama/durum kartı.
- 07:34: gerçek BlackList recode kaynak kesitleri (Eclipse, PreviewLook, VisualFusion).
- 08:44: gerçek Minecraft framebuffer kaydı; orijinal zamanlama korunur.
- Tüm bölüm başlangıçları `video-chapters.md` içinde ve MP4 chapter metadata alanında.

## Asıl kayıt

- Kaynak: `5236bd6`; yalnızca açıkça etkinleştirilen CI demo akışı genişletildi. Yeni normal-oyuncu modülü eklenmedi; önceki teslimin görsel modülleri gösteriliyor.
- Başarılı derleme/gerçek istemci çalıştırması: https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/49583329121
- JUnit: 87 test, 86 başarılı, 1 Windows'a özel atlama, 0 başarısızlık/hata.
- GUI/world smoke başarıyla tamamlandı; 18–22 ek sahneler gerçek local-world kaydında çalıştı.
- Ham kayıt: yaklaşık 59.88 saniye, 327 gerçek framebuffer karesi.
- Ham video Git blob: `3a02b7ea5a59467abcfd54ba7b76bfae4fa85d12`.
- İstemci log Git blob: `168a5d11f223f5198bcc96c84dd1ac84c5d2cd9b`.
- Gerçek ekran görüntüleri arşivi blob: `016ab99f846529cb03f487842bc944c5e401f94a`.
- Test sonuçları blob: `abae27bbaeed6f535a93ee796d8be29798723735`.
- Görsel olarak kontrol edilen kareler: kafes açık/küp ve halka kapalı; hareketli küp izi; çift zıplama halkası; Eclipse özel ayarları; Visual Fusion arama kartı.

## Dürüst kapsam

Orijinal Vamp çalıştırılmadı. Aktarılmayan 32 kaydın efektlerini oynanıyormuş gibi göstermiyoruz; kaynak kodundan açıklama kartları var. Videonun başında ve her kartında bu ayrım yazıyor. Mevcut BlackList Chams/Wings/China Hat gibi benzer adlar Vamp aktarımı sayılmadı. 3 kısmi kayıt, 3 bağımsız yeni efekt değildir: Vamp+ ve Menu aynı GUI uyarlamasının iki kayıt karşılığıdır; diğer kısmi uyarlama World Cubes fikridir.

Küp izleri ve çift halkalar Wyvern esinlidir; Vamp Trails/Shockwave olarak sunulmadı. Gerçek görüntünün üstüne yalnızca bilgi bandı eklendi; oyun efekti üretilmedi. Kare arası yapay görüntü üretme veya oyun görüntüsünü hızlandırma yok. CI yazılımsal render FPS’i gerçek bilgisayar performansı değildir. Hareket/zıplama boş yerel dünyadaki otomatik gösterimdir; gerçek sunucu oynanışı değildir.

## Yeniden üretme

1. Sağlanan Vamp arşivini yerel, Git dışı bir klasöre aç.
2. `python3 tools/build-vamp-audit.py SOURCE_ROOT ARCHIVE_ZIP`
3. CI gerçek istemci videosunu kanıt blob'undan indir.
4. Pillow ve imageio-ffmpeg yüklü Python ile `python3 tools/render-vamp-audit-video.py RAW_VIDEO`.

Büyük kaynak arşivi, çıkarılan üçüncü taraf kaynaklar, video ve ara kareler Git'e eklenmedi. Denetim JSON'u kaynak dosyalarının SHA-256 kimliklerini içerir.
