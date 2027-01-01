# JAR'dan kod çıkarma ve Purxiy karşılaştırması

## Kapsam ve kaynak düzeltmesi

Kullanıcının son düzeltmesine göre **20 MB'lık Clarity paketi tam/asıl kaynak
olarak kabul edilmiyor**. Önceki inceleme bu paketin içeriğini tarif ediyordu;
asıl arşivin eksiksizliğini kanıtlamıyordu. Asıl ZIP ile doğrulanmadan bu paket
üzerinden "birebir aktarım" denmeyecek.

`corz-client.zip` adıyla bir dosya, hem geniş Corz aramasında hem tam ad aramasında
Drive sonuçlarında bulunamadı. Görünen kaynak arşivi
`CorzClient-SourcedByDexter.zip`; diğer büyük kaynak adayı `clarity_client.zip`.
Kullanıcıdan hangisini kastettiği soruldu; isimler birbirinin yerine varsayılmadı.

## Gerçekte erişilen dosyalar

- **Clarity `clarity-1.4.8.jar`: 21.311.806 bayt.** İndirildi. `fabric.mod.json`
  ve manifest Minecraft **26.2**, Java **25**, resmi ad alanını bildiriyor.
  İçinde **816 `.class`**, bunların içinde **568 üst düzey Clarity sınıfı** var.
  JAR çalıştırılmadan kod çıkarma tamamlandı: **568/568 üst düzey hedef işlendi,
  579 Java dosyası yazıldı**, eksik üst düzey çıktı bulunmadı. Decompiler bir
  `CustomChat` lambda'sının iki kez işlenmesi hakkında bir uyarı verdi; uyarı
  kayıtlarda saklandı. Bilinen decompile-başarısızlık metinleri taramada bulunmadı;
  bu, çıktının derlendiğini veya her metodun doğru çıkarıldığını kanıtlamaz.
  Araç: `@run-slicer/vf 0.7.0-1.12.0` (Vineflower portu), JS uygulaması.
  Sonuç, özgün yazar kaynağı veya derlenebilir proje diye sunulmuyor.
- **Purxiy `Purxiy client herium.lol.zip`: 100.201.377 bayt.** İndirildi;
  1.338 Java kaynak dosyası ve iki build dosyası inceleme alanına çıkarıldı.
  `build.gradle`: Minecraft **1.21.11**, Java **21**, resmi Mojang mappings.
- **Corz `CorzClient-1.21.11-2.0.3.jar`: 38.272.307 bayt.** Metadata alınabildi,
  `canDownload=true`, fakat dosya içeriği yeniden indirme isteğinde de bağlantı
  hatası verdi. Dolayısıyla **Corz decompile edilmedi**.
- **Corz `CorzClient-SourcedByDexter.zip`: 46.862.263 bayt.** İçerik indirmesi yine
  başarısız. Özgün bot kaynakları henüz okunamadı.
- **Asıl `clarity_client.zip`: 171.437.329 bayt.** Bağlantının 104.857.600 baytlık
  sınırının üzerinde. İçeriği alınmadı; eksiksizliği veya daha küçük paketle
  eşitliği onaylanmadı.

Corz için sorun Java decompiler'ın bulunmaması değil, JAR baytlarının henüz
alınamaması. İndirilemeyen dosyanın kodu çıkarılmış gibi raporlanmayacak.

## Küçük Clarity paketi ile ayrı JAR arasında ölçülenler

20.252.622 baytlık Android Buildablesrc ZIP'i yalnızca **karşılaştırma nesnesi**
olarak yeniden alındı; esas kaynak olarak seçilmedi.

- Ayrı JAR'daki 568 üst düzey Clarity sınıf yolunun tamamına karşılık gelen Java
  yolu küçük ZIP'te var. ZIP ayrıca `$1` gibi 11 iç/anonim sınıf Java dosyası
  içeriyor. Bu, yalnızca **dosya/sınıf yolu kapsamı** kontrolüdür.
- İki dosyada da `assets/clarity/` altında **420 kaynak** var. Karşılıklı eksik
  kaynak yolu yok; ortak 420 kaynağın **bayt içerikleri aynı**.
- JAR'dan yeni çıkarılan 579 Java dosyası ile küçük ZIP'in Java dosyaları,
  yorum/boşluk dışındaki tokenlar açısından karşılaştırıldı: **153 dosya aynı,
  426 dosya farklı**. Importlar ve değişken adları da karşılaştırmaya dahil;
  decompiler/sürüm/seçenek farkları bu sayımı etkiler. Dolayısıyla 426 farklı
  dosya, 426 bozuk/eksik özellik anlamına gelmez. Ayrıntılı yollar JSON'da.
- Bu sonuçlar **asıl 171 MB ZIP'in kapsamını**, metodların eşitliğini,
  decompiler'ın doğruluğunu, Android/desktop native eşitliğini veya çalışır
  özellik eşitliğini kanıtlamaz. Farklı native bağımlılıklar bu asset sayımına
  dahil değildir.

Bu nedenle kullanıcının "20 MB eksik" uyarısı kaldırılmadı. Dosya adları ve
asset eşitliği, özgün kaynağa göre eksiksizlik iddiasına dönüştürülmedi.

## Purxiy: ad değil, kod/ayar/tetikleyici karşılaştırması

Aşağıdaki tablo, listelenen kaynak sınıfları ve mevcut BlackList sahipleri
okunarak çıkarıldı. **Aktarım yapıldı** veya **görüntüler birebir aynı** demek
değildir. BlackList karşılaştırma tabanı `8ca2adf` (preview.5 belgeleri dahil).

| Purxiy özelliği ve kaynak | Kaynakta görülen gerçek davranış | BlackList'te incelenen sahip | Birleştirme kararı / ayrım |
|---|---|---|---|
| `ripple/RippleModule.java`, `PurxiyRipple.java`, `RippleCapture.java` | Vuruşlarda model üzerinde ışık; kimin vuruşu seçimi, kritik yıldızlar, öldürmede ışık sütunu ve halka. Modül kategorisi `COMBAT`, ancak bu gözlenen işlevler görsel. | `HitFX`, `KillFX` | **JumpFX'e eşdeğer değil.** Görsel vuruş/öldürme yollarına aday; mevcut saldırı/Combat mantığını değiştirmek için gerekçe değil. |
| `shockwave/ShockwaveModule.java`, `Shockwave.java`, `ShockField.java`, `ShockGround.java` | İniş, adım ve patlama ayrı tetikleyiciler; güç/boyut/ışık ayarları; zemin geometrisinin görsel hareketi. `onLand`, `onStep`, `onBlast` girişleri var. | `JumpFX`, `JumpEffectsRuntime` yalnızca ilgili tetikleyici/efekt ailesi açısından | **Sadece bir zıplama çemberi değildir.** Mevcut `Shockwave` adlı JumpFX modu ile otomatik eşitlenemez; arazi örnekleme ve görsel yer değiştirme ayrıca uyarlanmalı. Sunucudaki blok durumunu değiştirmek hedef değil. |
| `jumpcircles/JumpCirclesModule.java` | Zıplamada halka; boyut, süre, ışık, başkaları seçeneği; kapatınca `JumpCircles.clear()`. | `JumpFX`, `JumpEffectsRuntime` | Gerçek halka karşılaştırması burada yapılmalı. Yeni bağımsız Jump Circles modülü yerine mevcut JumpFX sahipliğinde tetikleyici/çizim farkları karşılaştırılmalı. |
| `glass/GlassModule.java`, `GlassRenderer.java` | Frosted, glow, shimmer; kendin/diğer oyuncular/eşyalar/zırh ayrı kapsamlar. Renderer sahne dokusundan frosted örnek için blur çalıştırıyor. | `SelfVisuals` (görünen adı **Glass**), `GlassMaterial` | BlackList'te refraction, flow, gloss, edge highlight, iridescence ve enhanced refraction zaten var. Frosted ayarı yalnız isim olarak Gloss'a eşlenemez; örnekleme/blur farkı var. **Glass Hands/Body diye ikinci modül açılmayacak.** |
| `outline/BlockOutlineModule.java`, `PurxiyOutline.java`, `OutlineShape.java` | Outline/Corners; ikinci renkli gradient, aim-light, glide, shimmer, mining progress, place/break feedback, hidden edges. | `BlockOverlay`, `SelectionOverlayRuntime` | BlackList'te glide süresi, tema/custom renk, outline opacity/thickness, fill ve glow mevcut. Corners, mining/feedback ve hidden-edge davranışları incelenen modülün ayar listesinde aynı biçimde yok; mevcut özelliğe eklenme adayı. **Yeni Block Overlay oluşturulmayacak.** |
| `ambience/AmbienceModule.java`, `AmbienceField.java`, `AmbienceStyle.java` | Motes/Stardust/Petals/Snow; react/curious/daylight/depth-of-field; 2.400 elemanlık sınırlı alan; WAITING/FLYING/RESTING/FLOATING durumları, zemin/sıvı bilgisi. | `AmbientParticles`, `AmbientParticleField` | BlackList'te Both/Sparkles/Comets, hareket genlikleri, periyot, ömür ve parçacık üst sınırı mevcut. Petal/Snow'un düşme/dinlenme/sıvı davranışı, yalnız sprite adını değiştirerek aktarılmış sayılamaz. Ortak bütçe ve lifecycle korunmalı. |
| `afterglow/AfterglowModule.java`, `Dissolve.java`, `DissolvingCollector.java`, `AfterglowField.java` | Ölen varlığın ışığa çözünmesi; kimler/yalnız kendi öldürmelerin/fall-over/ses/hız/ışık ayarları. | `KillFX` ve model snapshot/material yolları | BlackList'in finisher listesiyle aynı uygulama sayılmadı. Model yakalama ve dissolve geometrisi, yalnız ek parçacık çıkarmaktan farklı. Eski Sahur/pet efektleri silinmeyecek. |
| `trail/TrailModule.java`, `TrailStyle.java`, `TrailGeometry.java`, `TrailPath.java` | Line, Path, Helix, Stardust. Line/Helix kalça seviyesine bağlı; Path zemindeki ışık izi. | `Trails` | BlackList'te Ribbon, Glow, Comet, Ghost Echo, Helix, Stardust ve alpha/width eğrileri var. Helix/Stardust ad ortaklığı algoritma eşitliği değil. Path, Ghost Echo yerine konulmayacak; yeni Trail modülü yerine mevcut sistem genişletilmeli. |
| `sky/SkyModule.java`, `SkyStyle.java`, `PurxiySky.java` | Galaxy/Aether/Nocturne/Amethyst/Opaline/Rain/Snow/Fire; stil bazlı renk; Galaxy'de nebula/yıldız/comet/aurora/planet/singularity; kalite ve animasyon ayarları. | `CustomSky`, `SkyShader`, `BlacklistSkyPassRuntime` | BlackList'te gökyüzü stilleri, tema/custom tint ve efekt sistemleri zaten var. Purxiy'nin ayarlarını birebir karşılayan uniform/pipeline olmadan isim eklemek yeterli değil. **Tek görünür sky sistemi korunacak.** |

### Önceki rapordaki somut düzeltme

Önceki tabloda `Purxiy Jump Circles/Ripple/Shockwave` birlikte JumpFX'e aday
olarak yazılmıştı. **Ripple bu gruptan çıkarıldı**; hit/kill ailesine taşındı.
Shockwave satırına da arazi hareketi farkı eklendi. Ayrıca kategori filtresiyle
hazırlanan 45 modüllük Purxiy listesi, `COMBAT` altında duran görsel Ripple'ı
kapsamıyordu. Bu sayım **bütün görsellerin eksiksiz listesi** olarak
kullanılmayacak; Ripple ek kayıt olarak envantere işlendi.

## Dokunulmayanlar ve test sınırı

- Bu tur istemci Java kodu, modül kayıtları, Combat veya botlar değiştirilmedi.
- Corz Crystal botu UHC botuna veya Purxiy'nin başka botuna eşlenmedi.
- Decompile, bayt kodunu Java'ya geri çevirir; özgün yorumları/yerel değişken
  adlarını ve her durumda derlenebilirliği geri getirme garantisi yoktur.
- JAR'daki sınıflar/native kütüphaneler çalıştırılmadı. Decompiler ayrı bir araç
  olarak çalıştırıldı; Java çıktısına karşı build veya oyun testi yapılmadı.
- Aynı sınıf adı/ayar adı/asset sayısı, davranış eşitliği sertifikası değildir.
- Bu inceleme yeni bir Minecraft build'i veya yeni özellik teslimatı değildir;
  preview.5'in önceki test sonucu yeni aktarılmış kod için kullanılamaz.

## Devam için gereken tek arşiv bilgisi

`corz-client.zip` ile `CorzClient-SourcedByDexter.zip` mi, yoksa
`clarity_client.zip` mi kastedildiği netleştirilmeli. Drive indirmesi hata veren
Corz JAR'ı doğrudan sohbet eki olarak gelirse aynı statik decompile yöntemiyle
incelenebilir. Asıl Clarity arşivi için 100 MiB altında kaynak/asset parçaları
veya erişilebilir bir kaynak deposu gerekir. Public paylaşım, parola veya token
istenmiyor.

## Drive teslimatı

[JAR'dan çıkarılan Clarity kodu ve Purxiy karşılaştırma paketi](https://drive.google.com/file/d/1rK2S6YYuDqB5jWJS1yFcgFVDjfOYfgvz/view)
— 1.378.793 bayt. Drive boyutu/MD5 yerel ZIP ile eşleşti. İçinde 579 Java çıktısı,
27 karşılaştırılmış Purxiy dosyası, ilgili BlackList sahiplerinin kopyaları,
raporlar, hashler ve decompiler uyarısı var. **Corz kodu içermez.** Paylaşım
izinleri değiştirilmedi. Paketteki rapor kopyası yüklemeden önce oluşturulduğundan
kendi ZIP'inin hash/linkini içermez; son teslim bilgisi depodaki JSON'dadır.
