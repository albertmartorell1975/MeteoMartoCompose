# Validation Report: favorites-detail-hero-transition

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA**: `0efd0e8` (`0efd0e8ee936726a9a854e4f76146d8ba930fdc0`)
> **Published Code SHA**: `e41e8ca` *(verified byte-for-byte code-tree parity with `0efd0e8`)*
> **Mode**: `Full 4-Level` (`complexity: medium`, `UI Involved: yes`)
> **Spec Contract**: `docs/features/favorites-detail-hero-transition/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 6 `Given / When / Then` Acceptance Scenarios verified with real Compose `SharedTransitionLayout` / `sharedBounds` / `sharedElement` choreography (`CONTAINER`, `TITLE`, `ICON`, `TEMPERATURE`) synchronized with `FndMotion.HeroBoundsSpec` (`420ms`) and `HeroFadeEnterSpec` (`60ms + 360ms == 420ms`). Diff is minimal and proportionate (`11` files, `+357 / -54` lines), zero new dependencies, zero `@ExperimentalSharedTransitionApi` leaks in public signatures, and concise accurate KDoc with zero forbidden-zone bloat. |
| **2. Security & Scope Discipline** | `PASS` | Strictly within `favorites-detail-hero-transition` (`WIP=1`): changed files match `spec.md` `Expected File Changes` 1-to-1; zero modifications to `libs.versions.toml`, `app/build.gradle.kts`, `AndroidManifest.xml`, `MmNavigation.kt`, `TopAppBarCustom.kt`, ViewModels, Room schemas, or harness files. Zero secrets, zero Intent/DeepLink regressions, zero PII logged. |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs --base feature/favorites-detail-hero-transition` passed (`0` blockers, `0` warnings, `0` pre-existing info; `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false`). Scoped Gradle verification passed on JDK 21: `FavoriteHeroKeysTest` (`--rerun-tasks`, `1/1`), full `testPreDebugUnitTest` + `lintPreDebug` (`0` Lint issues in all 11 touched files), and `:app:verifyRoborazziPreDebug` (`72/72` Design System snapshots green with `0` snapshot diffs). Clean Architecture/SOLID (incl. Trigger #18 Process Death), Compose Lookahead/Perf (`HeroBoundsTransform` top-level `val`, `remember(content.cities)` unique key calculation, `skipToLookaheadSize()` before `.verticalScroll()`, `zIndexInOverlay` layering), and Memory/Lifecycle lenses all pass. |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Verified live on `emulator-5554` (API 37) against the pre-installed `app-pre-debug.apk`: forward & reverse Hero mid-flight morph screenshots visually inspected (card container, city title, weather icon with radial halo, and temperature gliding in overlay above `0f` container with zero `TopAppBarCustom` overlap, zero white flash, and zero `MmLoadingOverlay` scrim flash), predictive back swipe (canceled + completed), `TopAppBarCustom` Back, non-hero `CityForecast <-> Favorites` fade-through, rapid double-tap guard (`Lifecycle.State.RESUMED` + single Back pop), Arabic RTL (`--locales ar`) & `200%` font scale screenshots inspected with zero clipping, and Probes 4A & 4B (`PID_AFTER != PID_BEFORE`) passed across `FavoritesDetailScreen` (plus post-LMK Back to `FavoritesScreen`), `FavoritesScreen` (with delete confirmation dialog open), and root `CityWeatherScreen`. Zero new crashes and zero new ANRs. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate.

### 2.3 Follow-ups, Spec-Smell Advisories & Non-Blocking Observations (Low / Out-of-Scope)
- **Pre-existing `FavoritesDetailViewModel` loading flag (`Low`, observed visually in Level 4)**: `FavoritesDetailViewModel.kt:120` sets `isLoading = true` before the local Room lookup. Live Level 4 verification on `emulator-5554` confirmed **no visible `MmLoadingOverlay` scrim flash** during the forward Hero morph because Room resolves in ~5–15ms, well before `AnimatedVisibility(SurfaceFadeSpec = 340ms)` becomes perceptible. No change needed.
- **Daytime vs. nocturnal ambient shell coverage note (`Low`)**: During live Level 4 testing on `emulator-5554`, the device's active location (`Horinouchi`, nighttime) exercised the nocturnal `NightPalette` (`#0E1419`) shell end-to-end (Scenario 3). The daytime `DayBaselinePalette` shell path (Scenario 1) shares the exact same `SharedTransitionLayout`, `AppShellState.resolveShellPalette`, `animatedShellBackground`, and `MmAtmosphericBackdrop` wiring and was verified via code inspection, `AppShellStateTest` (`3/3`), and `FavoritesScreenSuccessPreview` / `FavoriteItemPreview`.

### 2.4 ⚠️ Runtime Anomalies (Pre-Existing / Out-of-Scope ANRs & Crashes)
**0 new crashes and 0 new ANRs** occurred during this validation session (`2026-12-26`). However, `run-probe.mjs` surfaced **5 pre-existing DropBox `data_app_anr` entries from `2026-12-24`** stored on the emulator snapshot (all strictly pre-existing and out of scope for `favorites-detail-hero-transition`, with **zero frames** in any of the 11 modified files):

1. **2026-12-24 10:36:08 | PID `18589`** — `Subject`: `Process ProcessRecord{bd7d5ee 18589:com.martorell.albert.meteomartocompose/u0a235} failed to complete startup` | `MainFrames`: `com.google.firebase.sessions.FirebaseSessionsComponent$MainModule$Companion.sessionConfigsDataStore(FirebaseSessionsComponent.kt:148)`.
2. **2026-12-24 10:36:32 | PID `18699`** — `Subject`: `Process ProcessRecord{a9ff589 18699:com.martorell.albert.meteomartocompose/u0a235} failed to complete startup` | `MainFrames`: `kotlinx.coroutines.scheduling.SchedulerCoroutineDispatcher.createScheduler(Dispatcher.kt:112)`.
3. **2026-12-24 10:37:37 | PID `18846`** — `Subject`: `Process ProcessRecord{a6f720a 18846:com.martorell.albert.meteomartocompose/u0a235} failed to complete startup` | `MainFrames`: `android.view.Choreographer.<init>(Choreographer.java:368)`.
4. **2026-12-24 10:48:47 | PID `0`** — `Activity`: `com.martorell.albert.meteomartocompose/.MainActivity` | `Subject`: `Input dispatching timed out (Application does not have a focused window).` | `MainFrames`: `androidx.compose.ui.text.SaversKt.<clinit>(Savers.kt:379)`.
5. **2026-12-24 10:50:15 | PID `20502`** — `Activity`: `com.martorell.albert.meteomartocompose/.MainActivity` | `Subject`: `Input dispatching timed out (Application does not have a focused window).`

- **Scope justification**: All 5 entries pre-date `0efd0e8` by 2 days (`2026-12-24` vs `2026-12-26`) and originate in Firebase Sessions / ART cold-startup class initialization under heavy emulator CPU load; zero stack frames touch any hero transition or navigation file in this feature.
- **Recommended follow-up**: Optional cold-startup audit (`FirebaseSessions` / baseline profile) if startup ANRs ever recur on real devices, and clearing stale emulator DropBox history when refreshing the AVD snapshot.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Inspected `AndroidManifest.xml` (untouched; single `MainActivity` with existing `LAUNCHER` + `meteomarto://alert` deep link, `InitializationProvider` `exported="false"`), all 11 diff files, and Gradle configuration (untouched). No secrets, API keys, PII logging, new Intents/PendingIntents, storage changes, or Bundle payload inflation introduced.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict |
| :--- | :--- | :--- | :---: |
| `FavoriteHeroKeysTest.normalize keyFor and uniqueCityKeys trim whitespace reject blanks produce distinct per-anchor keys and drop duplicate colliding keys` | Trimming/blank-rejection normalization, per-anchor key uniqueness across all 4 `FavoriteHeroAnchor` values, and duplicate trimmed-key exclusion to prevent `SharedTransitionScope` active-key collision crashes. | `FavoriteHeroTransition.kt#L39-L51` (`normalize`, `keyFor`, `uniqueCityKeys`) | `KEEP` |

---

## 3.2 Verification & Edge-Case Audit (SHA `0efd0e8` / Published `e41e8ca`)

| Check / Mechanical Trace Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/favorites-detail-hero-transition` | `Executed` | `PASS` | `0 blockers, 0 warnings, 0 pre-existing info; FILES_AUDITED=11, ADDED_LINES=357, ADDED_TESTS=1, PITEST_REQUIRED=false, SNAPSHOT_VISUAL_AUDIT_REQUIRED=0, ROOM_MIGRATION_CHANGED=false @ 0efd0e8` |
| `[Phase 3A · Trace 1 — Untouched-Caller Ripple Trace]` | `Inspected` | `PASS` | `MmWeatherInfo.kt:55-62,66-72,79-111,131-140` & `ForecastSuccessBody.kt:28-39,71-78` default new modifiers to `Modifier`; untouched `CityWeatherScreen.kt:195-209` & previews omit them; `SharedTransitionLayout` in `Navigation.kt:274-295` sits inside `MmNavigation`'s content slot preserving `NavigationSuiteType`, `TopAppBarCustom`, `MmLoadingOverlay`, `authSubGraph`, and `HighTemperatureAlertScreen`; `AppShellState.resolveDashboardTransitionKind` routes only `FavoritesList <-> FavoriteCityDetail` to `heroContainerEnter()`/`heroContainerExit()`. |
| `[Phase 3A · Trace 2 — SDK Callback & Failure-Path Trace]` | `Inspected` | `PASS` | All 5 hero modifiers in `FavoriteHeroTransition.kt:61-166` short-circuit to `this` when scopes or key are `null`; `FavoritesScreen.kt:115-117,138-140` + `FavoriteHeroKeys.uniqueCityKeys` exclude duplicate colliding keys; `FndMotion.kt:34-37,91-105` aligns `HeroFadeEnterSpec` (`60ms + 360ms == 420ms`) with `HeroBoundsSpec` (`420ms`); `zIndexInOverlay` (`0f` container, `1f` children), `OverlayClip(shape)`, `favoriteHeroIcon` before `.size(...)`, and `favoriteHeroContentSkipLookahead()` before `.verticalScroll()` prevent reflow/clipping; `HomeNavGraph.kt:79-84` guards `goToDetail` with `Lifecycle.State.RESUMED`. |
| `[Phase 3A · Trace 3 — State/Data Continuity & Preview Trace]` | `Inspected` | `PASS` | Frame-0 `CONTAINER` attaches synchronously via `route.cityName`; `FavoritesViewModel` retains `Success` across pop (`WhileSubscribed(5_000L)`); Process Death on `FavoritesDetailScreen` restores from `SavedStateHandle("cityName")` + Room SSOT and degrades cleanly on Back; `FavoriteItem.kt:99-111` `Box(Modifier.weight(1f), Alignment.CenterStart)` preserves tight LTR/RTL + `200%` font scale bounds; standalone `@Preview`s short-circuit hero modifiers cleanly. |
| Scoped Unit Tests (`FavoriteHeroKeysTest --rerun-tasks` + full `testPreDebugUnitTest`) | `Executed` | `PASS` | JDK 21 (`jbr-21.0.11`): `FavoriteHeroKeysTest` (`1/1` executed fresh), `AppShellStateTest` (`3/3`), `FavoritesViewModelTest` (`3/3`), `FavoritesDetailViewModelTest` (`3/3`), all module unit tests `BUILD SUCCESSFUL` (`130/130` tests across `27` suites). |
| Android Lint (`lintPreDebug` XML hunk check) | `Executed` | `PASS` | `lintPreDebug` `BUILD SUCCESSFUL`; `0` Lint issues across all 11 touched files in `app/build/reports/lint-results-preDebug.xml`. |
| Roborazzi Design System Regression (`:app:verifyRoborazziPreDebug --no-daemon`) | `Executed` | `PASS` | `72/72` Design System preview snapshots verified (`failures=0`, `errors=0`, `skipped=0`) with empty `git status --porcelain` (zero snapshot churn). |
| Scoped PITest Mutation Testing | `N/A` | `N/A` | `PITEST_REQUIRED=false` (`static-audit.mjs` manifest: zero edits in pure JVM `:domain` / `:usecases` / `:data` modules). |
| Snapshot PNG Visual Audit | `N/A` | `N/A` | `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0` (zero Roborazzi PNG snapshots changed). |
| Level 4 Live Hero Motion, Predictive Back, Rapid Tap, RTL & `200%` Font Scale (`emulator-5554`, API 37) | `Executed` | `PASS` | Visually verified forward & reverse mid-flight Hero morph frames (`Tokyo` card container + title + icon with dark halo + temperature gliding in overlay, zero `TopAppBarCustom` overlap, zero white/loading flash), predictive back swipe (canceled stays on `Tokyo`, completed returns to `FavoritesScreen`), `TopAppBarCustom` Back, non-hero `CityForecast <-> Favorites` tab switch, rapid double-tap on `Horinouchi` + single Back pop, Arabic RTL (`--locales ar`) mirrored card/detail screenshots, and `200%` font scale (`font_scale=2.0`) screenshots with zero clipping or truncation. |
| Level 4 Probes 4A & 4B + Hygiene Cleanup (`run-probe.mjs`) | `Executed` | `PASS` | All 3 probed destinations passed 4A + 4B (`PID_AFTER != PID_BEFORE`, `0` crashes, `0` new ANRs) + post-LMK Back from `FavoritesDetailScreen` to `FavoritesScreen`. Final `--reset-only` verified `always_finish_activities=0`, `Night mode: no`, `debug.force_rtl=0`, `font_scale=1.0`, `animator_duration_scale=1.0`, app locales `[]`. Worktree remained strictly read-only (`HEAD == 0efd0e8`, empty `git status --porcelain`). |

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `DashboardScreens.CityForecast(cityName = "Tokyo")` (`FavoritesDetailScreen`, nocturnal `NightPalette` detail + post-LMK Back to `FavoritesScreen`) | `PASS` | `PASS` | 4A: `PID 9259 -> 9259`, `0` crashes, `0` new ANRs, exact UI restored (`Tokyo`, `Temps de la ciutat`, all telemetry). 4B: `PID 9259 -> killed=true -> 10254`, `0` crashes, `0` new ANRs, exact UI restored; subsequent Back returned cleanly to `FavoritesScreen` (`Tokyo`, `Horinouchi`) with zero stuck overlays or duplicate-key exceptions. |
| `DashboardScreens.Favorites` (`FavoritesScreen` with `DeleteFavoriteConfirmationDialog` open for `"Tokyo"` via `SavedStateHandle`) | `PASS` | `PASS` | 4A: `PID 10254 -> 10254`, `0` crashes, `0` new ANRs, confirmation dialog (`"Desmarca la ciutat com a favorita"`, `"Segur que vols desmarcar Tokyo com a favorita?"`, `"Cancel·la"`, `"Desmarca"`) restored identically. 4B: `PID 10254 -> killed=true -> 10626`, `0` crashes, `0` new ANRs, dialog restored identically. |
| `DashboardScreens.CityForecast(cityName = null)` (Root `CityWeatherScreen`, `"Horinouchi"`, structural survival check per Shared Navigation Infrastructure Rule) | `PASS` | `PASS` | 4A: `PID 10626 -> 10626`, `0` crashes, `0` new ANRs, `"Horinouchi"` forecast + shell actions restored cleanly. 4B: `PID 10626 -> killed=true -> 11048`, `0` crashes, `0` new ANRs, exact UI restored. |
