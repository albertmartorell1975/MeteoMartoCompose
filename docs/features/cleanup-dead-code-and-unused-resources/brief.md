# Feature Brief: cleanup-dead-code-and-unused-resources

## Goal & Expected User-Visible Behavior
Slice 1 of the approved 3-slice codebase simplification sequence (split from `codebase-simplification-anti-overengineering`): execute a pure, behavior-preserving cleanup of dead legacy files, unused XML strings/colors/launcher mipmaps, unused `MmSnackbar` composable, dead extension helpers, and forbidden-zone KDoc bloat with zero DI, ViewModel, persistence, or visual behavior changes.

## Technical Context & Constraints
- Delete legacy Android Studio M3 theme package (`ui/theme/{Color,Theme,Type}.kt`, 0 callers).
- Delete dead helpers in `utils/Extensions.kt` (`Context.MeteoMartoApp`, `Double.fahrenheitToCelsius()`, `NavBackStackEntry.sharedViewModel`) and trim `previewAsyncImageCoil` tutorial KDoc to a concise comment.
- Remove 3 unused string keys in both `values/strings.xml` and `values-ca/strings.xml` (`weather_warnings_tab`, `location_rationale_action`, `train_again`), 7 unused template colors in `values/colors.xml` (preserving `splash_background`), and obsolete `ic_launcher` / `ic_launcher_round` drawable/mipmap assets (preserving `res/drawable/ic_launcher_foreground.xml` used by `NotificationServiceImpl`).
- Delete unused `MmSnackbar(...)` composable in `MmSnackbar.kt` (preserving `MmSnackbarHost`, `showMmSnackbar`, and `MmSnackbarPreview` with zero Roborazzi drift).
- Trim forbidden-zone KDoc (`private`, redundant `override`, test source, verbose tutorial) in `WorkScheduler.kt`, `AndroidAppLogger.kt`, `AndroidErrorMapper.kt`, `MeteoMartoComposeLayout.kt`, and `TestMeteoMartoApp.kt`.
- Preserve all `CONSTRAINTS.md` invariants and `72/72` Roborazzi snapshots.

## Key Verification Expectations
- `node .agents/skills/workflow-validator/scripts/static-audit.mjs --base feature/cleanup-dead-code-and-unused-resources`
- `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`
- `./gradlew assemblePreDebug` and `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
