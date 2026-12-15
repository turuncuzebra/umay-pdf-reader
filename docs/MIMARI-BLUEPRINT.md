# UMAY PDF Reader — MİMARİ, BLUEPRINT VE MÜHENDİSLİK DÖKÜMANI

Sürüm: **5.22** (versionCode 39) · Tarih: **14 Aralık 2026**
Paket: `com.umay.pdfreader` · Dil: Kotlin + Java · UI: XML layout + ViewBinding
Bu dosya, projeyi ilk kez gören bir geliştirici veya yapay zekâ ajanının
programı A'dan Z'ye anlaması için yazıldı.

---

## 1. PROGRAM NEDİR

UMAY PDF Reader, tek bir Android uygulamasında toplanmış bir **akademik çalışma
asistanıdır**. Yaptığı işler:

- PDF / EPUB / DOCX / TXT okuma, sesli okuma (TTS), çeviri, OCR
- Ders, sınav, ödev ve ders programı takibi
- Kitaplık ve raf yönetimi, okuma ilerlemesi, yer imi
- Gizli kasa (şifreli dosya alanı)
- Namaz vakitleri, hava durumu, kampüs duyuruları
- Canlı TV + radyo (uygulama içinde, ExoPlayer)
- Yapay zekâ sohbeti (isteğe bağlı API anahtarı)
- Bulut yedekleme, widget, tema stüdyosu

Hedef kullanıcı: üniversite öğrencisi. Arayüz dili Türkçe (İngilizce çeviri dosyası var).

---

## 2. SÜRÜM VE DERLEME KİMLİĞİ

| Alan | Değer |
|---|---|
| applicationId | `com.umay.pdfreader` |
| versionName / versionCode | 5.22 / 39 |
| minSdk / targetSdk / compileSdk | 26 / 36 / 36 |
| Kotlin | 2.1.20 |
| Android Gradle Plugin | 8.12.0 |
| Gradle | 8.13 |
| Java | 17 |
| APK boyutu (debug) | ~76 MB (play ve github) |
| Birim test sayısı | 267 (her iki flavor) |

### Flavor yapısı
`flavorDimensions += "store"` ile iki ürün:

| | `play` | `github` |
|---|---|---|
| `BuildConfig.PLAY_BUILD` | true | false |
| TV / radyo modülü | var (v5.25'te geri getirildi) | var |
| Tüm dosya izni (`MANAGE_EXTERNAL_STORAGE`) | yok | var |
| `REQUEST_INSTALL_PACKAGES` (APK içi güncelleme) | yok | var |
| Kişisel tohum verisi (ders programı, hocalar) | yok | var (`src/github/java/...`) |
| Cleartext HTTP | açık (TV/radyo HTTP yayınları için) | açık |
| Sınav sayacı `specialUse` servisi | yok | var |

Release derlemesi keystore yoksa **hata verir** (`assemble*Release`).

---

## 3. KLASÖR AĞACI (ÖZET)

```
UmayPdfReader/
├─ build.gradle.kts            # AGP/Kotlin sürümleri
├─ settings.gradle.kts         # tek modül: :umay
├─ gradle.properties
├─ IS-PLANI-VE-INCELEMELER.md  # 93 maddelik iş planı (58 [x])
├─ docs/
│  ├─ MIMARI-BLUEPRINT.md      # BU DOSYA
│  ├─ kurulum/                 # kullanıcı kurulum notları, sürüm bilgisi
│  └─ logs/                    # eski derleme kayıtları
├─ incelemeler/                # kart kart cihaz inceleme raporları (7 dosya)
├─ guncellemeler/              # GUNCELLEME-00…27 .md + .tar.gz arşivleri
├─ tools/                      # yardımcı Python betikleri (paket bölme, TV portu)
└─ umay/
   ├─ build.gradle.kts         # modül yapılandırması, flavor, bağımlılıklar
   ├─ libs/biometric-1.1.0.aar
   └─ src/
      ├─ main/
      │  ├─ AndroidManifest.xml
      │  ├─ assets/            # channels.m3u, radios.m3u, i18n, yedek JSON
      │  ├─ java/com/umay/pdfreader/
      │  │  ├─ *.kt             # 39 sınıf kökte (ekranlar, servisler, reklam)
      │  │  ├─ core/             # 29 yardımcı sınıf (metin, tarih, ses, tema)
      │  │  ├─ data/             # 33 veri sınıfı (kitaplık, ders, not, yedek)
      │  │  ├─ ai/              # AI sohbet, onay, anahtar, çeviri
      │  │  ├─ prayer/          # namaz vakitleri + uyarı alıcısı
      │  │  ├─ vault/           # gizli kasa (kripto + UI)
      │  │  ├─ shelf/           # raf yönetimi
      │  │  ├─ weather/         # hava durumu + uyarılar
      │  │  ├─ tts/             # sesli okuma, Edge TTS, transkript
      │  │  ├─ tv/              # 58 Java sınıfı: UMAY Multi TV 10.76 portu
      │  │  ├─ data/            # repository uygulamaları (köprü katmanı)
      │  │  └─ domain/          # use case'ler
      │  └─ res/                # 53 layout, 797 string, drawable, xml
      ├─ github/java/...        # kişisel tohumlar (SemesterSeed, ScheduleSeed…)
      ├─ play/AndroidManifest.xml  # mağaza temizliği (remove kuralları)
      ├─ test/java/...          # 33 test dosyası, 267 test
      └─ androidTest/           # Espresso (az sayıda)
```

---

## 4. MİMARİ

### 4.1 Katmanlar
1. **UI katmanı** — Activity + XML layout + ViewBinding. Tek Activity yaklaşımı
   yok; her ekran ayrı Activity. Ana ekran `MainActivity` (2678 satır).
2. **Alan (domain) katmanı** — `domain/usecase/*`, `data/repository/*` arayüzleri.
   Bu katman ince; çoğu iş Activity içinde. (`BridgesTest` bu köprüyü test eder.)
3. **Veri katmanı** — `AppPrefs` (SharedPreferences), `LibraryDb` (SQLite),
   dosya sistemi (`filesDir`), `BookStore` (kitap kayıtları), çeşitli `*Store`
   nesneleri (Course, Grade, Prep, Streak, Weather, Competition…).

### 4.2 Durum saklama
| Veri | Yer | Anahtar / dosya |
|---|---|---|
| Profil | SharedPreferences | `profile_json` (JSON: name, university, department, class) |
| Kitaplık | SQLite `LibraryDb` + `files/books/` | — |
| Okuma ilerlemesi | SharedPreferences | `read_pages_*`, `ReadProgressStore` |
| Kasa | `files/vault/*.enc` | PBKDF2-120k + AES; eski biçim `VaultLegacy` |
| AI anahtarı | `umay_ai_keys` (yedeğe girmez) | `AiKeyStore` |
| Oturum | `umay_auth` | `AuthStore` (PBKDF2 + hesap başına tuz) |
| Hava | SharedPreferences + JSON cache | `WeatherStore` |
| Namaz | SharedPreferences | `PrayerTimes` anahtarları |
| TV/radyo | SharedPreferences `canlitv` | `tv/Prefs.java` |

Yedekleme kapsamı: `umay_vault`, `umay_auth`, `umay_ai_keys`, `files/vault`
**hariç** (hem bulut yedeği hem cihaz aktarımı).

### 4.3 Arka plan işleri
- `ReadService` — sesli okuma (foreground, mediaPlayback)
- `MicRecordingService` — ders ses kaydı (foreground, microphone)
- `ExamCountdownService` — sınav sayacı bildirimi (github flavor)
- `tv/AudioService` — TV/radyo arka plan sesi
- `CampusWorker`, `PrepWorker`, `WeatherAlertWorker`, `SyncScheduler` — WorkManager
- `ReminderReceiver`, `BootReceiver`, `LibrarySyncReceiver`, `PrayerAlertReceiver`

---

## 5. ANA SAYFA (KART KART)

Ana ekran tek kaydırmalı sayfadır. Sıra bugün şöyledir:

| # | Kart | Ne yapar | Ekran |
|---|---|---|---|
| 1 | **Profil** | Ad, üniversite, bölüm, sınıf, avatar; e-posta/parola ile yerel oturum; çıkış | `ProfileActivity` |
| 2 | **Namaz** | Şehir, sıradaki vakit, 6 vakit, uyarı anahtarları, test bildirimi | `prayer/PrayerActivity` |
| 3 | **UMAY Multi TV** | Canlı TV, radyo, 4'lü izleme, kayıtlar (uygulama içi, 10.76 portu) | `tv/MainActivity`, `tv/RadioActivity`, `tv/MultiActivity`, `tv/RecordingsActivity` |
| 4 | **Hava** | Anlık + 5 günlük tahmin, yağmur/fırtına/kar uyarısı | `weather/WeatherActivity` |
| 5 | **Derslerim** | Ders kartları, "+ Ders", "Program", ders detayı (raflar/sınavlar) | `CoursesActivity`, `CourseDetailActivity`, `ScheduleActivity` |
| 6 | **Kitaplık** | Arama, sıralama, raflar, kitap açma, "kaldığın yerden devam" | `ReaderActivity`, `shelf/ShelfDetailActivity` |
| 7 | **Araçlar** | PDF seç, resimden PDF, kamera tarama, tüm cihaz tarama, rafları düzenle, sınavlar ve notlar, kampüs duyuruları | çeşitli |
| 8 | **Proje Yarışmaları** | TÜBİTAK 2209-A/B, 1512 kartları; resmî siteye gidiş | `CompetitionsActivity` |
| 9 | **Gizli Kasa** | PIN/parmak izi ile açılan şifreli alan | `vault/SecureVaultActivity` |

Üst çubuk: ayarlar (`SettingsActivity`), AI sohbet (`ai/ChatActivity`),
teşhis lambaları (`btnDiagBadge` → özellik künyesi).

---

## 6. TÜM EKRANLAR VE GÖREVLERİ

| Ekran | Görev |
|---|---|
| `MainActivity` | Ana sayfa, kartlar, kitaplık, arama, widget'lar |
| `OnboardingActivity` | İlk açılış tanıtımı |
| `ProfileActivity` | Profil + yerel oturum |
| `ReaderActivity` | PDF/EPUB/DOCX/TXT okuyucu, TTS, yer imi, ilerleme |
| `CoursesActivity` | Ders listesi |
| `CourseDetailActivity` | Ders rafları, sınavlar, ödevler, notlar |
| `ScheduleActivity` | Haftalık ders programı |
| `ExamsActivity` | Sınav takvimi |
| `FlashcardActivity` | Kartlarla tekrar |
| `ScannerActivity` | Kamera ile belge tarama |
| `DeepDocumentPickerActivity` | Tüm cihazda belge tarama (github) |
| `PermissionCenterActivity` | İzin durumu ve yönlendirme |
| `SettingsActivity` | Tüm ayarlar, AI onayı, güncelleme |
| `ThemeStudioActivity` | Tema/renk stüdyosu |
| `CompetitionsActivity` | Proje yarışmaları |
| `CampusActivity` | Kampüs duyuruları (WebView, alan adı kilidi) |
| `ai/ChatActivity` | AI sohbet (onay kapısı arkasında) |
| `prayer/PrayerActivity` | Namaz vakitleri |
| `weather/WeatherActivity` | Hava durumu |
| `vault/SecureVaultActivity` | Gizli kasa (FLAG_SECURE) |
| `shelf/ShelfDetailActivity` | Raf detayı |
| `tts/TranscriptActivity` | Ses transkripti |
| `tv/*` (13 ekran) | TV, radyo, çoklu ekran, kayıtlar, ayarlar, ülkeler, hakkında |

---

## 7. YETENEKLER (AYRINTILI)

### 7.1 Okuma
- PDF (PDFBox-Android), EPUB, DOCX (özel ayrıştırıcı + `OfficePreview` HTML),
  TXT/Markdown.
- Sayfa ilerlemesi, yer imi (`BookmarkStore`), son okunan, "kaldığın yerden devam".
- Sesli okuma: `TtsManager` (sistem TTS) + `EdgeTts` (isteğe bağlı), hız/ton,
  ekran kapalıyken devam (`ReadService`).
- Metin seçimi, arama, sayfa kaydırma, gece modu, tema.

### 7.2 Akademik
- Ders, sınav, ödev, proje teslimi; geri sayım (`Academy.daysLeft`).
- Not ortalaması (`GradeStore`), harf notu.
- Ders programı, haftalık görünüm, takvim.
- Flashcard tekrarı.
- Hazırlık/plan denetimi (`PrepAudit`, `PrepStore`).

### 7.3 Kitaplık
- Raf sistemi: 3 yerleşik raf + kullanıcı rafları (`ShelfManager`).
- Arama (normalize edilmiş), sıralama (alfabetik / en son eklenen).
- Kapak üretimi, yüzde ilerleme, dosya onarımı (`BookRepair`, `ShelfRepair`).

### 7.4 Güvenlik
- Gizli kasa: PBKDF2 + AES; eski biçim desteği (`VaultLegacy`); `FLAG_SECURE`.
- Yerel hesap: `AuthStore` (PBKDF2, hesap başına tuz).
- AI onayı: `AiConsent.ensure()` — 5 giriş noktası kapıda; Ayarlar'da anahtar.
- Bulut yedeği: `CloudBackup` (MediaStore), WAL checkpoint, geri yükleme.
- Güncelleme: `Updater` imza doğrulaması (github flavor).

### 7.5 Günlük
- Namaz vakitleri: çevrimdışı astronomik hesap (Adhan), 15 il, uyarılar.
- Hava: MGM verisi, 5 günlük tahmin, uyarı anahtarları.
- Kampüs: okul sitesi duyuruları, uygulama içi WebView, alan adı kilidi
  (`rumeli.edu.tr` ve alt alan adları).

### 7.6 Eğlence
- UMAY Multi TV 10.76: 279 kanal (channels.m3u), 10 uluslararası (intl.m3u), 13 ps.m3u, 32 radyo istasyonu (radios.m3u), çoklu ekran,
  kayıt (HLS), kalite seçimi, PiP, widget.
- Reklamlar: AdMob (şu an test kimliği).

### 7.7 Yapay zekâ
- Sohbet, özet, çeviri (ML Kit + isteğe bağlı API).
- Anahtar `AiKeyStore`'da; onay olmadan hiçbir istek gitmez.

---

## 8. AĞ VE DIŞ SERVİSLER

| Servis | Kullanım | Not |
|---|---|---|
| MGM | Hava durumu | Resmî olmayan kazıma (plan 4.3 açık) |
| rumeli.edu.tr | Kampüs duyuruları | WebView + alan adı kilidi |
| AdMob | Reklam | Test kimliği; yayın öncesi gerçek kimlik |
| Firebase Crashlytics | Hata raporu | Varsayılan **kapalı**; `-Pumay.crashlytics=true` + gerçek `google-services.json` ile açılır |
| AI sağlayıcı | Sohbet/çeviri | Kullanıcı anahtarı veya sunucu proxy'si (`umay.aiProxyUrl`). **APK'da anahtar yok** |
| TV yayınları | HLS | Kanal listesi `assets/channels.m3u` (her iki flavor) |
| Yarışma akışı | Günlük tarih tazeleme | `umay.competitionFeedUrl` (JSON) + `CompetitionWorker` (24 saat) |

---

## 9. İZİNLER

`INTERNET`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK`, `RECORD_AUDIO`,
`FOREGROUND_SERVICE` (+ mediaPlayback, microphone, specialUse),
`POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `SCHEDULE_EXACT_ALARM`,
`VIBRATE`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `REQUEST_INSTALL_PACKAGES`.

`play` flavor'da kaldırılanlar: `MANAGE_EXTERNAL_STORAGE`,
`REQUEST_INSTALL_PACKAGES`, TV bileşenleri, `ExamCountdownService`.

---

## 10. DERLEME, TEST VE KAPI

```bash
# Test + iki APK (kapı)
./gradlew :umay:testPlayDebugUnitTest :umay:testGithubDebugUnitTest \
          :umay:assemblePlayDebug :umay:assembleGithubDebug

# Yayın (keystore gerekir)
./gradlew :umay:assemblePlayRelease

# Cihaza kurulum (veri silmeden)
adb install -r umay/build/outputs/apk/github/debug/umay-github-debug.apk
```

Kapı kuralı: iki flavor testi **267/267**, iki APK derlenir, `adb install -r`
başarılı, `FATAL`/`ANR` yok. Ancak o zaman iş `[x]` işaretlenir.

Test dosyaları: `umay/src/test/java/com/umay/pdfreader/` (33 dosya).
Kapsam: kasa biçimleri, yedek zip filtresi, geri sayım, raf kuralları,
metin normalizasyonu, ayrıştırıcılar, köprü katmanı.

---

## 11. GELİŞTİRİCİ TUZAKLARI

1. **Test classpath kopyası**: `$TEMP/umay-unit-test-cp` eski flavor artığı
   taşırsa `NoSuchMethodError` verir. Sil, tekrar dene.
2. **Windows dosya kilidi**: `package*Resources` dizini kilitlenirse
   `./gradlew --stop` + dizini sil.
3. **`adb` yolu**: `C:\Users\<user>\AppData\Local\Android\Sdk\platform-tools`.
4. **Git Bash yol dönüşümü**: `/sdcard/...` gibi yollar bozulur;
   `MSYS_NO_PATHCONV=1` kullan.
5. **`uiautomator dump`** bazen launcher ağacını döndürür; ekran görüntüsü ile doğrula.
6. **Kasa ekranı siyah görünür**: `FLAG_SECURE` (hata değil).
7. **Flavor eklendikten sonra** `:umay:assembleDebug` geçersizdir.
8. **Türkçe karakterli mutlak yol** bazı araçlarda bozulur; göreli yol kullan.
9. **Kart aralığı**: Ana ekran kartlarının margin'ini XML'de tek tek değiştirme; `HomeCards.applySpacing` tek kaynak 14dp'yi uygular. Görünürlük/`applyOrder` sonrası çağrıldığından emin ol (v5.26).
10. **Kılavuz TTS**: `ManualActivity.speakPage` yeni sayfayı okumadan önce `tts.stop()` çağırmalı; aksi halde önceki sayfanın sesi kuyrukta kalır (v5.26).
11. **Kart uzun basma**: Ana ekranda kart köküne `setOnLongClickListener` yetmez; `tvHeader`, `tvTileLive/Radio/Records`, `competitionCard`, `continueCard`, `tools` butonları gibi tıklanabilir çocuklar dokunuşu kendisi alır. `HomeCards.touchTargets` bu hedefleri kapsamalı (v5.27).
12. **Kart listesi**: `MOVABLE` 10 karttır (profil hariç; `np`/`hero` dahil). Yeni kart eklerken `home_card_order` eski 8'li kaydını migration etmeyi ve `HIDEABLE` filtresini korumayı unutma; `np/hero` popup'ında "Gizle" olmamalı (v5.27).
13. **Tanıtım videosu**: Kaynak videonun alt 2080..2340 px arası eski altyazı şeridi; ekran içeriği 0..2077 px. Yeni altyazılı çıktı için bu şeridi kesip (ekran içeriğini kırpmadan) siyah altyazı alanı ekle; dikey 1080×1920, yatay 1920×1080 (v5.27).
14. **Play veri güvenliği**: Aktarım şifreleme sorusu Evet, veri silme Evet + gizlilik URL'si olmalı; önceki kayıt Hayır/90 gün yanlıştı, 16 Ara 2026'da düzeltildi.

---

## 12. BİLİNEN AÇIK NOKTALAR

| # | Konu | Durum |
|---|---|---|
| 1 | Namaz şehir listesi 15 il (81 olmalı) | Açık |
| 2 | Hava verisi MGM kazıma (resmî değil) | Açık (4.3) |
| 3 | AdMob test kimliği | Açık (D1) |
| 4 | PSS 474 MB (TV portu sonrası yükseldi) | İncelenecek |
| 5 | 5.5 paket bölme: 59 sınıf `data/` + `core/` altına taşındı; kökte 39 kaldı | Kısmen |
| 6 | 6.1 alt menü (5 sekme) | Onay bekliyor |
| 7 | Kart sırası değişikliği | Onay bekliyor |
| 8 | Play kapalı test, gizlilik politikası, keystore | Dış işler |

---

## 13. İŞ PLANI DURUMU

`IS-PLANI-VE-INCELEMELER.md`: **58 madde tamam**, 35 madde açık.
Fazlar: 0 (paket C temizliği) → 1 (kritik) → 2 (kırık özellik) →
3 (performans) → 4 (ağ/gizlilik) → 5 (mimari/temizlik) → 6 (ürün/mağaza) →
D1–D10 (dış işler: AdMob, UMP, gizlilik, Data Safety, Firebase, kapalı test,
alan adı, keystore, GitHub).

---

## 14. DEĞİŞİKLİK KAYDI

Her tur `guncellemeler/GUNCELLEME-XX-tarih-saat.md` + `.tar.gz` olarak saklanır.
Kart incelemeleri `incelemeler/KART-XX-*.md` altındadır.
Son arşiv: **GUNCELLEME-27** (14 Aralık 2026).
