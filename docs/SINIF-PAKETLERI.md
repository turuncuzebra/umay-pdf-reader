# Sınıf paketleri (10.12)

v58 öncesi: 98 sınıf `com.umay.pdfreader` kökünde duruyordu.
v58 sonrası: 59 sınıf iki alt pakete taşındı; kökte 39 sınıf kaldı.

## `com.umay.pdfreader.data` (33 sınıf)
Kalıcı veri ve dosya işleri.

- Kitaplık: `BookStore`, `Book`, `BookRepair`, `BookRetriever`, `BookmarkStore`,
  `LibraryDb`, `LocalDocumentIndexer`, `LocalCheckpointManager`, `DocReload`
- Ders/not: `CourseStore`, `CourseOrder`, `CourseShelfStore`, `CourseAudioStore`,
  `CourseVideoStore`, `GradeStore`, `PrepStore`, `StreakStore`, `ReadProgressStore`,
  `ReadProgressBits`, `AnalyticsStore`, `AuthStore`, `FavoritesStore`, `ColumnOrder`
- Yedek/aktarım: `BackupZip`, `CloudBackup`, `ExportManager`, `FolderImporter`,
  `DocumentConverter`, `Dedup`, `CacheKeeper`, `SyncScheduler`
- Akış: `CompetitionStore`, `CompetitionFeed`, `CampusFeed`

## `com.umay.pdfreader.core` (29 sınıf)
Ekransız yardımcılar.

- Metin: `TextUtil`, `TextPager`, `TextQuality`, `MarkdownLite`, `LineBoxes`,
  `PageRefParser`, `UniversalParser`
- Tarih/sayı: `DateMath`, `Academy`
- Ses: `AudioEnvelope`, `LampSound`, `LampToneBuilder`
- Tanı: `CrashLog`, `DiagnosticTestManager`, `PrepAudit`, `Updater`
- Arayüz yardımcısı: `EdgeToEdge`, `HomeCards`, `ThemeStudio`, `LangHelper`,
  `OpenWithDialog`, `ScheduleEditDialog`, `SeyirDefteri`, `ScanUpright`,
  `ArabicOcr`, `OfficePreview`, `DocsExport`, `FlashcardManager`, `PomodoroManager`

## Kökte kalan 39 sınıf (bilerek)
- Ekranlar (`*Activity`), servisler (`ReadService`, `MicRecordingService`,
  `ExamCountdownService`), işçiler (`CampusWorker`, `PrepWorker`, `CompetitionWorker`),
  `UmayApp`, `UmayWidgetProvider`
- XML'de tam adıyla geçen görünümler: `NeonCardLayout`, `MonthCalendarView`,
  `ProgressRingView`, `WaveformView` (`res/layout` değişmesin diye)
- Reklam: `AdMobManager`, `AdConsent`, `AdsPolicy`
- Çekirdek: `MainActivity`, `ApiClient`, `AppPrefs`, `HomeCards` dışındaki akış sınıfları

Taşıma kuralları:
- Manifest bileşenleri taşınmadı → dış niyetler, bildirimler, widget'lar bozulmadı.
- XML'de geçen görünümler taşınmadı → layout dosyaları değişmedi.
- Tüm dosyalara `import com.umay.pdfreader.*`, `core.*`, `data.*` eklendi;
  açık içe aktarmalar yeni yola çevrildi.
