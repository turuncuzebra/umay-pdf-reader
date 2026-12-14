# KART 04 — DERSLERİM (CourseDetailActivity / CoursesActivity)
Tarih: 2026-12-14 · Sürüm: 5.22 (github flavor)

## Kartta ne var
- Ana sayfa: "+ Ders", "Program", ders kartları (BLG205, BLG203, BLG207…),
  her kartta kaynak/ödev/sınav sayısı ve "Ödev: 4 gün" gibi uyarı.
- Ders ekranı: sekmeler **Raflar** ve **Sınavlar**, "Ders Kitapları / Slayt /
  Dokümanlar" grupları, dosya kartları, "Sınav Ekle" ve "Ders Düzenle".

## Cihazda denenenler (19:36–19:40)
| Adım | Sonuç |
|---|---|
| Ders kartına dokun | ✔ `CourseDetailActivity` açıldı |
| Sekmeler | ✔ Raflar ↔ Sınavlar geçişi çalışıyor |
| Dosya açma | ✔ `ReaderActivity` açıldı, PDF sayfası göründü (1/203) |
| Sınav takvimi | ✔ Takvim ve sınav listesi göründü |
| FATAL / donma | ✔ Yok |

## BULUNAN HATA (düzeltildi)
**Sınav geri sayımı yıl sınırını aşınca yanlış.**
- Ekranda: "Sıradaki sınav: Final · 4 Oca 2027 (**656 gün kaldı**)".
- Doğrusu: **21 gün**.
- Kök neden: `Academy.dayOrdinal()` formülü `yıl*1000 + yılınGünü` idi.
  2027*1000+4 − (2026*1000+348) = 656. Yıl sınırı hesaba katılmıyordu.
- Düzeltme: yerel gün numarası (`LocalDate.toEpochDay()`).
- Test: `AcademyDaysLeftTest` — 4 test (21 gün, aynı gün 0, dün −1, 386 gün).

## Açık noktalar
| # | Konu | Önem |
|---|---|---|
| D1 | "+ Ders" ve "Program" ekranları bu turda denenmedi | Düşük |
| D2 | Ses kaydı akışı (mikrofon) denenmedi; izin isteyeceği için ayrı tur | Orta |
