# Maktabati (مكتبتي)

A modern, fast, bilingual (Arabic & English) manga and manhwa reader for Android, built on top of the [Mihon](https://github.com/mihonapp/mihon) open-source reading engine.

## What's New in Maktabati

- **Maktabati Identity & Visual System**
  - Custom open-book & golden bookmark adaptive launcher icon (plus monochrome themed icon and splash mark).
  - Editorial emerald-teal & warm gold Material 3 theme (`MaktabatiColorScheme`) as the default light, dark, and AMOLED theme.
  - Balanced typography (`MaktabatiTypography`) with generous line heights tailored for both Latin and Arabic scripts.
  - App name localized as **Maktabati** (English) and **مكتبتي** (Arabic).
  - Release builds use `applicationId = app.mihon` to preserve in-place database, library, backup, and OAuth compatibility; **debug builds use `app.mihon.dev`**, so the debug APK can be installed side-by-side with official Mihon.
- **Redesigned Navigation & Home Hub**
  - Bottom navigation streamlined to **Home**, **Explore**, **Library**, **Updates**, and **More** (with Reading History accessible directly from Home and More, and existing shortcuts preserved).
  - New **Home Dashboard** driven purely by live SQLDelight/domain flows:
    - Continue reading cards with chapter progress bars and one-tap resume into the reader.
    - Recently updated library carousel.
    - Latest chapters feed with relative timestamps.
    - Recently added & recently read carousels.
    - Proper status bar and display cutout insets on `HomeTopBar`, and centered empty-state copy.
- **Library & Manga Details**
  - Reading progress indicators in Library comfortable grid, Library list, and Manga Details chapter header.
  - Stable Compose item keys across Library grids and list for smoother scrolling and recomposition.
- **Explore, Sources & Keiyoushi Extension Store**
  - Automatic, one-time first-launch registration of the official **Keiyoushi** extension store via its live protobuf endpoint:
    `https://github.com/keiyoushi/extensions/raw/repo/index.pb`
    *(Note: the older `https://raw.githubusercontent.com/keiyoushi/extensions/repo/index.min.json` and `repo.json` URLs now return HTTP 404.)*
  - Respects user-configured stores (no duplicates) and respects manual removal after initialization. Retries on the next launch if the first launch is offline.
  - Quick global search bar and horizontally scrollable live source status chips (active sources count, local source readiness, extension updates count) for narrow and RTL screens.
  - Shared bounded transient retry policy (`withTransientRetry`) with exponential backoff across source paging, remote manga/chapter updates, and reader page loading (`HttpPageLoader`), keeping strict `CancellationException` propagation.
  - Localized source-aware error messages for HTTP 403/404/429/5xx, timeouts, and SSL errors.
- **Automatic Chapter Updates**
  - Bounded `UpdateNotificationDeduplicator` prevents duplicate chapter notifications across worker retries and repeated runs.
  - Preserves WorkManager battery-not-low, Wi-Fi-only, charging, category filter, and configurable interval constraints.
- **Download Manager**
  - Reactive queue status bar showing live active, queued, and failed counts with RTL-safe horizontal insets and responsive wrapping.
  - One-tap **Retry failed** action that safely re-queues failed downloads and starts `DownloadWorker` so foreground service and queue FAB state remain synchronized.
- **Full Arabic & English Support**
  - Native RTL and LTR layout mirroring (`supportsRtl="true"`, `start`/`end` spacing).
  - All new Maktabati UI strings added in both `base/strings.xml` and `ar/strings.xml`.

## Downloading & Installing the Debug APK

Prebuilt APKs are uploaded automatically as GitHub Actions artifacts whenever changes are pushed to `maktabati-development` (or triggered manually via **Actions → Maktabati Free APK Build → Run workflow**):

- **`Maktabati-arm64-v8a-debug-<sha>`** — recommended for modern 64-bit Android phones (smaller download).
- **`Maktabati-universal-debug-<sha>`** — works on all CPU architectures (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`).

To install on Android (8.0 / API 26 or newer):
1. Download the artifact zip from the GitHub Actions run and extract the `.apk` file.
2. Open the `.apk` on your phone and allow installation from your browser or file manager if prompted.
3. Because the debug package ID is `app.mihon.dev`, it installs alongside official Mihon (`app.mihon`) without overwriting it.

## Free APK Builds (GitHub Actions)

No paid services or signing secrets are required. The workflow [`.github/workflows/maktabati-apk.yml`](.github/workflows/maktabati-apk.yml) runs on free `ubuntu-latest` GitHub-hosted runners and executes:

1. `./gradlew spotlessCheck`
2. `./gradlew verifySqlDelightMigration`
3. `./gradlew :core:common:testDebugUnitTest :domain:testDebugUnitTest :app:testDebugUnitTest`
4. `./gradlew :app:assembleDebug`

## Building Locally

Requirements:
- **JDK 21** (bytecode targets Java 17)
- **Android SDK** with Platform `37.2` and Build-Tools `36.0.0` (minSdk `26`, targetSdk `36`)

```bash
./gradlew spotlessCheck verifySqlDelightMigration
./gradlew :core:common:testDebugUnitTest :domain:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

Generated APKs appear under `app/build/outputs/apk/debug/`.

## Project Structure

- `:app` — UI, navigation, Home dashboard, reader engine, sources, extensions, downloads, updates, migrations
- `:domain` — Domain models, repository interfaces, interactors
- `:data` — SQLDelight database, migrations, repositories, `ExtensionStoreService`, `SourcePagingSource`
- `:core:common` — Shared utilities, preferences, coroutines, `SourceRetryPolicy`
- `:core:archive`, `:core-metadata`, `:core:metro`, `:core:navigation` — Archives, metadata, DI, Navigation 3
- `:i18n` — moko-resources localized strings (`base`, `ar`, and upstream locales)
- `:presentation-core`, `:presentation-widget` — Shared Compose UI and widgets
- `:source-api`, `:source-local` — Extension-compatible source API and local source
- `:icons:*`, `:telemetry`, `:baseline-profile` — Icons, telemetry stub, baseline profiles

## Development Status

See [PROGRESS.md](PROGRESS.md) for the handover audit, verification results, and environment limitations.

## Upstream Credits & License

Maktabati is a fork of [Mihon](https://github.com/mihonapp/mihon) and uses Mihon's open-source internal engine, licensed under the [Apache License 2.0](LICENSE). All original copyright notices and upstream licenses remain preserved.
