# AnisV2.1.1 — Static project audit

Audit date: 2026-12-20  
Base branch: `main`  
Audit/fix branch: `audit/fix-api24-and-stale-adhan`

## Scope inspected

- Gradle settings, version catalog, wrapper and app module configuration
- Android manifest and app startup/navigation
- Prayer calculation, location persistence and alarm scheduling
- Quran asset parsing and repository
- Audio playback controller and download implementation
- Existing unit and Compose/Robolectric test inventory
- GitHub Actions APK workflow and latest run

This is a source-level review, not a claim of exhaustive device, security, accessibility or religious-content certification.

## Findings and changes

### Fixed — Java time APIs on the declared minimum Android versions

The app declares `minSdk = 24` and uses `java.time` across prayer scheduling and Hijri/calendar code. The app module did not enable core library desugaring or include its runtime library. Those APIs are not available natively on Android 7.0/7.1 (API 24/25).

Change: enabled core library desugaring and added `com.android.tools:desugar_jdk_libs:2.1.5` through the version catalog. Java 17 source/target compatibility is unchanged.

### Fixed — stale adhan alarms after clearing location

`AdhanScheduler.rescheduleAll()` previously returned immediately when saved coordinates were absent. Any alarms booked while a location existed could therefore remain scheduled.

Change: when coordinates are missing, cancel the complete bounded scheduling window (two days behind through two days ahead), across all prayer identifiers. Added a unit test for the cancellation date window.

## Confirmed project structure

- Single Android app module, Kotlin + Jetpack Compose.
- App ID defaults to `com.anis.app2`; min SDK 24, target SDK 36.
- Quran Uthmani text is bundled in assets; recitation is streamed and downloadable audio is managed separately.
- Prayer times are calculated locally from saved coordinates.
- Adhan uses AlarmManager, a receiver and a foreground media-playback service.
- Existing test suite includes prayer, Quran data, navigation, render/contrast, adhkar, downloads, playback and widget tests.
- CI workflow builds debug and unsigned release APKs and runs `:app:testDebugUnitTest`.

## Follow-up risks / recommendations

1. Exact-alarm scheduling falls back to inexact alarms when Android 12+ exact-alarm access is unavailable. This is a graceful fallback, but users should be told that delivery may be delayed and offered a clear settings path if exact timing is essential.
2. CI currently uses mutable action tags (`actions/checkout@v4`, `actions/setup-java@v4`, `actions/upload-artifact@v4`). A pin check confirmed all five direct action references use mutable tags. Consider pinning third-party actions to reviewed full commit SHAs and enabling dependency review.
3. Release APK is uploaded unsigned. A signed production artifact still requires a deliberate signing/release process; do not store signing credentials in source control.
4. UI tests are Robolectric-based. Add device/emulator smoke coverage for alarm delivery, notification permission, background playback, and API 24/25 runtime compatibility.
5. Review accessibility semantics and screen-reader labels for icon-only controls, and validate Arabic/English layouts on compact and large screens.

## Verification status

GitHub Actions run #27 on the unmodified `main` commit completed successfully: debug APK build, unsigned release build, artifact uploads, and `:app:testDebugUnitTest` all passed.

That run does not include the changes on this audit branch. The workflow currently triggers on pushes to `main` and manual dispatch, not pull requests, so this draft PR has no automatic validation run. The branch changes still need a fresh build and test run before merge.
