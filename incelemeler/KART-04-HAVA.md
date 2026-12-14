# KART 03 — HAVA (weather/WeatherActivity)
Tarih: 2026-12-14 · Sürüm: 5.22 (github flavor)

## Kartta ne var
- Ana sayfa: "Hava · İstanbul", sıcaklık, durum, en düşük/en yüksek, kaynak + saat,
  varsa uyarı şeridi.
- Ekran: şehir satırı, "ŞİMDİ" bloğu (7°, Çok bulutlu, Nem %65, Rüzgar 5 km/sa,
  "MGM · 19:08 · Bakırköy"), 5 günlük tahmin, 3 uyarı anahtarı (Yağmur/Fırtına/Kar),
  "Yenile" düğmesi, veri kaynağı notu.

## Cihazda denenenler (19:22–19:26)
| Adım | Sonuç |
|---|---|
| Kart → ekran | ✔ `weather.WeatherActivity` |
| Yenile | ✔ Veri yenilendi, saat güncellendi |
| Şehir listesi | ✔ Açıldı (başlık "Şehir") |
| Yağmur uyarısı aç/kapa | ✔ AÇIK ↔ KAPALI değişiyor |
| Fırtına uyarısı aç/kapa | ✔ AÇIK ↔ KAPALI değişiyor |
| Kar uyarısı | ✔ AÇIK (dokunulmadı) |
| Test sonrası durum | ✔ Üçü de AÇIK'a geri alındı |
| FATAL / donma | ✔ Yok |

## Bulgular
| # | Konu | Önem |
|---|---|---|
| H1 | Veri kaynağı **MGM** (resmî olmayan kazıma). Plan maddesi 4.3 açık | Orta |
| H2 | Uyarı satırları, üstte uyarı şeridi çıkınca aşağı kayıyor. Kullanıcı için sorun değil; otomasyonda koordinat kayması yapıyor | Bilgi |
| H3 | Sayfanın en altındaki kaynak notu tam görünmüyor (yazı kesiliyor) | Düşük |
| H4 | Sıcaklık birimi ayarı yok (yalnız °C) | Düşük |

## Not
Test sırasında uyarı anahtarları bir ara kapalı kaldı; hepsi yeniden **AÇIK**
yapıldı ve doğrulandı.
