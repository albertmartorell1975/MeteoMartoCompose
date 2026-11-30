# Progress Log

## Current Verified State

- Repository root: `c:\Projectes\AI\MeteoMartoCompose` (temporary integration `base_branch`: `feature/MM-02-design-system`)
- Standard startup/verification gate: `@compiler` canonical check (`./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` with JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Current next ready feature: `auth-login-overhaul` (after `auth-splash-overhaul` PR merge) or independent `auth-signup-overhaul` / `city-forecast-state-and-palette`
- Current blocker: None (`auth-splash-overhaul` accepted and published for PR review targeting `feature/MM-02-design-system`).
- Last verified at: `2026-11-30` (`auth-splash-overhaul` PR #17 Review Round #2 independent re-validation Iteration 4 passed on JDK `21.0.11` & `emulator-5554` API `37`: `assemblePreDebug` `1m 17s`, `testPreDebugUnitTest lintPreDebug` `39s` with `0` lint warnings on `splash_background`/`values/themes.xml`/`values-v31/themes.xml`, uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks` `2m 24s` with `97/97` `:app`, `60/60` Roborazzi `unchanged`, `1/1`, `3/3`, `3/3`, live OS Light & OS Dark Mode Android 12+ starting-window captures verified `non_F8F9FA_samples=0` across `4,400` grid points with zero `@mipmap/meteo_marto` icon flash or dark flash and `0` logcat errors, `0` `.kt` changes)

## Session Log

### Session 001

- Date: `2026-11-20`
- Agent: 🟣 `[ORCHESTRATOR · harness-starter]`
- Goal: Initialize the Foundation v2.0.0 startup harness for the `MeteoMartoCompose` modernization backlog derived from `@build-brief`.
- Completed: Enriched `AGENTS.md` context routing; created `CONSTRAINTS.md`, `PROGRESS.md`, `feature_list.json` (12 session-sized modernization slices), `.github/workflows/gate.yml` (JDK 21 + `preDebug` canonical gate), and unified `docs/features/<feature-id>/{ui/screens,ui/resources,validator}/` directories while preserving legacy `docs/features/design_system/` (`MM-02`) and `docs/features/temperature_warning/` (`MM-01`).
- Verification run: Validated `feature_list.json` JSON syntax and DAG integrity (`0` cycles, all `depends_on` resolved), verified `AGENTS.md` budget (`< 120` lines / `< 6 KB`) and referenced paths check.
- Files or artifacts updated: `AGENTS.md`, `CONSTRAINTS.md`, `PROGRESS.md`, `feature_list.json`, `.github/workflows/gate.yml`, `docs/features/<feature-id>/{ui/screens,ui/resources,validator}/`.
- Next best step: Review/commit harness files, reconcile `develop` / `gh auth login` as needed, then run `@workflow-orchestrator` starting with `secrets-build-hygiene`.

### Session 002

- Date: `2026-11-20`
- Agent: 🔵 `[PLANNER · workflow-planner]`
- Goal: Produce the unified implementation specification for `secrets-build-hygiene` (Issue `#2`).
- Completed: Inspected Gradle build files, `flavors.gradle`, `.gitignore`, `.github/workflows/design-system-ci.yml`, `.github/workflows/gate.yml`, `ApiKeyInterceptor.kt`, `AppProvideModule.kt`, `CityRoomDataSource.kt`, and `CityMapper.kt`; verified `secrets-gradle-plugin` latest stable version (`2.0.1`); authored `docs/features/secrets-build-hygiene/spec.md` covering `secrets-gradle-plugin` + `local.defaults.properties` (`dependency-manager` Rule 12), JVM 21 alignment across `:domain`, `:usecases`, `:data`, and `:app`, and Design System CI/Dokka path fixes (`ui/designsystem/**`). Updated `feature_list.json` (`status: "in_progress"`).
- Verification run: Read-only repository inspection and JSON/spec structure review (no executable/build files modified).
- Files or artifacts updated: `docs/features/secrets-build-hygiene/spec.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review of `docs/features/secrets-build-hygiene/spec.md` (`require_review_after: "planner"`), then hand off to `workflow-implementer` in an isolated git worktree.

### Session 003

- Date: `2026-11-20`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Implement `secrets-build-hygiene` (Issue `#2`) in isolated worktree `.worktrees/impl-secrets-build-hygiene`.
- Completed: Aligned `:domain`, `:usecases`, and `:data` (`domain/build.gradle.kts`, `usecases/build.gradle.kts`, `data/build.gradle.kts`) to `JavaVersion.VERSION_21`, `jvmToolchain(21)`, and `JvmTarget.JVM_21`; added `secrets-gradle-plugin = "2.0.1"` in `gradle/libs.versions.toml` and registered it in root `build.gradle.kts`; created `local.defaults.properties` (`API_KEY_VALUE=DEFAULT_OPENWEATHER_API_KEY`); removed hardcoded `API_KEY_VALUE` from `pre` and `pro` in `flavors.gradle`; applied and configured `secrets` in `app/build.gradle.kts` (`local.properties`, `local.defaults.properties`, `ignoreList.add("sdk.*")`); updated `.github/workflows/design-system-ci.yml` (`push` and `pull_request` paths) and `app/build.gradle.kts` Dokka `isDesignSystemMode` regex to `ui/designsystem` (`0` new `@Test` methods).
- Verification run (JDK `21.0.11`):
  - `./gradlew :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL`).
  - `./gradlew assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL`); inspected `app/build/generated/source/buildConfig/pre/debug/com/martorell/albert/meteomartocompose/BuildConfig.java` (`API_KEY_VALUE = "DEFAULT_OPENWEATHER_API_KEY"`, `sdk.dir` omitted).
  - `./gradlew :app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon`: PASS (`BUILD SUCCESSFUL`).
  - `git grep -n "API_KEY_VALUE" flavors.gradle`: PASS (`0` matches).
  - `./gradlew assemblePreDebug testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache --no-daemon` and `./gradlew :app:lintPreDebug --no-daemon`: FAIL at `:app:generatePreDebugAndroidTestLintModel` (`Could not find androidx.compose.ui:ui-test-junit4:` in `:app:preDebugAndroidTestRuntimeClasspath`, pre-existing from commit `52268232`).
  - `./gradlew testPreDebugUnitTest`: FAIL (`120` tests completed, `77` failed — all `39/39` non-screenshot JVM tests passed; `64/64` `RoborazziPreviewParameterizedTests` and `13/17` legacy `*ScreenshotTest` failed due to pre-existing `roborazzi.test.*` flags in `app/build.gradle.kts` and snapshot diffs).
- Files or artifacts updated: `gradle/libs.versions.toml`, `build.gradle.kts`, `local.defaults.properties`, `flavors.gradle`, `app/build.gradle.kts`, `domain/build.gradle.kts`, `usecases/build.gradle.kts`, `data/build.gradle.kts`, `.github/workflows/design-system-ci.yml`, `feature_list.json` (`status: "blocked"`), `PROGRESS.md`.
- Next best step: Resolve the two pre-existing gate blockers (`androidTestImplementation(platform(libs.androidx.compose.bom))` for `lintPreDebug` and Roborazzi `testPreDebugUnitTest` snapshot/property config) before re-running the canonical gate and handing off to `workflow-validator`.

### Session 004

- Date: `2026-11-20`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Apply the amended `app/build.gradle.kts` gate fixes for `secrets-build-hygiene` (commit `8f132c2`) and pass the full `@compiler` verification suite.
- Completed: Restored `androidTestImplementation(platform(libs.androidx.compose.bom))` and `testImplementation(platform(libs.androidx.compose.bom))` in `app/build.gradle.kts`; removed hardcoded `roborazzi.test.record/compare/verify = "true"` from `testOptions.unitTests.all` while retaining `robolectric.pixelCopyRenderMode = "hardware"`; verified zero snapshot PNG modifications (`git status`). Updated `feature_list.json` (`status: "passing"`) and `PROGRESS.md`.
- Verification run (JDK `21.0.11`):
  - `./gradlew assemblePreDebug`: PASS (`BUILD SUCCESSFUL in 16s`; `BuildConfig.java` exposes `API_KEY_VALUE = "DEFAULT_OPENWEATHER_API_KEY"`, omits `sdk.dir`).
  - `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 37s`, configuration cache stored; `:app:testPreDebugUnitTest` `120/120` passed, `0` failed, `0` skipped; `:app:lintPreDebug` passed).
  - `./gradlew :domain:test :usecases:test :data:test :app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon`: PASS (`BUILD SUCCESSFUL in 21s`; `:usecases:test` `6/6` passed; Dokka generated `app/build/dokka/design-system`).
  - `git grep -n "API_KEY_VALUE" flavors.gradle`: PASS (`0` matches).
- Files or artifacts updated: `app/build.gradle.kts`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent validation by `workflow-validator` in an isolated worktree.

### Session 005

- Date: `2026-11-20`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete independent validation, consolidation, and PR publication for `secrets-build-hygiene` (Issue `#2`).
- Completed: Executed independent 4-level validation in `.worktrees/val-secrets-build-hygiene` (`workflow-validator` returned `accept` including `emulator-5554` cold launch verification; `0` `.kt` KDoc targets per `spec.md` §5); persisted `docs/features/secrets-build-hygiene/validator/validation-report.md`; updated `spec.md` (`[x]`, `accepted`), `CONSTRAINTS.md`, `README.md`, `feature_list.json` (`status: "accepted"`), and `PROGRESS.md`; consolidated with atomic Conventional Commits and published PR targeting `feature/MM-02-design-system`.
- Verification run: Independent validator re-ran `assemblePreDebug`, `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (cold + warm config cache), `:app:testPreDebugUnitTest --rerun-tasks` (`120/120`), `:domain:test :usecases:test :data:test` (`:usecases:test` `6/6`), `dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs`, `generateProDebugBuildConfig`, and live `emulator-5554` launch (`0` crashes).
- Files or artifacts updated: `docs/features/secrets-build-hygiene/spec.md`, `docs/features/secrets-build-hygiene/validator/validation-report.md`, `CONSTRAINTS.md`, `README.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review & merge of the `secrets-build-hygiene` PR into `feature/MM-02-design-system`, then start `domain-error-contract`.

### Session 006

- Date: `2026-11-20`
- Agent: 🔵 `[PLANNER · workflow-planner]`
- Goal: Produce the unified implementation specification for `pragmatic-testing-cleanup` (Issue `#4`).
- Completed: Audited `app/build.gradle.kts`, `usecases/build.gradle.kts`, `data/build.gradle.kts`, `gradle/libs.versions.toml`, `.github/workflows/design-system-ci.yml`, `MmPreview.kt`, all `ui/designsystem/components/*.kt` previews, all 81 snapshots under `app/src/test/snapshots/`, `ExampleInstrumentedTest.kt`, `TestMeteoMartoApp.kt`, `docs/testing_strategy_guide.md`, and all 10 existing unit test classes plus their underlying production classes/interfaces. Authored `docs/features/pragmatic-testing-cleanup/spec.md` with an exact before/after Closed Test Plan (`63` manual `@Test` + `81` PNGs -> `25` pure JVM `@Test` across `9` classes `<= 3`/class with `0` MockK & `0` Robolectric unit tests + `36` deterministic Design System Roborazzi PNGs). Updated `feature_list.json` (`pragmatic-testing-cleanup.status` -> `"in_progress"`).
- Verification run: Read-only repository inspection, JSON validity verification, and spec completeness review (no executable, build, or snapshot files modified).
- Files or artifacts updated: `docs/features/pragmatic-testing-cleanup/spec.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review of `docs/features/pragmatic-testing-cleanup/spec.md` (`require_review_after: "planner"`), then hand off to `workflow-implementer` in an isolated git worktree.

### Session 007

- Date: `2026-11-20`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Implement `pragmatic-testing-cleanup` (Issue `#4`) in isolated worktree `.worktrees/impl-pragmatic-testing-cleanup`.
- Completed:
  - Retired `app/src/androidTest/` (`ExampleInstrumentedTest.kt`), 7 legacy screen `*ScreenshotTest.kt` files, 17 screen PNGs, 28 obsolete Design System PNGs, `MarkCityAlertNotifiedUseCaseTest.kt`, and `TemperatureCheckWorkerTest.kt`.
  - Applied minimal production testability refactors: `FavoritesDetailViewModel.kt` (`savedStateHandle.get<String>(CITY_NAME_ARG).orEmpty()`), `CityWeatherViewModel.kt` (removed stray `Log.d`), and extracted pure Kotlin `TemperatureCheckCoordinator.kt` (rethrowing `CancellationException`) from `TemperatureCheckWorker.kt`.
  - Trimmed `MmPreview.kt` `@MmDevicePreview` to Phone + Tablet, consolidated `MmButton.kt` into `MmButtonStatesPreview` (`@MmPreview`), fixed `MmWeatherInfo.kt` Coil `.crossfade(enable = !LocalInspectionMode.current)`, regenerated & verified `36` deterministic Design System PNGs, and added `'app/src/test/snapshots/**'` to `.github/workflows/design-system-ci.yml`.
  - Created `MainDispatcherRule.kt` and manual in-memory `Fake*` classes (`FakeAuthSources.kt`, `FakeCityWeatherDependencies.kt`, `FakeUseCaseRepositories.kt`) and refactored all 9 retained unit test classes (`22` `:app` + `3` `:usecases` = `25` pure JVM `@Test`, strictly `<= 3`/class, `0` MockK, `0` Robolectric).
  - Removed unused `androidTestImplementation`, `mockk`, `androidx-work-testing`, `androidx-test-core`, and `androidx-junit` from `app/build.gradle.kts`, `usecases/build.gradle.kts`, `data/build.gradle.kts`, and `gradle/libs.versions.toml`.
  - Rewrote `docs/testing_strategy_guide.md` aligned with `testing-setup` v2.4.0 and `design-system-governance` §4.
- Verification run (JDK `21.0.11`):
  - `./gradlew assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 2m 57s`).
  - `./gradlew :app:recordRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 19s`).
  - `./gradlew :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 48s`, `36/36` PNGs verified, `0` diffs).
  - `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 9s`, configuration cache stored; `:app:testPreDebugUnitTest` `58/58` = `22` unit + `36` Roborazzi previews, `0` failed, `0` skipped; `:app:lintPreDebug` passed).
  - `./gradlew :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 23s`; `:usecases:test` `3/3` passed, `0` failed, `0` skipped).
  - Hygiene invariants: `0` `io.mockk` matches, `0` `RobolectricTestRunner` in `app/src/test/`, `0` `androidTestImplementation` lines, `0` files in `app/src/androidTest/`, `0` `*ScreenshotTest.kt` files, exact `36` PNGs under `app/src/test/snapshots/`.
- Files or artifacts updated: `app/build.gradle.kts`, `usecases/build.gradle.kts`, `data/build.gradle.kts`, `gradle/libs.versions.toml`, `.github/workflows/design-system-ci.yml`, `MmPreview.kt`, `MmButton.kt`, `MmWeatherInfo.kt`, `FavoritesDetailViewModel.kt`, `CityWeatherViewModel.kt`, `TemperatureCheckCoordinator.kt`, `TemperatureCheckWorker.kt`, `MainDispatcherRule.kt`, `FakeAuthSources.kt`, `FakeCityWeatherDependencies.kt`, `FakeUseCaseRepositories.kt`, 9 refactored `*Test.kt` files, `app/src/test/snapshots/` (`36` PNGs), `docs/testing_strategy_guide.md`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent 4-level validation by `workflow-validator` in an isolated git worktree.

### Session 008

- Date: `2026-11-20`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete independent validation, KDoc documentation, consolidation, and PR publication for `pragmatic-testing-cleanup` (Issue `#4`).
- Completed: Executed independent 4-level validation in `.worktrees/val-pragmatic-testing-cleanup` (`workflow-validator` returned `accept`, `25/25` tests audited as `KEEP`, `36/36` Roborazzi previews `0` diffs, `emulator-5554` cold launch `0` crashes); ran `workflow-documenter` (`flash`) in `.worktrees/doc-pragmatic-testing-cleanup` adding English KDoc to `TemperatureCheckCoordinator.kt` (`095c8ce`); persisted `validation-report.md`, updated `spec.md` (`[x]`, `accepted`), `CONSTRAINTS.md`, `feature_list.json` (`accepted`), and `PROGRESS.md`; consolidated with atomic layer commits and published PR targeting `feature/MM-02-design-system`.
- Verification run: Independent validator re-ran `assemblePreDebug`, `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`, `:app:verifyRoborazziPreDebug --no-daemon` (`58/58` = `22` unit + `36` Roborazzi), `:domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`:usecases:test` `3/3`), full hygiene `git grep` sweeps, and `emulator-5554` cold launch (`TotalTime: 3387ms`, `0` crashes); ran `./gradlew prepareKotlinBuildScriptModel --build-cache --no-daemon`.
- Files or artifacts updated: `TemperatureCheckCoordinator.kt`, `docs/features/pragmatic-testing-cleanup/spec.md`, `docs/features/pragmatic-testing-cleanup/validator/validation-report.md`, `CONSTRAINTS.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review & merge of the `pragmatic-testing-cleanup` PR into `feature/MM-02-design-system` (verify both `Quality Gate` and `Design System CI` are green), then start `domain-error-contract`.

### Session 009

- Date: `2026-11-21`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Apply PR #5 Review Round #1 (`review-fix`) fixes for `pragmatic-testing-cleanup` (Issue `#4`) in isolated worktree `.worktrees/impl-pragmatic-testing-cleanup`.
- Completed:
  - **Finding 1 (`AppLogger` abstraction & `"TempAlert"` logging)**: Created `AppLogger.kt` (`d`, `e`) and `AndroidAppLogger.kt` (`@Inject constructor()` delegating to `android.util.Log.d` / `Log.e`) under `app/src/main/java/com/martorell/albert/meteomartocompose/utils/` (zero KDoc, deferred to `workflow-documenter`); bound `AndroidAppLogger` -> `AppLogger` via `@Binds @Singleton` in `AppBindingModule.kt`; injected `AppLogger` into `CityWeatherViewModel` and restored `"TempAlert"` debug logging in `startMonitoring()`; added `FakeAppLogger` in `FakeCityWeatherDependencies.kt` and verified the `"TempAlert"` debug entry inside the existing `startMonitoring` `@Test` in `CityWeatherViewModelTest.kt` (`3` `@Test` methods preserved, `0` MockK, `0` Robolectric).
  - **Finding 2 (Cross-OS Roborazzi Anti-Aliasing Tolerance)**: Created `RoborazziPreviewTester.kt` under `app/src/test/java/com/martorell/albert/meteomartocompose/ui/designsystem/` delegating `ComposePreviewTester<AndroidPreviewJUnit4TestParameter>` to `AndroidComposePreviewTester` (`final` in Roborazzi `1.73.0`) with a custom `Capturer` applying `RoborazziOptions.CompareOptions(changeThreshold = 0.01f)`; wired `useScanOptionParametersInTester = true` and `testerQualifiedClassName` in `app/build.gradle.kts` without mutating any of the `36` snapshot PNGs.
- Verification run (JDK `21.0.11`):
  - `./gradlew assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 46s`).
  - `./gradlew :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 10s`, `36/36` Design System previews verified via `RoborazziPreviewTester`, `0` snapshot PNG changes).
  - `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 6s`, configuration cache entry stored; `:app:testPreDebugUnitTest` `58/58` = `22` pure JVM unit tests across 8 classes `<= 3`/class + `36` Roborazzi previews, `0` failed, `0` skipped; `:app:lintPreDebug` passed with `0` warnings on modified/new `.kt` files).
  - `./gradlew :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 20s`, `:usecases:test` `3/3` passed, `0` failed, `0` skipped).
  - Hygiene invariants: `0` `io.mockk`, `0` `RobolectricTestRunner` in `app/src/test/`, `0` `androidTestImplementation` in Gradle scripts, `0` snapshot PNG changes (`36` PNGs untouched), `0` KDoc on `AppLogger.kt` / `AndroidAppLogger.kt`.
- Files or artifacts updated: `AppLogger.kt`, `AndroidAppLogger.kt`, `AppBindingModule.kt`, `CityWeatherViewModel.kt`, `FakeCityWeatherDependencies.kt`, `CityWeatherViewModelTest.kt`, `RoborazziPreviewTester.kt`, `app/build.gradle.kts`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent re-validation by `workflow-validator` in an isolated git worktree, followed by KDoc documentation via `workflow-documenter` for `AppLogger.kt` and `AndroidAppLogger.kt`.

### Session 010

- Date: `2026-11-21`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete PR #5 Review Round #1 (`review-fix`) re-validation, KDoc documentation, incremental consolidation, and push for `pragmatic-testing-cleanup` (Issue `#4`).
- Completed: Executed independent re-validation in `.worktrees/val-pragmatic-testing-cleanup-r1` (`workflow-validator` returned `accept`, Iteration `2 — PR Review Round #1`, `spec.md` untouched); ran `workflow-documenter` (`flash`) in `.worktrees/doc-pragmatic-testing-cleanup-r1` adding English KDoc to `AppLogger.kt` and `AndroidAppLogger.kt` (`d8118ba`); updated `validation-report.md`, `feature_list.json` (`status: "accepted"`), and `PROGRESS.md`; consolidated Round #1 delta via atomic layer commits and pushed to `origin/feature/pragmatic-testing-cleanup`.
- Verification run: Independent validator re-ran `assemblePreDebug`, `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`, `:app:verifyRoborazziPreDebug --no-daemon` (`36/36` `unchanged`, `58/58` tests in `:app`), `:domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`:usecases:test` `3/3`); ran `./gradlew prepareKotlinBuildScriptModel --build-cache --no-daemon`.
- Files or artifacts updated: `AppLogger.kt`, `AndroidAppLogger.kt`, `AppBindingModule.kt`, `CityWeatherViewModel.kt`, `FakeCityWeatherDependencies.kt`, `CityWeatherViewModelTest.kt`, `RoborazziPreviewTester.kt`, `app/build.gradle.kts`, `docs/features/pragmatic-testing-cleanup/validator/validation-report.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Verify both `Quality Gate` and `Design System CI` turn green on PR #5, resolve review threads, and merge PR #5 into `feature/MM-02-design-system` before starting `domain-error-contract`.

### Session 011

- Date: `2026-11-21`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Apply PR #5 Review Round #2 (`review-fix`) fixes for `pragmatic-testing-cleanup` (Issue `#4`) in isolated worktree `.worktrees/impl-pragmatic-testing-cleanup`.
- Completed:
  - **Finding 1 (`AppLogger` explicit method names)**: Renamed `d(...)` -> `debug(...)` and `e(...)` -> `error(...)` in `AppLogger.kt`, `AndroidAppLogger.kt`, `CityWeatherViewModel.kt` (`appLogger.debug("TempAlert", ...)`), and `FakeAppLogger` (`FakeCityWeatherDependencies.kt`), leaving existing KDoc untouched for `workflow-documenter` and preserving `CityWeatherViewModelTest.kt` (`3` `@Test` methods asserting `"TempAlert"` in `appLogger.debugLogs`, `0` MockK, `0` Robolectric).
  - **Finding 2 (Eliminate live HTTP network race in `MmWeatherInfoPreview`)**: Updated `MmWeatherInfoPreview()` in `MmWeatherInfo.kt` to provide both `LocalInspectionMode provides true` and `LocalAsyncImagePreviewHandler provides previewAsyncImageCoil` inside `CompositionLocalProvider`, deterministically disabling crossfade and synchronously rendering Coil's green `previewAsyncImageCoil` placeholder with zero network requests; re-recorded cleanly so ONLY the `6` `MmWeatherInfoPreview` PNGs changed (`0` churn on the other `30` PNGs; `36` PNGs total) and visually confirmed the deterministic green placeholder in the recorded snapshots.
- Verification run (JDK `21.0.11`):
  - `./gradlew :app:recordRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 48s`; only the `6` `MmWeatherInfoPreview` PNGs modified; `30` non-`MmWeatherInfo` PNGs untouched).
  - `./gradlew :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 45s`; `results-summary.json`: `total: 36, recorded: 0, added: 0, changed: 0, unchanged: 36`).
  - `./gradlew assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 29s`).
  - `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 8s`, configuration cache entry stored; `:app:testPreDebugUnitTest` `58/58` = `22` pure JVM unit tests across 8 classes `<= 3`/class + `36` Roborazzi previews, `0` failed, `0` skipped; `:app:lintPreDebug` passed with `0` warnings on modified `.kt` files).
  - `./gradlew :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 19s`; `:usecases:test` `3/3` passed, `0` failed, `0` skipped).
  - Hygiene invariants: `0` `io.mockk` across `app/usecases/data/domain`, `0` `RobolectricTestRunner` in `app/src/test/`, exact `36` PNGs in `app/src/test/snapshots/`, `0` KDoc modifications in `AppLogger.kt` / `AndroidAppLogger.kt`.
- Files or artifacts updated: `AppLogger.kt`, `AndroidAppLogger.kt`, `CityWeatherViewModel.kt`, `FakeCityWeatherDependencies.kt`, `MmWeatherInfo.kt`, `app/src/test/snapshots/*MmWeatherInfo*` (`6` PNGs), `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent re-validation by `workflow-validator` in an isolated git worktree, followed by KDoc sync if needed via `workflow-documenter`.

### Session 012

- Date: `2026-11-23`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete PR #5 Review Round #2 (`review-fix`) re-validation, KDoc check, incremental consolidation, and push for `pragmatic-testing-cleanup` (Issue `#4`).
- Completed: Executed independent re-validation in `.worktrees/val-pragmatic-testing-cleanup-r2` (`workflow-validator` returned `accept`, Iteration `3 — PR Review Round #2`, `spec.md` untouched); ran `workflow-documenter` (`flash`) in `.worktrees/doc-pragmatic-testing-cleanup-r2` confirming English KDoc in `AppLogger.kt` and `AndroidAppLogger.kt` already accurately matches `debug` / `error` (no KDoc changes needed); updated `validation-report.md`, `feature_list.json` (`status: "accepted"`), and `PROGRESS.md`; consolidated Round #2 delta via atomic commits and pushed to `origin/feature/pragmatic-testing-cleanup`.
- Verification run: Independent validator re-ran `assemblePreDebug`, `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`, `:app:verifyRoborazziPreDebug --no-daemon` (`36/36` `unchanged`, `58/58` tests in `:app`), `:domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`:usecases:test` `3/3`), and visually verified updated `MmWeatherInfoPreview` PNGs render the deterministic green Coil placeholder.
- Files or artifacts updated: `AppLogger.kt`, `AndroidAppLogger.kt`, `CityWeatherViewModel.kt`, `FakeCityWeatherDependencies.kt`, `MmWeatherInfo.kt`, `app/src/test/snapshots/*MmWeatherInfo*` (`6` PNGs), `docs/features/pragmatic-testing-cleanup/validator/validation-report.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Verify both `Quality Gate` and `Design System CI` turn green on PR #5, resolve review threads, and merge PR #5 into `feature/MM-02-design-system` before starting `domain-error-contract`.

### Session 013

- Date: `2026-11-23`
- Agent: 🔵 `[PLANNER · workflow-planner]`
- Goal: Produce the unified implementation specification for `domain-error-contract` (Issue `#6`).
- Completed: Audited `:domain`, `:data`, `:usecases`, and `:app` Gradle build configs, `gradle/libs.versions.toml`, `CustomError.kt`, `CustomErrorFlow.kt`, all 7 `:data` repository/data-source interfaces, all 5 affected `:usecases`, `AccountServiceImpl`, `AuthErrorMapper`, `AuthRepositoryImpl`, `CityWeatherRepositoryImpl`, `CityRoomDataSource`, `LocationServerDataSourceImpl`, `FirebaseRemoteConfigDataSourceImpl`, `AppBindingModule`, `ErrorUiMappers.kt`, `strings.xml`, all 5 ViewModels/Screens, and all existing unit tests/fakes. Authored `docs/features/domain-error-contract/spec.md` specifying pure `:domain` `DomainError` + `Result<out T, out E : DomainError>` (eliminating `CustomError`, `CustomErrorFlow`, and unused Arrow `Either` while adding explicit `kotlinx-coroutines-core = "1.11.0"` to `:data` and `:usecases`), `CancellationException`-safe `safeCall`/`safeSyncCall`, injectable `ErrorMapper`/`AndroidErrorMapper`/`AuthErrorMapper`, UI-layer `UiText` + `DomainError.toUiText()`, and a Closed Test Plan of `6` new pure-JVM `@Test` methods across `3` classes (`<= 3`/class, `0` MockK, `0` Robolectric). Updated `feature_list.json` (`domain-error-contract.status` -> `"in_progress"`).
- Verification run: Read-only repository inspection, `git grep` audits (`CustomError`, `Either`, `arrow.`, `ResultResponse`), and JSON/spec structure verification (zero executable, build, or resource files modified).
- Files or artifacts updated: `docs/features/domain-error-contract/spec.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review of `docs/features/domain-error-contract/spec.md` (`require_review_after: "planner"`), then hand off to `workflow-implementer` in an isolated git worktree.

### Session 014

- Date: `2026-11-23`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Implement `domain-error-contract` (Issue `#6`) in isolated worktree `.worktrees/impl-domain-error-contract` (`wt/impl-domain-error-contract`).
- Completed:
  - **Dependencies**: Unified `kotlinx-coroutines = "1.11.0"` and added `kotlinx-coroutines-core` in `gradle/libs.versions.toml`, `data/build.gradle.kts`, and `usecases/build.gradle.kts`; removed unused `arrow` (`arrow-core`, `arrow-fx-coroutines`, `bundles.arrow`) from `gradle/libs.versions.toml`, `data/build.gradle.kts`, `usecases/build.gradle.kts`, and `app/build.gradle.kts`; enabled `isReturnDefaultValues = true` in `app/build.gradle.kts` `testOptions.unitTests` so pure JVM unit tests can construct Firebase/Android exceptions without Robolectric or MockK.
  - **`:domain`**: Created pure Kotlin `DomainError.kt` (`Network`, `Auth`, `Location`, `Local`, `Unknown`) and `Result.kt` (`Success`, `Error`, `map`, `onSuccess`, `onError`, `getOrNull`, `fold`) with zero external/Android imports.
  - **`:data`**: Deleted legacy `CustomError.kt` and `CustomErrorFlow.kt`; created `ErrorMapper.kt` and `ExceptionMapper.kt` (`toDomainError`, `safeCall`, `safeSyncCall` strictly rethrowing `CancellationException` and guarding against cause-chain cycles); migrated all 7 `:data` repository and data-source interfaces to `Result<..., DomainError>`.
  - **`:usecases`**: Migrated `LoadCityWeatherByCoordinatesUseCase`, `LoadCityWeatherByNameUseCase`, `CurrentLocationUseCase`, `LogInUseCase`, and `SignUpUseCase` to `Result<..., DomainError>`.
  - **`:app` Data, Framework, DI & Presentation**: Created `AndroidErrorMapper.kt` and registered `@Binds @Singleton` in `AppBindingModule.kt`; refactored `AuthErrorMapper.kt` (`@Inject constructor(private val errorMapper: ErrorMapper)` matching `FirebaseAuthWeakPasswordException` before `FirebaseAuthInvalidCredentialsException`); migrated `AccountServiceImpl`, `AuthRepositoryImpl`, `CityWeatherRepositoryImpl`, `CityRoomDataSource` (`Local.NotFound` on `null`), `LocationRepositoryImpl`, `LocationServerDataSourceImpl`, `FirebaseRemoteConfigDataSourceImpl`, and `RemoteConfigRepositoryImpl`; created `UiText.kt`, replaced `ErrorUiMappers.kt` with exhaustive `DomainError.toUiText()`, added localized error strings in `strings.xml` (removing `error_firebase`), and updated all 5 ViewModels (`Login`, `SignUp`, `CityWeather`, `Favorites`, `FavoritesDetail`) and 5 Screens.
  - **Pure JVM Tests (`6` new `@Test` total, `<= 3`/class, `0` MockK, `0` Robolectric)**: Created `ExceptionMapperTest.kt` (`3 @Test`), `AndroidAndAuthErrorMapperTest.kt` (`2 @Test`), and `ErrorUiMappersTest.kt` (`1 @Test`); mechanically migrated existing fakes and 5 unit test classes preserving exact `@Test` counts (`22` existing + `3` new `:app` + `3` new `:data` + `3` existing `:usecases`).
- Verification run (JDK `21.0.11`):
  - `./gradlew assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 16s`; full Hilt DI graph, resources, and APK verified; `0` compiler warnings on modified/new files).
  - `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 10s`, configuration cache entry stored; `:app:testPreDebugUnitTest` `61/61` = `25` pure JVM unit tests + `36` Roborazzi previews, `0` failed, `0` skipped; `:app:lintPreDebug` passed with `0` warnings on modified/new `.kt` files).
  - `./gradlew :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 43s`; `:data:test` `3/3`, `:usecases:test` `3/3`, `:domain:test` `NO-SOURCE`, `0` failed, `0` skipped).
  - `./gradlew :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 48s`; `results-summary.json`: `total: 36, recorded: 0, added: 0, changed: 0, unchanged: 36`; `0` PNG diffs).
  - Hygiene invariants: `0` `CustomError`, `0` `CustomErrorFlow`, `0` `ResultResponse`, `0` `customTryCatch`, `0` `customFlowTryCatch`, `0` `arrow.`, `0` `io.mockk` across `app/data/domain/usecases`; `0` `android.*` in `:domain`; `0` `RobolectricTestRunner` in `app/src/test/`; `0` KDoc comments on all 8 KDoc-deferred production files.
- Files or artifacts updated: `gradle/libs.versions.toml`, `data/build.gradle.kts`, `usecases/build.gradle.kts`, `app/build.gradle.kts`, `DomainError.kt`, `Result.kt`, `ErrorMapper.kt`, `ExceptionMapper.kt`, 7 `:data` interfaces, 5 `:usecases` classes, `AndroidErrorMapper.kt`, `AppBindingModule.kt`, `AuthErrorMapper.kt`, 8 `:app` data/framework implementations, `UiText.kt`, `ErrorUiMappers.kt`, `strings.xml`, 5 ViewModels, 5 Screens, 3 new test files, 3 updated fake files, 5 updated test files, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent 4-level validation by `workflow-validator` in an isolated git worktree, followed by KDoc authoring via `workflow-documenter`.

### Session 015

- Date: `2026-11-23`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete independent validation, KDoc documentation, consolidation, and PR publication for `domain-error-contract` (Issue `#6`).
- Completed: Executed independent 4-level validation in `.worktrees/val-domain-error-contract` (`workflow-validator` returned `accept`, all `6` new tests audited as `KEEP`, `emulator-5554` verified online -> offline `"Connectivity error"` -> retry recovery with `0` crashes); ran `workflow-documenter` (`flash`) in `.worktrees/doc-domain-error-contract` adding English KDoc to all 8 new/refactored public files (`68f7a34`); persisted `validation-report.md`, updated `spec.md` (`[x]`, `accepted`), `CONSTRAINTS.md`, `docs/ui_state_management_patterns.md`, `feature_list.json` (`accepted`), and `PROGRESS.md`; consolidated with atomic layer commits and published PR targeting `feature/MM-02-design-system`.
- Verification run: Independent validator re-ran `assemblePreDebug`, `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`61/61` `:app` = `25` pure JVM unit + `36` Roborazzi `unchanged`), `:domain:test :usecases:test :data:test --rerun-tasks` (`:data:test` `3/3`, `:usecases:test` `3/3`), `:app:verifyRoborazziPreDebug`, hygiene greps (`0` `CustomError`/`CustomErrorFlow`/`arrow.`/`io.mockk`), and `emulator-5554` runtime flow; ran `./gradlew prepareKotlinBuildScriptModel --build-cache --no-daemon`.
- Files or artifacts updated: 8 KDoc-enriched `.kt` files, `docs/features/domain-error-contract/spec.md`, `docs/features/domain-error-contract/validator/validation-report.md`, `CONSTRAINTS.md`, `docs/ui_state_management_patterns.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review & merge of the `domain-error-contract` PR into `feature/MM-02-design-system`, then start `weather-condition-room-migration`.

### Session 016

- Date: `2026-11-23`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Apply PR #7 Review Round #1 (`review-fix`) refinements for `domain-error-contract` (Issue `#6`) in isolated worktree `.worktrees/impl-domain-error-contract` (`wt/impl-domain-error-contract`).
- Completed:
  - **Finding 1 (Named HTTP status constants)**: Defined `HTTP_UNAUTHORIZED = 401` and `HTTP_FORBIDDEN = 403` in `data/.../util/ExceptionMapper.kt` (no KDoc added; deferred to `workflow-documenter`) and referenced them in both `ExceptionMapper.kt` and `app/.../data/error/AndroidErrorMapper.kt`.
  - **Finding 2 (Remove redundant `withContext(Dispatchers.IO)`)**: Removed redundant `withContext(Dispatchers.IO)` wrappers and unused `Dispatchers`/`withContext` imports across `CityRoomDataSource.kt` (`CityDao` methods are already `suspend`/`Flow` and `db.withTransaction` is main-safe).
  - **Finding 3 (Eliminate `@SuppressLint("MissingPermission")`)**: Removed `@SuppressLint("MissingPermission")` from `LocationServerDataSourceImpl.kt`, injected `@param:ApplicationContext private val context: Context`, and added an explicit Lint-recognized `ContextCompat.checkSelfPermission` guard for `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` returning `Result.Error(DomainError.Location.PermissionDenied)` before accessing `fusedLocationProviderManager.lastLocation`.
  - **Finding 4 (Unify `Result.fold` -> `when (result)`)**: Replaced all 4 `Result.fold(...)` call sites in `LoginViewModel.kt`, `SignUpViewModel.kt`, `CityWeatherViewModel.kt`, and `FavoritesDetailViewModel.kt` with exhaustive `when (result)` and removed unused `fold` imports while keeping `Result.fold` intact in `:domain/Result.kt`.
  - **Finding 5 (Remove unused string resource)**: Removed unused `<string name="city_forecast_error">` from `app/src/main/res/values/strings.xml` after confirming `0` remaining references.
- Verification run (JDK `21.0.11`):
  - `./gradlew assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 32s`, `0` compiler warnings on modified files).
  - `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 25s`, configuration cache entry stored; `:app:testPreDebugUnitTest` `61/61` = `25` pure JVM unit tests + `36` Roborazzi previews, `0` failed, `0` skipped; `:app:lintPreDebug` `0` `MissingPermission` or other warnings on `LocationServerDataSourceImpl.kt` or any modified file).
  - `./gradlew :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 23s`; `:data:test` `3/3`, `:usecases:test` `3/3`, `:domain:test` `NO-SOURCE`; `31` total pure JVM unit tests).
  - `./gradlew :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 49s`; `results-summary.json`: `total: 36, recorded: 0, added: 0, changed: 0, unchanged: 36`; `0` PNG diffs).
- Files or artifacts updated: `ExceptionMapper.kt`, `AndroidErrorMapper.kt`, `CityRoomDataSource.kt`, `LocationServerDataSourceImpl.kt`, `LoginViewModel.kt`, `SignUpViewModel.kt`, `CityWeatherViewModel.kt`, `FavoritesDetailViewModel.kt`, `strings.xml`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent re-validation by `workflow-validator` in an isolated git worktree, followed by KDoc documentation via `workflow-documenter` for `HTTP_UNAUTHORIZED` / `HTTP_FORBIDDEN`.

### Session 017

- Date: `2026-11-24`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete PR #7 Review Round #1 (`review-fix`) re-validation, KDoc update, incremental atomic consolidation, and push for `domain-error-contract` (Issue `#6`).
- Completed: Executed independent 4-level validation in `.worktrees/val-domain-error-contract-r1` (`workflow-validator` returned `accept`, Iteration `2 — PR #7 Review Round #1`, `spec.md` untouched, live `emulator-5554` verified online `"Mountain View"`, Favorites Room query, and revoked location permission flow with `0` errors); ran `workflow-documenter` (`flash`) in `.worktrees/doc-domain-error-contract` adding English KDoc to `HTTP_UNAUTHORIZED` and `HTTP_FORBIDDEN` in `ExceptionMapper.kt` (`e95c61f`); persisted `validation-report.md`, updated `feature_list.json` (`status: "accepted"`), and `PROGRESS.md`; consolidated Round #1 delta via atomic layer commits and pushed to `origin/feature/domain-error-contract`.
- Verification run: Independent validator re-ran `assemblePreDebug :domain:test :usecases:test :data:test --no-daemon` (`:data:test` `3/3`, `:usecases:test` `3/3`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`0` `MissingPermission` or other warnings on modified files), `:app:verifyRoborazziPreDebug --no-daemon` (`61/61` `:app` = `25` pure JVM unit tests + `36` Roborazzi `unchanged`), hygiene greps (`0` magic `401`/`403`, `0` `withContext` in `CityRoomDataSource.kt`, `0` `@SuppressLint` in `LocationServerDataSourceImpl.kt`, `0` `.fold(` in ViewModels, `0` `city_forecast_error`), and `emulator-5554` live runtime verification.
- Files or artifacts updated: `ExceptionMapper.kt`, `AndroidErrorMapper.kt`, `CityRoomDataSource.kt`, `LocationServerDataSourceImpl.kt`, `LoginViewModel.kt`, `SignUpViewModel.kt`, `CityWeatherViewModel.kt`, `FavoritesDetailViewModel.kt`, `strings.xml`, `docs/features/domain-error-contract/validator/validation-report.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Verify CI checks stay green on PR #7, resolve review threads, and merge PR #7 into `feature/MM-02-design-system` before starting `weather-condition-room-migration`.


### Session 018

- Date: `2026-11-24`
- Agent: 🔵 `[PLANNER · workflow-planner]`
- Goal: Produce the unified implementation specification for `weather-condition-room-migration` (Issue `#8`).
- Completed: Audited `:domain`, `:data`, `:usecases`, and `:app` Gradle configs, `CityWeatherDomain.kt`, OpenWeather response DTOs (`CityWeatherResponse`, `Weather`, `Sys`, `Main`, `Rain`, `Coord`), `Result.kt`, `CityWeatherLocalDataSource.kt`, `CityWeatherRepositoryImpl.kt`, `MeteoMartoDatabase.kt`, `CityWeather.kt`, `CityDao.kt`, `UserDao.kt`, `LocationDao.kt`, `AppProvideModule.kt`, `CityRoomDataSource.kt`, `AuthRoomDataSource.kt`, `LocationLocalServerDataImpl.kt`, `CityMapper.kt`, `MmWeatherInfo.kt`, legacy screens, and existing unit tests/fakes. Authored `docs/features/weather-condition-room-migration/spec.md` covering pure `:domain` `WeatherCondition` (`800` -> `SUNNY`, `200..232`/`300..321`/`500..531`/`600..622` -> `RAIN`, fallback -> `BASELINE`), computed `CityWeatherDomain.weatherCondition`, deterministic `resolveIsNight` (`"n"`/`"d"` icon suffix primary, `dt < sunrise || dt > sunset` fallback), non-destructive Room `v2 -> v3` `MIGRATION_2_3` with `exportSchema = true` + tracked `app/schemas/.../3.json` + `.addMigrations(MIGRATION_2_3)` replacing `.fallbackToDestructiveMigration(true)`, SSOT refresh/favorite persistence of `weatherConditionId` + `isNight` + `rain`, PR #7 follow-up cleanups (`AuthRoomDataSource.kt`, `LocationLocalServerDataImpl.kt`, unused `Result.fold`), and a pure JVM Closed Test Plan of `5` new `@Test` methods across `3` classes (`<= 3`/class, `0` MockK, `0` Robolectric, `0` `androidTest`). Updated `feature_list.json` (`weather-condition-room-migration.status` -> `"in_progress"`).
- Verification run: Read-only repository inspection and spec/budget/schema-governance consistency audit (zero executable, build, or resource files modified).
- Files or artifacts updated: `docs/features/weather-condition-room-migration/spec.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review of `docs/features/weather-condition-room-migration/spec.md` (`require_review_after: "planner"`), then hand off to `workflow-implementer` in an isolated git worktree.

### Session 019

- Date: `2026-11-24`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Implement `weather-condition-room-migration` (Issue `#8`) in isolated worktree `.worktrees/impl-weather-condition-room-migration` (`wt/impl-weather-condition-room-migration`).
- Completed:
  - **Gradle Config**: Added `dependencies { testImplementation(libs.junit) }` to `domain/build.gradle.kts` (zero runtime/implementation deps) and `arg("room.schemaLocation", "$projectDir/schemas")` to `ksp { ... }` in `app/build.gradle.kts`.
  - **`:domain`**: Created pure Kotlin `WeatherCondition.kt` (`BASELINE`, `SUNNY`, `RAIN` + `fromOpenWeatherId` with named constants), added `weatherConditionId: Int = 0`, `isNight: Boolean = false`, and computed `weatherCondition` on `CityWeatherDomain.kt`, and removed unused `Result.fold` + its KDoc from `Result.kt`.
  - **`:data`**: Extended `CityWeatherLocalDataSource.updateCity(...)` with `weatherConditionId: Int`, `isNight: Boolean`, and `rain: Double?`.
  - **`:app` Persistence, Migration, DI, Mappers & Data Sources**: Added `@ColumnInfo(defaultValue = "0")` `weatherConditionId` and `isNight` (without Kotlin defaults) to `CityWeather.kt`; created `MeteoMartoDatabaseMigrations.kt` (`MIGRATION_2_3` executing non-destructive `ALTER TABLE CityWeather ADD COLUMN ... INTEGER NOT NULL DEFAULT 0`); bumped `MeteoMartoDatabase.kt` to `version = 3` and `exportSchema = true` (preserving trailing commas) and tracked KSP-generated `app/schemas/.../MeteoMartoDatabase/3.json`; updated `CityDao.update(...)`; replaced `.fallbackToDestructiveMigration(true)` with `.addMigrations(MIGRATION_2_3)` and removed 3 unused imports in `AppProvideModule.kt`; added `resolveIsNight(...)`, updated `toRoom()`/`toDomain()`/`listToDomain()` in `CityMapper.kt`; updated `CityRoomDataSource.kt` to reuse `val mappedCity = cityServer.toRoom()` and drop unused imports; removed redundant `withContext(Dispatchers.IO)` in `AuthRoomDataSource.kt` and replaced it with `db.withTransaction` in `LocationLocalServerDataImpl.kt`. Zero KDoc written on KDoc-deferred files.
  - **Pure JVM Closed Test Plan (`5` new `@Test` across `3` classes, `<= 3`/class, `0` MockK, `0` Robolectric, `0` `androidTest`)**: Created `WeatherConditionTest.kt` (`1 @Test`), `CityMapperTest.kt` (`2 @Test`), and `MeteoMartoDatabaseMigrationTest.kt` (`2 @Test`).
- Verification run (JDK `21.0.11`):
  - `./gradlew assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 51s`; tracked `3.json` schema generated, full Hilt DI graph verified, `0` compiler warnings on modified/new files).
  - `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 16s`, configuration cache stored; `:app:testPreDebugUnitTest` `65/65` = `29` pure JVM unit tests across 12 classes `<= 3`/class + `36` Roborazzi previews, `0` failed, `0` skipped; `:app:lintPreDebug` `0` warnings on modified/new `.kt` files).
  - `./gradlew :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 23s`; `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3`; total `36` pure JVM unit tests, `0` failed, `0` skipped).
  - `./gradlew :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 49s`; `results-summary.json`: `total=36, recorded=0, added=0, changed=0, unchanged=36`, `0` PNG diffs).
  - Hygiene invariants: `0` `fallbackToDestructiveMigration` in `app/src/main/`; `0` `withContext` in `AuthRoomDataSource.kt`, `LocationLocalServerDataImpl.kt`, `CityRoomDataSource.kt`; `0` `Result.fold` in `domain/`; `0` `io.mockk` across `app/data/domain/usecases`; `0` `RobolectricTestRunner` in `app/src/test/`; `0` `android.*` in `domain/src/main/`; `app/schemas/.../3.json` tracked; `0` KDoc on deferred files.
- Files or artifacts updated: `domain/build.gradle.kts`, `app/build.gradle.kts`, `WeatherCondition.kt`, `CityWeatherDomain.kt`, `Result.kt`, `CityWeatherLocalDataSource.kt`, `CityWeather.kt`, `MeteoMartoDatabaseMigrations.kt`, `MeteoMartoDatabase.kt`, `app/schemas/.../3.json`, `CityDao.kt`, `AppProvideModule.kt`, `CityMapper.kt`, `CityRoomDataSource.kt`, `AuthRoomDataSource.kt`, `LocationLocalServerDataImpl.kt`, `WeatherConditionTest.kt`, `CityMapperTest.kt`, `MeteoMartoDatabaseMigrationTest.kt`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent 4-level validation by `workflow-validator` in an isolated git worktree, followed by KDoc documentation via `workflow-documenter`.

### Session 020

- Date: `2026-11-24`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete strict independent validation, KDoc documentation, atomic consolidation, and PR publication for `weather-condition-room-migration` (Issue `#8`).
- Completed: Executed strict adversarial 4-level validation in `.worktrees/val-weather-condition-room-migration` (`workflow-validator` returned `accept`, all `5/5` new tests audited as `KEEP`, real SQLite `v2 -> v3` parity verified against `3.json`, and live `emulator-5554` in-place upgrade verified `PRAGMA user_version = 3` preserving `User`/`LocationLocal`/`CityWeather` favorites with `0` errors); ran `workflow-documenter` (`flash`) in `.worktrees/doc-weather-condition-room-migration` adding English KDoc to `WeatherCondition.kt`, `CityWeatherDomain.kt`, `MeteoMartoDatabaseMigrations.kt`, and `CityMapper.kt` (`1bea611`); persisted `validation-report.md`, updated `spec.md` (`[x]`, `accepted`), `CONSTRAINTS.md`, `feature_list.json` (`accepted`), and `PROGRESS.md`; consolidated with atomic layer commits and published PR targeting `feature/MM-02-design-system`.
- Verification run: Independent validator re-ran `assemblePreDebug`, `:domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`1/1`, `3/3`, `3/3`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`0` warnings in `lint-results-preDebug.xml` on modified/new `.kt` files), `:app:verifyRoborazziPreDebug --rerun-tasks --no-daemon` (`65/65` `:app` = `29` pure JVM unit tests + `36/36` Roborazzi `unchanged`), full hygiene greps, and live `emulator-5554` SQLite + cold-launch verification; orchestrator ran `./gradlew prepareKotlinBuildScriptModel :domain:test compilePreDebugKotlin --build-cache --no-daemon` post-KDoc.
- Files or artifacts updated: `WeatherCondition.kt`, `CityWeatherDomain.kt`, `MeteoMartoDatabaseMigrations.kt`, `CityMapper.kt`, `docs/features/weather-condition-room-migration/spec.md`, `docs/features/weather-condition-room-migration/validator/validation-report.md`, `CONSTRAINTS.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review & merge of the `weather-condition-room-migration` PR into `feature/MM-02-design-system`, then start `dynamic-weather-theme-tokens`.

### Session 021

- Date: `2026-11-24`
- Agent: 🔵 `[PLANNER · workflow-planner]`
- Goal: Produce the unified implementation specification for `dynamic-weather-theme-tokens` (Issue `#10`).
- Completed: Audited `DESIGN.md`, `docs/ui/meteomarto_design_contract.txt`, `docs/ui/resources/{ic_logo,ic_warning,ic_error_forecast}.webp`, `app/src/main/res/font/roboto_flex.ttf`, `WeatherCondition.kt`, `CityWeatherDomain.kt`, all `ui/designsystem/foundation/*.kt` and `ui/designsystem/components/*.kt` files, `MeteoMartoComposeLayout.kt`, all screen call sites, `app/build.gradle.kts`, `.github/workflows/design-system-ci.yml`, `RoborazziPreviewTester.kt`, and `MeteoMartoDatabaseMigrationTest.kt`. Authored `docs/features/dynamic-weather-theme-tokens/spec.md` covering the 5 KISS `SimpleWeatherPalette` constants & deterministic `resolveWeatherPalette` (`ExtremeAlert > Night > Sunny > Rain > DayBaseline`), WCAG-AA-verified `FndColors` (adding `background` and tightening `Rain` `cold` to `#1565C0` for strict `>= 4.5:1` on `#F4F8FB`), variable-weight `RobotoFlex` & `>= 12.sp` `FndTypography` (`labelSmall: 11.sp -> 12.sp`) + `toMaterialTypography()`, `FndShapes` (`8/20/28dp`/pill) + `toMaterialShapes()`, deterministic `MeteoMartoTheme` (removing Android 12+ wallpaper `dynamicColor` override) + `DayBaselinePalette` root `MeteoMartoComposeLayout`, verbatim `.webp` asset bundling into `app/src/main/res/drawable/`, clean refresh of the existing `36` Design System Roborazzi PNGs (zero `Mm*` component code changes), and a pure JVM Closed Test Plan of `3` new `@Test` methods across `2` classes (`<= 3`/class, `<= 6`/feature, `0` MockK, `0` Robolectric, `0` `androidTest`). Updated `feature_list.json` (`dynamic-weather-theme-tokens.status` -> `"in_progress"`).
- Verification run: Read-only repository inspection, WCAG AA contrast ratio calculation across all 5 palettes, and spec/budget/governance consistency audit (zero executable, build, or resource files modified).
- Files or artifacts updated: `docs/features/dynamic-weather-theme-tokens/spec.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review of `docs/features/dynamic-weather-theme-tokens/spec.md` (`require_review_after: "planner"`), then hand off to `workflow-implementer` in an isolated git worktree.


### Session 022

- Date: `2026-11-24`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Implement `dynamic-weather-theme-tokens` (Issue `#10`) in isolated worktree `.worktrees/impl-dynamic-weather-theme-tokens` (`wt/impl-dynamic-weather-theme-tokens`).
- Completed:
  - **Foundation Tokens & Theme (`:app` — `ui/designsystem/foundation/`):**
    - Created `WeatherPalette.kt` with `@Immutable SimpleWeatherPalette`, the 5 authoritative KISS palettes (`DayBaselinePalette`, `SunnyPalette`, `RainPalette`, `NightPalette`, `ExtremeAlertPalette`) matching `DESIGN.md` hex values verbatim, `LocalWeatherPalette`, and deterministic `resolveWeatherPalette(...)` (`ExtremeAlert > Night > Sunny > Rain > DayBaseline` via exhaustive `when (condition)`).
    - Updated `FndColors.kt` adding `background: Color`, replacing legacy purple `FndColorsLight`/`FndColorsDark` with WCAG-AA-verified (`>= 4.5:1`) presets for all 5 palettes (including `Rain` `cold = #1565C0` on `#F4F8FB` and accessible dark `onPrimary` on `Sunny`, `Night`, `ExtremeAlert`), adding `FndColors.Companion.fromPalette(palette)` with luminance fallback for custom palettes, defaulting `LocalFndColors` to `DayBaselineFndColors`, and removing stale KDoc (deferred to `workflow-documenter`).
    - Updated `FndTypography.kt` registering variable `RobotoFlex` weights (`Normal 400`, `Medium 500`, `SemiBold 600`, `Bold 700`) backed by `R.font.roboto_flex`, raising `labelSmall` from `11.sp` to `12.sp`, and adding `FndTypography.toMaterialTypography()` mapping all 15 Material 3 text styles.
    - Created `FndShapes.kt` (`input = 8.dp`, `card = 20.dp`, `dialog = 28.dp`, `pill = CircleShape` using named constants), `LocalFndShapes`, and `FndShapes.toMaterialShapes()`.
    - Updated `DesignSystem.kt` adding `MeteoMartoTheme.palette` and `MeteoMartoTheme.shapes` getters, removing Android 12+ wallpaper `dynamicColor` overrides, providing cached immutable default tokens, and wiring `colorScheme`, `typography`, and `shapes` into `MaterialTheme`.
    - Updated `MeteoMartoComposeLayout.kt` to pass `palette = DayBaselinePalette` and paint the root `Box` with `MeteoMartoTheme.colors.background`. Zero KDoc written on the 5 KDoc-deferred foundation files; zero edits to `ui/designsystem/components/*.kt`, legacy `ui/theme/*.kt`, `ic_splash.xml`, or `:domain`/`:data`/`:usecases`.
  - **WebP Assets & Roborazzi Baseline:** Copied `ic_logo.webp`, `ic_warning.webp`, and `ic_error_forecast.webp` verbatim from `docs/ui/resources/` into `app/src/main/res/drawable/` (zero mockups from `docs/ui/screens/`); refreshed and verified the exact `36` existing Design System Roborazzi PNGs (`30` modified, `0` added/deleted, `36/36 unchanged` on verification).
  - **Pure JVM Closed Test Plan (`3` new `@Test` across `2` classes, `<= 3`/class, `0` MockK, `0` Robolectric, `0` `androidTest`):** Created `WeatherThemePaletteTest.kt` (`2 @Test`) and `DesignSystemResourcesTest.kt` (`1 @Test`).
- Verification run (JDK `21.0.11`):
  - `./gradlew :app:recordRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 54s`).
  - `./gradlew :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 47s`; `results-summary.json`: `total=36, recorded=0, added=0, changed=0, unchanged=36`).
  - `./gradlew assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 30s`; `0` compiler warnings on modified/new files).
  - `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 9s`, configuration cache stored; `:app:testPreDebugUnitTest` `68/68` = `32` pure JVM unit tests across 14 classes `<= 3`/class + `36` Roborazzi previews, `0` failed, `0` skipped; `:app:lintPreDebug` `0` warnings on modified/new `.kt` files).
  - `./gradlew :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 22s`; `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3`; total `39` pure JVM unit tests across all modules).
  - `./gradlew :app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 42s`).
  - Hygiene invariants: `0` `dynamicLightColorScheme`/`dynamicDarkColorScheme` in `ui/designsystem/`; `0` `11.sp` in `ui/designsystem/`; `0` changes in `ui/designsystem/components/`; exact `36` PNGs in `app/src/test/snapshots/`; `0` `io.mockk`; `0` `RobolectricTestRunner` in `app/src/test/`; `0` KDoc on the 5 KDoc-deferred files.
- Files or artifacts updated: `WeatherPalette.kt`, `FndColors.kt`, `FndTypography.kt`, `FndShapes.kt`, `DesignSystem.kt`, `MeteoMartoComposeLayout.kt`, `app/src/main/res/drawable/{ic_logo,ic_warning,ic_error_forecast}.webp`, `app/src/test/snapshots/*.png` (`30` refreshed / `36` total), `WeatherThemePaletteTest.kt`, `DesignSystemResourcesTest.kt`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent 4-level validation by `workflow-validator` in an isolated git worktree, followed by English KDoc authoring via `workflow-documenter` for the 5 foundation files.

### Session 023

- Date: `2026-11-24`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete independent 4-level validation, English KDoc documentation, atomic consolidation, and PR publication for `dynamic-weather-theme-tokens` (Issue `#10`).
- Completed: Executed independent 4-level validation in `.worktrees/val-dynamic-weather-theme-tokens` (`workflow-validator` returned `accept`, all `3/3` new tests audited as `KEEP`, SHA-256 WebP parity verified, exhaustive WCAG AA contrast check passed, and live `emulator-5554` Light & OS Dark Mode verified deterministic `DayBaselinePalette` pinning with `0` crashes); ran `workflow-documenter` (`flash`) in `.worktrees/doc-dynamic-weather-theme-tokens` adding English KDoc (`+187/-0`) to `WeatherPalette.kt`, `FndColors.kt`, `FndShapes.kt`, `FndTypography.kt`, and `DesignSystem.kt` (`0f6ef30`); persisted `docs/features/dynamic-weather-theme-tokens/validator/validation-report.md`; updated `spec.md` (`[x]`, `accepted`), `CONSTRAINTS.md` (#13 enriched), `feature_list.json` (`accepted`), and `PROGRESS.md`; consolidated with atomic layer commits and published PR targeting `feature/MM-02-design-system`.
- Verification run: Independent validator re-ran `assemblePreDebug --no-daemon`, `:domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`1/1`, `3/3`, `3/3`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`0` warnings on all 8 touched `.kt` files), uncached `:app:verifyRoborazziPreDebug --rerun-tasks --no-daemon` (`68/68` `:app` = `32` pure JVM unit tests + `36/36` Roborazzi `unchanged`), `:app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon` (pre- and post-KDoc with `0` warnings), full hygiene greps, and live `emulator-5554` Light/Dark launch verification.
- Files or artifacts updated: `WeatherPalette.kt`, `FndColors.kt`, `FndShapes.kt`, `FndTypography.kt`, `DesignSystem.kt`, `MeteoMartoComposeLayout.kt`, `app/src/main/res/drawable/{ic_logo,ic_warning,ic_error_forecast}.webp`, `WeatherThemePaletteTest.kt`, `DesignSystemResourcesTest.kt`, `app/src/test/snapshots/*.png`, `docs/features/dynamic-weather-theme-tokens/spec.md`, `docs/features/dynamic-weather-theme-tokens/validator/validation-report.md`, `CONSTRAINTS.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review & merge of the `dynamic-weather-theme-tokens` PR into `feature/MM-02-design-system` (verify `Quality Gate` and `Design System CI` are green), then start `design-system-components-alignment`.

### Session 024

- Date: `2026-11-25`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Apply PR #11 Review Round #1 (`review-fix`) refinements for `dynamic-weather-theme-tokens` (Issue `#10`) in isolated worktree `.worktrees/impl-dynamic-weather-theme-tokens` (`wt/impl-dynamic-weather-theme-tokens`).
- Completed:
  - **Finding 2 (Centralize Color Primitives)**: Created `FndColorPrimitives.kt` (`internal object FndColorPrimitives`, zero KDoc deferred to `workflow-documenter`) holding all `37` unique raw hex `Color(0xFF...)` literals once with semantic constant names (`0` duplicates, `0` unused); refactored `WeatherPalette.kt` and `FndColors.kt` to reference `FndColorPrimitives.*` and Compose `Color.White` exclusively (`0` inline `Color(0x...)` literals remaining, exact ARGB values preserved, `FndColors.kt:56` `fromPalette` KDoc left untouched for `workflow-documenter` Finding 1).
  - **Finding 3 (Remove Unused Public `FndFontAxes` & Audit Unused Symbols)**: Removed unused public `object FndFontAxes` (and its KDoc block) from `FndTypography.kt`, replaced its 4 constants with `private const val` (`FONT_WIDTH_DEFAULT`, `FONT_SLANT_DEFAULT`, `FONT_OPSZ_DEFAULT`, `FONT_OPSZ_TAG`) referenced inside `robotoFlexFont(...)`, retained actively used `FndFontWeight`, and audited all touched foundation files (`WeatherPalette.kt`, `FndColors.kt`, `FndShapes.kt`, `FndTypography.kt`, `DesignSystem.kt`, `FndColorPrimitives.kt`) confirming `0` unused classes, objects, imports, or helpers.
- Verification run (JDK `21.0.11`):
  - `./gradlew assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 33s`, `0` compiler warnings on modified/new files).
  - `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 8s`, configuration cache stored; `:app:testPreDebugUnitTest` `68/68` = `32` pure JVM unit tests across 14 classes `<= 3`/class + `36` Roborazzi previews, `0` failed, `0` skipped; `:app:lintPreDebug` `0` warnings on all foundation files).
  - `./gradlew :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 20s`; `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3`; total `39` pure JVM unit tests, `0` failed, `0` skipped).
  - `./gradlew :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 56s`; `results-summary.json`: `total=36, recorded=0, added=0, changed=0, unchanged=36`, `0` PNG diffs).
  - `./gradlew :app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 25s`, `0` Dokka/compiler warnings on foundation files).
  - Hygiene invariants: `0` `Color(0x` in `WeatherPalette.kt`/`FndColors.kt`, `0` `FndFontAxes` in `app/src/main/`, `0` KDoc on `FndColorPrimitives.kt`, `0` changes to `spec.md`, `ui/designsystem/components/*.kt`, or `app/src/test/snapshots/*.png`, `0` new `@Test` methods.
- Files or artifacts updated: `FndColorPrimitives.kt`, `WeatherPalette.kt`, `FndColors.kt`, `FndTypography.kt`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent re-validation by `workflow-validator` in an isolated git worktree, followed by `workflow-documenter` to simplify `FndColors.Companion.fromPalette` KDoc (Finding 1) and add KDoc to `FndColorPrimitives.kt`.

### Session 025

- Date: `2026-11-25`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete PR #11 Review Round #1 (`review-fix`) independent re-validation, KDoc simplification, incremental atomic consolidation, and push for `dynamic-weather-theme-tokens` (Issue `#10`).
- Completed: Executed independent 4-level re-validation in `.worktrees/val-dynamic-weather-theme-tokens-r1` (`workflow-validator` returned `accept`, Iteration `2 — PR #11 Review Round #1`, `spec.md` & `36` Roborazzi PNGs untouched, `100%` programmatic ARGB parity across `37/37` unique `FndColorPrimitives`, `0` `FndFontAxes`, live `emulator-5554` cold launch `0` crashes); ran `workflow-documenter` (`flash`) in `.worktrees/doc-dynamic-weather-theme-tokens-r1` simplifying `FndColors.Companion.fromPalette` & preset KDoc (Finding 1) and adding concise English KDoc to `FndColorPrimitives.kt` (`911ed86`); persisted updated `validation-report.md`, restored `feature_list.json` (`status: "accepted"`), updated `PROGRESS.md`, consolidated Round #1 delta via atomic commits, and pushed to `origin/feature/dynamic-weather-theme-tokens`.
- Verification run: Independent validator re-ran `assemblePreDebug --no-daemon`, `:domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`1/1`, `3/3`, `3/3`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`0` warnings on all 9 touched `.kt` files), uncached `:app:verifyRoborazziPreDebug --rerun-tasks --no-daemon` (`68/68` `:app` = `32` pure JVM unit tests + `36/36` Roborazzi `unchanged`), `:app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon` (pre- and post-KDoc with `0` warnings), and live `emulator-5554` cold launch.
- Files or artifacts updated: `FndColorPrimitives.kt`, `WeatherPalette.kt`, `FndColors.kt`, `FndTypography.kt`, `docs/features/dynamic-weather-theme-tokens/validator/validation-report.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Verify `Quality Gate` and `Design System CI` remain green on PR #11, resolve review threads, and merge PR #11 into `feature/MM-02-design-system` before starting `design-system-components-alignment` (which also tracks Option A unified Design System documentation).

### Session 026

- Date: `2026-11-25`
- Agent: 🔵 `[PLANNER · workflow-planner]`
- Goal: Produce the unified implementation specification for `design-system-components-alignment` (Issue `#12`).
- Completed: Audited `DESIGN.md`, `docs/ui/meteomarto_design_contract.txt`, `docs/ui/atmospheric_baseline.md`, `docs/ui/nocturne_atmosphere.md`, Stitch HTML layouts under `docs/ui/screens/`, bundled WebP drawables (`ic_logo`, `ic_warning`, `ic_error_forecast`), all 11 foundation files under `ui/designsystem/foundation/`, all 11 component files under `ui/designsystem/components/`, all existing screen/navigation callers, `RoborazziPreviewTester.kt`, `WeatherThemePaletteTest.kt`, `app/build.gradle.kts`, `.github/workflows/design-system-ci.yml`, `strings.xml`, `docs/testing_strategy_guide.md`, `docs/build-brief.md`, and `README.md`. Authored `docs/features/design-system-components-alignment/spec.md` covering full Material 3 container/surface/outline role wiring across all 5 KISS palettes (`33` new unique primitives in `FndColorPrimitives.kt`, `10` new `FndColors` roles, pure `FndColors.toMaterialColorScheme()`), alignment of all existing `Mm*` components plus new stateless `MmCard` (`FndShapes.card = 20.dp`) and `MmSnackbarHost` (`compose-modifier-and-layout-style`, `edge-to-edge`, `design-system-governance`, `kotlin-style`), 10 surgical 1-line caller compatibility updates, deterministic Roborazzi expansion (`36` -> `60` PNGs via `@MmDynamicPalettesPreview`), a pure JVM Closed Test Plan (`+1 @Test` in `WeatherThemePaletteTest.kt`, `3` total `<= 3`/class, `0` MockK, `0` Robolectric), KDoc deferral for `workflow-documenter`, and Stage 5 Consolidation of unified `docs/design-system.md` (Option A from PR #11). Updated `feature_list.json` (`design-system-components-alignment.status` -> `"in_progress"`).
- Verification run: Read-only repository inspection, W3C WCAG AA (`>= 4.5:1`) contrast audit across all 5 palettes and container/surface/snackbar pairs, caller-compatibility sweep, and spec/budget/governance consistency check (zero executable, build, resource, or snapshot files modified).
- Files or artifacts updated: `docs/features/design-system-components-alignment/spec.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review of `docs/features/design-system-components-alignment/spec.md` (`require_review_after: "planner"`), then hand off to `workflow-implementer` in an isolated git worktree.

### Session 027

- Date: `2026-11-25`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Implement `design-system-components-alignment` (Issue `#12`) in isolated worktree `.worktrees/impl-design-system-components-alignment` (`wt/impl-design-system-components-alignment`).
- Completed:
  - **Foundation M3 Container Roles & Dimensions (`:app` — `ui/designsystem/foundation/`):**
    - Added 33 unique raw hex primitives to `FndColorPrimitives.kt` (`70` unique constants total, `0` duplicates, `0` unused, `0` inline `Color(0x...)` literals outside this file).
    - Added 10 Material 3 container/surface/outline roles (`primaryContainer`, `onPrimaryContainer`, `secondaryContainer`, `onSecondaryContainer`, `onSurfaceVariant`, `outline`, `outlineVariant`, `surfaceContainerLow`, `surfaceContainer`, `surfaceContainerHigh`) to `FndColors` and all 5 presets (`DayBaselineFndColors`, `SunnyFndColors`, `RainFndColors`, `NightFndColors`, `ExtremeAlertFndColors`).
    - Added `weatherIconSize = 90.dp`, `errorIconSize = 120.dp`, and `borderStrokeWidth = 1.dp` to `FndDimensions.kt`.
    - Extracted `internal fun FndColors.toMaterialColorScheme(): ColorScheme` in `DesignSystem.kt` wiring all container, surface-container (`Lowest`/`Low`/`Default`/`High`/`Highest`), `surfaceVariant`/`onSurfaceVariant`, and `outline`/`outlineVariant` roles cleanly into `lightColorScheme`/`darkColorScheme`.
  - **Localized Strings (`app/src/main/res/values/strings.xml`):** Added `retry_action` and `loading_content_description`.
  - **Stateless `Mm*` Components (`:app` — `ui/designsystem/components/`):**
    - Updated `MmPreview.kt` (`showBackground = true` on `RTL`/`Large Font`, `@MmDynamicPalettesPreview`, and `MmDynamicPalettesShowcase`).
    - Aligned `MmButton.kt` (`FndShapes.pill`, `>= 48.dp` `heightIn` + `minimumInteractiveComponentSize()`, explicit theme colors, extracted expressive weight/content helpers, `MmText.LabelLarge` previews + `MmButtonPalettesPreview`).
    - Created stateless `MmCard.kt` (static + clickable overloads with `FndShapes.card`, `surface`/`onSurface`, `outlineVariant` border, `minimumInteractiveComponentSize()` on clickable, plus `@MmPreview` and `@MmDynamicPalettesPreview`).
    - Aligned `MmDialog.kt` (`FndShapes.dialog`, `icon`, `properties`, `iconContentColor`, 200%-font-scale-safe `FlowRow` in `MmDialogPreviewLayout`, dynamic palettes preview).
    - Aligned `MmErrorState.kt` (removed root `.fillMaxSize()`, localized `R.string.retry_action`, default `R.drawable.ic_error_forecast` at `errorIconSize`, optional `description`/`icon`, `maxContentWidth` constraint, `MmText.LabelLarge` CTA, dynamic palettes preview).
    - Aligned `MmLoadingOverlay.kt` (removed root `.fillMaxSize()`, `SCRIM_ALPHA`, localized TalkBack `contentDescription`, multiline modifier chain).
    - Aligned `MmNavigation.kt` (`@Immutable MmNavigationItem`, `isItemSelected`, `background`/`onSurface` + explicit `NavigationSuiteDefaults.colors`/`itemColors`, `.consumeWindowInsets(innerPadding)`, `maxLines = 1`/`Ellipsis`, upgraded `@MmPreview` + `@MmDevicePreview`).
    - Aligned `MmScaffold.kt` (default `background`/`onSurface`, removed root `.fillMaxSize()` and stale KDoc, added `MmScaffoldPreview`).
    - Aligned `MmSnackbar.kt` (`rememberUpdatedState`, new stateless themed `MmSnackbarHost`, removed stale KDoc, added `@MmPreview` + `@MmDynamicPalettesPreview`).
    - Aligned `MmText.kt` (all 15 `FndTypography` scale methods, explicit `Column` import, enriched previews).
    - Aligned `MmTextField.kt` (removed redundant outer `Box` and inner `.fillMaxWidth()`, `FndShapes.input`, `singleLine`, explicit `OutlinedTextFieldDefaults.colors(...)`, `LocalInspectionMode` shake guard, Normal/Error/Disabled + dynamic palettes previews).
    - Aligned `MmWeatherInfo.kt` (`weatherIconSize` token, `MmCard` wrapper guaranteeing WCAG AA `>= 4.60:1` for thermal `hot`/`cold` on `surface`, removed inner `.fillMaxWidth()` and stale KDoc, added `MmWeatherInfoPalettesPreview`).
  - **Minimal Caller Compatibility Updates (10 surgical 1-line edits — zero screen redesigns):** `Navigation.kt` (`MmSnackbarHost`), `LoginScreen.kt` (`MmLoadingOverlay`), `SignUpScreen.kt` (`MmLoadingOverlay`), `CityWeatherScreen.kt` (`MmScaffold`, `MmLoadingOverlay`), `FavoritesScreen.kt` (`MmLoadingOverlay`, `MmErrorState`), `FavoritesDetailScreen.kt` (`MmScaffold`, `MmLoadingOverlay`, `MmErrorState`).
  - **Closed Test Plan & Golden Snapshots:** Added `+1 @Test` in `WeatherThemePaletteTest.kt` (`3/3`, `<= 3`/class, `0` MockK, `0` Robolectric); regenerated and verified `60` deterministic Design System Roborazzi PNGs (`14` obsolete pre-background RTL/Large Font PNGs removed -> exact `60` PNGs, `60/60 unchanged`). Zero KDoc written on new/modified public symbols (deferred to `workflow-documenter`); zero durable docs created/edited (deferred to Stage 5 Consolidation).
- Verification run (JDK `21.0.11`):
  - `./gradlew :app:recordRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 19s`).
  - `./gradlew :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 6s`; `results-summary.json`: `total=60, recorded=0, added=0, changed=0, unchanged=60`).
  - `./gradlew assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 35s`; `0` compiler warnings on modified/new files).
  - `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 48s`, configuration cache entry stored; `:app:testPreDebugUnitTest` `93/93` = `33` pure JVM unit tests across 14 classes `<= 3`/class + `60` Roborazzi previews, `0` failed, `0` skipped; `:app:lintPreDebug` `0` warnings on all 23 touched `.kt` files and new `strings.xml` entries).
  - `./gradlew :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 23s`; `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3`; total `40` pure JVM unit tests).
  - `./gradlew :app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 40s`, `0` Dokka warnings).
  - Hygiene invariants: `0` inline `Color(0x` outside `FndColorPrimitives.kt`; `70` unique primitives (`0` duplicates, `0` unused); `0` hardcoded root `.fillMaxSize()` in `MmScaffold`/`MmErrorState`/`MmLoadingOverlay`; `0` `11.sp` in `ui/designsystem/`; exact `60` PNGs in `app/src/test/snapshots/`; `0` `io.mockk`; `0` `RobolectricTestRunner` in `app/src/test/`; `0` KDoc authored on new/modified public symbols.
- Files or artifacts updated: `FndColorPrimitives.kt`, `FndColors.kt`, `FndDimensions.kt`, `DesignSystem.kt`, `strings.xml`, `MmPreview.kt`, `MmButton.kt`, `MmCard.kt`, `MmDialog.kt`, `MmErrorState.kt`, `MmLoadingOverlay.kt`, `MmNavigation.kt`, `MmScaffold.kt`, `MmSnackbar.kt`, `MmText.kt`, `MmTextField.kt`, `MmWeatherInfo.kt`, `Navigation.kt`, `LoginScreen.kt`, `SignUpScreen.kt`, `CityWeatherScreen.kt`, `FavoritesScreen.kt`, `FavoritesDetailScreen.kt`, `WeatherThemePaletteTest.kt`, `app/src/test/snapshots/*.png` (`60` total), `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent 4-level validation by `workflow-validator` in an isolated git worktree, followed by English KDoc authoring via `workflow-documenter` and unified `docs/design-system.md` publication during Stage 5 Consolidation.

### Session 028

- Date: `2026-11-25`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Apply Repair Pass (Iteration 1 / `MAX_REPAIR_ATTEMPTS = 2`) for `design-system-components-alignment` (Issue `#12`) resolving `workflow-validator` Finding 1 (High) in `.worktrees/impl-design-system-components-alignment` (`wt/impl-design-system-components-alignment`).
- Completed:
  - **Finding 1 (Unclipped `MmWeatherInfoPalettesPreview` snapshot)**: Added `private const val DYNAMIC_PALETTES_PREVIEW_HEIGHT_DP = 1600` and imported `androidx.compose.ui.tooling.preview.Preview` in `MmWeatherInfo.kt`; replaced `@MmDynamicPalettesPreview` on `MmWeatherInfoPalettesPreview()` with `@Preview(name = "Dynamic Palettes", group = "Palettes", showBackground = true, heightDp = DYNAMIC_PALETTES_PREVIEW_HEIGHT_DP)` while keeping `MmPreview.kt` and `MmDynamicPalettesShowcase` untouched.
  - **Snapshot Replacement & Visual Verification**: Deleted the superseded `MmWeatherInfoKt.MmWeatherInfoPalettesPreview.Dynamic_Palettes_Palettes_WITH_BACKGROUND.png`, recorded the unclipped `MmWeatherInfoKt.MmWeatherInfoPalettesPreview.Dynamic_Palettes_Palettes_H1600dp_WITH_BACKGROUND.png` (`59` other PNGs untouched -> exact `60` PNGs), and visually inspected the rendered PNG confirming `SunnyPalette`, `RainPalette` (all 5 telemetry rows), and `ExtremeAlertPalette` (all 5 telemetry rows + elevated `#8B2323` `MmCard`) render 100% unclipped. Zero new `@Test` methods, zero KDoc comments, and zero durable Markdown doc edits.
- Verification run (JDK `21.0.11`):
  - `./gradlew :app:recordRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 23s`).
  - `./gradlew :app:verifyRoborazziPreDebug --rerun-tasks --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 57s`; `results-summary.json`: `total=60, recorded=0, added=0, changed=0, unchanged=60`).
  - `./gradlew assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 20s`).
  - `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 34s`, configuration cache reused; `:app:testPreDebugUnitTest` `93/93`, `0` failed, `0` skipped; `0` lint warnings on `MmWeatherInfo.kt`).
  - `./gradlew :app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon`: PASS (`BUILD SUCCESSFUL in 54s`, `0` Dokka warnings).
- Files or artifacts updated: `MmWeatherInfo.kt`, `app/src/test/snapshots/com.martorell.albert.meteomartocompose.ui.designsystem.components.MmWeatherInfoKt.MmWeatherInfoPalettesPreview.Dynamic_Palettes_Palettes_H1600dp_WITH_BACKGROUND.png` (replaced clipped PNG; exact `60` PNGs), `feature_list.json`, `PROGRESS.md`.
- Next best step: Independent re-validation by `workflow-validator` in an isolated git worktree (`Iteration 2`).

### Session 029

- Date: `2026-11-25`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete independent validation (Iteration 2), English KDoc documentation, unified Design System docs (`docs/design-system.md`), atomic consolidation, and PR publication for `design-system-components-alignment` (Issue `#12`).
- Completed: Executed independent 4-level validation in `.worktrees/val-design-system-components-alignment-i2` (`workflow-validator` returned `accept` across all 4 levels: Finding 1 unclipped `MmWeatherInfoPalettesPreview` `_H1600dp` visually verified, `WeatherThemePaletteTest` `3/3 KEEP`, uncached `60/60` Roborazzi `unchanged`, live `emulator-5554` Light & OS Dark Mode cold launches `0` crashes); ran `workflow-documenter` (`flash`) in `.worktrees/doc-design-system-components-alignment` adding English KDoc (`+423/-0`) to all 16 Design System `.kt` files (`d5d2a92`); verified post-KDoc `compilePreDebugKotlin :app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon` (`0` warnings); authored unified `docs/design-system.md` (Option A from PR #11), updated `docs/testing_strategy_guide.md` (`36` -> `60` PNGs + `@MmDynamicPalettesPreview` + `RoborazziPreviewTester`), `README.md`, `spec.md` (`[x]`, `accepted`), `validation-report.md`, `feature_list.json` (`accepted`), and `PROGRESS.md`; consolidated with atomic layer commits and published PR targeting `feature/MM-02-design-system`.
- Verification run: Independent validator Iteration 2 re-ran `:app:verifyRoborazziPreDebug --rerun-tasks --no-daemon` (`60/60 unchanged`), `assemblePreDebug --no-daemon`, `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`93/93`, `0` lint warnings on all 23 touched `.kt` files & 2 new strings), `:domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`1/1`, `3/3`, `3/3`), `:app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon` (`0` warnings), and live `emulator-5554` Light & OS Dark Mode cold launches; orchestrator verified post-KDoc `compilePreDebugKotlin :app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon` (`BUILD SUCCESSFUL in 1m 38s`, `0` warnings).
- Files or artifacts updated: 16 KDoc-enriched Design System `.kt` files, `strings.xml`, 6 caller compatibility `.kt` files, `WeatherThemePaletteTest.kt`, `app/src/test/snapshots/` (`60` PNGs), `docs/design-system.md`, `docs/testing_strategy_guide.md`, `README.md`, `docs/features/design-system-components-alignment/spec.md`, `docs/features/design-system-components-alignment/validator/validation-report.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review & merge of the `design-system-components-alignment` PR into `feature/MM-02-design-system` (verify `Quality Gate` and `Design System CI` are green), then start `navigation-shell-unification`.

### Session 030

- Date: `2026-11-26`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Apply PR #13 Review Round #1 (`review-fix` Mode) Finding 1 (Option B — Decouple `MmNavigation` from `NavDestination`) for `design-system-components-alignment` in isolated worktree `.worktrees/impl-design-system-components-alignment-r1` (`wt/impl-design-system-components-alignment`).
- Completed:
  - **`MmNavigation.kt`**: Removed `currentRoute: NavDestination?` parameter and all `androidx.navigation.*` imports (`NavDestination`, `hasRoute`, `hierarchy`); promoted `isItemSelected: (MmNavigationItem) -> Boolean` to a required parameter before `modifier: Modifier = Modifier` per `design-system-governance` §1 (`items`, `isItemSelected`, `onItemClick`, `modifier`, optional slots, trailing `content`); updated `MmNavigationPreview()` to drop `currentRoute = null` while preserving `isItemSelected = { it.route == "city" }` (`0` visual change); removed the stale `@param currentRoute` KDoc tag without authoring new KDoc (deferred to `workflow-documenter`).
  - **`Navigation.kt`**: Replaced `currentRoute = currentDestination` with `isItemSelected = { item -> currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true }`, reusing the existing `hasRoute` and `hierarchy` imports, and removed the unused `nestedScroll` import.
  - **Strict Boundaries**: Zero edits to `spec.md`, `docs/design-system.md`, or any snapshot PNG (`60/60 unchanged`); zero new `@Test` methods.
- Verification run (JDK `21.0.11`):
  - `.\gradlew.bat assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 36s`; `0` compiler warnings on modified files).
  - `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 18s`, configuration cache entry stored; `:app:testPreDebugUnitTest` `93/93` = `33` pure JVM unit tests + `60` Roborazzi previews, `0` failed, `0` skipped; `lint-results-preDebug.xml`: `0` warnings on `MmNavigation.kt` and `Navigation.kt`).
  - `.\gradlew.bat :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 17s`; `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3` = `7/7`, `0` failed, `0` skipped).
  - `.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 57s`; `results-summary.json`: `total=60, recorded=0, added=0, changed=0, unchanged=60`).
  - `.\gradlew.bat :app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 27s`; `0` Dokka warnings).
  - Hygiene: `0` `androidx.navigation` matches in `MmNavigation.kt`; `0` snapshot PNG diffs; `0` edits to `spec.md` or `docs/design-system.md`.
- Files or artifacts updated: `app/src/main/java/com/martorell/albert/meteomartocompose/ui/designsystem/components/MmNavigation.kt`, `app/src/main/java/com/martorell/albert/meteomartocompose/ui/navigation/Navigation.kt`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent validation by `workflow-validator` in an isolated git worktree, followed by `workflow-documenter` KDoc refinement and Stage 5 `docs/design-system.md` consolidation before pushing the PR #13 Review Round #1 delta.

### Session 031

- Date: `2026-11-26`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete PR #13 Review Round #1 (`review-fix` Mode) independent re-validation (Iteration 3), KDoc audit, incremental atomic consolidation, and push for `design-system-components-alignment` (Issue `#12`).
- Completed: Executed independent validation in `.worktrees/val-design-system-components-alignment-r1` (`workflow-validator` returned `accept`, Iteration `3 — PR #13 Review Round #1`, `spec.md` & `60` Roborazzi PNGs untouched, `0` `androidx.navigation` imports in `MmNavigation.kt`); ran `workflow-documenter` (`flash`) in `.worktrees/doc-design-system-components-alignment-r1` confirming `MmNavigation.kt` KDoc already accurately documents the decoupled `isItemSelected` signature with `0` edits needed; synced `docs/design-system.md#L88` (`decoupled isItemSelected predicate (zero NavDestination coupling)`), persisted `validation-report.md`, restored `feature_list.json` (`status: "accepted"`), updated `PROGRESS.md`, consolidated the Round #1 delta via atomic commits, pushed to `origin/feature/design-system-components-alignment`, cleaned temporary worktrees/`wt/*` branches, and returned root workspace to `feature/MM-02-design-system`.
- Verification run: Independent validator Iteration 3 re-ran `assemblePreDebug --no-daemon` (`1m 28s`), `:app:verifyRoborazziPreDebug --rerun-tasks --no-daemon` (`60/60 unchanged`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`93/93`, `0` lint warnings on `MmNavigation.kt`, `Navigation.kt`, and all `23` cumulative touched `.kt` files), `:domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`1/1`, `3/3`, `3/3`), and `:app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon` (`0` warnings); Level 4 `SKIPPED` (`emulator-5554` `package` service unresponsive; zero visual diff and Iteration 2 previously verified cold launches).
- Files or artifacts updated: `MmNavigation.kt`, `Navigation.kt`, `docs/design-system.md`, `docs/features/design-system-components-alignment/validator/pr-review.md`, `docs/features/design-system-components-alignment/validator/validation-report.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Verify CI checks (`Quality Gate` and `Design System CI`) remain green on PR #13, resolve the 6 review threads, and merge PR #13 into `feature/MM-02-design-system` before starting `navigation-shell-unification`.

### Session 032

- Date: `2026-11-26`
- Agent: 🟣 `[ORCHESTRATOR · harness-starter]`
- Goal: Re-slice the pending (`not_started`) modernization backlog in `feature_list.json` into atomic, human-reviewable PR units chained via `depends_on` (preserving all 6 `accepted` features and discovery docs untouched).
- Completed: Split the multi-concern `not_started` entries into `9` atomic, single-concern slices (`navigation-shell-unification`, `auth-splash-overhaul` -> `auth-login-overhaul` -> `auth-terms-overhaul`, `auth-signup-overhaul`, `city-forecast-state-and-palette` -> `city-forecast-screen-and-error-ui` [including `LogoutDialog` via `MmDialog`], `favorites-list-overhaul`, and `high-temp-alert-screen-overhaul`; `15` total entries: `6` `accepted` + `9` `not_started`); created the corresponding `docs/features/<feature-id>/{ui/screens,ui/resources,validator}/` directories, retired empty superseded folders, and added `.gitattributes` (`linguist-generated=true` for Roborazzi snapshots, Room schemas, and validator reports).
- Verification run: Validated `feature_list.json` JSON syntax, DAG acyclicity, `depends_on` reference integrity, and `docs/features/<feature-id>/` directory parity.
- Files or artifacts updated: `feature_list.json`, `PROGRESS.md`, `.gitattributes`, `docs/features/<new-feature-id>/{ui/screens,ui/resources,validator}/`.
- Next best step: Start `navigation-shell-unification` once PR #13 is merged into `feature/MM-02-design-system`.

### Session 033

- Date: `2026-11-27`
- Agent: 🔵 `[PLANNER · workflow-planner]`
- Goal: Produce the unified implementation specification for `navigation-shell-unification` (Issue `#14`).
- Completed: Audited `MainActivity.kt`, `ui/AppState.kt`, `ui/AppShellState.kt`, `ui/FabState.kt`, `ui/navigation/{Navigation,NavigationUtils,HomeNavGraph,authSubGraph,favoriteSubGraph}.kt`, `ui/navigation/shared/{BottomBarUtils,FabCustom,TopAppBarCustom}.kt`, `MmNavigation.kt`, `MainViewModel.kt`, `FndDesignSystemViewModel.kt`, all feature screens/ViewModels, `NotificationServiceImpl.kt`, `AppConstants.kt`, `strings.xml`, and existing tests. Authored and trimmed (Option 1 human checkpoint) `docs/features/navigation-shell-unification/spec.md` strictly to the atomic navigation shell and route contract slice: canonical `ui.navigation` consolidation (`Destinations.kt`, `@Immutable TopLevelRoute.kt`, deterministic `AppShellState` + `@Immutable AppShellChrome`, `@Stable AppState` with `windowSizeClass`, intent-driven navigation methods, and preserved `FabState` delegation), removal of duplicate `DashboardScreens.Favorites` in `favoriteSubGraph.kt` and unused `AuthScreens.Splash`, unified ID-only `DashboardScreens.CityForecast(cityName: String? = null)` contract compatible with both `FavoritesDetailViewModel.CITY_NAME_ARG` (`"cityName"`) and downstream forecast state unification, `collectAsStateWithLifecycle()` in `Navigation.kt`, stateless `TopAppBarCustom` decoupled from `AppState`/`hiltViewModel` with `@MmPreview`/`@MmDevicePreview`, a pure-JVM Closed Test Plan (`AppShellStateTest.kt` with `2` cohesive `@Test` methods, zero MockK, zero Robolectric), KDoc deferral for `workflow-documenter`, and Stage 5 `CONSTRAINTS.md` consolidation. Preserved `MainActivity.kt`, `AndroidManifest.xml`, `ui/FabState.kt`, and `ui/navigation/shared/FabCustom.kt` untouched and recorded deferred follow-ups in `feature_list.json` (`auth-splash-overhaul`, `city-forecast-screen-and-error-ui`, `high-temp-alert-screen-overhaul`), with `navigation-shell-unification.status` -> `"in_progress"`.
- Verification run: Read-only codebase audit, JSON validity verification, and scope/hygiene boundary review (zero `.kt`, `.kts`, `.xml`, `.java`, or snapshot files modified).
- Files or artifacts updated: `docs/features/navigation-shell-unification/spec.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review of `docs/features/navigation-shell-unification/spec.md` (`require_review_after: "planner"`), then hand off to `workflow-implementer` in an isolated git worktree.

### Session 034

- Date: `2026-11-27`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Implement `navigation-shell-unification` (Issue `#14`) strictly per `docs/features/navigation-shell-unification/spec.md` §6 in isolated worktree `.worktrees/impl-navigation-shell-unification` (`wt/impl-navigation-shell-unification`).
- Completed:
  - **Type-Safe Destinations & `TopLevelRoute` (`ui/navigation/`)**: Created `Destinations.kt` (deleting `NavigationUtils.kt`) with `SubGraphs` (`Auth`, `Dashboard`), `AuthScreens` (`Login`, `Terms`, `SignUp` — removed unused `Splash`), unified `DashboardScreens.CityForecast(val cityName: String? = null)` (`isFavoriteDetail`, `companion object { fun fromCityName(...) }`), `DashboardScreens.Favorites`, `DashboardScreens.HighTemperatureAlert(val temperature: Double)`, and reified `NavHostController.navigatePoppingUpToStartDestination<T>(route)` (eliminating `SubGraphs.FavoritesGraph` and `FavoritesScreens`); created `@Immutable TopLevelRoute.kt` (deleting `shared/BottomBarUtils.kt`).
  - **Deterministic `AppShellState` & `@Stable AppState` (`ui/navigation/`)**: Moved/refactored `ui/AppShellState.kt` -> `ui/navigation/AppShellState.kt` (`@Immutable AppShellChrome`, `internal sealed interface ShellDestination`, exhaustive `resolveChrome`/`isTopLevelRouteSelected`, proactive `hasRoute<T>()` classification, bottom `NAV_OPTIONS`); moved/refactored `ui/AppState.kt` -> `ui/navigation/AppState.kt` (`@Stable`, `windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass`, `currentBackStackEntry`, `shellChrome`, `isTopLevelRouteSelected` reactive + entry-scoped overload for non-`@Composable` `MmNavigation` lambda, proactive `dashboardBackStackEntryOrNull`, preserved `FabState` delegation verbatim, intent-driven navigation methods, bottom `NAV_OPTIONS`).
  - **Decoupled `TopAppBarCustom` & Hardened Shell (`ui/navigation/`)**: Refactored `TopAppBarCustom.kt` to be 100% stateless with zero `AppState`/`NavDestination`/`hiltViewModel` coupling, `MmText.TitleLarge`, `AutoMirrored` icons, explicit `TopAppBarDefaults.topAppBarColors`, and `@MmPreview`/`@MmDevicePreview` previews; updated `Navigation.kt` (`collectAsStateWithLifecycle()` on `mainViewModel.state` & `designSystemViewModel.fontScale`, single `dashboardViewModel` lookup, `LaunchedEffect(currentBackStackEntry?.id)` scroll reset, decoupled `TopAppBarCustom`, `MmNavigation`, preserved Favorite FAB block, removed `favoriteSubGraph`); updated `HomeNavGraph.kt` (unified `DashboardScreens.CityForecast` start destination dispatching `FavoritesDetailScreen` vs. `CityWeatherScreen`, single `DashboardScreens.Favorites` registration, preserved `HighTemperatureAlert` deep link) and `authSubGraph.kt` (intent-driven `AppState` methods); deleted `favoriteSubGraph.kt`.
  - **Closed Test Plan**: Created `AppShellStateTest.kt` (`2` cohesive pure JVM `@Test` methods; `0` MockK, `0` Robolectric).
  - **Strict Hygiene**: Zero edits to `AndroidManifest.xml`, `MainActivity.kt`, `ui/FabState.kt`, `ui/navigation/shared/FabCustom.kt`, `ui/screens/**`, ViewModels, `ui/designsystem/**`, durable docs, or Roborazzi PNGs (`60/60` untouched); zero KDoc authored (deferred to `workflow-documenter`).
- Verification run (JDK `21.0.11`):
  - `.\gradlew.bat assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 19s`; `0` compiler warnings; `app-pre-debug.apk` built).
  - `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 18s`, configuration cache entry stored; `:app:testPreDebugUnitTest` `95/95` = `35` pure JVM unit tests + `60` Roborazzi previews, `0` failed, `0` skipped; `lint-results-preDebug.xml` `0` warnings on all 9 touched `.kt` files).
  - `.\gradlew.bat :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 19s`; `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3`; `42` total pure JVM unit tests).
  - `.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 59s`; `results-summary.json`: `total=60, recorded=0, added=0, changed=0, unchanged=60`).
- Files or artifacts updated: `Destinations.kt`, `TopLevelRoute.kt`, `AppShellState.kt`, `AppState.kt`, `TopAppBarCustom.kt`, `Navigation.kt`, `HomeNavGraph.kt`, `authSubGraph.kt`, `AppShellStateTest.kt`; deleted `NavigationUtils.kt`, `shared/BottomBarUtils.kt`, `ui/AppShellState.kt`, `ui/AppState.kt`, `favoriteSubGraph.kt`; updated `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent 4-level validation by `workflow-validator` in an isolated git worktree.

### Session 035

- Date: `2026-11-27`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Apply Repair Pass 1 (Iteration 1 Finding — Mandatory REVISE Trigger #15 Dead Code) for `navigation-shell-unification` (Issue `#14`) in isolated worktree `.worktrees/impl-navigation-shell-unification` (`wt/impl-navigation-shell-unification`).
- Completed:
  - **`AppState.kt`**: Deleted the unused 1-argument `@Composable fun isTopLevelRouteSelected(route: Any): Boolean` overload (`-4` lines), retaining only the actively used `fun isTopLevelRouteSelected(entry: NavBackStackEntry?, route: Any): Boolean` called from `Navigation.kt`. Kept `Navigation.kt`, `spec.md`, `AppShellStateTest.kt`, and all other files untouched (`0` unused imports, `0` KDoc added, `0` new `@Test` methods).
- Verification run (JDK `21.0.11`):
  - `git grep -n "isTopLevelRouteSelected" -- app/src/`: PASS (only the 2-arg `AppState.isTopLevelRouteSelected(entry, route)` exists).
  - `.\gradlew.bat assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 41s`; `0` compiler warnings).
  - `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 8s`, configuration cache reused; `:app:testPreDebugUnitTest` `95/95` = `35` pure JVM unit tests + `60` Roborazzi previews, `0` failed, `0` skipped; `lint-results-preDebug.xml` `0` warnings on `AppState.kt`).
  - `.\gradlew.bat :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 18s`; `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3`; `42` total pure JVM unit tests).
  - `.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 50s`; `results-summary.json`: `total=60, recorded=0, added=0, changed=0, unchanged=60`).
- Files or artifacts updated: `app/src/main/java/com/martorell/albert/meteomartocompose/ui/navigation/AppState.kt`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent re-validation (Iteration 2) by `workflow-validator` in an isolated git worktree.

### Session 036

- Date: `2026-11-27`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete independent 4-level validation (Iteration 2), concise English KDoc documentation, durable constraint update, atomic consolidation, and PR publication for `navigation-shell-unification` (Issue `#14`).
- Completed: Executed independent validation Iteration 2 in `.worktrees/val-navigation-shell-unification-i2` (`workflow-validator` returned `accept` across all 4 levels: Finding 1 Trigger #15 dead code resolved, `AppShellStateTest` `2/2 KEEP`, uncached `60/60` Roborazzi `unchanged`, live `emulator-5554` Probes 4A Activity recreation + 4B LMK `am kill` passed across all 6 destinations `CityForecast(null)`, `Favorites`, `CityForecast("Mountain View")`, `HighTemperatureAlert(38.5)`, `AuthScreens.Terms`, `AuthScreens.SignUp` + Logout teardown with `0` crashes); ran `workflow-documenter` (`flash`) in `.worktrees/doc-navigation-shell-unification` adding concise English KDoc (`+21/-0`, `680ea51`) to `Destinations.kt`, `TopLevelRoute.kt`, `AppShellState.kt`, `AppState.kt`, and `TopAppBarCustom.kt`; audited KDoc-only diff and verified post-KDoc `compilePreDebugKotlin`; persisted `docs/features/navigation-shell-unification/validator/validation-report.md`, updated `spec.md` (`[x]`, `accepted`), `CONSTRAINTS.md`, `feature_list.json` (`accepted`), and `PROGRESS.md`; consolidated with atomic layer commits and published PR targeting `feature/MM-02-design-system`.
- Verification run: Independent validator Iteration 2 re-ran `assemblePreDebug --no-daemon` (`1m 46s`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`95/95`, `0` lint warnings on all 9 touched `.kt` files), `:domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`1/1`, `3/3`, `3/3`), `:app:verifyRoborazziPreDebug --rerun-tasks --no-daemon` (`60/60 unchanged`), and live `emulator-5554` Probes 4A/4B across all 6 destinations; orchestrator verified post-KDoc `compilePreDebugKotlin --no-daemon` on JDK `21.0.11`.
- Files or artifacts updated: 5 KDoc-enriched navigation `.kt` files, `Navigation.kt`, `HomeNavGraph.kt`, `authSubGraph.kt`, `AppShellStateTest.kt`, `docs/features/navigation-shell-unification/spec.md`, `docs/features/navigation-shell-unification/validator/validation-report.md`, `CONSTRAINTS.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review & merge of the `navigation-shell-unification` PR into `feature/MM-02-design-system` (verify `Quality Gate` is green), then start `auth-splash-overhaul` (or parallel wave with independent `auth-signup-overhaul` / `city-forecast-state-and-palette`).

### Session 037

- Date: `2026-11-27`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Apply PR #15 Review Round #1 (`review-fix` Mode) Finding 1 for `navigation-shell-unification` (Issue `#14`) in isolated worktree `.worktrees/impl-navigation-shell-unification-r1` (`wt/impl-navigation-shell-unification`).
- Completed:
  - **`TopAppBarCustom.kt`**: Imported `androidx.compose.material3.Surface` and wrapped `TopAppBarCustom(...)` in `Surface(color = MeteoMartoTheme.colors.background)` inside both `TopAppBarCustomTopLevelPreview()` and `TopAppBarCustomDetailPreview()` so Light Mode (`DayBaselinePalette` `#F8FAFC`) and Dark Mode (`NightPalette` `#0B1120`) render with unmistakable contrast behind the transparent `TopAppBar`. Preserved production `TopAppBarCustom(...)`, its existing KDoc comment, and `containerColor = Color.Transparent` untouched.
  - **Strict Boundaries**: Zero edits to `spec.md`, durable Markdown docs (Finding 2 reserved for `workflow-orchestrator` Stage 5), or Roborazzi snapshots (`60/60` untouched); zero new `@Test` methods.
- Verification run (JDK `21.0.11`):
  - `.\gradlew.bat assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 31s`; `0` compiler warnings).
  - `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 12s`, configuration cache entry stored; `:app:testPreDebugUnitTest` `95/95` = `35` pure JVM unit tests + `60` Roborazzi previews, `0` failed, `0` skipped; `lint-results-preDebug.xml` `0` warnings on `TopAppBarCustom.kt`).
  - `.\gradlew.bat :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 19s`; `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3`; `42` total pure JVM unit tests).
  - `.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m`; `results-summary.json`: `total=60, recorded=0, added=0, changed=0, unchanged=60`).
- Files or artifacts updated: `app/src/main/java/com/martorell/albert/meteomartocompose/ui/navigation/shared/TopAppBarCustom.kt`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent re-validation (Iteration 3 — PR #15 Review Round #1) by `workflow-validator` in an isolated git worktree, followed by Stage 5 durable documentation (`docs/navigation-shell.md` & `README.md`) by `workflow-orchestrator`.

### Session 038

- Date: `2026-11-27`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete PR #15 Review Round #1 (`review-fix` Mode) independent re-validation (Iteration 3), durable navigation shell documentation (`docs/navigation-shell.md` + `README.md`), incremental atomic consolidation, and push for `navigation-shell-unification` (Issue `#14`).
- Completed: Executed independent validation Iteration 3 in `.worktrees/val-navigation-shell-unification-r1` (`workflow-validator` returned `accept` across all 4 levels: Finding 1 `TopAppBarCustom` preview `Surface(color = MeteoMartoTheme.colors.background)` verified, `spec.md` & `60/60` Roborazzi snapshots untouched, `0` production runtime delta preserving Iteration 2 live `emulator-5554` Probes 4A/4B across all 6 destinations); confirmed existing `TopAppBarCustom` KDoc requires zero edits (only private `@Preview` functions changed); authored `docs/navigation-shell.md` (component map, Mermaid architecture diagram, `AppState` vs `AppShellState`, unified `CityForecast` route contract, chrome matrix, stateless `TopAppBarCustom`, `TopAppBarState` scroll reset, and `collectAsStateWithLifecycle()`) and linked it from `README.md`; persisted `validation-report.md`, restored `feature_list.json` (`status: "accepted"`), updated `PROGRESS.md`, consolidated Round #1 delta via atomic commits, pushed to `origin/feature/navigation-shell-unification`, cleaned temporary worktrees/`wt/*` branches, and returned root workspace to `feature/MM-02-design-system`.
- Verification run: Independent validator Iteration 3 re-ran `assemblePreDebug --no-daemon` (`1m 23s`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`95/95`, `0` lint warnings on `TopAppBarCustom.kt` and all 9 cumulative touched `.kt` files), `:domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`1/1`, `3/3`, `3/3`), and `:app:verifyRoborazziPreDebug --rerun-tasks --no-daemon` (`60/60 unchanged`).
- Files or artifacts updated: `TopAppBarCustom.kt`, `docs/navigation-shell.md`, `README.md`, `docs/features/navigation-shell-unification/validator/pr-review.md`, `docs/features/navigation-shell-unification/validator/validation-report.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Verify `Quality Gate` stays green on PR #15, resolve the 5 review threads, and merge PR #15 into `feature/MM-02-design-system` before starting `auth-splash-overhaul` (or parallel wave with independent `auth-signup-overhaul` / `city-forecast-state-and-palette`).

### Session 039

- Date: `2026-11-27`
- Agent: 🔵 `[PLANNER · workflow-planner]`
- Goal: Produce the unified implementation specification for `auth-splash-overhaul` (Issue `#16`).
- Completed: Inspected `AndroidManifest.xml`, `MainActivity.kt`, `MainViewModel.kt`, `Navigation.kt`, `AppState.kt`, `AppShellState.kt`, `SplashUI.kt`, `MeteoMartoComposeLayout.kt`, `FndDensityProvider.kt`, `DesignSystem.kt`, `FndColors.kt`, `FndDimensions.kt`, `FndTypography.kt`, `MmScaffold.kt`, `MmText.kt`, `MmPreview.kt`, `AppConstants.kt`, `SplashInteractors.kt`, `UserLoggedUseCase.kt`, `SplashModule.kt`, `AuthRepositoryImpl.kt`, `AccountServiceImpl.kt`, `strings.xml`, `dimens.xml`, `ic_splash.xml`, `ic_logo.webp`, `FakeAuthSources.kt`, `MainDispatcherRule.kt`, existing ViewModel tests, and the Stitch reference `docs/ui/screens/meteomarto_splash_welcome/{screen.png,code.html}`. Authored and refined (human checkpoint) `docs/features/auth-splash-overhaul/spec.md` specifying: (1) Stitch-aligned `SplashScreen` / stateless `SplashContent` using text-free `R.drawable.ic_logo` under static `DayBaselinePalette` (`MmScaffold`, `MmText.HeadlineMedium` with existing localized `R.string.login_title` — intentionally omitting Stitch's fabricated `"DYNAMIC FORECASTS & RADAR"` subtitle so `strings.xml` stays untouched — `safeDrawingPadding()`, token-only radial atmospheric backdrop, `graphicsLayer` halo pulse, pill `LinearProgressIndicator`, `@MmPreview` + `@MmDevicePreview`, removing orphaned `SplashUI.kt`, `ic_splash.xml`, and `R.dimen.standard_height`); (2) passive `MainViewModel` with `@Immutable sealed interface MainUiState`, `stateIn(SharingStarted.Lazily)` (preventing >5s background restarts from resetting `NavHost.startDestination`), `SavedStateHandle` process-death restoration (`KEY_STARTUP_RESOLVED`), and scheme-validated cold deep-link delay bypass (`skipSplashDelay()`); (3) single root `MeteoMartoComposeLayout(fontScale = fontScale)` and hoisted `appState: AppState = rememberAppState()` in `Navigation.kt`; (4) Activity/Manifest edge-to-edge hardening (`adjustResize`, `window.isNavigationBarContrastEnforced = false` after `enableEdgeToEdge()`); and (5) pure-JVM Closed Test Plan (`MainViewModelTest.kt` with `2` cohesive `@Test` methods, `MainDispatcherRule`, `FakeAuthRepository`, `SavedStateHandle`, Turbine, `0` MockK, `0` Robolectric, `0` Roborazzi snapshot edits). Updated `feature_list.json` (`auth-splash-overhaul.status` -> `"in_progress"`).
- Verification run: Read-only repository audit, visual Stitch/WebP inspection, `git grep` orphan verification, and JSON/spec structure check (zero `.kt`, `.kts`, `.xml`, `.java`, or snapshot files modified).
- Files or artifacts updated: `docs/features/auth-splash-overhaul/spec.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review of `docs/features/auth-splash-overhaul/spec.md` (`require_review_after: "planner"`), then hand off to `workflow-implementer` in an isolated git worktree.

### Session 040

- Date: `2026-11-30`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Implement `auth-splash-overhaul` (Issue `#16`) in isolated worktree `.worktrees/impl-auth-splash-overhaul` (`wt/impl-auth-splash-overhaul`).
- Completed:
  - **Constants & Orphan Resource Cleanup**: Added `SPLASH_DISPLAY_DURATION_MS = 2_000L` to `AppConstants.kt` (no KDoc; deferred to `workflow-documenter`), deleted orphaned `app/src/main/res/drawable/ic_splash.xml` and `SplashUI.kt`, removed orphaned `<dimen name="standard_height">40dp</dimen>` from `dimens.xml`, and kept `strings.xml` untouched (omitting Stitch's fabricated `"DYNAMIC FORECASTS & RADAR"` subtitle).
  - **Activity & Manifest Edge-to-Edge Hardening**: Added `android:windowSoftInputMode="adjustResize"` on `MainActivity` in `AndroidManifest.xml`; updated `MainActivity.kt` to call `enableEdgeToEdge()` followed immediately by `window.isNavigationBarContrastEnforced = false`, removed imperative `viewModel.checkAuthStatus(...)`, and validated `intent?.data?.scheme == AppConstants.DEEP_LINK_SCHEME` to invoke synchronous `viewModel.skipSplashDelay()` before `setContent`.
  - **Passive `MainViewModel`**: Introduced `@Immutable sealed interface MainUiState` (`Loading`, `Authenticated`, `Unauthenticated`), injected `SavedStateHandle`, replaced mutable state + `checkAuthStatus` with passive `flow { ... }.stateIn(viewModelScope, SharingStarted.Lazily, MainUiState.Loading)` recording `KEY_STARTUP_RESOLVED = true` on resolution and bypassing `SPLASH_DISPLAY_DURATION_MS` on `KEY_SKIP_SPLASH_DELAY` or `KEY_STARTUP_RESOLVED` (zero `init {}`, `companion object` at bottom).
  - **Unified Root Layout & Hoisted `rememberAppState()`**: Hoisted `appState: AppState = rememberAppState()` to `Navigation(...)` in `Navigation.kt`, wrapped both `SplashScreen` and extracted `private fun NavigationShell(...)` inside a single root `MeteoMartoComposeLayout(fontScale = fontScale)`, and mapped `MainUiState` exhaustively to `SplashScreen` / `SubGraphs.Dashboard` / `SubGraphs.Auth`.
  - **Stitch Welcome `SplashScreen` / `SplashContent`**: Created `SplashScreen.kt` with `LocalInspectionMode`-guarded `rememberInfiniteTransition` halo pulse (`1.0f..1.08f`, `0.65f..0.95f`), stateless `SplashContent` using `MmScaffold`, token-only radial atmospheric glow `Canvas`, `safeDrawingPadding()`, `widthIn(max = maxContentWidth)` + `verticalScroll`, concentric `graphicsLayer` halo + surface disc + circular `R.drawable.ic_logo`, `MmText.HeadlineMedium(R.string.login_title)`, pill `LinearProgressIndicator` (`R.string.loading_content_description`), and `@MmPreview` + `@MmDevicePreview` wrapped in `MeteoMartoComposeLayout`.
  - **Pure JVM Unit Tests**: Added `userLoggedCallCount` to `FakeAuthRepository` (`FakeAuthSources.kt`) and created `MainViewModelTest.kt` (`2` cohesive `@Test` methods using `MainDispatcherRule(StandardTestDispatcher())`, `FakeAuthRepository`, `SavedStateHandle`, and Turbine verifying passive startup, `SPLASH_DISPLAY_DURATION_MS` gating, deep-link `skipSplashDelay()`, and `SavedStateHandle` process-death restoration at virtual time `0ms`).
- Verification run (JDK `21.0.11`):
  - `.\gradlew.bat assemblePreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 1m 35s`; `app-pre-debug.apk` built; `0` compiler warnings on modified/new files).
  - `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`: PASS (`BUILD SUCCESSFUL in 1m 18s`, configuration cache entry stored; `:app:testPreDebugUnitTest` `97/97` = `37` pure JVM unit tests including `MainViewModelTest` `2/2` + `60` Roborazzi previews, `0` failed, `0` skipped; `lint-results-preDebug.xml` `0` warnings on all modified/new Kotlin/Manifest code).
  - `.\gradlew.bat :domain:test :usecases:test :data:test --no-daemon`: PASS (`BUILD SUCCESSFUL in 22s`; `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3`; `44` total pure JVM unit tests).
  - `.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon`: PASS (`BUILD SUCCESSFUL in 56s`; `results-summary.json`: `total=60, recorded=0, added=0, changed=0, unchanged=60`).
  - Hygiene invariants: `0` `SplashUI`/`ic_splash`/`standard_height`/`checkAuthStatus`/`init {` in `MainViewModel.kt`, `0` inline `Color(0x` or wildcard imports, `0` `io.mockk`/`RobolectricTestRunner`, `0` KDoc comments on KDoc-deferred symbols, `0` edits to untouched adjacent files or snapshots.
- Files or artifacts updated: `AndroidManifest.xml`, `MainActivity.kt`, `AppConstants.kt`, `MainViewModel.kt`, `Navigation.kt`, `SplashScreen.kt`, deleted `SplashUI.kt` & `ic_splash.xml`, `dimens.xml`, `FakeAuthSources.kt`, `MainViewModelTest.kt`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent 4-level validation by `workflow-validator` in an isolated git worktree (with hydrated `app-pre-debug.apk`), followed by Stage 4 KDoc authoring via `workflow-documenter` and Stage 5 `docs/navigation-shell.md` update via `workflow-orchestrator`.


### Session 041

- Date: `2026-11-30`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete independent validation, KDoc documentation, durable navigation documentation, atomic consolidation, and PR publication for `auth-splash-overhaul` (Issue `#16`).
- Completed: Executed independent 4-level validation in `.worktrees/val-auth-splash-overhaul` (`workflow-validator` returned `accept` on Iteration 1: all 18 Mandatory REVISE Triggers passed, `MainViewModelTest` `2/2 KEEP`, uncached `60/60` Roborazzi `unchanged`, `0` lint warnings on all touched code/Manifest files, `"DYNAMIC FORECASTS & RADAR"` omitted & `strings.xml` untouched, Level 4 `SKIPPED` headless with physical Pixel 7a untouched); ran `workflow-documenter` (`flash`) in `.worktrees/doc-auth-splash-overhaul` adding concise English KDoc (`+15/-0`, `0b6f129`) to `MainViewModel.kt`, `SplashScreen.kt`, and `AppConstants.kt`; audited KDoc-only diff and verified post-KDoc `compilePreDebugKotlin` on JDK `21.0.11`; updated `docs/navigation-shell.md`, marked `docs/features/auth-splash-overhaul/spec.md` `[x]`/`accepted`, persisted `docs/features/auth-splash-overhaul/validator/validation-report.md`, updated `feature_list.json` (`accepted`) and `PROGRESS.md`; consolidated via atomic Conventional Commits, removed temporary worktrees/`wt/*` branches, pushed `origin/feature/auth-splash-overhaul`, opened PR targeting `feature/MM-02-design-system`, and returned root workspace to `feature/MM-02-design-system`.
- Verification run: Independent validator re-ran `assemblePreDebug --no-daemon` (`2m 5s`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`1m 19s`, `97/97` `:app`, `0` lint warnings on all touched code/Manifest), uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`2m 14s`, `60/60 unchanged`, `1/1`, `3/3`, `3/3`); orchestrator verified post-KDoc `compilePreDebugKotlin --no-daemon` on JDK `21.0.11`.
- Files or artifacts updated: `AndroidManifest.xml`, `MainActivity.kt`, `AppConstants.kt`, `MainViewModel.kt`, `Navigation.kt`, `SplashScreen.kt`, deleted `SplashUI.kt` & `ic_splash.xml`, `dimens.xml`, `FakeAuthSources.kt`, `MainViewModelTest.kt`, `docs/navigation-shell.md`, `docs/features/auth-splash-overhaul/spec.md`, `docs/features/auth-splash-overhaul/validator/validation-report.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review & merge of the `auth-splash-overhaul` PR into `feature/MM-02-design-system` (verify `Quality Gate` is green), then start `auth-login-overhaul` (or independent `auth-signup-overhaul` / `city-forecast-state-and-palette`).


### Session 042

- Date: `2026-11-30`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Execute full live Level 4 Runtime, Activity Recreation & Process Death validation on `emulator-5554` for `auth-splash-overhaul` (Issue `#16`, PR `#17`) and publish updated validation evidence.
- Completed: Built and installed `app-pre-debug.apk` from `feature/auth-splash-overhaul` (`b2ee0d8`) inside `.worktrees/val-auth-splash-overhaul-l4` strictly onto `emulator-5554` (API `37`, `1080x2400`, physical Pixel 7a untouched); ran independent read-only `workflow-validator` Iteration 2 returning `accept` with all Level 4 probes `PASS` (`0` fatal/binder errors in `logcat`): L4-1 Cold Launch in OS Light & OS Dark Mode (`DayBaselinePalette` `#F8F9FA` pinned, text-free `ic_logo`, `"Welcome to Meteo Marto"`, zero radar subtitle, bottom pill progress bar), L4-2 Cold Deep Link `meteomarto://alert/high-temperature/38.5` bypassing 2s splash (`+400ms`), Probe 4A (`always_finish_activities=1->0`) across `Login`/`Terms`/`SignUp`, Probe 4B (`KEYCODE_HOME` -> `am kill` -> Recents restore with `PID_AFTER != PID_BEFORE`) across `SignUp` (`6365->6965`), `Terms` (`6965->7208` & timed `7208->7428` at `<=1.2s` vs `2.65–3.78s` cold launch), `Login` (`7687->8008`), and `HighTemperatureAlert(38.5)` (`8233->8358`), plus `>5s` background return (`6.2s` on `Terms`) preserving backstack; verified emulator cleanup (`always_finish_activities=0`, `Night mode: no`); removed `.worktrees/val-auth-splash-overhaul-l4` & `wt/val-auth-splash-overhaul-l4`; updated `validation-report.md`, `feature_list.json`, and `PROGRESS.md`; committed and pushed docs-only delta to PR `#17`, and returned root workspace to `feature/MM-02-design-system`.
- Verification run: Live `emulator-5554` Level 4 probe matrix (`11/11` rows `PASS`, `0` crashes in `logcat`); zero production or test source code modified (`b2ee0d8` APK verified directly).
- Files or artifacts updated: `docs/features/auth-splash-overhaul/validator/validation-report.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human review & merge of PR `#17` into `feature/MM-02-design-system` (all 4 validation levels `PASS`).


### Session 043

- Date: `2026-11-30`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Apply PR `#17` Review Round `#1` fixes (`review-fix` mode) for `auth-splash-overhaul` in isolated worktree `.worktrees/impl-auth-splash-overhaul-r1`.
- Completed: (1) Finding 1 — replaced `AppConstants.SPLASH_DISPLAY_DURATION_MS = 2_000L` with `val SPLASH_DISPLAY_DURATION: Duration = 2.seconds`, switched `MainViewModel.kt` to `delay(AppConstants.SPLASH_DISPLAY_DURATION)`, and updated `MainViewModelTest.kt` virtual-time assertions to `Duration` (`1.milliseconds`) while preserving `2/2` `@Test` methods and existing KDoc untouched; (2) Finding 2 — aligned `SplashScreen.kt` visually with Stitch `screen.png` while preserving title-only copy (`R.string.login_title` only, `strings.xml` untouched): removed opaque `160.dp` `INNER_DISC_SIZE` white circle and unused constants, upgraded the backdrop via `Modifier.drawWithCache` with a luminous `surface -> background` center wash, soft warm amber top-left glow (`SunnyFndColors.primaryContainer`), subtle cool sky mid-right glow (`MeteoMartoTheme.colors.primaryContainer`), and gentle warm bottom wash (`SunnyFndColors.secondaryContainer`), replaced the halo behind `ic_logo` with a smooth warm radial fade (`SunnyFndColors.primaryContainer -> SunnyFndColors.secondaryContainer -> Color.Transparent`), raised title weight to `FontWeight.ExtraBold`, and switched the bottom pill `LinearProgressIndicator` to high-contrast `MeteoMartoTheme.colors.onSurface` with balanced bottom spacing inside `safeDrawingPadding()`; (3) verified all JDK `21.0.11` gates and hygiene invariants with zero out-of-scope edits (`60/60` Roborazzi snapshots untouched); updated `feature_list.json` (`status: "passing"`) and `PROGRESS.md`.
- Verification run: `.\gradlew.bat assemblePreDebug --no-daemon` (`PASS` in `1m 29s`, `0` compiler warnings, fresh `app-pre-debug.apk` `74,515,693 B`); `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`PASS` in `1m 16s`, config cache stored, `:app:testPreDebugUnitTest` `97/97` across `17` classes = `37` pure JVM + `60` Roborazzi, `0` failed/skipped, `0` lint warnings on modified code/test lines); `.\gradlew.bat :domain:test :usecases:test :data:test --no-daemon` (`PASS` in `21s`: `1/1`, `3/3`, `3/3`); `.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon` (`PASS` in `1m 7s`, `results-summary.json`: `60/60 unchanged`); hygiene greps (`0` matches for `SPLASH_DISPLAY_DURATION_MS`, `INNER_DISC_SIZE`, `Color(0x`, or wildcard imports).
- Files or artifacts updated: `AppConstants.kt`, `MainViewModel.kt`, `MainViewModelTest.kt`, `SplashScreen.kt`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent 4-level validation (including live emulator screenshot verification of updated `SplashScreen`) by `workflow-validator` in an isolated worktree, followed by Stage 4 `AppConstants.kt` KDoc sync via `workflow-documenter`.


### Session 044

- Date: `2026-11-30`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete PR #17 Review Round #1 (`review-fix` Mode) independent re-validation (Iteration 3), KDoc sync, incremental atomic consolidation, GitHub thread replies, and push for `auth-splash-overhaul` (Issue `#16`).
- Completed: Executed independent 4-level re-validation Iteration 3 in `.worktrees/val-auth-splash-overhaul-r1` (`workflow-validator` returned `accept`: Finding 1 `kotlin.time.Duration` migration and Finding 2 `SplashScreen.kt` Stitch visual alignment verified both statically and visually live on `emulator-5554` via `splash_r1_light.png` & `splash_r1_dark.png`, plus cold deep link `+400ms` and Probe 4B `Terms` `PID 10500 -> 10642` with `0` logcat errors, `spec.md` & `strings.xml` & `60/60` Roborazzi snapshots untouched, physical Pixel 7a untouched); ran `workflow-documenter` (`flash`) in `.worktrees/doc-auth-splash-overhaul-r1` syncing `AppConstants.SPLASH_DISPLAY_DURATION` KDoc (`292f82e`, `+1/-1`); audited KDoc-only diff and verified post-KDoc `compilePreDebugKotlin`; synced `docs/navigation-shell.md`, persisted Iteration 3 `validation-report.md`, restored `feature_list.json` (`status: "accepted"`), updated `PROGRESS.md`, consolidated Round #1 delta via atomic commits, cleaned temporary worktrees/`wt/*` branches, pushed to `origin/feature/auth-splash-overhaul`, replied to PR #17 review threads on GitHub, and returned root workspace to `feature/MM-02-design-system`.
- Verification run: Independent validator Iteration 3 re-ran `assemblePreDebug --no-daemon` (`1m 23s`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`15s`, `0` lint warnings), uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`2m 11s`, `97/97` `:app`, `60/60 unchanged`, `1/1`, `3/3`, `3/3`), live `emulator-5554` visual & Probe 4B verification; orchestrator verified post-KDoc `compilePreDebugKotlin --no-daemon` on JDK `21.0.11`.
- Files or artifacts updated: `AppConstants.kt`, `MainViewModel.kt`, `SplashScreen.kt`, `MainViewModelTest.kt`, `docs/navigation-shell.md`, `docs/features/auth-splash-overhaul/validator/pr-review.md`, `docs/features/auth-splash-overhaul/validator/validation-report.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Human visual review & merge of PR `#17` into `feature/MM-02-design-system` (verify `Quality Gate` stays green and resolve the 3 review threads), then start `auth-login-overhaul` (or independent `auth-signup-overhaul` / `city-forecast-state-and-palette`).


### Session 045

- Date: `2026-11-30`
- Agent: 🟡 `[IMPLEMENTER · workflow-implementer]`
- Goal: Apply PR `#17` Review Round `#2` (`review-fix` Mode) XML-only startup theme fix for `auth-splash-overhaul` in isolated worktree `.worktrees/impl-splash-r2`.
- Completed: Eliminated Android 12+ double-splash / legacy `@mipmap/meteo_marto` icon flash on cold launch (Option 1, zero `.kt` changes): added `<color name="splash_background">#F8F9FA</color>` to `app/src/main/res/values/colors.xml` (preserving all existing colors), set `<item name="android:windowBackground">@color/splash_background</item>` inside `Theme.MeteoMartoCompose` in `app/src/main/res/values/themes.xml`, and created `app/src/main/res/values-v31/themes.xml` setting `android:windowBackground`, `android:windowSplashScreenBackground`, `android:windowSplashScreenAnimatedIcon` (`@android:color/transparent`), and `android:windowLightStatusBar` (`true`); verified all JDK `21.0.11` gates and strict XML-only scope boundaries; updated `feature_list.json` (`status: "passing"`) and `PROGRESS.md`.
- Verification run (JDK `21.0.11`): `.\gradlew.bat assemblePreDebug --no-daemon` (`PASS` in `1m 20s`, fresh `app-pre-debug.apk` `74,515,961 B`); `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`PASS` in `57s`, config cache stored, `:app:testPreDebugUnitTest` `97/97` across `17` classes = `37` pure JVM + `60` Roborazzi, `0` failed/skipped, `lint-results-preDebug.xml` `0` warnings on `splash_background` in `colors.xml`, `values/themes.xml`, and `values-v31/themes.xml`); `.\gradlew.bat :domain:test :usecases:test :data:test --no-daemon` (`PASS` in `19s`: `1/1`, `3/3`, `3/3`); `.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon` (`PASS` in `1m 7s`, `results-summary.json`: `60/60 unchanged`); zero `.kt`, spec, docs, Manifest, `strings.xml`, Gradle, or snapshot PNG changes.
- Files or artifacts updated: `app/src/main/res/values/colors.xml`, `app/src/main/res/values/themes.xml`, `app/src/main/res/values-v31/themes.xml`, `feature_list.json` (`status: "passing"`), `PROGRESS.md`.
- Next best step: Independent 4-level validation (including live emulator cold-launch verification confirming zero `@mipmap/meteo_marto` flash) by `workflow-validator` in an isolated git worktree.


### Session 046

- Date: `2026-11-30`
- Agent: 🟣 `[ORCHESTRATOR · workflow-orchestrator]`
- Goal: Complete PR #17 Review Round #2 (`review-fix` Mode — Option 1 Android 12+ starting-window theme alignment) independent re-validation (Iteration 4), atomic consolidation, and push for `auth-splash-overhaul` (Issue `#16`).
- Completed: Executed independent 4-level re-validation Iteration 4 in `.worktrees/val-splash-r2` (`workflow-validator` returned `accept`: verified XML-only delta `colors.xml` + `values/themes.xml` + `values-v31/themes.xml`, `0` `.kt` changes so Stage 4 `workflow-documenter` N/A, `0` lint warnings on new/modified XML lines, uncached `97/97` `:app` + `60/60` Roborazzi `unchanged` + `7/7` `:domain/:usecases/:data`, and live `emulator-5554` API `37` cold-start captures in both OS Light Mode & OS Dark Mode confirming `non_F8F9FA_samples=0` across `4,400` grid points, crisp dark status-bar icons via `windowLightStatusBar=true`, zero `@mipmap/meteo_marto` icon flash, zero dark flash, seamless Compose `SplashScreen` -> `AuthScreens.Login` transition, `0` logcat errors, physical Pixel 7a untouched); persisted Iteration 4 `validation-report.md`, restored `feature_list.json` (`status: "accepted"`), updated `PROGRESS.md`, consolidated Round #2 delta via atomic commits, removed temporary worktrees/`wt/*` branches, pushed to `origin/feature/auth-splash-overhaul`, posted Round #2 summary comment on PR `#17`, and returned root workspace to `feature/MM-02-design-system`.
- Verification run: Independent validator Iteration 4 re-ran `assemblePreDebug --no-daemon` (`1m 17s`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`39s`, `0` lint warnings on touched XML lines), uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`2m 24s`, `97/97` `:app`, `60/60 unchanged`, `1/1`, `3/3`, `3/3`), and live `emulator-5554` starting-window pixel-sampled verification in both Light & OS Dark Mode.
- Files or artifacts updated: `app/src/main/res/values/colors.xml`, `app/src/main/res/values/themes.xml`, `app/src/main/res/values-v31/themes.xml`, `docs/features/auth-splash-overhaul/validator/pr-review.md`, `docs/features/auth-splash-overhaul/validator/validation-report.md`, `feature_list.json`, `PROGRESS.md`.
- Next best step: Verify `Quality Gate` passes on PR `#17`, resolve the 3 review threads, and merge PR `#17` into `feature/MM-02-design-system` before starting `auth-login-overhaul` (or independent `auth-signup-overhaul` / `city-forecast-state-and-palette`).
