# UMAY PDF Reader — ANA İŞ PLANI VE İNCELEME KAYDI
**Sürüm:** 5.22 (kod 39) · **Oluşturma:** 14 Aralık 2026 · **Son güncelleme:** 14 Aralık 2026
**Hedef:** Tüm hataları kapatmak ve uygulamayı **Google Play'e yüklenebilir** hale getirmek.
**Bu dosya tek kaynaktır.** Her iş bitince `[ ]` → `[x]` yap ve altına tarih yaz.

**DURUM (14 Ara 2026, 17:30):** 30 / 79 satır tamam (74 kod maddesi + 5 dış izlek).
`play`/`github` flavor ayrımı HENÜZ YOK; "her iki flavor derlemesi" kapısı Paket C'de kurulunca işleyecek.
Şu anki kapı: `:umay:testDebugUnitTest` (241 test) + `:umay:assembleDebug`.
Kayıtlar: `guncellemeler/GUNCELLEME-01..03-*.md` · Yedek: `guncellemeler/GUNCELLEME-00-BASELINE-*.tar.gz`.
Her güncellemede derleme kontrolü yapıldı (`assembleDebug` geçti).

Kaynak incelemeler:
- **B (Buffy):** Statik kod incelemesi + cihaz doğrulaması (`HATA-RAPORU-2026-12-14.md`).
- **C (Claude):** Risk odaklı inceleme (Play, reklam, hukuk, ürün).
- **G (Gemini):** 9 paket üzerinde satır bazlı inceleme (dosya/metot kanıtlı).

Doğrulama durumu: `✓` kodda doğrulandı · `?` doğrulanmadı, kontrol edilecek

---

## PARALEL İZLEK — DIŞ İŞLER (kod akışını BLOKLAMAZ)

Bunlar koddan bağımsız; senin hesap/konsol işin. Kod tarafı bunları bekletmez.

- [ ] **P1 Gerçek AdMob ID + UMP onay formu** — AdMob konsolu + Play uygulama içi mesajlar.
- [ ] **P2 Gizlilik politikası + `app-ads.txt`** — web sitesi ve Play Data Safety formu.
- [ ] **P3 App Links alan adı** — `umaypdfreader.app` sahipliği + `assetlinks.json`.
- [ ] **P4 Gerçek Firebase projesi** — `google-services.json` + Crashlytics.
- [ ] **P5 Play kapalı test** — 12 test kullanıcısı + geri bildirim turu.

---

## FAZ 0 — PLAY ENGELİCİLERİ (yayın öncesi zorunlu)

- [x] **0.9 Sınav sayacı `specialUse` servisini kaldır** — 14 Ara GÜNCELLEME 16: servis play manifestinden çıktı, `refresh/hasUpcomingExam` play'de kapalı; bildirim + tam alarm yolu kalır. (C) — `ExamCountdownService`; bildirim + exact alarm yeterli. (Eski 4.4.)

- [x] **0.1 Kişisel verileri yayından çıkar** — 14 Ara GÜNCELLEME 15: tohumlar `src/github`'a taşındı; `play` APK'sında kişisel isim yok (dex taraması 0). (C+G) ✓
  `MainActivity`, `activity_main.xml`, `strings.xml` (ad-soyad, üniversite), `ScheduleSeed`, `SemesterSeed`, `ProjectSeed`, `assets/tubitak_2209a.pdf`, `RealDocProbeTest.kt` (`C:/Users/isitm/...` yolu).
  Yap: genel sürümde boş profil + "okulunu/derslerini ekle" sihirbazı. Kişisel tohumlar `personal` flavor'da kalsın.
  Bitti: temiz kurulumda hiçbir gerçek ad, hoca, ders programı ve TÜBİTAK dosyası yok.

- [x] **0.2 Telifli/yetkisiz IPTV akışlarını çıkar** — 14 Ara GÜNCELLEME 15: 26 kanal çıktı (Sky/Cinemax/Cartoon Network/Discovery/BBC/FX/Zee/Colors/Sony/Disney + GitHub yeniden yayınları); 305 → 279 kanal. (C+G) ✓
  `assets/channels.m3u`: Sky Cinema (109.169.87.42), Cinemax (88.212.15.50), Cartoon Network, FX, yabancı ticari kanallar.
  Yap: yalnız resmî/açık (FTA) yayınlar; TV'yi `play` flavor'da hiç derleme.
  Bitti: listede yetkisiz yayın yok; DMCA riski kalktı.

- [x] **0.3 `play` / `github` flavor ayrımı** — 14 Ara GÜNCELLEME 15: `store` boyutu, `play`/`github`; iki flavor 267 test geçti. (C)
  TV/radyo, Edge TTS, `Updater`, `MANAGE_EXTERNAL_STORAGE`, `specialUse` FGS, cleartext yalnız `github`'de.

- [x] **0.4 `MANAGE_EXTERNAL_STORAGE` kaldır, SAF'a geç** — 14 Ara GÜNCELLEME 16: izin ve `DeepDocumentPickerActivity` play'den çıktı, giriş gizlendi; SAF (OpenDocument) yolu duruyor. (B+C+G) ✓
  `AndroidManifest.xml`, `DeepDocumentPickerActivity`.
  Yap: `ACTION_OPEN_DOCUMENT_TREE` + kalıcı URI izni; "klasör ekle".
  Bitti: tüm dosya erişimi izni yok, tarama yine çalışıyor.

- [x] **0.5 APK içi güncellemeyi `play`'den çıkar** — 14 Ara GÜNCELLEME 16: `REQUEST_INSTALL_PACKAGES` yok, iki düğme gizli; güncelleme yalnız Play Core. (C) — `REQUEST_INSTALL_PACKAGES`, `Updater.kt`. Yalnız Play Core.

- [x] **0.6 Edge "doğal ses" kodunu `play`'den çıkar** — 14 Ara GÜNCELLEME 16: `TtsManager.synthesizeEdge` play'de hiç çağrılmıyor; cihaz TTS'i kullanılıyor. (C) — `EdgeTts.kt`, `EdgeToken.kt`. Varsayılan cihaz TTS'i; doğal ses için resmî servis.

- [ ] **0.7 Gerçek AdMob kimlikleri + UMP onay formu** (C) ✓ — test App ID/birimler, onay akışı yok.

- [ ] **0.8 Gizlilik politikası + mağaza formları** (C) ✓ — uygulama içi bağlantı yok. Mikrofon, belge→AI, reklam kimliği yazılmalı. Data Safety, içerik derecelendirme, `app-ads.txt`.

- [x] **0.9 Release imzası zorunlu olsun** — 14 Ara GÜNCELLEME 16: keystore yoksa `assemblePlayRelease` hata veriyor (debug'a düşmüyor). (B+C+G) ✓ — `umay/build.gradle.kts` keystore yoksa debug'a düşüyor. Play App Signing + 2 yerde keystore yedeği.

- [x] **0.10 Cleartext trafiği kapat** — 14 Ara GÜNCELLEME 16: `play` manifesti `usesCleartextTraffic=false`; github sürümünde TV için açık kalır. (B+C+G) ✓ — `usesCleartextTraffic=true`, 59 kanal + 9 radyo `http://`. `network_security_config.xml` ile daralt.

- [x] **0.11 App Links alan adını doğrula** — 14 Ara GÜNCELLEME 16: doğrulanamayan `https` `autoVerify` filtresi kaldırıldı (özel `umay://` şeması duruyor). (C) — `umaypdfreader.app` sahibi değilsen `autoVerify` filtresini kaldır.

- [ ] **0.12 Crashlytics'i aç** (B+C) ✓ — `google-services.json` sahte anahtar, koleksiyon kapalı. Gerçek Firebase projesi.

- [ ] **0.13 Kapalı test + hedef yaş grubu** (C) — Play Console'da yaş aralığı ve reklam politikası.

---

## FAZ 1 — VERİ KAYBI VE GÜVENLİK

- [x] **1.16 İlk AI kullanımında onay diyaloğu** — "belge metni AI servisine gider" bildirimi; onay yoksa istek gönderilmez. (Yeni, 14 Ara.)

### Gizli Kasa
- [x] **1.1 PIN hash'ini PBKDF2'ye çevir** — 14 Ara, GÜNCELLEME 02. (B+C+G) ✓
  `SecureVaultActivity.setPin/verifyPin` tek tur SHA-256. ≥120.000 tur PBKDF2 + `MessageDigest.isEqual`.
- [x] **1.2 Varsayılan `1234` PIN'ini kaldır** — 14 Ara, GÜNCELLEME 02. (B+C+G) ✓ — `SecureVaultUi:85-87`. Mevcut PIN asla ezilmesin; eski dosyalar kaybolmasın.
- [x] **1.3 AES-CBC → AES-GCM + akış** — 14 Ara, GÜNCELLEME 02 (eski CBC dosyalar okunur). (B+C+G) ✓ — `encryptToVault/decryptTo` `readBytes()` ile OOM. `CipherInputStream/OutputStream`, 64 KB tampon, GCM etiketi.
- [x] **1.4 Keystore anahtarını biyometriğe bağla** — 14 Ara, GÜNCELLEME 07 (BIOMETRIC_STRONG + CryptoObject).
- [x] **1.5 Kasa geçici dosya ve önizleme** — 14 Ara, GÜNCELLEME 06. (G) ? — `onDestroy` `vault_in_` klasörünü siliyor ama dosyalar `cacheDir` kökünde; `loadThumb()` `pinCached` yerine `pinForBiometric()` okuyor.

### Kayıt ve kitaplık
- [x] **1.6 Okuma ekranı kaydı silinmesin** — 14 Ara GÜNCELLEME 17: kayıt ön plan servisinde sürüyor; `ReaderActivity.onDestroy` yalnız sayaç işini bırakıyor, dosyayı silmiyor. (B) ✓ — `ReaderActivity:245-247` `stopRecording(false)`.
- [x] **1.7 Mikrofon için foreground servis** — 14 Ara, GÜNCELLEME 07 (`MicRecordingService`).
- [x] **1.8 Kitaplık yazma yarışı** — 14 Ara, GÜNCELLEME 08 (`@Synchronized`). (B) ✓ — `BookStore.saveBooks` + `LibraryDb.replaceAll`. Tek yazar / satır bazlı yazma.
- [x] **1.9 Açılış tohumlama yarışı** — 14 Ara, GÜNCELLEME 08 (tek arka plan zinciri). (B+G) ✓ — `ScheduleSeed`, `SemesterSeed`, `ProjectSeed`, `ShelfCurator` farklı thread'lerde. Tek sıralı başlatıcı.
- [x] **1.10 EXIF akışını kapat** — 14 Ara, GÜNCELLEME 04. (B) ✓ — `BookStore.loadBitmapForPdf`.
- [x] **1.11 `renameTo` sonucunu kontrol et** — 14 Ara, GÜNCELLEME 04 (importPdf dönüşümü). (B) ✓ — `BookStore.importPdf`.
- [x] **1.12 Yedekleme/geri yükleme tamiri** — 14 Ara, GÜNCELLEME 09 (DB + yer imi + Zip-Slip + test). (G) ✓ — `CloudBackup`: yedek `cacheDir`'de (sistem silebilir), restore profili/rafları uygulamıyor, SQLite'a yazmıyor, akademik veri yok. `Documents/UmayPDF` + `LibraryDb.replaceAll` + `invalidateCache` + ders/not/yer imi.
- [x] **1.13 Hesap parolası hash'i** — 14 Ara, GÜNCELLEME 08 (PBKDF2 + tuz + ayrı prefs). (G) ? — `ProfileActivity`: `SHA-256("umay|email|pass")`, tuzsuz, yedekte. PBKDF2 + `umay_prefs` yedeğe girmesin.
- [x] **1.14 AI anahtar güvenliği** — 14 Ara, GÜNCELLEME 09 (x-goog-api-key + Keystore prefs). (C) ✓ — `?key=` URL'de (3 yer) → `x-goog-api-key`; kullanıcı anahtarı şifreli prefs; gömülü anahtar `play`'de yasak; kota sunucuda.
- [x] **1.15 Güncelleyici imza kontrolü** — 14 Ara, GÜNCELLEME 08 (paket adı + SHA-256 imza). (B) — `Updater` (yalnız `github` flavor'da kalacak).

---

## FAZ 2 — KIRIK ÖZELLİKLER (kullanıcıya yanlış sonuç veriyor)

- [x] **2.1 Takvim 1 gün kayması** — 14 Ara, GÜNCELLEME 01. (G) ✓
  `MonthCalendarView` 3 yerde (`onSingleTapUp`, `onDraw`, `onMeasure`): `DAY_OF_WEEK - 1` → `(DAY_OF_WEEK + 5) % 7`.
  Bitti: Pazar doğru sütunda; tıklama ve gün sayısı doğru.
- [x] **2.2 Takvimden seçilen gün sınava geçmiyor** — 14 Ara, GÜNCELLEME 01. (G) ✓ — `CourseDetailActivity.addExamDialog(millis)` parametreyi kullanmıyor, hep 14 gün sonrası.
- [x] **2.3 Widget süresi +24 saat, renk çökmesi** — 14 Ara, GÜNCELLEME 01. (G) ✓
  `UmayWidgetProvider`: `minsTodayLeft + d * 24 * 60` → `(d - 1) * 24 * 60`; `nextClassText()` bir dalda çözülmüş renk, diğerinde kaynak ID döndürüyor → `getColor()` çöküyor. Tüm dallar `R.color.*` ID döndürsün.
- [x] **2.4 TV ayar menüsü kayması + ters mesaj** — 14 Ara, GÜNCELLEME 01. (G) ✓ — `tv/MainActivity.settingsDialog()` `case 10` / `default` eşleşmiyor; Toast ters durumu yazıyor.
- [x] **2.5 TV/radyo bildirimi "Durdur" çalışmıyor** — 14 Ara, GÜNCELLEME 01. (G) ✓ — `AudioService.onStartCommand` `getBooleanExtra("stop")` bakıyor, bildirim `"action"` gönderiyor.
- [x] **2.6 Geçici ses odağında otomatik devam** — 14 Ara, GÜNCELLEME 01. (G) ✓ — `ReadService` `LOSS_TRANSIENT` → `pauseInternal()` → `abandonAudioFocus()`; GAIN gelmiyor. `pauseInternal(abandonFocus=false)`.
- [x] **2.7 Günlük bildirim tekilleştirme** — 14 Ara, GÜNCELLEME 01. (G) ✓ — `Reminder.runDailyChecks` `today = daysLeft(now, now)` = 0; anahtar hep `_0`, prefs şişiyor. Gerçek `yyyyMMdd`.
- [x] **2.8 Raf listesi çelişkisi** — 14 Ara, GÜNCELLEME 06. (G) ? — `MainActivity.fillShelves` ile `ShelfManager.autoClassify` (`CourseStore.allLinkedBookIds`) farklı sonuç. Tek kaynak.
- [x] **2.9 TTS "mekanik ses kapalı" kuralı** — 14 Ara, GÜNCELLEME 04. (G) ? — `TtsManager` Edge hatasında `TtsEnginePolicy.afterEdgeFailure()` yerine doğrudan yerleşik motora düşüyor.
- [x] **2.10 `LocalCheckpointManager` ölü sistem** — 14 Ara, GÜNCELLEME 04 (attach çağrılıyor). (G) ✓ — `attach()` hiç çağrılmıyor; `ReadService` boşuna logluyor. Bağla veya kaldır.

---

## FAZ 3 — PERFORMANS, PİL, BELLEK

- [x] **3.12 Açılışta WebView + 467 MB PSS** — 14 Ara GÜNCELLEME 16: açılıştan WebView kaldırıldı; ölçüm **PSS 462 → 269 MB**, **GL 123 → 22 MB**. — 14 Ara cihaz ölçümü: ana ekranda TOTAL PSS 467 MB, Java heap 119 MB, GL mtrack 122 MB, `WebViews: 1`. `MainActivity:458` → `CampusFeed.checkWithWebView` açılışta WebView kuruyor; `AdMobManager.initialize` `UmayApp`'te. WebView yalnız Kampüs ekranı açılınca kurulmalı; `NeonCardLayout`/`WeatherFxView` `onDraw` tahsisleri (3.5) ile birlikte ölçülmeli.

- [x] **3.11 ML Kit 35 MB çeviri modeli uyarısı** — 14 Ara GÜNCELLEME 17: ilk çeviride "Çeviri modeli (~35 MB)" diyaloğu; Wi-Fi / mobil / şimdi değil seçenekleri. (ML Kit sürümü Wi-Fi zorunluluğu API'si sunmadığı için seçim yalnız bilgilendirir.) — ilk indirmede "mobil veri/Wi-Fi" seçimi ve boyut bilgisi. (Yeni, 14 Ara.)

- [x] **3.1 2 dakikalık tanılamayı kaldır** — 14 Ara, GÜNCELLEME 05. (B+G) ✓ — `diagTick` ağ + TTS + çeviri + disk taraması. Yalnız kullanıcı "Test" deyince; periyodikte ucuz kontroller.
- [x] **3.2 Ana thread'de disk taraması** — 14 Ara, GÜNCELLEME 05. (G) ✓ — `ShelfDetailActivity.reload()` `walkTopDown`. IO coroutine.
- [x] **3.3 Adapter içinde SQLite** — 14 Ara GÜNCELLEME 18: ders kartı istatistiği bir kez hesaplanıp önbelleğe alındı; program tablosu 5 sn önbellekte. Liste değişince temizlenir. (G) ✓ — `MainActivity` `BooksAdapter`/`CoursesAdapter` `onBindViewHolder` içinde `statsOf/slotsOf/examsOf`. `reload()` sırasında önceden hazırla.
- [x] **3.4 Avatar decode** — 14 Ara, GÜNCELLEME 05. (G) — `MainActivity.reload()` UI thread'de `BitmapFactory.decodeFile`.
- [x] **3.5 `onDraw` içinde nesne üretimi**  — 14 Ara GÜNCELLEME 18: `TvMiniView`, `RadioMiniView` renk/gradient önbelleğe alındı; `WeatherFxView` ışık dalgası artık gradient üretmiyor. `NeonFrameDrawable` yalnız kayan gradient çizer (kaçınılmaz). (G) ✓ — `WeatherFxView`, `TvMiniView`, `RadioMiniView`, `NeonFrameDrawable`: her karede `LinearGradient`/`parseColor`. `onSizeChanged`'a taşı.
- [x] **3.6 Animasyonları arka planda durdur** — 14 Ara, GÜNCELLEME 05 (ana ekran lambaları; diğer ekranlar sırada). (B+G) ✓ — `lampBlinkStep`, `greenPulse` `onPause`'da iptal değil; `blinkHandler` temizlenmiyor.
- [x] **3.7 Executor sızıntıları** — 14 Ara, GÜNCELLEME 03 (alan havuzları; tek seferlik havuzlar görev bitince kapanır). (B+G) ✓ — `MainActivity.sweepExecutor/coverExecutor`, `CourseDetailActivity` (her `importAudio`/`importVideo`'da yeni executor). `onDestroy` → `shutdownNow`.
- [x] **3.8 LogoLoader bellek** — 14 Ara, GÜNCELLEME 03. (G) ✓ — `LruCache(120)` ham bitmap, `inSampleSize` yok. Byte tabanlı cache + 128 px.
- [x] **3.9 TV adaptörleri** — 14 Ara GÜNCELLEME 19: `tv/MainActivity`, `RadioActivity`, `RecordingsActivity` satırları ViewHolder ile yeniden kullanılıyor; her kaydırmada yeni LinearLayout kurulmuyor. (G) — `convertView` kullanılmıyor (`tv/MainActivity`, `RadioActivity`, `RecordingsActivity`). ViewHolder.
- [ ] **3.10 Filtrelemede adaptör/raf yeniden kurma** — 14 Ara kısmi: arama 220 ms geciktirilir (her tuşta raf kurulmaz). Adaptörün yerinde güncellenmesi sırada. (G) — her harfte yeni `BooksAdapter`, tüm raflar `removeAllViews`.

---

## FAZ 4 — AĞ VE GİZLİLİK SERTLEŞTİRME

- [x] **4.1 Campus WebView alan adı kilidi** — 14 Ara GÜNCELLEME 18: `shouldOverrideUrlLoading` yalnız `rumeli.edu.tr` ve alt alan adlarına izin veriyor; dosya erişimi kapalı. (G) — `CampusActivity.openWeb` her URL'ye izin veriyor; dış linkler tarayıcıya.
- [x] **4.2 `OfficePreview` CSS renk doğrulama** — 14 Ara GÜNCELLEME 20: `safeHex` yalnız 6 haneli hex renk yazar; diğer değerler atlanır.
- [ ] **4.3 MGM/kampüs resmî olmayan kaynak** (C) — Referer taklidi + HTML kazıma. Lisanslı servis veya kullanıcı tanımlı RSS.
~~4.4 Sınav sayacı `specialUse` servisi~~ → **0.9'a taşındı** (Faz 0).
- [x] **4.8 Sınav geri sayımı yıl sınırı ONARIMI** — 14 Ara GÜNCELLEME 27: `Academy.dayOrdinal` `yıl*1000+gün` yerine `LocalDate.toEpochDay()` kullanıyor; "4 Oca 2027 → 656 gün" hatası 21 güne düzeldi. `AcademyDaysLeftTest` (4 test).
- [x] **4.7 Yeni UMAY Multi TV (10.76) uygulama İÇİNE taşındı** — 14 Ara GÜNCELLEME 24: 58 Java sınıfı `com.umay.pdfreader.tv` paketine alındı, `media3` eklendi, Guard uyarlandı, manifest bileşenleri eklendi. Cihazda TV listesi, ATV canlı yayın ve radyo (31 istasyon) görüldü. APK 76 MB. Play flavor'da TV yok (doğru).
- [x] **4.6 TV/radyo kartı yeni uygulamayı açar (ONARIM)** — 14 Ara GÜNCELLEME 23: `openMultiTv()` açık bileşen ile `com.cengiz.canlitv/.MainActivity` açar; kurulu değilse yerleşik ekran. Cihazda Canlı TV + Radyo kutuları doğrulandı.
- [x] **4.5 `allowBackup` kapsamı** — 14 Ara GÜNCELLEME 18: `umay_vault`, `umay_auth`, `umay_ai_keys` ve `files/vault` hem bulut yedeğinden hem cihaz aktarımından hariç. (B+C) — kasa hariç; profil/hesap ve AI anahtarı da yedeğe girmesin.

---

## FAZ 5 — MİMARİ VE TEMİZLİK

- [x] **5.1 Kullanılmayan bağımlılıklar** — 14 Ara GÜNCELLEME 20: Retrofit, converter-gson ve Gson kaldırıldı (kodda hiç kullanılmıyordu). (G) ✓ — `retrofit2`, `converter-gson`, `gson` kodda yok.
- [x] **5.2 Ölü layoutlar** — 14 Ara GÜNCELLEME 20: `analiz_bak`, `item_main_book`, `item_recent_book`, `card_student_profile` silindi (hiç referans yoktu). (G) — `analiz_bak.xml`, `item_main_book.xml`, `item_recent_book.xml`, `card_student_profile.xml`.
- [x] **5.3 Ölü sınıflar** — 14 Ara GÜNCELLEME 20: `PublicDomainBooks`, `PublicDomainDialog`, `ClassroomModeManager` (+ testi) silindi; `data/` ve `domain/` katmanı testlerle bağlı olduğu için kaldı. (G) — `PublicDomainBooks/Dialog`, `ClassroomModeManager`, `data/domain` katmanı: bağla veya kaldır.
- [ ] **5.4 AppPrefs büyük verileri taşı** (G) — `read_pages_*`, tanılama raporu, hava cache'i SharedPreferences'tan çıksın.
- [ ] **5.5 Paketleri böl** — 14 Ara GÜNCELLEME 22 (KISMİ): 24 sınıf alt pakete taşındı: `weather/`(4), `prayer/`(2), `vault/`(4), `shelf/`(4), `ai/`(5), `tts/`(5). Manifest ve tüm importlar güncellendi; 263/263 test, iki APK geçti. Kalan ~95 sınıf kökte. (G) — 95+ sınıf tek pakette: `reader/`, `tts/`, `ai/`, `academic/`, `vault/`, `shelf/`, `weather/`.
- [x] **5.6 AGP/Kotlin yükselt** — 14 Ara GÜNCELLEME 21: AGP 8.1.4→8.12.0, Kotlin 1.9.10→2.1.20, Gradle 8.7→8.13. `suppressUnsupportedCompileSdk` kaldırıldı. 263/263 test, iki APK derlendi. (G) — AGP 8.9+, Kotlin 2.0+; `suppressUnsupportedCompileSdk=36` ve classpath kopyalama hack'i kalksın.
- [x] **5.10 Tam mimari dokümantasyon + AI inceleme paketleri** — 14 Ara GÜNCELLEME 28: `docs/MIMARI-BLUEPRINT.md` (mimari, klasör ağacı, 9 kart, 44 bileşen, izinler, tuzaklar). Claude ve Gemini için 415 dosyalık inceleme zip'leri `AI-INCELEME/` altında.
- [x] **5.7 `docs/kurulum/surum-bilgisi.txt`** — 14 Ara GÜNCELLEME 20: sürüm, flavor, APK yolu ve komutlar yazıldı. (G) — hâlâ v5.13.
- [ ] **5.8 Metinler ve erişilebilirlik** (B) — 86 sabit metin, 157 `SetTextI18n`, 32 `SmallSp`, emoji → vektör ikon.
- [ ] **5.9 Kullanılmayan kaynaklar** (B) — 176 `UnusedResources`.

---

## FAZ 6 — ÜRÜN VE MAĞAZA KALİTESİ

- [ ] **6.1 Alt menü (5 sekme)** (C) — Bugün / Kütüphane / Dersler / Araçlar / Ayarlar.
- [x] **6.12 Ana sayfa kart gizleme + taşıma (v48)** — 14 Ara GÜNCELLEME 30: Ayarlar → Ana sayfa görünümü ile 6 kart gizlenir/açılır; gizli kart arka planda çalışır. Uzun bas → Yukarı/Aşağı taşı ile sıralama, `umay_home` tercihinde saklanır. Profil/Derslerim/Kitaplık sabit. GitHub `9e8e724`.
- [x] **6.11 Ana sayfa kart sırası (onaylı)** — 14 Ara GÜNCELLEME 29: sıra Profil → Namaz → Hava → Derslerim → Kitaplık → UMAY Multi TV → Proje Yarışmaları → Araçlar → Gizli Kasa. `activity_main.xml` blokları taşındı; iki flavor derlendi, cihazda doğrulandı.
- [ ] **6.2 Ana sayfa sadeleştirme** (C) — namaz + hava ince şerit; TV ve kasa "Araçlar"a.
- [ ] **6.3 Ayarlar "Gelişmiş" bölümü** (C).
- [ ] **6.4 Animasyon kapatma / sade tema** (C).
- [ ] **6.5 Reklam yerleşim kuralları** (C) — okuyucuda yok, sesli okumada yok, app-open yok.
- [ ] **6.6 Premium/abonelik (Play Billing)** (C) — bağımlılık yok; önce fiyat testi.
- [ ] **6.7 AAB + boyut** (C) — 63 MB APK; ABI/dil bölme.
- [ ] **6.8 Tablet/yatay destek** (B+C) — 23 Activity dikey kilitli.
- [ ] **6.9 Testler** (B+C) — kasa, kayıt, yedek, kitaplık yazma, bildirim için birim + Espresso.
- [ ] **6.10 Kullanım ölçümü** (C) — onaylı anonim olay sayımı.

---

# EK A — GEMİNİ BULGULARI (özet, dosya kanıtlı)

**A. Kırık işlevler (hepsi kodda doğrulandı):**
1. `MonthCalendarView.kt:75,183,234` — `DAY_OF_WEEK - 1`; Pazar Pazartesi sütununda.
2. `UmayWidgetProvider.kt:92` — `d * 24 * 60`; yarınki ders +24 saat.
3. `UmayWidgetProvider.kt:45,67` — çözülmüş renk + `getColor()` → çökme.
4. `CloudBackup.kt:36,172` — yedek `cacheDir`'de; restore profili/rafları/DB'yi uygulamıyor.
5. `tv/MainActivity.java:404,412` — menü indeksi kayması; Toast ters.
6. `tv/AudioService.java:103,110` — "Durdur" aksiyonu yok sayılıyor.
7. `CourseDetailActivity.kt:1458,1500` — `millis` kullanılmıyor, hep +14 gün.
8. `ReadService.kt:628,1037` — geçici odakta odak bırakılıyor; otomatik devam yok.
9. `Reminder.kt:285` — `daysLeft(now, now)` = 0.
10. `ShelfManager.autoClassify` vs `MainActivity.fillShelves` — liste çelişkisi.
11. `UmayApp` + `MainActivity` — tohumlama yarışı.
12. `TtsManager.speak` — `TtsEnginePolicy` atlanıyor.

**B. Güvenlik/gizlilik:**
13. Kasa: zorla `1234`, tek tur SHA-256, AES-CBC, `readBytes` OOM, Keystore biyometri bağı yok, geçici dosya temizliği yanlış, thumbnail PIN hatası.
14. PII: ad, okul, ders programı, hoca adları, proje tarihleri, TÜBİTAK PDF, `RealDocProbeTest` masaüstü yolu.
15. `channels.m3u` — Sky Cinema, Cinemax, Cartoon Network, FX, yabancı ticari akışlar.
16. `usesCleartextTraffic=true`; release debug imzasına düşüyor; profil parolası tuzsuz SHA-256; Campus WebView alan adı kilidi yok.

**C. Performans:**
17. 2 dakikada tam tanılama (TTS + WebSocket + ML Kit + disk).
18. `onDraw` içinde `LinearGradient`/`parseColor`; 10+ `NeonCardLayout` döngüsü.
19. UI thread'de `walkTopDown`, SQLite (`onBindViewHolder`), bitmap decode.
20. `LogoLoader` 120 ham bitmap; TV adaptörlerinde `convertView` yok.
21. Executor ve `blinkHandler` sızıntıları.

**D. Mimari:**
22. `LocalCheckpointManager.attach()` hiç çağrılmıyor.
23. 95+ sınıf tek pakette; `tv/` ayrı Java dünyası.
24. Retrofit/Gson ölü; `data/domain` katmanı yalnız testte; `PublicDomain*`, `ClassroomModeManager` kopuk.
25. Ölü layoutlar; eski `surum-bilgisi.txt`.
26. SharedPreferences'a büyük veri (bit dizileri, rapor, hava cache).
27. AGP 8.1.4 + Kotlin 1.9.10, SDK 36 için hack'ler.

**Gemini'de doğrulanmayan / eksik kalan:** `ProfileActivity` parola hash'i (`?`), `loadThumb` PIN akışı (`?`), `ShelfManager` çelişkisi (`?`), TTS politika atlaması (`?`). Bunlar Faz 2'de "kontrol et" olarak duruyor.

---

# EK B — CLAUDE BULGULARI (ayrıntılı)

**Kapsam notu:** Claude okuyucu iç mantığını, dönüştürücüyü ve ders ekranlarını okumadı. Uygulamayı derleyip çalıştırmadı.

## Play / hukuk
- **K1 Edge TTS:** `EdgeTts.kt` Microsoft Edge Read Aloud WebSocket'ine bağlanıyor; Chrome eklentisi kimliği ve tarayıcı başlığı taklit ediliyor. `EdgeToken.kt` erişim kontrolünü aşan token üretiyor. Şartlar dışı; Play'de risk. Çözüm: Play'de cihaz TTS'i; doğal ses için Azure/Google Cloud TTS.
- **K2 305 kanal:** TRT dışında GitHub'dan alınmış yabancı ticari yayınlar (Colors, Zee, YuppTV). Telif ihlali; Play ret ve hesap kapatma. Çözüm: Play'de TV modülü hiç derlenmesin; ayrı `github` flavor.
- **K3 `MANAGE_EXTERNAL_STORAGE`:** Play yalnız belirli çekirdek işlevlere verir; beyan formu ister. Çözüm: SAF (`ACTION_OPEN_DOCUMENT_TREE`).
- **K4 APK içi güncelleme:** Play'den dağıtılan uygulamanın kendini APK ile güncellemesi politikaya aykırı.
- **K5 Reklam:** test App ID + test birimler; `adsEnabled()` false döndüğü için hiç reklam yok. UMP onay formu yok; AB/EEA ve KVKK için gerekli.
- **K6 Gizlilik politikası:** kaynakta bağlantı yok. Mikrofon, belge→AI, reklam kimliği yazılmalı.
- **K7 `specialUse` FGS:** sınav geri sayımı için sürekli ön plan servisi gereksiz; WorkManager + exact alarm yeterli.

## Güvenlik / veri
- **Y1 cleartext:** `usesCleartextTraffic=true` + 59 `http://` kanal. Kapat, `network_security_config` ile daralt.
- **Y2 AI:** günlük kota istemcide (silinebilir/saat değiştirilebilir); gömülü anahtar APK'dan çıkarılabilir; kullanıcı anahtarı düz prefs; anahtar URL'de (`?key=`); belge içeriği üçüncü tarafa gidiyor, uyarı yok.
- **Y3 Kasa:** PBKDF2 120k dosya anahtarı için iyi; ama AES-CBC bütünlük yok ve 4–6 hane PIN çevrimdışı denenebilir. AES-GCM + Keystore + artan bekleme.
- **Y4 Veri kaynakları:** MGM uç noktaları belgelenmiş API değil, Referer taklidi; kampüs HTML kazıma. Resmî/lisanslı kaynak veya kullanıcı tanımlı RSS.
- **Y5 PII:** ders kodları, hoca adları, program, proje tarihleri, profil adı, TÜBİTAK PDF gömülü. Başka kullanıcıda görünür; KVKK riski.
- **Y6 Release imza:** keystore yoksa debug imzasına sessiz düşüş; yanlış paket dağıtma riski.
- **Y7 Crashlytics:** `google-services.json` sahte; koleksiyon kapalı; saha çökmesi görünmüyor.
- **Y8 App Links:** `umaypdfreader.app` sahibi değilse doğrulama başarısız.

## Kalite / ürün
- God Activity'ler: 2.593 / 2.021 / 1.548 satır.
- Kotlin 1.9.10 + AGP 8.1.4, yerel biometric AAR, elle classpath yaması.
- 29 test var; okuyucu, TTS, hatırlatıcı, reklam kapısı için cihaz testi yok.
- 63 MB APK; AAB'ye geçiş.
- Hedef yaş grubu ve reklam politikası kararı.
- `SCHEDULE_EXACT_ALARM` Android 14+ varsayılan değil; ilk açılışta anlaşılır istek.
- ML Kit çeviri modeli (~35 MB) indirmesi için uyarı + Wi-Fi seçeneği.

## Ürün / para
- 5 sekmeli alt menü; ana sayfada TV ve kasa "Araçlar"a, namaz + hava ince şerit.
- Ayarlar "Gelişmiş" alt sayfası; animasyon kapatma; okuyucu paneli varsayılan kapalı (zaten öyle).
- Reklam: okuyucuda yok, sesli okumada yok, app-open yok; ödüllü AI hakkı; raflarda tek native.
- Abonelik: Play Billing yok; premium = reklamsız + yüksek AI + bulut yedeği + doğal ses.
- AAB, tablet/yatay, ilk 2 dakika deneyimi, kapalı test.

## Claude'un hatalı/eksik noktaları
- "Kasa PBKDF2 120.000 tur iyi" → yalnız dosya anahtarı için; PIN hash'i tek tur SHA-256.
- "Gömülü Gemini anahtarı APK'da" → bu iki APK'da yok (dex taraması temiz); yine de `play` derlemesinde zorunlu kontrol gerekir.
- "Okuyucuda iki Kontroller paneli" → kendi de belirttiği gibi ekran görüntüsü hatası; kodda tek panel.
- Claude; `ReaderActivity`, dönüştürücü, raf kürasyonu ve ders ekranlarını okumadı.

## DIŞ İŞLER — panel/hesap gerekir (kodla bitmez)

- [ ] **D1 Gerçek AdMob App ID + birim kimlikleri** — AdMob panelinden alınır; test kimlikleri kalırsa reklam geliri olmaz.
- [ ] **D2 UMP onay formu** — AB/İngiltere için reklam onayı; AdMob panelinde yayınlanır.
- [ ] **D3 Gizlilik politikası sayfası + uygulama içi bağlantı** — mikrofon, belge→AI, reklam kimliği yazılmalı.
- [ ] **D4 `app-ads.txt`** — alan adına yüklenir; AdMob doğrular.
- [ ] **D5 Play Data Safety + içerik derecelendirme formu** — Play Console.
- [ ] **D6 Gerçek Firebase projesi + `google-services.json`** — Crashlytics toplanmaya başlar.
- [ ] **D7 Play kapalı test + hedef yaş grubu** — 12 test kullanıcısı, 14 gün.
- [ ] **D8 App Links alan adı** — `umaypdfreader.app` alınırsa `assetlinks.json` + filtre geri gelir.
- [ ] **D9 Release keystore üretimi + 2 yedek** — `GUNCELLEME_ANAHTARLARI/umay-release.jks`.
- [ ] **D10 GitHub deposuna son sürümü yükleme** — Paket C bitince.

---

# EK C — YOL HARİTASI

| Hafta | İş |
|---|---|
| 1 | Faz 0 (0.1–0.13): PII, telifli kanallar, flavor, izinler, imza |
| 2 | Faz 1 (1.1–1.15): kasa, kayıt, yedek, yarışlar |
| 3 | Faz 2 (2.1–2.10): kırık özellikler + cihaz testi |
| 4 | Faz 3 (3.1–3.10): performans/pil + Faz 4 |
| 5 | Faz 5: mimari temizlik + Faz 6: mağaza kalitesi |
| 6 | Kapalı test, Crashlytics, Play yükleme |

**Altın kural:** Bir iş `[x]` olmadan yeni özellik eklenmez. Her işten sonra: derleme + cihazda dene + bu dosyayı güncelle.

## 10) CLAUDE 2. TUR — ONAYLI AÇIK İŞLER (14 Ara 2026)

- [x] **10.1 TV kodunu github source set'ine taşı** — 58 Java sınıfı `src/github/java/.../tv`, 7 asset `src/github/assets`, media3 yalnız `githubImplementation`, bileşenler `src/github/AndroidManifest.xml`. Ortak kod `Class.forName` köprüsü kullanıyor. Play APK'sında tv sınıfı, media3 ve m3u yok. — 58 Java sınıfı (`tv/`), media3 bağımlılıkları ve `channels/intl/ps/radios.m3u` yalnız github'da. Play APK'sında bulunmayacak. Ortak koddaki `tv.*` çağrıları ince bir köprü arkasına alınacak.
- [x] **10.2 Play APK'sından büyük asset'leri çıkar** — TÜBİTAK PDF'i `src/github/assets` altına taşındı; play APK'sında yok (3 MB tasarruf). m3u listeleri 10.1 ile taşınacak. — `tubitak_2209a.pdf` (3 MB) ve m3u listeleri github'a. Play APK'sı küçülecek.
- [x] **10.3 `ReadService` specialUse iznini play'de kaldır** — play manifest override; APK'da `foregroundServiceType=0x2` (yalnız mediaPlayback). — yalnız `mediaPlayback` kalsın.
- [x] **10.4 Edge ses ayar satırını play'de gizle** — `PLAY_BUILD` iken anahtar GONE. — sınıflar github'a, ayar `PLAY_BUILD` ile kapalı.
- [x] **10.5 AdMob gerçek kimlik + UMP onay akışı** — UMP 3.0.0 eklendi; reklam SDK'sı onaydan sonra başlıyor. Birim kimlikleri `local.properties` (`umay.admobBanner`, `umay.admobRewarded`) veya `UMAY_ADMOB_*` ortam değişkeninden geliyor; boşsa test kimliğiyle reklam kapalı. Ayarlar'da 'Reklam gizlilik ayarları' satırı var. **Kalan:** AdMob panelinde gerçek birim + UMP formu oluşturulup kimliklerin yazılması. — test birimleri yayına çıkmadan değişecek.
- [x] **10.6 Gizlilik politikası + Data Safety + içerik derecelendirme** — TR+EN politika metni `docs/GIZLILIK-POLITIKASI.md`; uygulama içinde `LegalActivity` + `assets/legal/gizlilik.html` (Ayarlar → Gizlilik politikası). **Kalan:** Play Console Data Safety formu ve yaş derecelendirmesi beyanı (metin hazır). — mikrofon, AI, reklam kimliği beyanı.
- [ ] **10.7 Crashlytics'i aç** — **kod tarafı hazır (v56):** `-Pumay.crashlytics=true` manifest değerini `true` yapar, varsayılan kapalı. Kurulum: `docs/kurulum/FIREBASE-CRASHLYTICS.md`. **Kalan:** gerçek `google-services.json` (şu anki sahte, project_number 000000000000).
- [x] **10.8 AI anahtarını istemciden çıkar** — **v58:** gömülü anahtar (`BUILTIN_API_KEY`) tamamen kaldırıldı; APK'da `AIza…` anahtar yok (dex taraması). Yeni `AiProxy` + `umay.aiProxyUrl`; kota sunucuda, cihaz başına günlük (`server/ai-proxy/worker.js`, Cloudflare Workers). Kullanıcı anahtarı (GitHub sürümü) hâlâ destekli. **Kalan:** proxy'yi yayına alma (wrangler deploy) ve adresi `local.properties`'e yazma.
- [x] **10.9 Dokümantasyon düzeltmeleri** — kanal sayısı, cleartext, Crashlytics: yapıldı (blueprint güncellendi; v58'de AI proxy ve yarışma akışı satırları da eklendi).
- [x] **10.10 Büyük ekran + 16 KB sayfa testi** — `docs/OLCUM-TABLET-16KB.md`: `zipalign -P 16` geçti, 4 `.so` sıkıştırılmamış ve `p_align=0x4000`; 800dp tablet düzeninde (wm size/density) yazılar büyüdü, taşma ve çökme yok. Tek sütun kaldı (tasarım tercihi).
- [ ] **10.11 Bellek profili** — Ölçüldü, `docs/OLCUM-BELLEK.md`: ana sayfa 277 MB, kaydırma 280 MB, Ayarlar 298 MB, TV 279 MB, TV dönüşü 237 MB. Eski 466 MB kitaplık temizliğiyle düştü. **Kalan:** okuyucu 50 sayfa senaryosu (kitaplık boş, PDF yüklenince ölçülecek).
- [x] **10.12 Kalan sınıf taşıma (5.5)** — **v58:** 59 sınıf taşındı: `data/` (33: depolar, kitaplık, yedek, ders) ve `core/` (29: metin, tarih, ses, tema, sınav yardımcıları). Kökte 39 sınıf kaldı (ekranlar, servisler, manifest bileşenleri, XML'de adı geçen görünümler). Bkz. `docs/SINIF-PAKETLERI.md`. Manifest ve layout adları değişmedi.
- [ ] **10.13 Kart düzenleme: sürükleme** — şimdilik ▦ listesi + uzun basma şeridi var; gerçek parmak sürükleme yok.

## 11) 14 ARALIK — EKRAN DÜZENİ VE REKLAM (yeni)

- [x] **11.1 Kart aralıkları eşitlendi** — 9 kartın hepsi 14dp üst boşluk. Sarmalayıcı içindeki çift boşluk sıfırlandı.
- [x] **11.2 Düzenleme şeridi turuncu** — uzun basınca çıkan şerit `bg_card_bar` (turuncu, yuvarlak). Yazılar koyu.
- [x] **11.3 Program içeriği boşaltıldı** — 123 kitap, kitaplık veritabanı, ses/video kayıtları ve taramalar silindi. Kasa (10 MB), profil ve notlar korundu. `library.db` yedeği: `Masaüstü/Umay PDF Reader İnceleme/YEDEK-VERI-2026-12-14/`.
- [x] **11.4 Boş kitaplıkta kalan ince şerit** — **v57:** kaynağı Kitaplığım paneli (`NeonCardLayout`) idi; boşken yalnız çocukları gizleniyordu, çerçeve kalıyordu. Panele `libraryPanel` kimliği eklendi, kitaplık boşken panelin tamamı `GONE`. Cihazda Derslerim ile Favorilerim arasındaki şerit kalktı.
- [x] **11.5 Reklam sistemi** — **v58:** yerleşim kuralları koda girdi (`AdsPolicy`): banner yalnız ana ekranın altında; ödüllü video yalnız AI ekranlarında (ana sayfa/sohbet/okuyucu); reklam için izin + gerçek birim + ayar anahtarı birlikte gerekli. 3 birim testi eklendi. **Kalan:** AdMob panelinde gerçek birim kimlikleri + UMP mesajı (kullanıcı yapacak).

## 12) 14 ARALIK — DÖNEM NOTLARI, FİNAL HAFTASI, AGNO

- [x] **12.1 Dersler, hocalar, AKTS ve program geri yüklendi** — kitaplık boşaltılınca silinmişti; tohum yeniden çalıştı. 6 ders + hoca + AKTS + 8 blok program.
- [x] **12.2 Vize/quiz/proje notları ve ağırlıkları yazıldı** (`SemesterSeedV2`):
  - BLG205: vize 15 (%20) · final (%30) · proje (%50)
  - BLG203: vize 36 (%20) · final (%30) · proje (%50)
  - BLG207: vize 20 (%40) · quiz 10 (%10) · final (%50)
  - MAT205: vize 40 (%50) · final (%50)
  - MAT203: vize 53 (%40) · quiz (%5) · proje (%5) · final (%50)
  - YPZ201: vize 72 (%20) · final (%30) · proje (%50)
- [x] **12.3 Final haftası** — 4 Ocak 2027, 09:00, altı ders için final satırı.
- [x] **12.4 Hatırlatma** — 27 Aralık 2026, 09:00 "Final haftası başlıyor", alarm açık.
- [x] **12.5 AGNO / dönem ortalaması** — `GradeStore` (harf tablosu, AKTS ağırlıklı AGNO) ve `ExamsActivity` ekranı çalışıyor.
- [x] **12.6 Proje yarışmaları günlük güncelleme** — **v58:** `CompetitionFeed` (JSON) + `CompetitionWorker` (24 saat, ağ varsa) + açılışta 24 saatten eskiyse arka plan tazeleme. Sunucu kaydı aynı id ile gelirse sabit listeyi ezer; akış yoksa sabit liste kalır ve ekran "resmî sitede" uyarısını korur. **Kalan:** akışı barındırma (GitHub Pages/Sunucu) ve URL'yi `local.properties` → `umay.competitionFeedUrl` yazma.

## 13) 14 ARALIK — BOŞ RAF KURALI
- [x] **13.1 Boş raflar gizlenmez** — Favorilerim rafı boşken de başlık + "⭐ Bu raf boş" ipucu ile görünür. Yerleşik üç raf zaten görünür kalıyordu.
- [x] **13.2 Boşluk sembolü** — boş raf ipucu yıldız işaretiyle (`raf_bos_sembol`), ilk kullanan rafı tanır.

## 14) v59 — ABONELİK VE MAĞAZA (14 Aralık 2026, akşam)

- [x] **14.1 Kullanılmayan izin temizliği** — Play manifest'ten `FOREGROUND_SERVICE_SPECIAL_USE` kaldırıldı (APK'da 0).
- [x] **14.2 Play Billing altyapısı** — `billing-ktx:7.1.1`; `BillingManager` (plan sorgu, satın alma, acknowledge, geri yükleme); `AppPrefs.isPro` (bitiş zamanı); reklamlar Pro'da tamamen kapalı; Pro'da günlük AI hakkı 60 (ücretsiz 10).
- [x] **14.3 Ayarlar → Reklamsız sürüm** — plan penceresi (aylık/yıllık, Play fiyatıyla), "Geri yükle" düğmesi.
- [x] **14.4 İmzalı AAB** — `umay-play-release.aab` 38 MB, `jarsigner` doğrulandı; upload anahtarı `GUNCELLEME_ANAHTARLARI/umay-release.jks`.
- [x] **14.5 Yükleme rehberi** — `docs/MAGAZA-YUKLEME.md`: hesap, mağaza kaydı, formlar, `umay_noads` / `monthly` 39,90 TL / `yearly` 199 TL, test edicileri.
- [ ] **14.6 Play Console'a yükleme** — panel girişi ve form doldurma kullanıcıda (oturum açma gerekiyor).
