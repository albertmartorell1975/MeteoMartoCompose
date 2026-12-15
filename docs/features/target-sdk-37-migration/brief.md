# Feature Brief: target-sdk-37-migration

## Goal & Expected User-Visible Behavior
The app compiles and targets Android 17 (API 37) cleanly with full edge-to-edge compliance, adaptive large-screen resizability (phone and tablet), valid TLS/Firebase connectivity, and green unit, Lint, and Roborazzi snapshot verification.

## Technical Context & Constraints
- First feature of the Pixel 7a / Android 17 wave so all subsequent features compile and validate under `compileSdk = 37` and `targetSdk = 37`.
- Current baseline: AGP `8.12.2`, Gradle `8.14.3`, JDK `21`, `compileSdk = 36`, `targetSdk = 35`, `robolectric = 4.14.1`.
- Toolchain compatibility note: official un-suppressed API 37.0 support begins at AGP `9.1.1` + Gradle `9.3.1` (recommended as a dedicated prior slice if upgrading AGP 9.x to avoid bundling breaking toolchain changes into this slice); staying on AGP `8.12.2` / Gradle `8.14.3` requires explicit `android.suppressUnsupportedCompileSdk=37`.
- `RoborazziPreviewTester` does not pin an SDK, so bumping `targetSdk = 37` requires upgrading Robolectric to `4.17+` for API 37 support and verifying all 60 Roborazzi PNGs plus CI `ubuntu-latest` compatibility.
- Follow `dependency-manager` catalog rules (`gradle/libs.versions.toml` + atomic Gradle sync).

## Key Verification Expectations
- `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`
- `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- `./gradlew assemblePreDebug --no-daemon`
- Live verification on `Medium_Phone_API_37.0` (Android 17) and large-screen/tablet resizability, edge-to-edge, TLS/Firebase connectivity, and Process Death resilience.
