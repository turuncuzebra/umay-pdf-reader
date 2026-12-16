# Sürüm 5.29 / 47 — 16 Aralık 2026

## 1. Raf tutarlılığı ve kitaplar
- `ShelfManager.reconcile` ve `isReligiousTitle` / `coursePattern` kuralları sertleştirildi: ders rafları yalnızca o dersin kaynaklarını, Dini kitaplar rafı yalnızca dini eserleri tutar.
- Telefonda doğrulandı (5.29 / 47, `adb install -r`, veriler korundu):
  - Toplam 79 kitap.
  - Dini kitaplar = 3 (`Hakkin_Daveti_Kuran_Meali_ve_Tefsiri.pdf`, `Kuran_Meali.pdf`, `Kuran_Meali_Yasar_Nuri_Ozturk.epub`).
  - BLG207 Ayrık Matematik = 3 (yalnız Ayrık Matematik kitap/notları).
  - MAT205 Lineer Cebir = 3 (yalnız Lineer Cebir kitap/notları).
  - BLG203 = 25, BLG205 = 24, MAT203 = 7 (yalnız MAT203 kaynakları), YPZ201 = 14 (yalnız ML/NMF kaynakları); diğer raflar 0.
- EPUB içe aktarma hatası (`OPF (content.opf) bulunamadı`): `DocumentConverter.epubParagraphs` tek yönlü `ZipInputStream` yerine rastgele erişimli `ZipFile` + normalize yol kullanacak şekilde düzeltildi; Kuran EPUB telefona başarıyla aktarıldı.

## 2. Hava durumu kartı
- Kartın yanındaki alanda yarınki hava paneli eklendi; telefonda "Yarın, 9°/1°, Puslu" görüldü.
- Yağmur, kar, tipi, fırtına ve benzeri durumlar için uyarı bandı ve görsel (`bg_weather_alert.xml`, TR/EN metinler) eklendi; `WeatherAlerts` birim testleri geçti.
- Not: MGM verisinde test anında bugün/yarın için uyarı olmadığından uyarı bandı canlı veriyle cihazda gözlemlenemedi.

## 3. Kartlar ve raflar taşınabilir
- `activity_main.xml` içindeki raf blokları `cardLibrary` içinden `homeContent` doğrudan çocuğu yapıldı.
- `HomeCards`: kart + raf karışık sıra yönetimi (`order`, `applyOrder`, `move`, `refreshPopup`), bozuk eski sıra migrasyonu, gizli komşuları atlama ve ekran altına taşarsa popup'ın kartın üstünde açılması düzeltildi.
- `MainActivity`: `renderFavorites`, `renderDynamicShelves`, `applyShelfBlockOrder`, `normalizeShelfSpacing`; `HomeCards.enableShelfReorder` ile raflar uzun basınca ▲ ▼ ✕ menüsüyle taşınır.
- Telefonda MAT205 rafı taşındı; `home_card_order` içinde kartlar ve raflar birlikte kaydedildi. Uygulama verisi incelendiğinde güncel sıra korunmuş durumda:
  `prayer,weather,courses,tv,np,hero,library,shelf:shelf_favorites,shelf:shelf_ders_kitaplari,shelf:shelf_ders_slayt_notlar,shelf:shelf_cihang_taramalari,shelf:shelf_blg203,shelf:shelf_blg205,shelf:shelf_blg207,shelf:shelf_mat203,shelf:shelf_mat205,shelf:shelf_ypz201,comp,tools,vault`.

## 4. Cihazdaki dosyaları tarama
- Play sürümünde SAF (`OpenDocumentTree`) klasör seçici ile `Download/UmayKaynak` tarandı; 18 belge bulundu, 9 yeni belge seçildi.
- İlk aktarımda 9 belgeden 8'i başarıyla içe alındı; EPUB düzeltmesinden sonra Dini Kitaplar klasörü yeniden taranıp EPUB da aktarıldı.

## 5. PC sürümü (v2.0.0)
- Varsayılan port 8777 yapıldı (`server.js`, `start.bat`), `start.bat` Node kontrolü + tarayıcı açma yapıyor, `package.json` v2.0.0 ve `README.md` güncellendi.
- Masaüstü kısayolu `Umay PDF Reader.lnk` hedefi `.../UmayPdfReader-PC/start.bat`, çalışma klasörü doğru doğrulandı.
- `makeCover` arka plan sekmesinde askıda kalma sorunu için 2.5 sn timeout + `renderTask.cancel` eklendi.
- `docxToPdf` `ReferenceError: arrayBuffer is not defined` hatası `arrayBuffer: arrayBuf` ile düzeltildi.
- Preview üzerinden test edilenler: PDF/TXT/PPTX/DOCX içe aktarma; PDF açma, sayfa ileri, zoom, sığdır, arama (2 sayfa), özet, sınav (4 soru), kuyruk ekleme, tema, sesli okuma başlat/durdur; raf ekleme, yeniden adlandırma, silme; kitabı rafa taşıma (`pickShelf`) ve raf silinince kitabın geri dönmesi.
- Test edilmeyen: resimden PDF / OCR yükleme akışı.

## 6. Web sitesi
- `../turuncu-zebra-webos-v7/umay-pdf/` güncel 5.29 içeriğiyle deploy edildi (`deploy.sh` çıkış kodu 0).
- Canlı kontroller: `https://www.turuncuzebra.com/umay-pdf/` HTTP 200; `video/tanitim-yatay.mp4` ve `video/tanitim-dikey.mp4` HTTP 200; `sitemap.xml` HTTP 200; `/guncellemeler/` HTTP 200; ekran görüntüleri (`ekran/ekran-01..05-*.jpg`) HTTP 200; preview'da bölümler ve video yüklendi; bozuk iç bağlantı yok.

## 7. Google Play
- Mağaza ayarları > Mağaza girişi iletişim bilgileri > Web sitesi `https://www.turuncuzebra.com/umay-pdf/` olarak değiştirildi ve "Kaydet ve yayınla" ile yayınlandı ("Değişiklik yayınlandı").
- İngilizce (en-US) mağaza girişi Console'da mevcut ve kayıtlı: `Umay PDF Reader`, 78 karakterlik kısa açıklama, 1518 karakterlik tam açıklama, aynı ikon/ekran görüntüleri/promosyon videosu. Play'in HTML sayfası hâlâ "Bulunamadı" döndürüyor; çünkü uygulama yalnızca kapalı testte ve üretimde yayınlanmadı.
- Kapalı test (Alpha) kanalına 5.29 / 47 AAB yüklendi:
  - `umay-play-release.aab` (46.9 MB), versionCode 47 / versionName 5.29; Play otomatik sürüm adı "47 (5.29)".
  - Sürüm notları TR ve EN olarak girildi (`2/2 dil`), kullanıma sunum %100.
  - Tek uyarı: yerel kod için hata ayıklama sembolleri yüklenmedi (engelleyici değil).
  - Sürüm kaydedildi ve incelemeye gönderildi; kanal durumu **"Etkin 47 (5.29) sürümü incelemede"** (178 ülke/bölge).
- Mağaza girişi değişiklikleri (TR/EN metin, görseller ve video dahil 4 değişiklik) ayrıca incelemeye gönderildi. Play, 16 Aralık'ta devam eden inceleme nedeniyle "inceleme iptal edilip yeniden başlatılacak" uyarısı verdi; kullanıcı talebi doğrultusunda onaylandı. Yeni ön kontroller tamamlanınca mağaza girişi de incelemeye gidecek.
- 7 gün sorusu: Kapalı test kullanıcıları mevcut yayınlanmış sürümü hemen indirebilir; yeni sürüm Google incelemesinden sonra görünür. 7 gün zorunlu bekleme değil, inceleme süresi üst sınırıdır.

## 8. Doğrulama komutları
- `JAVA_HOME=/c/Users/isitm/.jdks/jdk-17.0.20.1+1 ./gradlew :umay:testPlayDebugUnitTest :umay:assemblePlayDebug` → başarılı.
- `JAVA_HOME=/c/Users/isitm/.jdks/jdk-17.0.20.1+1 ./gradlew :umay:bundlePlayRelease` → başarılı.
- Telefon kurulumu `adb install -r` ile 5.29 / 47; kullanıcı verileri korundu.

## 9. Bilinenler / yapılmayanlar
- Hava uyarı bandı gerçek MGM uyarısı olmadığı için cihazda canlı gözlemlenemedi (kod ve birim testleri mevcut).
- PC resimden PDF/OCR akışı preview'da test edilmedi.
- Play inceleme sonucu bu doküman yazılırken henüz gelmedi; 47 (5.29) sürümü ve mağaza girişi değişiklikleri incelemede.
- Mobil repo değişiklikleri bu oturumda commit edilmedi.
