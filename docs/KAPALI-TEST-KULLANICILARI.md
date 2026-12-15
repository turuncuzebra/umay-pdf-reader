# Kapalı Test Kullanıcı Listesi (temiz hâli)

Kaynak: kullanıcının el yazısı listesi (fotoğraf), 15 satır.
Play kapalı testi için 14 geçerli e-posta çıktı (onaylandı).

## Onay bekleyen liste

| # | E-posta | Not |
|---|---|---|
| 1 | kavcartaha@gmail.com | net |
| 2 | aysedilmaccc@gmail.com | net |
| 3 | mid5t35l@gmail.com | el yazısı "midst35l" veya "mid5t35l" olabilir |
| 4 | ahmetreis1543@gmail.com | net |
| 5 | cukur.nisa@gmail.com | el yazısı "cvkur.nisa" da olabilir |
| 6 | nurtenkosekilic@gmail.com | el yazısı "nurtenköse kilic" |
| 7 | ahmethkilic53@gmail.com | net |
| 8 | egecem279@gmail.com | net |
| 9 | abdussamedgulcu66@gmail.com | el yazısı "guku"/"gulcu" olabilir |
| 10 | dilmacbilal175@gmail.com | net |
| 11 | uyarzafercan@gmail.com | net |
| 12 | aaysan.kilic@gmail.com | el yazısı "ayşan.kilic" olabilir |
| 13 | abdullahtopsakal@gmail.com | net |
| 14 | 77blueangel77@gmail.com | net |

## 11. satır (tamamlandı)

- **11 – 251205027@stu.rumeli.edu.tr**: kullanıcı tam adresi verdi, listeye eklendi.
  Toplam **14 e-posta** onaylandı.

## 15 Aralık 2026 — Play Console sonucu

- Play Console listesi **"Umay PDF Okuyucu - Kapalı Test"** adıyla oluşturuldu ve
  kanala seçildi.
- `mid5t35l@gmail.com` Play Console tarafından **geçersiz** sayıldı (CSV yüklemesinde
  hata verdi) ve listeden çıkarıldı. Kalan **14 geçerli e-posta** yeterli.
- Test bağlantısı: https://play.google.com/apps/testing/com.umay.pdfreader

## Notlar

- Play kapalı testi için **en az 12 kullanıcı** ve **14 gün kesintisiz kayıt** kuralı var.
  Elimizde 13 e-posta var; 11 net, 4 tanesi el yazısından dolayı şüpheli.
- Şüpheli adresler yanlış yazılırsa davet e-postası gitmez ve 12 kişi şartı zorlaşır.
  Bu yüzden bu 4 adresi kullanıcı doğrulamalı.
- Play Console'da kapalı test oluşturulunca bu liste **Test kullanıcıları** alanına
  virgülle tek satır olarak yapıştırılabilir.

## Play Console'a yapıştırılacak tek satır

```
kavcartaha@gmail.com, aysedilmaccc@gmail.com, mid5t35l@gmail.com, ahmetreis1543@gmail.com, cukur.nisa@gmail.com, nurtenkosekilic@gmail.com, ahmethkilic53@gmail.com, egecem279@gmail.com, abdussamedgulcu66@gmail.com, dilmacbilal175@gmail.com, 251205027@stu.rumeli.edu.tr, uyarzafercan@gmail.com, aaysan.kilic@gmail.com, abdullahtopsakal@gmail.com, 77blueangel77@gmail.com
```

Not: 15 adres var; kapalı test için en az 12 kişi gerekir, bu liste yeterli.


## 15 Aralık 2026 (akşam) — 19 kişilik güncel liste

Play Console'daki **"Umay PDF Okuyucu - Kapalı Test"** listesi artık **19 e-posta**
içerir:

- Önceki 14 geçerli e-posta (yukarıdaki liste; `mid5t35l@gmail.com` geçersiz olduğu
  için yok).
- UMAY Multi TV - Kapalı Test (Alpha) listesindeki 18 kişiyle karşılaştırıldı;
  PDF listesinde eksik olan **4 kişi** eklendi:
  - celeparda808@gmail.com
  - midst351@gmail.com (`mid5t35l@gmail.com` yerine doğru adres; Multi TV listesinde vardı)
  - muratinanci01@gmail.com
  - senellkerem@gmail.com
- Geliştirici hesabı eklendi: **cengizkilic1980@gmail.com** (test bağlantısını açmak için).

Toplam: **19 test kullanıcısı**. **UMAY Multi TV listesine dokunulmadı**;
Multi TV 18 kullanıcı ve inceleme durumu aynen kaldı.

## Masaüstü kaydı (15 Aralık 2026)

- 19 kişilik liste + notlar: `Desktop/Geliştirmeye çalıştığım mobile aplikasyonlar/test kullanıcı mail listesi.txt`.
- Bu adresler Play kapalı test kullanıcısıdır; AdMob test cihazı değildir. AdMob test cihazı cihaz reklam kimliği ile eklenir ve PDF Reader AdMob uygulaması henüz oluşturulmadığından AdMob test cihazı kaydı yoktur.

## Kapalı test bağlantısı neden "App not available" gösteriyor?

1. Bağlantıyı açan Google hesabı (ekran görüntüsünde Cengiz Kılıç) seçili test
   listesinde yoktu. Artık `cengizkilic1980@gmail.com` listede.
2. Kapalı test kanalı ve test kullanıcısı değişikliği Google incelemesinde.
   İnceleme **"İncelemede"** durumundan çıkınca bağlantı çalışır.
3. Bağlantı yalnız test listesindeki e-postayla oturum açmış hesaplarda açılır.
   Gizli pencerede veya doğru hesapla giriş yapın:
   https://play.google.com/apps/testing/com.umay.pdfreader
   "Test'e katıl" deyip uygulamayı Play'den indirin.
