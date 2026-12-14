# KART 06 — KAMPÜS & GİZLİ KASA
Tarih: 2026-12-14 · Sürüm: 5.22 (github flavor)

## KAMPÜS DUYURULARI
### Cihazda denenenler (19:40–19:42)
| Adım | Sonuç |
|---|---|
| "Kampüs Duyuruları · 1 yeni" satırına dokun | ✔ `CampusActivity` açıldı |
| Liste | ✔ 14 Aralık duyuruları: Ulusal Staj Programı, Tiyatro Dersleri, Destek AFAD, Erasmus+… |
| "Yenile" | ✔ "İnternetten kontrol ediliyor..." durumu göründü |
| Duyuruya dokun | ✔ Duyuru, okul sitesinin sayfası olarak uygulama içinde açıldı (başlık, tarih, metin) |
| FATAL / donma | ✔ Yok |

### Bulgular
| # | Konu | Önem |
|---|---|---|
| C1 | Duyuru sayfası uygulama içi WebView; dış bağlantılar tarayıcıya gidiyor (4.1 kilidi) | Bilgi |
| C2 | "1 yeni" rozeti ana sayfada kalıyor; okundu işareti yok | Düşük |

## GİZLİ KASA
### Cihazda denenenler (19:42–19:43)
| Adım | Sonuç |
|---|---|
| "Kasayı Aç" | ✔ `vault.SecureVaultActivity` açıldı |
| PIN ekranı | ✔ "Kasa kilidini aç", 4 haneli alan, VAZGEÇ / TAMAM |
| PIN 1234 girildi | ✔ Kilit açıldı |
| Ekran görüntüsü | **Siyah** — beklenen davranış: `FLAG_SECURE` ekran görüntüsünü engelliyor |
| Kasa dosyaları | ✔ 5 şifreli dosya yerinde (`files/vault/*.enc`) |
| FATAL / donma | ✔ Yok |

### Bulgular
| # | Konu | Önem |
|---|---|---|
| V1 | `FLAG_SECURE` yüzünden ekran görüntüsü alınamıyor. Güvenlik için doğru; otomatik testte görsel doğrulama yapılamaz | Bilgi |
| V2 | Kasa içeriği bu turda tek tek açılmadı (görüntü alınamadığı için). Kullanıcı daha önce resim/belge açıldığını doğrulamıştı | Düşük |
| V3 | Yanlış PIN denemesi ve kilitlenme süresi bu turda denenmedi | Düşük |
