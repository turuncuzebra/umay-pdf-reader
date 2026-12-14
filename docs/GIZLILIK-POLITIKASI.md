# UMAY PDF Okucu — Gizlilik Politikası / Privacy Policy

Son güncelleme / Last update: **14 Aralık 2026**

Bu belge iki dillidir. Türkçe metin önce, İngilizce metin sonra gelir.
This document is bilingual. Turkish text comes first, English text after.

---

## TÜRKÇE

### 1. Kim sorumlu
Uygulama: **UMAY PDF Okucu** (paket adı `com.umay.pdfreader`).
Geliştirici: UMAY / Cengiz Kılıç.
İletişim: uygulama içindeki **Ayarlar → Hakkında** ekranından veya mağaza sayfasındaki geliştirici e-postasından.

### 2. Hangi veriler cihazda kalır
Aşağıdaki veriler **yalnız telefonda** saklanır, sunucumuza gönderilmez:

- Profil bilgisi: ad, üniversite, bölüm (isteğe bağlı).
- Kitaplık: seçtiğin PDF/DOCX/PPTX dosyaları, kapak resimleri, okuma ilerlemesi, sayfa notları.
- Ders bilgisi: ders adı, hoca, AKTS, notlar, program, sınav tarihleri.
- Seyir defteri (günlük) ve sohbet geçmişi.
- Ses kayıtları: yalnız **sen kayıt düğmesine bastığında** mikrofondan alınır ve cihazda saklanır.
- **Gizli Kasa**: dosyalar AES-GCM ile şifrelenir. Kasa anahtarı cihazın Android Keystore'unda tutulur. Kasa içeriği **yedeklemeye ve cihaz aktarımına dahil edilmez**; telefon değişirse kasa içeriği taşınmaz.

### 3. İnternete çıkan veriler
- **Hava durumu**: şehir adı MGM'ye (mgm.gov.tr) sorgu olarak gider.
- **Namaz vakitleri**: şehir bilgisi vakit servisine gider.
- **Kampüs duyuruları**: okul sitesi uygulama içinde açılır (WebView).
- **Yapay zekâ (AI)**: yalnız sen "AI" düğmesine bastığında, seçtiğin sayfanın **metni** veya yazdığın soru sağlayıcıya (Google Gemini ya da senin girdiğin başka bir sağlayıcı) gönderilir. Dosyanın kendisi gönderilmez. Her istek öncesi onay istenir.
- **Reklamlar**: Google AdMob. Reklam kimliği ve cihaz bilgisi Google'a gider. AB/İngiltere'de onay formu (UMP) gösterilir; izin vermezsen kişiselleştirilmiş reklam istenmez.
- **Hata raporu**: uygulama çökerse teknik hata kaydı Firebase Crashlytics'e gönderilebilir. İçinde dosya içeriği, not veya kasa verisi bulunmaz.
- **Güncelleme kontrolü**: APK sürümü ve paket adı kontrol edilir.

### 4. İzinler ve neden
| İzin | Neden |
|---|---|
| Mikrofon | Ders içi ses kaydı (yalnız düğmeye basınca) |
| Bildirim | Ders, sınav, namaz, hava uyarıları |
| Kesin alarm | Sınav/ders hatırlatması tam saatinde gelsin diye |
| Ağ | Hava, vakit, kampüs, AI, reklam |
| Dosya erişimi | Kendi seçtiğin belgeleri açmak için |

GitHub sürümünde ek olarak "tüm dosyalara erişim" ve "APK kurma" izinleri vardır. Mağaza (Play) sürümünde bu iki izin **yoktur**.

### 5. Saklama süresi ve silme
Veriler sen silene kadar cihazda kalır. **Ayarlar → Verileri temizle** ile kitaplık, notlar ve kayıtlar silinir. Uygulamayı kaldırınca cihazdaki tüm veriler silinir (kasa dahil).

### 6. Hakların
- Verilerinin kopyasını alma: **Ayarlar → Yedek al**.
- Silme: **Ayarlar → Verileri temizle** veya uygulamayı kaldırma.
- Reklam iznini değiştirme: **Ayarlar → Reklam gizlilik ayarları**.
- AI onayını geri çekme: AI düğmesine basmamak yeterli; istek gönderilmez.

### 7. Çocuklar
Uygulama 13 yaş altı çocuklara yönelik değildir. Reklamlar "G" (herkes için uygun) sınıfıyla sınırlıdır.

### 8. Değişiklikler
Politika değişirse bu sayfa güncellenir ve "Son güncelleme" tarihi değişir.

---

## ENGLISH

### 1. Who is responsible
App: **UMAY PDF Okucu** (package `com.umay.pdfreader`).
Developer: UMAY / Cengiz Kılıç.
Contact: in-app **Settings → About**, or the developer e-mail on the store page.

### 2. Data that stays on your device
- Profile: name, university, department (optional).
- Library: the PDF/DOCX/PPTX files you pick, covers, reading progress, page notes.
- Courses: name, instructor, credits, grades, schedule, exam dates.
- Journal and chat history.
- Audio: recorded from the microphone **only when you press record**; stored on the device.
- **Private vault**: files are encrypted with AES-GCM; the key stays in Android Keystore. Vault content is **excluded from backup and device transfer**.

### 3. Data that leaves the device
- **Weather**: the city name is sent to MGM (mgm.gov.tr).
- **Prayer times**: the city name is sent to the times service.
- **Campus news**: the university site opens inside an in-app WebView.
- **AI**: only when you press the AI button, the **text** of the page you chose (or your question) is sent to the provider (Google Gemini or a provider you configure). The file itself is not uploaded. You confirm every request.
- **Ads**: Google AdMob receives the ad ID and device data. In the EU/UK a consent form (UMP) is shown; without consent, personalised ads are not requested.
- **Crash reports**: technical crash data may go to Firebase Crashlytics. It contains no documents, notes or vault data.
- **Update check**: app version and package name.

### 4. Permissions and why
Microphone (course audio, only on demand), notifications (class, exam, prayer, weather), exact alarm (reminders on time), network (weather, prayer, campus, AI, ads), file access (open the documents you choose).
The GitHub build also has "all files access" and "install APK"; the Play build does **not**.

### 5. Retention and deletion
Data stays until you delete it. **Settings → Clear data** removes the library, notes and recordings. Uninstalling removes all local data, including the vault.

### 6. Your rights
Export (**Settings → Backup**), delete (**Settings → Clear data** or uninstall), change ad consent (**Settings → Ad privacy settings**), and stop AI requests by not pressing the AI button.

### 7. Children
The app is not directed to children under 13. Ads are limited to the "G" content rating.

### 8. Changes
If this policy changes, this page is updated and the "Last update" date changes.
