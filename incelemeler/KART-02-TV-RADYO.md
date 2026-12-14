# KART — UMAY MULTI TV / RADYO (uygulama içi)
Tarih: 2026-12-14 · Sürüm: 5.22 (github flavor)

## Sorun
Ana sayfadaki TV kartı, Canlı TV ve Radyo kutuları **eski** yerleşik TV ekranını
açıyordu. Telefonda kurulu yeni UMAY Multi TV (10.76) açılmıyordu; ayrıca
programın PDF Reader **içinde** olması gerekiyordu.

## Yapılan iş — yeni TV'yi içeri taşıma
- Kaynak: `CANLI-TV-APP` (com.cengiz.canlitv, 10.76, 58 Java dosyası).
- Hedef: `com.umay.pdfreader.tv`. Paket adı değiştirildi, `R` ve `BuildConfig`
  importları eklendi.
- Yeni uygulamanın resim/düzen dosyalarından eksik olan 22 dosya eklendi,
  çakışan 4 dosya korundu; 6 yardımcı asset (`backup_tr.json`, `good_tr.json`,
  `i18n.tsv`, `intl.m3u`, `ps.m3u`, `backup_radio.json`) kopyalandı.
- `media3` (ExoPlayer + HLS + UI 1.4.1) bağımlılıkları eklendi.
- `Guard` (resmi imza kontrolü) gömülü kullanım için uyarlandı: paket
  `com.cengiz.canlitv` değilse kontrol atlanır. Aksi hâlde "Resmi olmayan
  sürüm" uyarısı çıkıyor ve program açılmıyordu.
- `Update.java` dosya sağlayıcı yetkisi PDF Reader'ın yetkisine çevrildi
  (`.fileprovider`).
- Manifest'e eklendi: `tv.AboutActivity`, `tv.SettingsActivity`,
  `tv.CountryActivity`, `tv.UmayWidget`, `tv.PipReceiver`, `tv.UmayWidgetService`.
- `MainActivity.openMultiTv()` artık **önce yerleşik yeni TV'yi** açar; dış
  uygulama yalnız yedek yoldur.

## Cihazda görülenler (19:04–19:05)
- Canlı TV kutusu → `tv.MainActivity` yeni arayüz: "Umay Canlı Multi TV ve Radyo",
  kanal listesi (ATV, TV8, Star TV, Kanal D, TRT 1…), arama, Favori/Gizli/Son.
- ATV oynat → `tv.PlayerActivity`, ExoPlayer 1.4.1 başladı, canlı yayın göründü.
- Radyo kutusu → `tv.RadioActivity`, "31 istasyon", TRT FM / Süper FM / Metro FM.
- `FATAL` hata: yok.

## Açık noktalar
| # | Konu | Önem |
|---|---|---|
| T1 | Reklamlar şu an **test** reklamı (Google örnek kimliği). Yayın öncesi gerçek AdMob kimliği gerekli | Orta (D1) |
| T2 | Widget (`UmayWidget`) ve kısa yol düğmeleri denenmedi | Düşük |
| T3 | Play flavor'da TV yok (doğru). Github flavor'da var | Bilgi |
| T4 | APK boyutu media3 yüzünden arttı | Bilgi (6.7) |

## Kapı
- Play test 263 / 0, Github test 263 / 0
- İki APK derlendi; play APK'da `tv.MainActivity` **0**, github'da **1**.
