# CLAUDE İÇİN İNCELEME İSTEĞİ — UMAY PDF Reader 5.22

Bu paket, **UMAY PDF Reader** Android uygulamasının 14 Aralık 2026 tarihli
güncel kaynak kodunu ve dokümantasyonunu içerir.

## Pakette ne var
- `docs/MIMARI-BLUEPRINT.md` — mimari, klasör ağacı, tüm kartlar ve ekranlar
- `IS-PLANI-VE-INCELEMELER.md` — 93 maddelik iş planı (58 tamam)
- `incelemeler/` — kart kart cihaz test raporları (7 dosya)
- `umay/src/main/java` — Kotlin + Java kaynak (131 Kotlin, 58 Java)
- `umay/src/main/res` — layout, string, drawable
- `umay/src/main/AndroidManifest.xml`, `umay/build.gradle.kts`, kök Gradle dosyaları
- `umay/src/test` — 267 birim test

## Senden istenen
1. **Mimari değerlendirme:** Katmanlar, sorumluluk dağılımı, `MainActivity`
   (2678 satır) gibi büyük sınıflar, paket bölme planı (5.5) doğru mu?
2. **Kritik hata taraması:** Veri kaybı, kasa bozulması, yedek/geri yükleme,
   izinler, arka plan servisleri, Android 14/15/16 davranışları.
3. **Performans:** PSS 474 MB. TV portu (ExoPlayer + 58 sınıf) sonrası yükseldi.
   Bellek sızıntısı olabilecek yerleri işaret et.
4. **Mağaza riski:** Play politikası açısından riskli izin/servis/reklam kullanımı.
5. **Öncelik listesi:** En değerli 10 iyileştirme, gerekçesiyle.

## Kurallar
- Kod değiştirme; **rapor** yaz.
- Her bulguda dosya + satır belirt.
- Türkçe yaz, kısa ve net ol.
- Emin olmadığın yeri "doğrulanmalı" diye işaretle.
