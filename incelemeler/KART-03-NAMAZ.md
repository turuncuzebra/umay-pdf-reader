# KART 02 — NAMAZ (prayer/PrayerActivity)
Tarih: 2026-12-14 · Sürüm: 5.22 (github flavor)

## Kartta ne var
- Ana sayfa kartı: şehir, sıradaki vakit ve kalan süre, 5 vaktin saati.
- Ekran: "Sıradaki vakit" şeridi, ayar satırları (Vakit uyarıları, Şehir,
  Vakitten önce 20 dk, Vakit bitmeden 30 dk, Ses, Test uyarısı gönder),
  "Bugünün vakitleri" listesi, çevrimdışı hesap notu.

## Cihazda denenenler (19:08–19:11)
| Adım | Sonuç |
|---|---|
| Kart → ekran açıldı | ✔ `prayer.PrayerActivity`, başlık "Namaz vakitleri" |
| Vakitler doğru mu | ✔ 06:42 / 08:14 / 13:04 / 15:23 / 17:43 / 19:10 (İstanbul) |
| Şehir satırı → liste | ✔ 15 il listelendi (İstanbul … Denizli) |
| Ankara seçildi | ✔ Kart "Şehir: Ankara" oldu, vakitler yenilendi |
| İstanbul'a geri dönüldü | ✔ Kart "Şehir: İstanbul" |
| "Test uyarısı gönder" | ✔ Bildirim düştü: "Öğle namazına 20 dakika" (kanal: umay_prayer) |
| Kapanma / donma | ✔ Yok, FATAL hata yok |

## Bulgular
| # | Konu | Önem |
|---|---|---|
| N1 | Şehir listesi **15 il**. Türkiye'de 81 il var. Kalan 66 il eklenmeli | Orta |
| N2 | "Vakitten önce/bitmeden" yalnız hazır seçenekler (20/30 dk); serbest giriş yok | Düşük |
| N3 | Ses ayarı yalnız açık/kapalı; ses tonu seçimi yok | Düşük |
| N4 | Bildirim başlığındaki metinler kodun içinde sabit (5.8 kapsamı) | Düşük |

## Sonuç
Kart çalışıyor: vakitler doğru, şehir değişiyor, bildirim geliyor.
Tek gerçek eksik **N1 (81 il)**. Koordinat verisi gerektirdiği için tek tek
doğrulanarak eklenecek; yanlış koordinat vakitleri kaydırır.
