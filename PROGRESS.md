# MAKTABATI — Development Progress

Fork of [mihonapp/mihon](https://github.com/mihonapp/mihon) transformed into **Maktabati** (مكتبتي), a modern manga & manhwa reader for Android.

- **Branch**: `maktabati-development` (`main` untouched at `f0c8cca`)
- **Repository**: `https://github.com/zaki00077/mihon`
- **Architecture**: Kotlin, Jetpack Compose, Material 3 Expressive, Navigation 3, ViewModel + StateFlow, Metro DI, SQLDelight, OkHttp, Coil 3, moko-resources
- **Application ID**: `app.mihon` (release, preserves database/backup/OAuth compatibility) / **`app.mihon.dev`** (debug, installs side-by-side with official Mihon)
- **Display Branding**: **Maktabati** (EN) / **مكتبتي** (AR)

## Handover Audit Fixes

Following handover at commit `20de657`, a full code and configuration audit identified and fixed:

1. **Missing Keiyoushi default extension store initialization**
   - Keiyoushi was not configured anywhere in the repository.
   - The legacy URL `https://raw.githubusercontent.com/keiyoushi/extensions/repo/index.min.json` (and `repo.json`) now return **HTTP 404**.
   - Verified via `gh api` and `curl` that the live official endpoint is `https://github.com/keiyoushi/extensions/raw/repo/index.pb` (HTTP 200, 136,855 bytes, gzipped protobuf decoded natively by `ExtensionStoreService`).
   - Added `DefaultExtensionStoreMigration` + `SourcePreferences.defaultExtensionStoreInitialized` to register Keiyoushi once on first launch, preserve user-configured stores, avoid duplicates, respect manual removal, retry on next launch if offline, and propagate cancellation.
   - Added 7 unit tests in `app/src/test/java/mihon/core/migration/DefaultExtensionStoreMigrationTest.kt`.
2. **`HomeTopBar` missing status bar & display cutout insets**
   - Added `WindowInsets.statusBars.union(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))` in `HomeDashboardScreen.kt` so the top bar does not draw under system bars or cutouts on edge-to-edge devices.
   - Added `TextAlign.Center` to `HomeEmptyState` title and subtitle for clean wrapping in both English and Arabic.
3. **`Downloader.retryFailed()` bypassing `DownloadWorker`**
   - Removed the direct `launchDownloaderJob()` call inside `Downloader.retryFailed()` so `DownloadManager.retryFailedDownloads()` properly starts `DownloadWorker`, keeping foreground service execution and the queue FAB state synchronized.
4. **Narrow-screen & Arabic RTL layout fixes**
   - `DownloadQueueScreen.kt`: preserved RTL-safe horizontal `contentPadding` (`LocalLayoutDirection`) and added `Modifier.weight(1f)` + `spacedBy(8.dp)` to the summary row so Arabic text doesn't crowd the **Retry failed** button.
   - `SourcesScreen.kt`: made the Explore status `AssistChip` row horizontally scrollable (`horizontalScroll(rememberScrollState())`).
5. **CI workflow & documentation**
   - Added `:domain:testDebugUnitTest` to `.github/workflows/maktabati-apk.yml`.
   - Updated `README.md` with Keiyoushi `index.pb` details, APK installation steps, debug coexistence, project structure, and upstream attribution.

## Gradle Modules

| Module | Purpose |
| --- | --- |
| `:app` | Android app, UI, navigation, reader engine, sources, extensions, downloads, updates, migrations |
| `:baseline-profile` | Baseline profile generation for startup and scroll performance |
| `:core-metadata` | ComicInfo and metadata serialization |
| `:core:archive` | Archive reading/writing (ZIP/CBZ/RAR/7Z/TAR) |
| `:core:common` | Shared utilities, preferences, coroutines, i18n helpers, `SourceRetryPolicy` |
| `:core:metro` | Metro DI scope and qualifiers |
| `:core:navigation` | Navigation 3 routes and navigator helpers |
| `:data` | SQLDelight database, repositories, `ExtensionStoreService`, `SourcePagingSource`, chapter cache |
| `:domain` | Domain models, repository interfaces, interactors |
| `:i18n` | moko-resources localized strings (`base`, `ar`, and upstream locales) |
| `:icons:*` | Material Symbols & Simple Icons vector modules |
| `:presentation-core` | Shared Compose UI primitives, scaffolding, themes, pull-to-refresh |
| `:presentation-widget` | Home screen app widgets |
| `:source-api` | Extension-compatible source API (`HttpSource`, `SManga`, `SChapter`, `Page`) |
| `:source-local` | Local filesystem manga/archive source |
| `:telemetry` | Optional telemetry stub |

## Verification Results

- **Static & Formatting Checks**:
  - `./gradlew spotlessCheck`: **PASSED**
  - `./gradlew verifySqlDelightMigration`: **PASSED**
  - `./gradlew :app:lintDebug`: **PASSED** (0 findings in any touched Maktabati file; 101 pre-existing upstream findings)
- **Unit Tests** (`170/170 PASSED`, 0 failures, 0 errors, 0 skipped):
  - `:core:common:testDebugUnitTest`: **31 passed** (includes `SourceRetryPolicyTest`)
  - `:domain:testDebugUnitTest`: **93 passed**
  - `:app:testDebugUnitTest`: **46 passed** (includes `DefaultExtensionStoreMigrationTest`, `HomeDashboardStateTest`, `UpdateNotificationDeduplicatorTest`, `BackupStreamTest`, `DownloadProviderTest`, `MigratorTest`)
- **APK Build & Verification** (`./gradlew :app:assembleDebug` — `BUILD SUCCESSFUL`):
  - `app/build/outputs/apk/debug/app-universal-debug.apk`: **126M** (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`)
  - `app/build/outputs/apk/debug/app-arm64-v8a-debug.apk`: **61M**
  - `app/build/outputs/apk/debug/app-armeabi-v7a-debug.apk`: **55M**
  - `app/build/outputs/apk/debug/app-x86_64-debug.apk`: **64M**
  - `app/build/outputs/apk/debug/app-x86-debug.apk`: **64M**
  - `aapt2 dump badging`: `package: name='app.mihon.dev'`, `versionCode='39'`, `versionName='0.21.3-55'`, `targetSdkVersion='36'`, `compileSdkVersion='37'`, `application-label:'Maktabati'`, `application-label-ar:'مكتبتي'`, `launchable-activity='eu.kanade.tachiyomi.ui.main.MainActivity'`
  - `apksigner verify`: **VALID** (`CN=Android Debug`, SHA-256 `b14d0693585362916dfd12c17eef490761da2bc9b22a41f7126c288c64264df1`)
- **Previous GitHub Actions Run (pre-handover commit `20de657`)**:
  - Run `52203633701` (`Maktabati Free APK Build`): **success** (artifacts `Maktabati-universal-debug-20de657fc9a7020e89370641bb606ef3b6587b15` and `Maktabati-arm64-v8a-debug-20de657fc9a7020e89370641bb606ef3b6587b15`)

## What Could Not Be Verified in This VM

- **On-device / emulator UI walkthrough (Level 3)**: No Android device or emulator is attached (`adb devices` returned empty). Real-device testing is required to confirm runtime launch, splash screen visuals, Home/Library/Explore/Reader/Downloads/Settings flows, Arabic RTL mirroring across every screen, dark/light/AMOLED themes, Keiyoushi extension discovery & install, and offline downloaded chapter reading.
- **Live third-party extension sources**: No external extension APKs are installed in this VM. Keiyoushi `index.pb` endpoint reachability and gzipped protobuf header (`1f 8b`) were verified directly; actual extension installation and chapter reading should be verified on-device.
- **Local Gradle mirror note**: `repo.maven.apache.org` returned HTTP 429 from this VM's egress IP, so local builds used `~/.gradle/init.d/maven-mirror.gradle.kts` pointing to Google's Maven Central mirror (not committed to the repo).
