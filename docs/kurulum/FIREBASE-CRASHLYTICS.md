# Crashlytics'i açma (10.7)

Şu an gönderim **kapalı**. Sebep: `umay/google-services.json` sahte (project_number `000000000000`).
Bu dosya ile gönderim açılırsa Firebase istekleri hata verir.

## Adımlar
1. https://console.firebase.google.com adresinde proje oluştur (ör. `umay-pdf-reader`).
2. Android uygulaması ekle: paket adı `com.umay.pdfreader`.
3. `google-services.json` dosyasını indir ve `umay/google-services.json` üzerine yaz.
4. Kontrol: dosyada `project_number` artık `000000000000` olmamalı.
5. Derle:
   ```
   ./gradlew :umay:assemblePlayRelease -Pumay.crashlytics=true
   ```
6. Uygulamayı aç, bir test çökmesi üret (Ayarlar → Hata günlüğü → test) ve
   Firebase panelinde raporu gör.

## Notlar
- Anahtar yoksa `CRASHLYTICS_ENABLED=false` kalır, manifest `collection_enabled=false` olur.
- Hata kayıtları yine `CrashLog` ile cihazda tutulur (Ayarlar → Hata günlüğü).
- Release imzası `keystore.properties` olmadan derlenmez (kapı kuralı).
