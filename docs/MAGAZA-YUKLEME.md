# Play Console'a ilk yükleme — adım adım

Hazır dosya: `Masaüstü/Umay PDF Reader İnceleme/umay-play-v5.22-39.aab` (38 MB, imzalı)
Anahtar: `umay/GUNCELLEME_ANAHTARLARI/umay-release.jks` · bilgi dosyası `ANAHTAR-BILGISI.txt`

> Anahtarı ve şifreyi kaybetme. Kaybedersen uygulamayı bir daha güncelleyemezsin.
> Play App Signing açıksa bu dosya "upload key" olur; kaybında Play'den sıfırlanabilir.

## 1. Hesap
1. https://play.google.com/console → geliştirici hesabı (tek seferlik 25 USD).
2. Kimlik doğrulama (bireysel hesap: kimlik + adres).
3. Hesap tamamlanmadan uygulama yüklenemez.

## 2. Uygulama oluştur
- Ad: **UMAY PDF Okucu**
- Dil: Türkçe · Uygulama türü: Uygulama · Ücretsiz
- Beyanlar: reklam **var**, uygulama içi satın alma **var**

## 3. İlk paket
- **Test ve yayınlama → Kapalı test → Yeni sürüm**
- `umay-play-v5.22-39.aab` dosyasını yükle (versionCode 39)
- Play App Signing: **kabul et** (Google anahtarı yönetir)

## 4. Mağaza kaydı (zorunlu)
- Kısa/uzun açıklama, uygulama simgesi 512x512, öne çıkan görsel 1024x500
- En az 2 telefon ekran görüntüsü
- Kategori: Eğitim

## 5. Zorunlu formlar
- **Gizlilik politikası URL'si**: `docs/GIZLILIK-POLITIKASI.md` içeriğini bir sayfaya koy
  (GitHub Pages uygun). Uygulama içi ekran hazır: Ayarlar → Gizlilik politikası.
- **Data Safety**: hesap yok; toplananlar → AI'a gönderilen metin, reklam kimliği,
  çökme kaydı, ses kaydı (yalnız kullanıcı basınca). Hepsi şifreli iletim.
- **İçerik derecelendirmesi**: anket doldur, 13+ beklenir.
- **Hedef kitle**: 13+ seç (çocuklara yönelik değil).
- **Reklam beyanı**: evet, AdMob.
- **Devlet uygulaması değil**, **finansal ürün değil**.

## 6. Abonelik ürünleri
Play Console → **Para kazanma → Ürünler → Abonelikler**
1. Abonelik kimliği: `umay_noads`
2. Temel plan 1: `monthly` · otomatik yenilenen · **39,90 TL**
3. Temel plan 2: `yearly` · otomatik yenilenen · **199 TL**
4. Her iki planı da **etkin** yap ve ülke olarak Türkiye ekle.
5. Ürünler yayına alındıktan sonra Ayarlar → Reklamsız sürüm fiyatları gösterir.

Kod bu kimliklerle hazır:
- `BillingManager.SUB_ID = "umay_noads"`
- planlar: `monthly`, `yearly`
- satın alma sonrası `acknowledge` otomatik; uygulama açılışında `restore` çalışır.

## 7. Test
- **Lisans test edicileri** ekle (Play Console → Ayarlar). Test hesabıyla satın alma ücretsiz.
- Kapalı test: bireysel hesapta **12 test kullanıcısı, 14 gün** şart.
- Test sürümünde fiyat görünmezse: uygulama Play'den kurulu olmalı, test hesabı ekli olmalı.

## 8. Yayın
Kapalı test → üretim. Üretimde ilk inceleme genelde 1-7 gün.
