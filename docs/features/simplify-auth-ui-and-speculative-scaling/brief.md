# Feature Brief: simplify-auth-ui-and-speculative-scaling

## Goal & Expected User-Visible Behavior
Slice 3 of the approved 3-slice codebase simplification sequence: consolidate duplicated Auth form Compose layouts between `LoginScreen` and `SignUpScreen`, and remove the confirmed-unused speculative `fontScale` / `UserPreferences` / `FndDesignSystemViewModel` / `FndDensityProvider` + `androidx-datastore-preferences` stack so the app relies cleanly on native Android font scaling (`sp` + `LocalDensity`) with zero visual or behavioral regressions.

## Technical Context & Constraints
- **Owner Decision Confirmed (`2026-12-21`):** Remove the unwired `fontScale` / `UserPreferences` / `FndDesignSystemViewModel` / `FndDensityProvider` stack and `androidx-datastore-preferences` dependency (`UserPreferences.kt`, `UserPreferencesImpl.kt`, `FndDesignSystemViewModel.kt`, `FndDensityProvider.kt`, `bindUserPreferences` in `AppBindingModule.kt`, `fontScale` plumbing in `Navigation.kt`, `MeteoMartoComposeLayout.kt`, `DesignSystem.kt`, and `app/build.gradle.kts` / `gradle/libs.versions.toml`).
- Extract shared `internal fun AuthFormContent(...)` into `ui/screens/auth/AuthFormSupport.kt` and delegate from `LoginContent` (`LoginScreen.kt`) and `SignUpContent` (`SignUpScreen.kt`), preserving public signatures, `@Preview`s, and `MmTextField` error stability.
- Update durable project docs (`docs/design-system.md` & `docs/navigation-shell.md`) during Stage 4 consolidation to reflect removal of `FndDesignSystemViewModel` / `FndDensityProvider`.
- `UI Involved: yes` — verify `72/72` Roborazzi snapshots (`verifyRoborazziPreDebug`) and live emulator Level 4 probes (`Login`, `SignUp`, `CityForecast`, `Favorites`).

## Key Verification Expectations
- `node .agents/skills/workflow-validator/scripts/static-audit.mjs --base feature/simplify-auth-ui-and-speculative-scaling`
- `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`
- `./gradlew assemblePreDebug` and `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Live emulator Level 4 visual & Process Death verification.
