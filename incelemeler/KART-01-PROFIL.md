# KART 01 — PROFİL (`ProfileActivity`)
Tarih: 2026-12-14 · Sürüm: 5.22 (debug, github flavor)

## Kartta ne var
- Ad, üniversite, bölüm, sınıf alanları
- Avatar (galeriden seçme, 512 px JPEG olarak `filesDir/profile/avatar.jpg`)
- Oturum durumu yazısı + e-posta/parola ile giriş-kayıt + Google (yerel işaret) + Çıkış
- "Kaydet" düğmesi → `AppPrefs.KEY_PROFILE` JSON

## Kod incelemesi
| # | Bulgu | Önem | Not |
|---|---|---|---|
| P1 | Kaydet düğmesindeki yazı sabit: `"Profil kaydedildi ✓"` | Düşük | 5.8 maddesi (metinler `strings.xml`'e taşınacak) |
| P2 | Ad alanı boşken de kaydediliyor | Orta | Ana sayfada boş isim görünür. En az 1 karakter kontrolü eklenmeli |
| P3 | Google girişi gerçek OAuth değil, yerel işaret | Bilinen sınır | Play Console istemcisi gerekir; rapora yazıldı |
| P4 | Parola en az 4 karakter | Düşük | `AuthStore` PBKDF2 kullanıyor; sınır bilinçli |
| P5 | Çıkış, `KEY_ONBOARDING_DONE=false` yapıp Onboarding'e dönüyor | Orta | Kullanıcı verisi (kitaplık, kasa) silinmiyor; sadece oturum |
| P6 | Avatar seçiminde kırpma yok, sadece ölçek | Düşük | Kabul edilebilir |
| P7 | `showAvatar()` başarısız olursa sessiz geçiyor | Düşük | Hata günlüğü yok |

## Cihaz testi (yapılacaklar)
1. Profil kartını aç → alanlar dolu mu, avatar görünüyor mu?
2. Ad/üniversite/bölüm/sınıf değiştir → Kaydet → ana sayfaya dön → isim güncellendi mi?
3. Galeriden resim seç → avatar değişti mi? Uygulamayı kapat-aç → avatar kalıcı mı?
4. Kayıt ol (ör. `a@b.com` / `1234`) → "giriş yapıldı" yazısı geldi mi?
5. Çıkış → onay → Onboarding açıldı mı? Sonra ana ekrana dönünce kitaplık duruyor mu?
6. Boş ad ile kaydet → ana sayfada ne görünüyor? (P2 doğrulaması)

## Cihaz testi sonucu (14 Ara 18:54)
- Profil kartına dokunuldu → `ProfileActivity` açıldı. ✔
- Alanlar dolu geldi: Cengiz Kılıç / İstanbul Rumeli Üniversitesinde / Yapay Zeka ve Makine Öğretimi / 2. Sınıf. ✔
- Avatar göründü (galeriden seçilmiş eski resim). ✔
- "Kaydet" düğmesine basıldı → uyarı gösterildi, ekran kapandı, ana sayfaya dönüldü. ✔
- Oturum yazısı: "Misafir moddasın — sosyal giriş yapmadın". Giriş alanları ekranın altında, kaydırınca görünüyor. ✔
- Kaza/hata (FATAL): yok. ✔

### Test sırasında görülen ek sorunlar
| # | Bulgu | Önem |
|---|---|---|
| P8 | Üniversite alanındaki metin "İstanbul Rumeli Üniversitesinde" (ek hatalı). Kullanıcı verisi; uygulama eklemiyor | Bilgi |
| P9 | TV uygulaması küçük pencere (PiP) açıkken profil ekranının üstünü kapatıyor. Uygulama hatası değil, Android PiP davranışı | Bilgi |

## Durum
Kod incelemesi + cihaz testi tamam. P2 (boş ad) ve P1 (sabit metin) düzeltmesi bekliyor.
