# Maktabati (مكتبتي)

A modern, fast, bilingual (Arabic & English) manga and manhwa reader for Android, built on top of the [Mihon](https://github.com/mihonapp/mihon) open-source reading engine.

## What's New in Maktabati

- **Maktabati Identity & Visual System**
  - Custom open-book & golden bookmark adaptive launcher icon (plus monochrome themed icon and splash mark).
  - Editorial emerald-teal & warm gold Material 3 theme (`MaktabatiColorScheme`) as the default light, dark, and AMOLED theme.
  - Balanced typography (`MaktabatiTypography`) with generous line heights tailored for both Latin and Arabic scripts.
  - Preserves `applicationId = app.mihon` intentionally so existing databases, libraries, backups, and OAuth redirect schemes remain compatible in-place.
- **Redesigned Navigation & Home Hub**
  - Bottom navigation streamlined to **Home**, **Explore**, **Library**, **Updates**, and **More** (with Reading History accessible directly from Home and More, and existing shortcuts preserved).
  - New **Home Dashboard** driven purely by live SQLDelight/domain flows:
    - Continue reading cards with chapter progress bars and one-tap resume into the reader.
    - Recently updated library carousel.
    - Latest chapters feed with relative timestamps.
    - Recently added & recently read carousels.
- **Library & Manga Details**
  - Reading progress indicators in Library comfortable grid, Library list, and Manga Details chapter header.
  - Stable Compose item keys across Library grids and list for smoother scrolling and recomposition.
- **Explore & Source Reliability**
  - Quick global search bar and live source status chips (active sources count, local source readiness, extension updates count).
  - Shared bounded transient retry policy (`withTransientRetry`) with exponential backoff across source paging, remote manga/chapter updates, and reader page loading (`HttpPageLoader`), keeping strict `CancellationException` propagation.
  - Localized source-aware error messages for HTTP 403/404/429/5xx, timeouts, and SSL errors.
- **Automatic Chapter Updates**
  - Bounded `UpdateNotificationDeduplicator` prevents duplicate chapter notifications across worker retries and repeated runs.
  - Preserves WorkManager battery-not-low, Wi-Fi-only, charging, category filter, and configurable interval constraints.
- **Download Manager**
  - Reactive queue status bar showing live active, queued, and failed counts.
  - One-tap **Retry failed** action that safely resets failed downloads and restarts the download worker.
- **Full Arabic & English Support**
  - App name localized as **Maktabati** (English) and **مكتبتي** (Arabic).
  - Native RTL and LTR layout mirroring (`supportsRtl="true"`, `start`/`end` spacing).
  - All new Maktabati UI strings added in both `base/strings.xml` and `ar/strings.xml` (889/991 Arabic keys covered; 0 placeholder mismatches).

## Free APK Builds (GitHub Actions)

No paid services or signing secrets are required. The workflow [`.github/workflows/maktabati-apk.yml`](.github/workflows/maktabati-apk.yml) runs on free `ubuntu-latest` GitHub-hosted runners whenever changes are pushed to `maktabati-development` (or manually via **Actions → Run workflow**).

It runs:
1. `./gradlew spotlessCheck`
2. `./gradlew verifySqlDelightMigration`
3. `./gradlew :core:common:testDebugUnitTest :app:testDebugUnitTest`
4. `./gradlew :app:assembleDebug`

And uploads downloadable artifacts:
- `Maktabati-universal-debug-<sha>`
- `Maktabati-arm64-v8a-debug-<sha>`

## Building Locally

Requirements: JDK 21 and Android SDK with Platform `37.2` and Build-Tools `36.0.0`.

```bash
./gradlew spotlessCheck verifySqlDelightMigration
./gradlew :core:common:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

## Development Status

See [PROGRESS.md](PROGRESS.md) for module breakdown, verification results, and honest environment notes.

## Upstream Credits & License

Maktabati is a fork of [Mihon](https://github.com/mihonapp/mihon) and remains licensed under the [Apache License 2.0](LICENSE).
