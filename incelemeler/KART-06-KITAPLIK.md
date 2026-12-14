# KART 05 — KİTAPLIK & RAFLAR
Tarih: 2026-12-14 · Sürüm: 5.22 (github flavor)

## Bölümde ne var
- "Kaldığın yerden devam / Baştan Başla", sayfa göstergesi (1 / 203), "Sesli okuma hazır".
- "Kütüphanem" arama alanı, sıralama düğmeleri **Alfabetik** / **En son eklenen**.
- Raflar: Sık Kullanılanlar (113), Dini kitaplar, BLG207 Ayrık Matematik,
  MAT203 Olasılık ve İstatistik… Her rafta kitap kartları ve "‹ ›" gezinme.

## Cihazda denenenler (19:37–19:41)
| Adım | Sonuç |
|---|---|
| Arama alanına "kuran" yaz | ✔ Liste süzüldü, eşleşen kitap kaldı |
| Aramayı temizle | ✔ Tüm raflar geri geldi |
| "Alfabetik" düğmesi | ✔ Seçim değişti, liste yenilendi |
| Raf kartına dokun | ✔ Kitap açıldı (`ReaderActivity`) |
| PDF okuma | ✔ Sayfa göründü, üstte dosya adı ve "1 / 12" sayacı |
| FATAL / donma | ✔ Yok |

## Bulgular
| # | Konu | Önem |
|---|---|---|
| K1 | Arama sırasında raf başlıkları kalıyor, boş raf "Bu raf boş" diyor. Beklenen davranış | Bilgi |
| K2 | Arama 220 ms gecikmeli (3.10 kısmi). Adaptör hâlâ yeniden kuruluyor | Düşük |
| K3 | "Kaldığın yerden devam" kartı ile kitap açma arasında sayfa konumu tutarlı | Bilgi |

## Not
Bu turda `uiautomator dump` birkaç kez launcher ağacını döndürdü; doğrulama
ekran görüntüsü ile yapıldı.
