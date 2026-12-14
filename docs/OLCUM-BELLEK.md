# Bellek ölçümü — 14 Aralık 2026 (10.11)

Cihaz: Xiaomi (1280x2772), Android 13+, UMAY PDF Okucu 5.22 githubDebug.
Yöntem: `adb shell dumpsys meminfo com.umay.pdfreader` → `TOTAL PSS`.
Her senaryodan önce uygulama `force-stop` ile kapatıldı (TV senaryosu hariç).

| Senaryo | TOTAL PSS | Not |
|---|---|---|
| Ana sayfa, 50 sn boşta | **277 MB** | Başlangıç değeri |
| Ana sayfa, tüm kartlar kaydırıldı | **280 MB** | +3 MB |
| Ayarlar açık | **298 MB** | +21 MB (UMP + görünüm) |
| TV modülü açık (github) | **279 MB** | Değişmedi |
| TV'den ana sayfaya dönüş | **237 MB** | −40 MB (geri kazanıldı) |

Önceki ölçüm 466 MB idi. Fark kitaplık temizliğinden gelir (544 MB → 11 MB veri).

## Ana sayfa dağılımı (PSS, KB)

| Bölüm | PSS |
|---|---|
| Java Heap | 17.864 |
| Native Heap | 66.248 |
| Code | 67.272 |
| Graphics | 62.626 |
| Stack | 2.900 |
| Private Other | 24.584 |
| System | 37.178 |

## Yorum
- **Code 67 MB**: iki APK'da ortak; sınıf sayısı ve native kütüphanelerden (PDF motoru).
  10.12 sınıf bölme bu değeri düşürür.
- **Graphics 62 MB**: kart gradyanları ve gölgeler. Kart sayısı sabit olduğu için kabul edilebilir.
- **Ayarlar +21 MB**: UMP SDK'sı ilk açılışta yükleniyor (tahmin; kesin neden
  ölçülmedi). Reklam kimlikleri gelince tekrar ölçülmeli.
- **TV'den dönüş −40 MB**: TV kaynakları serbest bırakılıyor, sızıntı yok.

## Ölçülemeyen
- "Okuyucu 50 sayfa" senaryosu: kitaplık boşaltıldı (123 kitap silindi).
  Bir PDF yüklenince ölçülmeli.
