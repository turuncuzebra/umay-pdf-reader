# Play Console — Mağaza Kaydı Metinleri (kopyala-yapıştır)

Bu dosyadaki metinler Play Console formlarına doğrudan girilebilir.
Son güncelleme: 14 Aralık 2026, sürüm 5.22 (versionCode 39).

## 1. Uygulama adı (en fazla 30 karakter)

```
Umay PDF Okuyucu
```

Yedek: `Umay PDF Okuyucu ve Ders`

## 2. Kısa açıklama (en fazla 80 karakter)

```
PDF oku, ders raflarına ayır, TV-radyo dinle, sınav takvimini takip et.
```

## 3. Tam açıklama (en fazla 4000 karakter)

```
Umay PDF Okuyucu, üniversite öğrencileri için hazırlanmış hızlı bir PDF okuyucu ve ders çalışma yardımcısıdır. Ders notlarını tek yerde toplar, okurken ihtiyacın olan araçları aynı ekranda verir.

PDF OKUMA
• Büyük dosyalarda hızlı açılış ve akıcı sayfa geçişi
• Gece modu, sayfa sığdırma, çift sayfa görünümü
• Metin arama, yer imi ve son kaldığın sayfadan devam
• Okuma sırasında sesli okuma ve hız ayarı

DERS RAFLA
• Her ders için ayrı raf: kaynaklar dersin altında kalır
• Toplu içe aktarma: klasördeki tüm PDF'leri tek işlemde ekle
• Boş raflar gizlenir, kütüphane kalabalık görünmez
• Kartları gizle, sırala, raf sırasını değiştir

SINAV VE TAKVİM
• Sınav takvimi ve not takibi
• Ders programı, yaklaşan ödev ve teslim tarihleri
• Namaz vakti ve hava durumu kartları (İstanbul varsayılan)

TV VE RADYO
• Canlı TV kanalları ve radyo istasyonları
• Kayıt desteği (yalnız kendi içeriğin için kullan)

DİĞER
• Gizli Kasa: parmak izi veya PIN ile korunan özel alan
• Resimlerden PDF yapma, kamera ile belge tarama
• Proje ve yarışma duyuruları (TÜBİTAK BİDEB gibi açık kaynaklar)
• Reklamsız abonelik: aylık 39,90 TL veya yıllık 199 TL

GİZLİLİK
Dosyaların cihazında kalır. Okuduğun belgeler sunucuya yüklenmez.
Yapay zekâ yardımı kullanıldığında yalnızca sorduğun metin işlenir.
Gizlilik politikası: <GIZLILIK_URL>

Umay PDF Okuyucu, İstanbul Rumeli Üniversitesi öğrencileri için geliştirildi.
```

## 4. Kategori ve etiketler

- Kategori: **Kitaplar ve Referans**
- Etiketler: PDF okuyucu, ders notu, üniversite, belge tarayıcı
- İletişim e-postası: `cengizkilic1980@gmail.com`
- Web sitesi: (varsa) — yoksa boş bırak
- Gizlilik politikası URL: **zorunlu** (bkz. bölüm 9)

## 5. Reklam beyanı

- Uygulama reklam içeriyor: **Evet** (AdMob banner, geçiş ve ödüllü reklam)
- Uygulama içi satın alma: **Evet** (`umay_noads` aboneliği)

## 6. Uygulama erişimi

- Tüm işlevler kısıtlama olmadan kullanılabilir: **Evet**
- Giriş zorunlu değil. Gizli Kasa isteğe bağlı yerel PIN ile korunur.

## 7. İçerik derecelendirme anketi (IARC)

| Soru | Cevap |
|---|---|
| Şiddet | Hayır |
| Cinsellik / çıplaklık | Hayır |
| Küfür | Hayır |
| Uyuşturucu, alkol, tütün | Hayır |
| Kumar | Hayır |
| Korku / rahatsız edici içerik | Hayır |
| Kullanıcılar arası etkileşim | Hayır |
| Kullanıcı konumu paylaşımı | Hayır |
| Kişisel bilgi paylaşımı | Hayır |
| Dijital satın alma | Evet (abonelik) |
| Kullanıcı içeriği paylaşımı | Hayır (içerik cihazda kalır) |
| Reklam | Evet |

Beklenen sonuç: **Herkes (3+)** veya **12+**; reklam nedeniyle "reklam içerir" işareti.

## 8. Veri güvenliği formu

Toplanan veriler:

| Veri | Toplanıyor | Paylaşılıyor | Amaç | Not |
|---|---|---|---|---|
| Dosyalar ve belgeler | Hayır (cihazda kalır) | Hayır | — | Kütüphane yerel |
| E-posta adresi | Hayır | Hayır | — | Hesap yok |
| Uygulama içi arama geçmişi | Hayır | Hayır | — | Yerel |
| Uygulama etkileşimleri | Evet (anonim) | Evet (Google AdMob) | Reklam | Reklam kimliği |
| Kilitlenme günlükleri | Evet | Evet (Firebase Crashlytics, yalnız Play sürümü) | Hata ayıklama | Kişisel veri yok |
| Cihaz veya diğer kimlikler | Evet | Evet (AdMob) | Reklam | Reklam kimliği |

Ek sorular:
- Veriler aktarım sırasında şifreleniyor mu: **Evet**
- Kullanıcı verilerinin silinmesini isteyebilir mi: **Evet** (uygulamayı silmek yeterli, tüm veriler cihazda)

## 9. Zorunlu hazırlıklar

1. **Gizlilik politikası URL'si.** `assets/legal/gizlilik.html` dosyası var ama
   herkese açık adres gerekiyor. GitHub Pages veya benzeri bir yere yükle.
2. **Uygulama simgesi 512×512 PNG** (`umay/src/main/res/.../ic_launcher.xml` vektör;
   PNG'ye çevir).
3. **Öne çıkan görsel 1024×500 PNG** (reklam görseli, yazı içermemeli).
4. **Telefon ekran görüntüsü en az 2 adet** (16:9 veya 9:16, en az 320 px).
   Elimizde 16 görüntü var: `EKRAN-GORUNTULERI/`.
5. **Kısa açıklama ve tam açıklama** bu dosyada hazır.
6. **AAB**: `APK/umay-play-v5.22-39.aab` (imzalı, sürüm kodu 39).

## 10. Yükleme sırası

1. Play Console → Uygulama oluştur: ad, varsayılan dil Türkçe, uygulama, ücretsiz.
2. "Uygulama içeriği" bölümündeki tüm formları doldur (reklam, içerik derecelendirme,
   hedef kitle, veri güvenliği, gizlilik).
3. "Mağaza girişi" → metinleri yapıştır, görselleri yükle.
4. "Test ve yayınlama" → **Kapalı test** oluştur → AAB'yi yükle → test kullanıcı listesi ekle.
5. Üretim yayınına geçmeden önce en az 12 test kullanıcısı 14 gün kuralını kontrol et.


## 11. İngilizce mağaza girişi (en-US)

Uygulamada `values-en` var; mağaza metinleri de iki dilde hazır.

**Uygulama adı (30):**
```
Umay PDF Reader
```

**Kısa açıklama (80):**
```
Read PDFs, sort them into course shelves, watch TV, follow your exam calendar.
```

**Tam açıklama:**
```
Umay PDF Reader is a fast PDF reader and study helper built for university students. It keeps your course notes in one place and puts the tools you need on the same screen.

PDF READING
• Fast opening and smooth page turns on large files
• Night mode, fit to page, two-page view
• Text search, bookmarks, continue where you left off
• Read aloud with speed control

COURSE SHELVES
• A separate shelf for each course
• Bulk import: add every PDF in a folder in one step
• Empty shelves stay hidden, the library stays tidy
• Hide cards, sort them, change shelf order

EXAMS AND CALENDAR
• Exam calendar and grade tracking
• Class schedule, upcoming assignments and deadlines
• Prayer times and weather cards

TV AND RADIO
• Live TV channels and radio stations
• Recording support (for your own content only)

OTHER
• Private Vault: a space protected by fingerprint or PIN
• Make PDFs from images, scan documents with the camera
• Project and competition announcements
• Ad-free subscription: 39.90 TL per month or 199 TL per year

PRIVACY
Your files stay on your device. Documents you read are not uploaded. When you use the AI helper, only the text you ask about is processed.
Privacy policy: https://turuncuzebra.github.io/umay-pdf-reader/gizlilik.html
```

Not: İngilizce girişi Play Console'da "Mağaza girişleri → Çevirileri yönet →
Dil ekle → İngilizce (en-US)" ile açıp bu metinler yapıştırılır.


## 12. Anahtar kelimeli tam açıklamalar (Console'a girildi, taslak)

TR 1621 karakter, EN 1518 karakter. Console'da iki dilde de kaydedildi.

### TR
```
Umay PDF Okuyucu: üniversite öğrencileri için PDF okuyucu, ders notu arşivi ve sınav takvimi tek uygulamada.

PDF OKUYUCU
• Büyük PDF dosyalarını hızlı açar, sayfalar akıcı geçer
• Gece modu, sayfa sığdırma, çift sayfa görünümü
• Metin arama, yer imi, son kaldığın sayfadan devam
• Sesli okuma ve okuma hızı ayarı
• PDF birleştir, sayfa sil, resimden PDF yap
• Kamera ile belge tara, taranan belgeyi PDF olarak kaydet

DERS RAFI VE KÜTÜPHANE
• Her ders için ayrı raf: ders notu, slayt ve kitaplar dersin altında kalır
• Klasörden toplu içe aktarma: bir klasördeki tüm PDF'leri tek işlemde ekle
• Boş raflar gizlenir, kütüphane kalabalık görünmez
• Kart gizle, sırala, raf sırasını değiştir
• Favoriler rafı ve son okunanlar

SINAV TAKVİMİ VE DERS PROGRAMI
• Sınav takvimi, not takibi, ders programı
• Yaklaşan ödev ve teslim tarihleri
• Namaz vakti ve hava durumu kartları

CANLI TV VE RADYO
• Canlı TV kanalları ve radyo istasyonları
• Kanal listesi, kayıt desteği

DİĞER
• Gizli Kasa: parmak izi veya PIN ile korunan özel alan
• Proje ve yarışma duyuruları (TÜBİTAK BİDEB gibi açık kaynaklar)
• Yapay zekâ destekli soru sorma (günlük ücretsiz hak)
• Reklamsız abonelik: aylık 39,90 TL veya yıllık 199 TL

GİZLİLİK
Okuduğun belgeler cihazında kalır, sunucuya yüklenmez. Yapay zekâ kullanıldığında yalnızca sorduğun metin işlenir.
Gizlilik politikası: https://turuncuzebra.github.io/umay-pdf-reader/gizlilik.html

ANAHTAR KELİMELER: pdf okuyucu, pdf reader, pdf aç, ders notu, üniversite, sınav takvimi, ders programı, belge tarayıcı, pdf birleştir, gece modu, sesli okuma, canlı tv, radyo, ders rafı, not tut, yapay zeka
```

### EN
```
Umay PDF Reader: a PDF reader, course note library and exam calendar in one app for university students.

PDF READER
• Opens large PDF files fast, smooth page turns
• Night mode, fit to page, two-page view
• Text search, bookmarks, continue where you left off
• Read aloud with speed control
• Merge PDFs, delete pages, turn images into PDF
• Scan documents with the camera and save them as PDF

COURSE SHELVES AND LIBRARY
• A separate shelf for each course: notes, slides and books stay together
• Bulk import from a folder in one step
• Empty shelves stay hidden, the library stays tidy
• Hide cards, sort them, change shelf order
• Favorites shelf and recently read

EXAM CALENDAR AND SCHEDULE
• Exam calendar, grade tracking, class schedule
• Upcoming assignments and deadlines
• Prayer times and weather cards

LIVE TV AND RADIO
• Live TV channels and radio stations
• Channel list, recording support

OTHER
• Private Vault: a space protected by fingerprint or PIN
• Project and competition announcements
• AI question helper (free daily quota)
• Ad-free subscription: 39.90 TL per month or 199 TL per year

PRIVACY
Your documents stay on your device and are not uploaded. When you use the AI helper, only the text you ask about is processed.
Privacy policy: https://turuncuzebra.github.io/umay-pdf-reader/gizlilik.html

KEYWORDS: pdf reader, pdf viewer, open pdf, course notes, university, exam calendar, class schedule, document scanner, merge pdf, night mode, read aloud, live tv, radio, study shelf, ai helper
```
