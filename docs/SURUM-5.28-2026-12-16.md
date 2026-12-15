# UMAY PDF Reader 5.28 (versionCode 46) — 16 Aralık 2026

## 1. Düzeltilenler

### 1.1 Kart / raf aralıkları (kalıcı kural)
- **Ana sayfa (`HomeCards.applySpacing`)**: Artık sabit kart ID listesi yok. `homeContent` içindeki başlık çubuğu dışındaki **tüm doğrudan çocuklar** 14dp üst boşluk alır. Taşıma, gizleme, gösterme, otomatik açılan kartlar ve ileride eklenecek kartlar bu kuralı bozamaz.
- **Tüm değiştirme yolları** (`applyVisibility`, `applyOrder`, taşıma düğmeleri, Gizle düğmesi, düzenleme listesi) işlemden sonra `applySpacing` çağırır.
- **Kitaplık rafları (`MainActivity.normalizeShelfSpacing`)**: Yerleşik raf blokları 12dp üst boşluk alır. Özel raflar `shelfDynamicWrap` içinde tek tek 12dp üst boşluk alır; kapsayıcının kendi boşluğu 0'dır (çift boşluk olmaz). Sıra değişince, arama sonucu boş raflar gizlenince veya raflar geri gelince kural yeniden uygulanır.
- **Kök neden**: "Cihaz Tarama & Dokümanlar" rafından sonra gelen özel ders rafları `item_dynamic_shelf` içinde boşluksuz ekleniyordu; `shelfDynamicWrap` üst boşluğu 0'dı. Ölçülen boşluk 0 px idi.
- **Doğrulama (telefon 5.28/46)**: Ana kart aralıkları 45 px (14dp). Kütüphanede tüm raf geçişleri 39 px (12dp). Hava Durumu kartı gizlenip yeniden gösterildi; aralıklar korundu, kart geri geldi. Arama sonrası raflar arası boşluk korundu.

### 1.2 Kitaplık araması
- Arama, raf/ders/görünürlük filtresinden **önce** uygulamaya yüklenmiş tüm kitaplar (`BookStore` kayıtları) üzerinde çalışır.
- Çok kelimeli arama: Türkçe normalize edilir, kelimelerin hepsi başlıkta geçmelidir (sıra serbest).
- Gizli kasadaki dosyalar güvenlik gereği ana kütüphane aramasında çıkmaz.
- **Doğrulama (telefon)**: `BLG205` → özel raf kitabı bulundu; `Hafta Java` → Cihaz Tarama & Dokümanlar kitabı bulundu.

## 2. Build ve test
- `:umay:testPlayDebugUnitTest`: **271/271 geçti** (0 hata, 0 atlanan).
- `:umay:assemblePlayDebug` ve `:umay:bundlePlayRelease`: başarılı.
- APK: `umay/build/outputs/apk/play/debug/umay-play-debug.apk` (78 MB).
- AAB: `umay/build/outputs/bundle/playRelease/umay-play-release.aab` (45 MB).
- Telefon `Z5R87DU8V4LBSOVG`: `adb install -r` ile 5.28/46 kuruldu; kullanıcı verileri ve kart sırası korundu.

## 3. Play durumu
- **5.27/45 incelemede.** Bu incelemeyi sıfırlamamak için 5.28 Play'e **yüklenmedi**.
- 5.28 AAB hazır; 5.27 incelemesi tamamlanınca Kapalı test - Alpha'ya yüklenebilir.
- 5.27 ile gönderilenler: 5.27 AAB, mağaza girişi (yeni ikon, kapak, 5 ekran görüntüsü, TR açıklama), veri güvenliği düzeltmeleri.

## 4. Boyut kontrolü (5.27/45)
- AAB dosya boyutu 45 MB; Play'in gösterdiği 29 MB **cihaza özel indirme boyutudur** (AAB ABI/dil/yoğunluk parçalarına bölünür). Eksik dosya değildir.
- AAB içinde 1527 girdi var: dex ~11 MB, tüm ABI'lar ~44 MB (arm64-v8a + armeabi-v7a), kılavuz PDF 8,5 MB ve OCR modelleri dahil. Önceki AAB'ler de 43–45 MB idi.

## 5. Masaüstü
- Android APK Windows'ta doğrudan çalışmaz (emülatör / Phone Link / desteklenen cihazlarda Google Play Games gerekir).
- Ayrı hafif PC sürümü: `UMAY PDF Reader Masaüstü apk/UmayPdfReader-PC` (Node.js + tarayıcı; PDF açma, arama, TXT→PDF, yazdırma). `PORT=8899 node server.js` ile test edildi: HTTP 200.
- Android 5.28'in tüm özelliklerini içermez.

## 6. Web sitesi
- En güncel kaynak: `Geliştirmeye çalıştığım mobile aplikasyonlar/turuncu-zebra-webos-v7` (git, son commit 6 Aralık 2026).
- Yerel olarak hazırlanan değişiklikler (henüz yayınlanmadı):
  - `umay-pdf/index.html`: 5.28 bilgileri, 5 yeni ekran görüntüsü, yatay altyazılı video, JSON-LD `SoftwareApplication`, yeni bölümler.
  - `umay-pdf/ekran/ekran-01..05-*.jpg`, `umay-pdf/video/tanitim-yatay.mp4` (9,4 MB), `tanitim-dikey.mp4` (4,5 MB), posterler.
  - `index.html`: UMAY PDF uygulama kartı güncellendi; dikey video önizlemesi eklendi; masaüstü platform bilgisi gerçek PC sürümüne çekildi.
  - `sitemap.xml`, `guncellemeler/index.html`, `deploy.sh` (video klasörü) güncellendi.
- Yayınlamak için `bash deploy.sh` çalıştırılmalı; bu oturumda canlıya yükleme yapılmadı.

## 7. Claude inceleme paketi
- Masaüstü: `UMAY-PDF-Reader-v5.28-2026-12-16-Claude-Inceleme.zip`.
- İçinde başlangıç rehberi, program özeti, kod haritası, bilinen tuzaklar, 5.28 değişiklik özeti/diff, seçilmiş kaynak dosyalar, belgeler, 5 ekran görüntüsü ve kod envanteri var. APK/AAB/video/PDF/keystore/parola yok.
