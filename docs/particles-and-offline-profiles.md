# BlackList parçacıkları ve offline profiller

Bu özellikler **kaynak koda eklenmiştir**. Ana projenin decompile/derleme engelleri
halen geçerlidir; Minecraft 1.21.11 içinde çalışma ve ekran yerleşimi henüz test
edilmemiştir. Kaynak testlerinin geçmesi, çalışan mod JAR'ı anlamına gelmez.

## HitFX → Preset

Mevcut Cash ve diğer efektler korunur. Üç yeni seçenek vardır:

- **BlackList:** `1796129042308.jpg` fotoğrafından çıkarılan saydam yazı logosu.
- **BL Emblem:** diğer sağlanan fotoğraftan çıkarılan kompakt BL amblemi.
- **BlackList on top:** fotoğraftaki BLACKLIST yazısı ve altında ON TOP.

Yeni sprite atlasları `assets/blacklist-client/textures/particles/blacklist-*.png`
yolundadır. Her atlas, mevcut renderer'ın dokuz yatay UV hücresi sözleşmesini
korur. Fotoğrafın siyah arka planı transparandır; beyaz pikseller mevcut tema/
özel renklerle çarpılır. Fiziksel quad genişliği atlasın hücre en-boy oranını
izler; yazı kareye sıkıştırılmaz. Yazıların başlangıç açısı ve dönüş hızı kısıtlıdır.
Yeni efektlerin varsayılan yoğunluğu sekiz badge'dir; Amount/Size/Lifetime
ayarları bu presetleri de etkiler. Trails ve rings kendi normal atlasına döner.
Cash atlası, şapkalar, bıçaklar ve sesler bu eklemeyle kaldırılmaz.

Görseller `tools/prepare_brand_assets.py` ile mevcut fotoğraflardan üretilir.
ON TOP yazısı sabit bitmap çizimidir; işletim sistemi fontuna veya internete
bağımlı değildir.

## Ana menü → kullanıcı adına tıkla

İsim düğmesi offline profil ekranını açar:

1. 3–16 karakterlik bir isim yaz veya **Random** ile bir isim önerisi üret.
2. **Add** ile yerel listeye kaydet; bu işlem tek başına hesabı değiştirmez.
3. Satırdaki **Use** ile seçili offline kimliğe geç.
4. **Delete** yalnızca listeden siler; aktif kimliği değiştirmez.
5. **Launcher account** başlangıçtaki launcher hesabına döner.
6. **Microsoft accounts** mevcut Microsoft/token/proxy panelini açar.

En fazla 32 offline profil kaydedilir; liste sayfalanır. Offline liste yalnızca
isimleri içerir: `config/blacklist-client/accounts/offline-profiles.txt`.
Parola, access token veya Microsoft oturum bilgisi buraya yazılmaz. Dosya atomik
olarak değiştirilir (dosya sistemi desteklemiyorsa normal değiştirmeye düşer).
Bozuk/aşırı büyük veya sembolik bağlantılı dosya okunamazsa profil ekleme/silme
kapatılır; mevcut dosya otomatik sıfırlanmaz.

Switch işlemi oyun dünyası/aktif bağlantı yokken ve başka bir hesap oturumu açma
isteği sürmüyorken yapılabilir. Offline UUID standart `OfflinePlayer:<isim>`
hesabıyla üretilir. Profil, kullanıcı API'si, imzalama/telemetri/sosyal ve Realms
hizmetleri birlikte değiştirilir; eski Microsoft tokenı offline adla birleştirilmez.
Offline hazırlığında uzak profil sorgusu veya token doğrulaması yapılmaz.
Microsoft hesaplar için mevcut şifreli kasa ve giriş akışı korunur.

**Offline isimler Microsoft hesabı değildir.** Online-mode sunucular ve Realms
geçerli Microsoft kimlik doğrulaması isteyebilir; isim değiştirmek bir sunucunun
banını kaldırmaz veya giriş hakkı sağlamaz.

## Bağlantı kesilmesi ekranı

Sol altta iki düğme eklenir; sunucunun hata/kick/ban mesajı korunur:

- **Reconnect:** son yakalanan sunucuya **mevcut hesapla**, kullanıcı tıklamasıyla
  yeniden bağlanır. Auto Reconnect modülünün açık olması gerekmez. Son sunucu
  bilgisi yoksa düğme kapalıdır.
- **Offline profiles:** offline profil ekranını açar. Random → Add → Use ile
  bir profil seçilebilir; **Back** bağlantı kesilmesi ekranına döner. Profil
  kullanma işlemi kendiliğinden sunucu bağlantısı başlatmaz.

Önceden var olan Auto Reconnect modülünün açık olması durumunda, bağlantı
kesilmesi ekranına dönüldüğünde mevcut gecikmeli otomatik tekrar denemesi devam
edebilir. Yeni düğmeler otomatik isim rotasyonu veya ban tespiti yapmaz.

## Kontroller

- Python/Pillow testleri: üç atlasın fotoğraf pikselleri, transparanlık, dokuz
  hücre ve Cash'in korunması; seçim ve menü/mixin bağlantıları; aktif dünya
  koruması ve offline API seçimi.
- JDK 21 testleri: Minecraft'tan bağımsız gerçek `OfflineProfiles` sınıfını
  derleyip ad doğrulama, standart UUID, rastgele adlar, kapasite, tekilleştirme,
  yaz/oku/sil, bozuk dosya ve sembolik bağlantı korumalarını çalıştırır.
- Yeniden üretilebilirlik: Java içeriği ve üretilen PNG pikselleri karşılaştırılır.

Tam client derlemesi kurtarıldıktan sonra elle denenmesi gerekenler:
ana menüden offline/Microsoft/launcher geçişi, aktif dünyada geçiş engeli,
küçük/büyük GUI ölçeklerinde yerleşim ve klavye odağı, offline-mode test
sunucusuna giriş/reconnect, online-mode sunucusunda offline oturum reddi,
HitFX'te üç yeni preset + Cash/Bloom + trails/rings + resource reload.
