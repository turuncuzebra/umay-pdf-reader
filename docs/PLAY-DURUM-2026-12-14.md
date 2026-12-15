# Play Console Durumu — 14 Aralık 2026

## Yapıldı (Play Console'da, hesap: Cengiz Kılıç)

- **Uygulama oluşturuldu:** Umay PDF Okuyucu, `com.umay.pdfreader`,
  varsayılan dil Türkçe, tür Uygulama, ücretsiz.
  Konsol kimliği: `4975099884292589302`
- **Reklam beyanı:** "Evet, uygulamam reklam içeriyor" — kaydedildi.
- **Oturum açma bilgileri:** "Kısıtlı bölüm yok" — kaydedildi.
- **Reklam Kimliği (AD_ID):** "Evet, kullanılıyor" — kaydedildi.
- **Hedef kitle:** yalnız "18 yaş ve üstü" — kaydedildi.
- **İçerik derecelendirmesi (IARC):** anket dolduruldu.
  Kategori "Diğer Tüm Uygulama Türleri", şiddet/cinsellik/küfür/kumar yok,
  dijital satın alma var, uygulama içi satın alma etiketi işaretli.
  Sonuç: ESRB **Herkes**, PEGI **3**, ClassInd **Tüm yaşlar**. Kaydedildi.

## Kalan işler

1. **Veri güvenliği formu.** Sayfa açıldı, "Evet, veri topluyor/paylaşıyor"
   işaretlendi; veri türleri bölümünde seçim yapılması gerekiyor:
   - Uygulama etkinliği → "Diğer uygulama içi işlemler" (AdMob)
   - Cihaz veya diğer kimlikler → reklam kimliği (AdMob)
   - Uygulama bilgileri ve performansı → "Kilitlenme günlükleri" (Crashlytics)
   Amaç: Reklam / Pazarlama ve Analiz. Aktarım sırasında şifreleme: Evet.
2. **Gizlilik politikası URL'si.** Zorunlu. Şu an yalnız yerel dosya var
   (`assets/legal/gizlilik.html`). Herkese açık bir adrese yüklenmeli
   (GitHub Pages gibi) ve forma girilmeli.
3. **Mağaza girişi metinleri.** Hazır: `docs/PLAY-MAGAZA-METINLERI.md`.
4. **Görseller.** Hazır: `chatgpt inceleme/PLAY-GORSELLER/`
   - `umay-ikon-512.png` (512×512)
   - `on-izleme-1024x500.png` (öne çıkan görsel)
   - `ekran-n1-1080x1920.png`, `ekran-m1-1080x1920.png`,
     `ekran-tv3-1080x1920.png` (telefon ekran görüntüleri)
5. **Diğer beyanlar:** Resmi kurum uygulamaları (Hayır), Finans (Hayır),
   Sağlık (Hayır), Tüccar durumu (Hayır — satıcı değil).
6. **AAB yükleme.** Dosya seçme penceresi tarayıcı otomasyonuyla
   doldurulamıyor; AAB'yi kullanıcı seçmeli:
   `UmayPdfReader/umay/build/outputs/bundle/playRelease/umay-play-release.aab`
   (kopya: `Umay PDF Reader İnceleme/umay-play-v5.22-39.aab`)
   Yer: Test edin ve yayınlayın → Kapalı test → Yeni sürüm oluştur.
7. **Kapalı test kullanıcıları.** En az 12 kişi, 14 gün kesintisiz kayıt
   koşulu var. Test kullanıcı listesi e-posta ile eklenir.
8. **Abonelik ürünleri.** `umay_noads` için `monthly` ve `yearly`
   ürünleri Para kazanma → Ürünler → Abonelikler altında tanımlanmalı.

## Sonraki tur

- Kullanıcı Veri güvenliği seçimlerini bitirir veya onay verirse devam edilir.
- Gizlilik URL'si yayına alınır.
- Mağaza girişi doldurulur, görseller yüklenir.
- AAB kapalı teste yüklenir.

## 15 Aralık 2026 güncellemesi

- **Gizlilik politikası yayında:** https://turuncuzebra.github.io/umay-pdf-reader/gizlilik.html
  (GitHub Pages, `docs/` klasörü, commit `b8c44ef`). Play Console'daki
  "Gizlilik politikası" beyanına girildi ve kaydedildi.
- **Veri güvenliği formu tamamlandı** ve kaydedildi.
- **Resmi kurum, finans, sağlık, tüccar durumu** beyanları tamamlandı.
- **Uygulama içeriği bölümünde bekleyen beyan kalmadı.**
- **Mağaza girişi metinleri** (ad, kısa açıklama, tam açıklama) taslak olarak kaydedildi.
- **Kalan:** görselleri yükleme, AAB yükleme, kapalı test kullanıcıları, abonelik ürünleri.

## 14 Aralık 2026 (akşam) — sürüm incelemeye gönderildi

- **Ön plan hizmeti beyanı kaydedildi:** "Medya oynatma" ve "Arka planda ses
  girişi" seçildi, iki video alanı da https://turuncuzebra.github.io/umay-pdf-reader/video/
  adresiyle dolduruldu. (Doğrudan .mp4 bağlantısı formu geçmiyordu; video artık
  bir HTML sayfasında gömülü.) Sayfa: `docs/video/index.html`.
- **Mağaza ayarları tamamlandı:** uygulama kategorisi **Eğitim**; iletişim
  bilgileri e-posta `cengizkilic1980@gmail.com`, web sitesi
  `turuncuzebra.github.io/umay-pdf-reader/gizlilik.html`.
- **Reklam Kimliği beyanı yeniden kaydedildi** (manifestte AD_ID izni var,
  cevap "Evet").
- **Sürümdeki hata sayısı 0.** v5.23 (41) kapalı test kanalında
  **"İncelemede"** durumuna gönderildi (178 ülke/bölge).
- **Sıradaki:** Google incelemesi bitince test bağlantısı
  https://play.google.com/apps/testing/com.umay.pdfreader çalışır;
  ardından `umay_noads` abonelik ürünleri (aylık 39,90 TL, yıllık 199 TL)
  tanımlanabilir.

## 15 Aralık 2026 — test bağlantısı ve mağaza adı düzeltmesi

- **Test bağlantısının çalışmama nedeni bulundu:** Kapalı test kanalında seçili
  test kullanıcı listesi eski **"UMAY Multi TV - Kapalı Test (Alpha)"** listesiydi
  (18 kişi). Arkadaşların e-postaları listede yoktu; bu yüzden test bağlantısı
  onlara kapalıydı.
- **Yeni liste oluşturuldu:** "Umay PDF Okuyucu - Kapalı Test" — 14 geçerli
  e-posta (CSV ile yüklendi). `mid5t35l@gmail.com` Play Console tarafından
  geçersiz sayıldı, listeden çıkarıldı. Kalan 14 kişi 12 kişilik şartı karşılıyor.
  Liste kanala seçildi, kaydedildi ve incelemeye gönderildi.
- **Mağaza adı düzeltildi:** Türkçe mağaza girişindeki uygulama adı yanlışlıkla
  **"İngilizce"** yazıyordu. **"Umay PDF Okuyucu"** olarak düzeltildi, kaydedildi
  ve test kullanıcısı değişikliğiyle birlikte incelemeye gönderildi.
- **Dil kontrolü:** Uygulamada 829 Türkçe ve 829 İngilizce metin var; eksik yok.
  İngilizce mağaza girişi (en-US) zaten dolu: "Umay PDF Reader".
- **Not:** Test bağlantısı inceleme bitince ve yalnızca test listesindeki
  e-postalarla giriş yapan hesaplarda açılır. Önce
  https://play.google.com/apps/testing/com.umay.pdfreader adresine girip
  "Test'e katıl" denmeli, sonra uygulama Play'den indirilmeli.


## 15 Aralık 2026 (akşam) — 19 test kullanıcısı ve tanıtım videosu

- **PDF test listesi 19 kişiye çıkarıldı:** "Umay PDF Okuyucu - Kapalı Test"
  listesine Multi TV'nin 18 kişilik listesinden eksik olan 4 kişi
  (`celeparda808@gmail.com`, `midst351@gmail.com`, `muratinanci01@gmail.com`,
  `senellkerem@gmail.com`) ve geliştirici hesabı (`cengizkilic1980@gmail.com`)
  eklendi. **Multi TV listesine (18 kişi) ve incelemesine dokunulmadı.**
- **Test bağlantısı:** "App not available" ekranının nedeni, açılan hesabın seçili
  test listesinde olmaması ve test kanalı değişikliğinin hâlâ Google incelemesinde
  olmasıydı. Değişiklik yeniden incelemeye gönderildi; durum "İncelemede".
  İnceleme bitince https://play.google.com/apps/testing/com.umay.pdfreader
  listesindeki hesaplarla açılır.
- **Detaylı tanıtım videosu hazırlandı:** `docs/video/umay-pdf-okuyucu-tanitim.mp4`
  (1080×2340 dikey, 30 fps, H.264, 2 dk 41 sn, sessiz; kapak:
  `docs/video/umay-pdf-okuyucu-tanitim-kapak.png`). Bölümler: Ana Ekran, Ders
  Rafları, Ders Programı, Sınavlar ve Notlar, PDF Okuyucu, Kitap İçi Sohbet,
  Araçlar, Tema ve Dil. Telefondaki gerçek uygulama ekran kaydıyla hazırlandı.
