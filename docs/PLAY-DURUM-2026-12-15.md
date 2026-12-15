# Play Durum — 15 Aralık 2026 (v5.24 / 42)

## 1. Ücretsiz Google API / kullanıcı anahtarı
- Uygulamada **gömülü Google API anahtarı yoktur**; `AI_PROXY_URL` da boştur.
- Kullanıcı kendi ücretsiz Gemini anahtarını Google AI Studio'dan (`aistudio.google.com/app/apikey`, `AIza…`, kredi kartı gerekmez) alır ve **Ayarlar > Yapay Zekâ** bölümüne ekler. Anahtar cihazda saklanır, APK'ya gömülmez.
- Anahtar yoksa kitap içi sohbet **çevrimdışı PDF arama modunda** sayfa numaralı alıntılarla çalışır. Alternatif sağlayıcılar: OpenRouter ücretsiz modeller, OpenAI, yerel Ollama/LM Studio.
- Yanıltıcı "gömülü anahtar var" metinleri TR/EN düzeltildi (`ay_api_key_aciklama`, `ay_api_key_builtin_hint`, `guide_gemini`).
- Mağaza açıklamaları (TR/EN tam + anahtar kelimeli) bu bilgiyle güncellendi: `docs/PLAY-MAGAZA-METINLERI.md`.

## 2. Reklamlar — kontrol sonucu
- AdMob kodu tamdır: banner (ana ekran), ödüllü, geçiş, UMP onayı, G içerik derecelendirmesi, reklamsız abonelik/2 saat ödül guard'ı.
- Ancak reklamlar **şu an devre dışı**:
  - `local.properties` içinde `umay.admobBanner` / `umay.admobRewarded` / `umay.admobInterstitial` yok → `BuildConfig` alanları boş → Google'ın resmî test birimleri kullanılıyor.
  - `AdMobManager.adsEnabled()` test birimlerini görünce `false` döner; banner eklenmez, ödüllü kapı kullanıcıyı kilitlemez.
  - Manifest'teki `com.google.android.gms.ads.APPLICATION_ID` hâlâ Google test App ID'si (`ca-app-pub-3940256099942544~3347511713`).
  - `com.umay.pdfreader` için gerçek AdMob uygulaması/reklam birimleri oluşturulmamıştır. Multi TV hesabı askıda (D-87); Multi TV kimlikleri kullanılmaz.
- Yayına almak için (kullanıcı, AdMob paneli): uygulama oluştur → gerçek App ID'yi manifeste, 3 birim ID'sini `local.properties`'e yaz → yeni AAB → AdMob'da test cihazlarını ekle. Reklamlar ancak bundan sonra gösterilir.

## 3. Test kullanıcıları / test cihazları
- Play Console "Umay PDF Okuyucu - Kapalı Test" listesi **19 e-posta** (14 geçerli önceki + celeparda808, midst351, muratinanci01, senellkerem + geliştirici cengizkilic1980). Multi TV listesine dokunulmadı.
- Masaüstü kaydı: `Desktop/Geliştirmeye çalıştığım mobile aplikasyonlar/test kullanıcı mail listesi.txt`.
- **AdMob test cihazı e-postayla tanımlanmaz**; cihaz reklam kimliği (Advertising ID) gerekir. PDF Reader AdMob uygulaması olmadığı için şu an AdMob test cihazı kaydı yoktur; uygulama açılınca AdMob > Cihazlar bölümüne test cihazları eklenmeli.

## 4. Uygulama içi Kullanım Kılavuzu
- Ayarlar > **Kullanım Kılavuzu (PDF)**: 28 sayfa, ekran görüntüleriyle resimli Türkçe PDF; `assets/legal/kullanim-kilavugu.pdf` (8,57 MB) uygulamada PdfRenderer ile açılır. Kopya: `docs/KULLANIM-KILAVUZU.pdf`, `Desktop/Umay PDF Reader İnceleme/Umay-PDF-Okuyucu-Kullanim-Kilavuzu.pdf`.
- Arama: Türkçe karakter sadeleştirmeli (ı→i, ş→s, ğ→g, ü→u, ö→o, ç→c). Eşleşen tüm sayfa numaraları çip olarak listelenir; İleri/Önceki ve çiplerle sayfalar arasında atlanır.
- Telefonda doğrulandı: kılavuz açıldı (1/28), "api anahtari" araması 9 sayfa (`3,16,17,18,19,22,26,27,28`), "kasa" araması 8 sayfa, sayfa 3'e atladı, çipler 3/4/6/23/25 göründü.
- Not: Bu cihazda büyük asset'ler `AssetManager.open` ile açılamadığı için `ZipFile` fallback yüklemesi eklendi; dizin dosya adı `kullanim-kilavugu-index.json`.

## 5. Logo
- Tek kanonik logo: mevcut puzzle işareti (navy #0B0E14, cyan #00E5FF sol parça + çıkıntı, turuncu #FF6B00 sağ parça). Uygulama manifesti `@drawable/ic_app` bu logoyu kullanır.
- 512×512 mağaza ikonu: `docs/PLAY-GORSELLER/umay-ikon-512.png` (+ yuvarlak sürüm) ve `Desktop/Umay PDF Reader İnceleme/PLAY-GORSELLER/umay-ikon-512.png`. Play Console'a bu dosya yüklenmeli.
- Video ve kılavuzdaki marka işareti aynı logodur.

## 6. Video
- `docs/video/umay-pdf-okuyucu-tanitim.mp4`: 1080×2340, 30 fps, 160,93 sn, 21,9 MB, sessiz. Kapak: `umay-pdf-okuyucu-tanitim-kapak.png`.
- Masaüstü kopyaları: `Desktop/Umay-PDF-Okuyucu-Tanitim-2026-12-15.mp4`, `Desktop/Umay-PDF-Okuyucu-Tanitim-Kapak.png` ve `Desktop/Umay PDF Reader İnceleme/` altında.
- YouTube linki `docs/PLAY-MAGAZA-METINLERI.md` içine işlendi (TR/EN tam + anahtar kelimeli açıklamalar): https://youtube.com/shorts/ySU0Fa5ZNYU?feature=share — Play Console > Mağaza girişi > Tanıtım videosu alanına kullanıcı ekleyecek.

## 7. Doğrulama
- `:umay:testPlayDebugUnitTest` ve `:umay:testGithubDebugUnitTest` geçti.
- `:umay:assemblePlayDebug` ve `:umay:assembleGithubDebug` başarılı; playDebug APK telefona `adb install -r` ile kuruldu (5.23 / 41), veriler korundu.
- TR/EN string parity: 845 / 845.

## 8. Panelde bekleyen kullanıcı işleri
1. Play Console > Mağaza girişi: yeni 512 ikonu yükle, güncel TR/EN açıklamayı yapıştır, tanıtım videosu linkini ekle.
2. YouTube linkini bu sohbete ver → açıklamaya işlenecek.
3. AdMob'da PDF Reader uygulaması + birimler oluştur, App ID/unit ID'leri gönder; test cihazlarını ekle. (Multi TV hesabı açılana kadar reklamlar yayında olmayacak.)
4. Play'e yüklenecek imzalı release AAB hazır: `umay/build/outputs/bundle/playRelease/umay-play-release.aab` (43 MB) — Play Console > Kapalı test > yeni sürüm (42 / 5.24) olarak kullanıcı yükleyecek.

## 9. v5.24 / 42 — 15 Aralık 2026 akşam güncellemesi
- **YouTube:** https://youtube.com/shorts/ySU0Fa5ZNYU?feature=share mağaza metinlerine eklendi.
- **Yeniden adlandırma:** Ana ekran kartları (uzun bas → ✎ Kartı yeniden adlandır; Dersler kartı adı Dersler sayfası başlığına da yansır), ders içindeki yerleşik raflar (Ders Kitapları / Slayt Dosyaları / Dokümanlar) ve özel raflar uzun basılarak adlandırılabilir; varsayılan ada dönülebilir. Kart adları `umay_prefs.xml` `home_card_labels`, raf adları `umay_course_shelf_names` içinde.
- **Cihazı Tara geri geldi (Play dahil):** Play'de MANAGE_EXTERNAL_STORAGE yok; SAF klasör seçici (`OpenDocumentTree`) ile seçilen klasör ve alt klasörleri taranır, PDF/Word/PPTX/TXT bulunur, işaretliler Cihaz Tarama havuzuna + kütüphaneye aktarılır. GitHub sürümünde eski tam tarama aynen durur. Telefonda SAF klasör taraması 8 belgeyle doğrulandı.
- **Kılavuz:** `ZoomableImageView` ile iki parmakla büyütme (100–400%), sürükleme, +/−/Sığdır düğmeleri; sesli okuma (▶ Oku / ⏸ Duraklat / ▶ Devam / ⏹ Durdur) cümle parçası bazlı; arama sonucu seçilince ilgili sayfa otomatik okunur. Telefonda doğrulandı: %130 zoom, "takvim" araması 6 sayfa, otomatik okuma başladı (12 parça), duraklat/devam aynı parçadan sürdü.
- **Play TTS düzeltmesi:** Play sürümünde Edge Neural kapalı olduğundan `TtsManager` artık Play'de yerleşik TTS'i kullanır (eski GitHub kurulumundan kalan `tts_mode=edge` okumayı sessiz bırakmıyor).
- **Alarm:** Sınav/proje alarmı düzenleme diyaloğunda aç/kapat düğmesi; ödev/proje menüsüne "hatırlatıcı aç/kapat" eklendi; `updateExam` artık tür/ağırlık/alarmı sıfırlamıyor. Sınav ve ödev hatırlatıcıları 1 hafta (0..7 gün) kala başlar.
- **Telefon verisi:** BLG203/205/MAT203/YPZ201 derslerine 61 yeni kaynak (PPTX/DOCX → PDF dönüşümlü, 1.696 sayfa metni) eklendi; ders kartları: Veri 25, NTP 24, ML ~, Olasılık ~. Ayrık Matematik ve Lineer Cebir'in tüm belgeleri/kitapları silindi (ders kartları ve finalleri korundu).
- **Takvim:** 7 proje sunumu + 6 final (en yeni program) alarmı açık olarak eklendi; 5 vize kaydı korundu; prospektüsteki 4 proje ödevi (BLG203, BLG205, MAT203, YPZ201) hatırlatıcılı eklendi.
- **Doğrulama:** `testPlayDebugUnitTest` + `testGithubDebugUnitTest`, `assemblePlayDebug`, `assembleGithubDebug`, `bundlePlayRelease` başarılı; playDebug telefona kuruldu (5.24 / 42). TR/EN string parity: 868 / 868.

## 10. v5.25 / 43 — TV/radyo geri geldi + okuma sayfası senkronizasyonu
- **TV/radyo iki flavor'da da açık:** `tv/*` sınıfları, m3u/json kanal-radyo varlıkları, TV manifest bileşenleri ve media3 bağımlılıkları `main` kaynağına taşındı; `HomeCards`, `SettingsActivity`, `MainActivity` içindeki `PLAY_BUILD` TV gizleme filtreleri kaldırıldı. Play manifestinden `usesCleartextTraffic=false` kaldırıldı (HTTP/HLS yayınları için).
- **Okuma başlangıç sayfası:** `ReadService.openBook` artık önceki kitabın/sayfanın `speakJob`, `aheadJob` ve önden hazırlanmış `aheadChunks` önbelleğini sıfırlıyor; `ReaderActivity` oynat/duraklat ve "buradan oku" ekranda görünen sayfayı (`displayedPage`) kullanıyor. Böylece kitap içi arama, sohbet "Sayfa N" bağlantısı veya kılavuz aramasıyla açılan sayfadan okuma başlıyor.
- **Logo:** 512×512 mağaza ikonu `docs/PLAY-GORSELLER/umay-ikon-512.png` (ve yuvarlak sürüm) hazır; Play Console'a yükleme bu oturumda panel erişimi olmadığı için yapılamadı.
- **AAB:** `umay/build/outputs/bundle/playRelease/umay-play-release.aab` (5.25 / 43) kapalı test yüklemesi için hazır.

## 11. v5.26 / 44 — Kart aralığı kalıcı çözüm + kılavuz TTS + Play yükleme
- **Kart aralığı kök nedeni:** Her kartın farklı üst margin/padding'i vardı (`cardCourses` dış 14dp + iç panel 10dp, `cardLibrary` dış 14dp + `libraryPanel` 18dp, `npCard` 10dp, `heroWrap` 16dp); ilerleme FrameLayout boşken de 2dp+18dp yer kaplıyordu. `HomeCards.applyOrder` kartları taşıdığı için marginler kartla birlikte taşınıyordu.
- **Kalıcı düzeltme:** `HomeCards.applySpacing(activity, parent)` ana ekran görünürlüğü değiştikten sonra tüm kart üst boşluklarını 14dp'ye sabitler (alt 0, iç paneller 0). `MainActivity.onResume` sırası: `applyOrder` → `applySpacing`. XML'de iç panel marginleri sıfırlandı, boş ilerleme FrameLayout `gone`. Cihazda ölçüldü: tüm görünür kart araları 45px (≈14dp) — greeting/Courses/prayer/weather/now-playing/tvCard/competitions/tools/vault.
- **Kılavuz okuma hatası:** `ManualActivity.speakPage` eski TTS kuyruğunu temizlemeden yeni sayfayı ekliyordu; önceki sayfanın sesi çalmaya devam ediyordu. `speakPage` başında `tts.stop()` + `pendingSpeak=false` eklendi. Cihazda doğrulandı: "takvim" araması Sayfa 3'ü okurken Sayfa 9 çipine geçince `pageInfo` 9/28 ve `ttsStatus` "Sonuç okunuyor · Sayfa 9" oldu; arama indeksi 28/28 PDF ile eşleşiyor.
- **Play Console:** Kapalı test - Alpha kanalına 5.26 / 44 AAB yüklendi (eski yayın 5.23 / 41 idi), TR/EN sürüm notları girildi ve incelemeye gönderildi; kanal durumu "Etkin 44 (5.26) sürümü incelemede". Yalnızca 2 uyarı (APK boyutu, hata ayıklama sembolleri); engelleyici hata yok. Mağaza girişi canlı: 512×512 `icon.png`, 1024×500 `feature.png`, 4 telefon ekran görüntüsü, TR açıklamalar mevcut. YouTube tanıtım linki mağaza girişinin Video alanına kaydedildi; devam eden incelemeyi sıfırlamamak için bu değişiklik gönderilmedi (taslakta bekliyor).
- **Doğrulama:** `testPlayDebugUnitTest`, `testGithubDebugUnitTest`, `assemblePlayDebug`, `assembleGithubDebug`, `bundlePlayRelease` başarılı; playDebug telefona kuruldu (5.26 / 44), veriler korundu.

## 12. v5.27 / 45 — Tüm kartlar taşınabilir + logo/mağaza denetimi + altyazılı video (16 Aralık 2026)
- **Kart sıralama:** `HomeCards.MOVABLE` artık profil (`greetingCard`) dışındaki 10 kartı kapsıyor: prayer, weather, courses, **np (Şu an dinlenen)**, **hero (En son okunan)**, library, tv, comp, tools, vault. Eski 8 kartlık `home_card_order` kaydı ilk açılışta 10 karta migration edilir (`np,hero` 3. hareketli karttan sonra eklenir; mevcut özel sıra bozulmaz).
- **TV/radyo kartı taşıma hatası:** Kart kökü `tvCard` taşınıyordu ama TV başlığı (`tvHeader`, `tvCardTitle`, `tvCardSub`) ve `tvTileLive/Radio/Records` tıklanabilir olduğu için dokunuşu kendisi alıyordu; uzun basma hiç ulaşmıyordu. `enableReorder` artık bu hedeflerin tümüne uzun basma bağlar. Benzer şekilde `comp`, `hero` (`continueCard`), `np` (`npTitle`), `tools` butonları, `vault` (`vaultOpen`) hedefleri de eklendi.
- **Popover:** `np/hero` kartları içerik durumuna göre otomatik gizlendiği için kullanıcı gizleme listesinde yok; uzun basma şeridinde de bu iki kartta "Gizle" düğmesi gösterilmez (yalnız ▲ ▼ ✕). `applyOrder` sıra zaten aynıysa `removeAllViews` yapmaz.
- **Cihaz doğrulaması:** 5.27 / 45 telefona `adb install -r` ile kuruldu, veriler korundu. TV `Canlı TV` kutusuna uzun basınca ▲ ▼ Gizle ✕ açıldı; ▲ ile TV kartı Kitaplık'ın üstüne taşındı (`home_card_order`: `courses,prayer,weather,np,hero,tv,library,comp,tools,vault`). `np` kartında popup ▲ ▼ ✕ (Gizle yok) doğrulandı. Eski 8'li sıra `courses,prayer,weather,library,tv,comp,tools,vault` migration ile `np,hero` eklendi.
- **Play logosu:** Play'deki eski turuncu "U" ikonu kaldırıldı; doğru puzzle logosu `docs/PLAY-GORSELLER/umay-ikon-512.png` yüklendi (`umay-ikon-512.png`, 512×512, 1:1). Uygulama `ic_app` logosuyla aynı.
- **Mağaza görselleri:** Yeni 1024×500 `feature-1024x500.png` (puzzle logo + güncel başlık/özellikler) yüklendi. Eski 4 telefon ekran görüntüsü (eski tema, tekrarlı shot2=shot4) kaldırıldı; 5.27'den alınan 5 yeni 1080×1920 görüntü yüklendi: ana ekran, PDF okuyucu, haftalık ders programı, Derslerim, Kullanım Kılavuzu (`docs/PLAY-GORSELLER/ekran-01..05-*.png`).
- **Mağaza metni:** TR tam açıklama 2350 karakterlik güncel metinle değiştirildi (AI anahtarı, 28 sayfa kullanım kılavuzu, ders rafları, sınav takvimi, gizlilik; "Profil dışındaki tüm kartları yukarı aşağı taşı, gizle" satırı ile). Video alanı YouTube Shorts linki kayıtlı. Değişiklikler taslak olarak kaydedildi.
- **Veri güvenliği düzeltmesi:** Formda "Veriler aktarım sırasında şifreleniyor mu?" yanlışı **Hayır** işaretliydi → **Evet** yapıldı. Veri silme yanlışı "Hayır, 90 gün içinde otomatik silinir" idi → **Evet + https://turuncuzebra.github.io/umay-pdf-reader/gizlilik.html** yapıldı. Toplanan/paylaşılan 3 tür korundu (Uygulama etkinliği/Diğer işlemler, Uygulama bilgileri ve performansı/Kilitlenme günlükleri, Cihaz veya diğer kimlikler). Önizlemede "Veriler, aktarım sırasında şifreleniyor" ve "Veri silme destekleniyor" görüldü; değişiklik incelemeye gönderilmek üzere kaydedildi.
- **Uygulama içeriği denetimi:** 13 beyan tamamlanmış. Reklam Kimliği kullanılıyor; ön plan hizmeti `FOREGROUND_SERVICE_MEDIA_PLAYBACK` + `FOREGROUND_SERVICE_MICROPHONE`; foto/video `READ_MEDIA_IMAGES` + `READ_MEDIA_VIDEO`; gizlilik URL'si 200 döner ve silme bölümü TR/EN içerir; içerik derecelendirmesi IARC tamamlandı; hedef kitle 18+; oturum açma bilgileri "özel erişim gerekmez"; reklam "uygulama reklam içerir" işaretli; sağlık/finans/resmi kurum yok.
- **7 gün inceleme:** Play mesajı "İncelemeler genellikle 7 gün içinde tamamlanır ancak süre uzayabilir" der; 7 gün zorunlu bekleme değil üst sınırdır. Kapalı test sürümleri de Google incelemesinden geçer; yanlış kanala yüklenmiyor. Önceki 5.23 aynı gün yayınlanmıştı; 5.26 yeni gönderildi ve 5.27 gönderilince mevcut 44 incelemesi yenilenir.
- **Altyazılı videolar:** Mevcut 1080×2340 tanıtım videosunun gömülü alt şeridi (y≈2078..2340) kesilmeden sadece eski altyazı şeridi ayrıldı (ekran içeriği 1080×2078 korundu). Yeni siyah alt yazı alanı ile iki çıktı üretildi:
  - `docs/video/umay-pdf-okuyucu-tanitim-dikey-altyazili.mp4` — **1080×1920 (9:16)**, 30 fps, H.264, 160,93 sn, 20 MB; video 852×1640 ortada, alt 280 px siyah alan + ince cyan-turuncu çizgi; Instagram Reels için.
  - `docs/video/umay-pdf-okuyucu-tanitim-yatay-altyazili.mp4` — **1920×1080 (16:9)**, 30 fps, H.264, 160,93 sn, 9,4 MB; video ortada 446×858, sağ/sol marka ve özellik alanları, alt 220 px siyah altyazı alanı.
  - 39 zamanlı altyazı (bölüm etiketi + sayfayı anlatan açıklama); `docs/video/umay-pdf-okuyucu-tanitim-altyazi.srt`, `.ass` dikey/yatay dosyaları da kaydedildi. Videolar kırpılmadı; yazılar siyah alan içinde, video içeriğini kapatmıyor.
- **Kılavuz Play Console'da doküman olarak yüklenemez:** Play mağaza girişinde PDF/doküman yükleme alanı yoktur; yalnız metin, görsel ve YouTube video alanı vardır. Kılavuz uygulama içinde (Ayarlar > Kullanım Kılavuzu (PDF), 28 sayfa) ve mağaza açıklamasında anlatılıyor; yeni ekran görüntülerinden biri kılavuzu gösteriyor. Play dışında web sitesine/gizlilik sayfasına link verilebilir.
- **Doğrulama:** `testPlayDebugUnitTest`, `testGithubDebugUnitTest`, `assemblePlayDebug`, `assembleGithubDebug`, `bundlePlayRelease` başarılı; TR/EN string parity 869/869. Yeni 5.27 / 45 AAB Kapalı test - Alpha'ya yüklendi; TR/EN sürüm notları girildi (`2/2 dil`), %100 kullanıma sunum; sürüm + mağaza girişi + veri güvenliği birlikte "3 değişiklik incelemeye gönderildi" (16 Ara 2026). Play "önceki inceleme iptal edilip yeniden başlatılır" uyarısını gösterdi ve onaylandı; hızlı kontroller (en fazla ~14 dk) sonrası Google incelemesine gider. 5.27 incelemede; yayınlanınca kapalı test kullanıcıları güncellemeyi alır.
