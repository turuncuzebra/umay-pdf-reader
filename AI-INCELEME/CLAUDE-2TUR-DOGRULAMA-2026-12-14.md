# Claude 2. Tur Raporu — Doğrulama (UMAY PDF Reader 5.22)

Tarih: 14 Aralık 2026 · Doğrulayan: Buffy (kod okuma + iki flavor derleme + cihaz testi)

Claude'un raporundaki her madde kodda ve APK içinde tek tek kontrol edildi.
Sonuç: **1 madde yanlış**, **6 madde doğru**, **3 madde belge hatası**.

## A. Doğrulanan maddeler

| No | Claude'un iddiası | Sonuç | Kanıt |
|---|---|---|---|
| B1 | `src/play/java` boş, `PersonalSeeds` yok, play derlenmez | **YANLIŞ** | `umay/src/play/java/com/umay/pdfreader/PersonalSeeds.kt` var. `assemblePlayDebug` geçti, 267/267 test. Claude'un zip'ine bu dosya girmemiş. |
| B2 | TV asset'leri play APK'sında | **DOĞRU** | play APK içinde `assets/channels.m3u`, `radios.m3u`, `intl.m3u`, `ps.m3u` ve `tubitak_2209a.pdf` (3 MB) duruyor. |
| B3 | Reklam test kimliğinde, UMP yok | **DOĞRU** | `AdMobManager.kt:43,45` test birimleri. Ana kodda `ConsentInformation` / `UserMessagingPlatform` yok. |
| B5 | `ReadService` için `specialUse` play'de kalkmıyor | **DOĞRU** | `AndroidManifest.xml:303` `mediaPlayback\|specialUse`; `play/AndroidManifest.xml` bunu değiştirmiyor. |
| B7 | Edge ses sınıfları play dex'inde | **DOĞRU (kısmi)** | Sınıflar ortak kodda; çalışma anında `TtsManager` play'de kapatıyor. Ayar satırı hâlâ görünüyor. |
| Y1 | `BUILTIN_API_KEY` derleme zamanında gömülüyor | **DOĞRU** | `umay/build.gradle.kts:53` + `AppPrefs.kt:303`. |
| Y5 | `SCHEDULE_EXACT_ALARM` beyanı | **DOĞRU** | Manifestte var; kod izinsiz durumda yedek yola düşüyor. |
| — | Belge "TV: 116 kanal" diyor | **DOĞRU (belge hatası)** | `channels.m3u` 279, `intl.m3u` 10, `ps.m3u` 13, `radios.m3u` 32 kayıt. |
| — | Belge "cleartext iki flavor'da kapalı" | **DOĞRU (belge hatası)** | Ana manifest `true`, yalnız `play` manifesti `false` yapıyor. |
| — | Belge "Crashlytics release'te açık" | **DOĞRU (belge hatası)** | `firebase_crashlytics_collection_enabled` = false. |

## B. Claude'un eksik gördüğü ama bizde olanlar

- `guncellemeler/`, `tools/`, `docs/kurulum/` projede var; zip'e konmadı (boyut).
- Gradle wrapper var (`gradle/wrapper/`).
- APK ve cihaz logu zip'e konmadı (bilinçli).

## C. Gerçekten açık olan işler (Claude ile aynı fikirdeyim)

1. TV kodunu ve kanal listelerini `github` source set'ine taşı (B2). Play APK'sı küçülür, hukuki risk düşer.
2. `specialUse` iznini play'de kaldır (B5).
3. AdMob gerçek kimlik + UMP onay akışı (B3).
4. Gizlilik politikası + Data Safety formu (B4).
5. Crashlytics'i aç (B6).
6. AI anahtarını istemciden çıkar, sunucu proxy + kota (Y1).
7. `.m3u` ve `tubitak_2209a.pdf` dosyalarını play'den çıkar (B2).
8. Edge ses ayar satırını play'de gizle (B7).
9. Dokümantasyondaki 3 yanlış bilgiyi düzelt (kanal sayısı, cleartext, Crashlytics).

## D. Claude'un yanıldığı nokta

**B1**: Play flavor zaten derleniyor. Bu turda `assemblePlayDebug` + `assembleGithubDebug` çalıştı, ikisi de başarılı, 267/267 test geçti.
