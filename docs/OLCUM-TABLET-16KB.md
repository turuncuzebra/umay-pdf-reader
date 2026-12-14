# Büyük ekran ve 16 KB sayfa testi (10.10)

Tarih: 14 Aralık 2026. UMAY PDF Okucu 5.22 playDebug + githubDebug.

## 16 KB sayfa boyutu
Android 15+ 16 KB sayfalı cihazlar için gerekenler kontrol edildi.

| Kontrol | Sonuç |
|---|---|
| `zipalign -c -P 16 -v 4` | **Doğrulama başarılı** |
| Paylaşılan kütüphane sıkıştırması | 4 `.so` dosyası da **Stored** (sıkıştırılmamış) |
| ELF `LOAD` hizası (`p_align`) | `libmlkit_google_ocr_pipeline.so` → **0x4000** |
| | `libtranslate_jni.so` → **0x4000** |
| ABI | `arm64-v8a`, `armeabi-v7a` (x86 yok) |

Sonuç: APK 16 KB sayfalı cihazlarda kurulabilir. Ek ayar gerekmez.

## Büyük ekran (tablet)
Cihazda `wm size 1600x2560` + `wm density 320` (= 800x1280 dp, sw800dp) ile
tablet düzeni zorlandı; iş sonunda `wm size reset` ve `wm density reset` yapıldı.

Görülenler:
- `values-sw600dp/dimens.xml` devreye girdi (sayfa kenarı 28dp, kart dolgusu 22dp,
  başlık 28sp). Yazılar büyüdü, taşma yok.
- Ana sayfa tek sütun. Kartlar tam genişlik. Sağ tarafta boşluk kalmıyor.
- Derslerim şeridi yatay kaydırılıyor; 800dp'de 6 ders kartı sığmıyor, kaydırma çalışıyor.
- FATAL/ANR **0**.

## Not
Tablet için iki sütunlu ızgara yok. Tek sütun kullanılabilir durumda; istenirse
`layout-sw600dp` ile 2 sütun eklenebilir. Bu bir tasarım tercihi, hata değil.
