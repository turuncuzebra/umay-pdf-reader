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
