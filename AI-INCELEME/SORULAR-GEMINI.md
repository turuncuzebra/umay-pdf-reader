# GEMINI İÇİN İNCELEME İSTEĞİ — UMAY PDF Reader 5.22

Bu paket, **UMAY PDF Reader** Android uygulamasının 14 Aralık 2026 tarihli
güncel kaynak kodunu ve dokümantasyonunu içerir.

## Pakette ne var
- `docs/MIMARI-BLUEPRINT.md` — mimari, klasör ağacı, tüm kartlar ve ekranlar
- `IS-PLANI-VE-INCELEMELER.md` — 93 maddelik iş planı (58 tamam)
- `incelemeler/` — kart kart cihaz test raporları (7 dosya)
- `umay/src/main/java` — Kotlin + Java kaynak
- `umay/src/main/res` — layout, string, drawable
- `umay/src/main/AndroidManifest.xml`, `umay/build.gradle.kts`
- `umay/src/test` — 267 birim test

## Senden istenen
1. **Kod kalitesi:** Tekrarlar, ölü kod, kullanılmayan kaynak (lint 174 uyarı),
   sabit metinler (159 `SetTextI18n`), erişilebilirlik.
2. **Hata avı:** Null/boş veri, JSON ayrıştırma, tarih hesabı, dosya yolu,
   şifreleme akışı (kasa), yedek geri yükleme.
3. **Test boşlukları:** Hangi kritik akışın testi yok? (kasa, kayıt, yedek,
   kitaplık yazma, bildirim)
4. **Kullanıcı deneyimi:** Ana sayfa kart sırası, 5 sekmeli alt menü önerisi,
   metin tutarlılığı.
5. **Yol haritası:** 4 haftalık, öncelikli ve ölçülebilir plan.

## Kurallar
- Kod değiştirme; **rapor** yaz.
- Her bulguda dosya + satır belirt.
- Türkçe yaz, kısa ve net ol.
- Emin olmadığın yeri "doğrulanmalı" diye işaretle.
