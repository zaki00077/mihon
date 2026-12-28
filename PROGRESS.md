# MAKTABATI — Development Progress

Fork of [mihonapp/mihon](https://github.com/mihonapp/mihon) transformed into **Maktabati** (مكتبتي), a modern manga & manhwa reader for Android.

- **Branch**: `maktabati-development` (`main` untouched)
- **Repository**: `https://github.com/zaki00077/mihon`
- **Architecture**: Kotlin, Jetpack Compose, Material 3 Expressive, Navigation 3, ViewModel + StateFlow, Metro DI, SQLDelight, OkHttp, Coil 3, moko-resources
- **Application ID**: `app.mihon` (`app.mihon.dev` for debug builds) — preserved intentionally so existing databases, libraries, backups, and OAuth redirect schemes remain compatible in-place; display branding is **Maktabati** / **مكتبتي**.

## Gradle Modules

| Module | Purpose |
| --- | --- |
| `:app` | Android app, UI, navigation, reader engine, sources, extensions, downloads, updates |
| `:baseline-profile` | Baseline profile generation for startup and scroll performance |
| `:core-metadata` | ComicInfo and metadata serialization |
| `:core:archive` | Archive reading/writing (ZIP/CBZ/RAR/7Z/TAR) |
| `:core:common` | Shared utilities, preferences, coroutines, i18n helpers, `SourceRetryPolicy` |
| `:core:metro` | Metro DI scope and qualifiers |
| `:core:navigation` | Navigation 3 routes and navigator helpers |
| `:data` | SQLDelight database, repositories, `SourcePagingSource`, chapter cache |
| `:domain` | Domain models, repository interfaces, interactors |
| `:i18n` | moko-resources localized strings (`base`, `ar`, and upstream locales) |
| `:icons:*` | Material Symbols & Simple Icons vector modules |
| `:presentation-core` | Shared Compose UI primitives, scaffolding, themes, pull-to-refresh |
| `:presentation-widget` | Home screen app widgets |
| `:source-api` | Extension-compatible source API (`HttpSource`, `SManga`, `SChapter`, `Page`) |
| `:source-local` | Local filesystem manga/archive source |
| `:telemetry` | Optional telemetry stub |

## Phase Checklist

- [x] **Step 1 — Analyze and Protect**
  - Inspected Gradle modules and Kotlin architecture
  - Created `maktabati-development` branch (original `main` untouched)
  - Installed Android SDK Platform `37.2` locally
  - Verified baseline `:app:assembleDebug` (`BUILD SUCCESSFUL` in 5m 45s)
- [x] **Step 2 — Maktabati Branding**
  - Custom open-book & golden bookmark adaptive launcher icon, monochrome icon, brand mark (`ic_maktabati.xml`), and splash icon (`ic_maktabati_splash.xml`)
  - Editorial emerald-teal & warm gold `MaktabatiColorScheme` set as `AppTheme.DEFAULT` (light, dark, AMOLED)
  - `MaktabatiTypography` tuned for both Latin and Arabic line heights
  - Localized `app_name`: **Maktabati** (EN) / **مكتبتي** (AR)
  - Updated `LogoHeader`, splash theme, debug/main brand colors, and notification icons
- [x] **Step 3 — Complete UI Redesign**
  - Bottom navigation updated to **Home**, **Explore**, **Library**, **Updates**, **More** (History kept wired in `entryProvider`, shortcuts, Home header, and More menu)
  - New **Home Dashboard** (`HomeDashboardViewModel`, `HomeDashboardScreen`, `HomeDashboardTab`) powered by live `GetLibraryManga`, `GetHistory`, and `GetUpdates` flows (Continue reading with progress bars & resume button, Recently updated, Latest chapters, Recently added, Recently read, clean empty state)
  - Reading progress indicators in Library comfortable grid, Library list, and Manga Details `ChapterHeader` (phone & tablet)
  - Preserved Mihon's reader engine (vertical webtoon, horizontal pager, RTL/LTR, chapter/page nav, position restoration, prefetching, WebGPU viewer)
- [x] **Step 4 — Source System Reliability**
  - Shared bounded transient retry (`mihon.core.common.net.withTransientRetry`) with exponential backoff across `SourcePagingSource`, `UpdateMangaFromRemote`, and `HttpPageLoader` (never retries `CancellationException`, 4xx except 429, or SSL errors)
  - Blank chapter URL guard in `UpdateMangaFromRemote`
  - Live Explore status chips (active sources count, local readiness, extension updates count) + quick global search bar
  - Source-aware localized error messages in `ExceptionFormatter` (`HTTP 403/404/429/5xx`, timeouts, SSL errors) shown via `formatWithSource(source?.name)` in `BrowseSourceScreen`
- [x] **Step 5 — Automatic Chapter Updates**
  - Added bounded `UpdateNotificationDeduplicator` in `LibraryUpdateNotifier` to prevent duplicate chapter notifications across worker retries/runs
  - Renamed error log output to `maktabati_update_errors.txt`
  - Preserved battery-not-low, Wi-Fi-only, charging, interval, and category inclusion/exclusion scheduling in `LibraryUpdateWorker`
- [x] **Step 6 — Download Manager**
  - Added `Downloader.retryFailed()`, `DownloadManager.retryFailedDownloads()`, and reactive `DownloadQueueCounts` combining individual `Download.statusFlow` updates
  - Added live queue status bar (`active • queued • failed`) and one-tap **Retry failed** action in `DownloadQueueScreen`
- [x] **Step 7 — Arabic and English Localization**
  - Added all new Maktabati strings in both `base/strings.xml` and `ar/strings.xml`
  - Verified 889/991 (89%) Arabic coverage, 0 missing core keys, and 0 placeholder mismatches
  - Native RTL/LTR layout mirroring (`supportsRtl="true"`, `start`/`end` spacing)
- [x] **Step 8 — Performance Optimizations**
  - Added stable `key = { it.libraryManga.id }` across `LibraryCompactGrid`, `LibraryComfortableGrid`, and `LibraryList`
  - Offloaded dashboard state derivation to `Dispatchers.Default` with `distinctUntilChanged`
  - Bounded transient retries with strict cancellation propagation in `HttpPageLoader`
- [x] **Step 9 — Testing & Verification**
  - Added unit tests:
    - `core/common/src/test/kotlin/mihon/core/common/net/SourceRetryPolicyTest.kt` (5 tests)
    - `app/src/test/java/eu/kanade/tachiyomi/data/library/UpdateNotificationDeduplicatorTest.kt` (4 tests)
    - `app/src/test/java/eu/kanade/tachiyomi/ui/home/HomeDashboardStateTest.kt` (3 tests)
  - Verification results (all passing):
    - `./gradlew spotlessCheck`: **PASSED**
    - `./gradlew verifySqlDelightMigration`: **PASSED** (prior run; no schema changes afterward)
    - `./gradlew :core:common:testDebugUnitTest :app:testDebugUnitTest`: **PASSED** (all existing + 12 new tests)
    - `./gradlew :app:lintDebug`: **PASSED** (0 findings in any file touched; 101 pre-existing upstream findings)
    - `./gradlew :app:assembleDebug -Pandroid.injected.build.abi=arm64-v8a`: **PASSED** (`app/build/intermediates/apk/debug/app-arm64-v8a-debug.apk`, 66 MB; 0 compiler warnings)
    - `aapt2 dump badging`: confirmed `package: name='app.mihon.dev'`, `application-label:'Maktabati'`, `application-label-ar:'مكتبتي'`
- [x] **Step 10 — Free GitHub Actions APK Build**
  - Added [`.github/workflows/maktabati-apk.yml`](.github/workflows/maktabati-apk.yml) using free `ubuntu-latest` runner, JDK 21, SDK `37.2`, unit tests, spotless, migration checks, and downloadable universal + `arm64-v8a` APK artifacts (no paid services or secrets required)
- [x] **Step 11 — Documentation & Git**
  - Updated `README.md` and `PROGRESS.md`
  - Commits stored on `maktabati-development` (`main` untouched)

## What Could Not Be Verified in This VM

- **On-device / emulator UI walkthrough**: No Android device or emulator is attached in this cloud VM. Please install the APK from GitHub Actions artifacts (or local build) and verify navigation, RTL Arabic rendering, dark/light/AMOLED themes, downloads, and automatic updates on a real device.
- **Live third-party extension sources**: No external extension APKs are installed in this VM. Source retry/error/deduplication/paging behavior was verified via unit tests; actual end-to-end reading from third-party extensions should be tested after installing your preferred extensions on-device.
- **Local Gradle mirror note**: `repo.maven.apache.org` returned HTTP 429 from this VM's egress IP, so local builds used `~/.gradle/init.d/maven-mirror.gradle.kts` pointing to Google's Maven Central mirror (not committed to the repo).
