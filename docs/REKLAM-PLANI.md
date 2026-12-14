# Reklam planı (v59)

Üç tür var. Abonelik varsa üçü de kapanır.

## 1. Banner — üst seviye ekranların altı
| Ekran | Banner |
|---|---|
| Ana sayfa | var |
| Dersler | var |
| Ayarlar | var |
| Okuyucu, sohbet, kasa, tarama, pomodoro, TV | **yok** |

Ekran başına tek banner. Alt menü/buton dibine yapıştırılmaz (kazara tıklama
riskini önlemek için). Kod: `AdsPolicy.bannerAllowed`, `AdsManager.attachBanner`.

## 2. Ödüllü video — kullanıcı kendi açar
| Ödül | Nerede | Kural |
|---|---|---|
| +3 AI hakkı | AI kotası dolunca | mevcut akış |
| **2 saat reklamsız** | Ayarlar → "2 saat reklamsız" | günde en çok 5 |

Süre bitince reklamlar kendiliğinden geri gelir; kullanıcı bilgilendirilir.
Kod: `AdsManager.offerAdFreeTwoHours`, `AppPrefs.adsFreeUntil`.

## 3. Geçiş reklamı — çok sıkı
- Yalnız **belge içe alma bittiğinde**.
- 5 dakika soğuma, oturumda en çok 1 kez.
- Sayfa geçişi, kitap açma, okuyucudan çıkış: yok.
- Kod: `AdsManager.afterHeavyTask`, `AdsPolicy.interstitialAllowed`.

## Abonelik
| Paket | Fiyat | Ne verir |
|---|---|---|
| Aylık | **39,90 TL** | Reklamsız, günde 60 AI hakkı |
| Yıllık | **199 TL** | Aynısı, 12 aylık fiyatın %58 altı |
| Ücretsiz | 0 | Günde 10 AI hakkı, reklamlı |

Ürün kimliği `umay_noads`, temel planlar `monthly` ve `yearly`.
Kod: `BillingManager`, `AppPrefs.isPro`.

## Ayar anahtarları (local.properties)
```
umay.admobBanner=ca-app-pub-.../...
umay.admobRewarded=ca-app-pub-.../...
umay.admobInterstitial=ca-app-pub-.../...
```
Boşsa Google test kimlikleri kullanılır ve reklam **bilerek kapalı** kalır.
