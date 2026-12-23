# BlackList tanıtım filmi
Idea: "Siteye gir, loader'ı indir, lisans anahtarını yaz, oyunda BlackList GUI açılsın" — ürünün tek vaat edilen akışı, 12 saniyede baştan sona.
Hero: Ortadaki uygulama penceresi. Başta tarayıcı sitesi, sonunda aynı pencere loader'a, ardından oyun dünyasının içindeki BlackList paneline dönüşür. Değişim: boş bir indirme sayfasından çalışır, modülleri açılmış bir oyun istemcisine.
Look: 2D katmanlı sahne. Tek parlak mor ışık hep odak nesnesinde; çevre koyu. Renkler: derin gece moru (#0d0620), ana mor (#8b4dff), açık lavanta (#c09aff), beyaz metin. Neden: sitenin ve loader'ın mevcut mor kimliği; koyu zemin parlak pencereyi öne çıkarır.
Seconds: 12. Shape: 1920x1080 (geniş).

| Time | Movement | Light | Camera | Sound |
|---|---|---|---|---|
| 0.0-2.5 | Site penceresi yerinde; imleç yukarıdan iner, İNDİR butonuna yaklaşır (hafif overshoot yok, sakin varış) | Ana ışık pencerede, uzaklar karanlık | Yavaş yakınlaşma başlar | Gece müzik yatağı, imleçte hafif kayma sesi, butonda klik |
| 2.5-3.6 | Buton parlar; pencere hafif geriye çekilip (pull) loader penceresine küçülür | Işık pencereyle birlikte küçülür, kenar parlaması sürer | Yakınlaşma sürer | Whoosh + klik |
| 3.6-6.0 | Lisans anahtarı kutuya yazılır; imleç BAŞLAT'a iner | Işık anahtar kutusunda toplanır | Hafif yakınlaşma | Tuş baskı hissi veren yumuşak klikler yatakta kaybolur, BAŞLAT'ta belirgin klik |
| 6.0-8.7 | İlerleme çubuğu dolar: doğrula → indir → başlat | Işık çubuğun dolan kısmıyla yürür | Yakınlaşma sürer | Riser, 8.7'de çözülür; müzik 8.6-9.15 arasında susar |
| 8.7-10.3 | Oyun dünyası açılır; BlackList paneli sağdan kayarak girer (pull ile) | En parlak nokta panele taşınır | En yakın çerçeve | Power-up, panel kayışında whoosh |
| 10.3-12.0 | Modül anahtarları tek tek açılır (KillFX, Glass, ESP, Sakura, Fly); imleç parıltısı geç kalıp sakinleşir | Panel parlaması sabitlenir | Son hafif yakınlaşma, sabit bitiş | Her anahtarda klik, sonda shimmer |

Words on screen: Sahne içi arayüz yazıları (BlackList, VIP LOADER, İNDİR, BAŞLAT, durum satırları). Film üstü büyük vaat yazısı yok — ürün kendini göstersin.
