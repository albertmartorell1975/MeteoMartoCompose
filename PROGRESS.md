# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `favorites-title-and-background-polish` (`not_started` — Planner checkpoint ready; next ready: `gps-recovery-fresh-location`)
- Open PRs / blockers: None (PR #43 merged @ `5e0b918`; Foundation v3.2.0 synced @ `8607222`)
- Last verified: `2026-12-17 @ 8607222`

## Active Handoff

- Goal: Review & approve `docs/features/favorites-title-and-background-polish/spec.md` (`complexity: low`, 1-file `strings.xml` update + live OS Light/Dark continuity verification, zero Nano Banana assets needed).
- In-flight notes / pending decisions: Planner audited `MainActivity`, `NavigationShell`, `TopAppBarCustom`, `MmNavigation`, `MmScaffold`, and `FavoritesScreen` — zero code-level seams found under `DayBaselinePalette` (`#F8F9FA`); awaiting human approval at `require_review_after: "planner"` before launching Stages 2–5.
- Next step: Developer approves `spec.md` (`[Approve & Proceed]`) -> run Implementer + live Android 17 Validator (OS Light & Dark modes + Probes 4A/4B) -> consolidate & open PR against `feature/MM-02-design-system`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-17` | `forecast-atmospheric-backdrop-unification` | `merged (PR #43)` | `5e0b918` | Unified `AuthAtmosphericBackdrop` & `ForecastAtmosphericBackdrop` into stateless `MmAtmosphericBackdrop` (light `0.85f`/`0.65f`, nocturnal `primaryContainer @ 0.95f` + `secondary @ 0.22f`, `ExtremeAlert` `0.85f`/`0.85f`); `67/67` Roborazzi, `@compiler`, live API 37 authenticated Probes 4A/4B green. |
| `2026-12-16` | `auth-textfield-error-stability` | `merged (PR #42)` | `d705a26` | Made `MmTextField` stateless (zero focus-shake), pruned dead `FndMotion.ErrorShake`/`SpringExpressiveFloat`, and added `AuthFieldSupportingText` on `LoginScreen`/`SignUpScreen` (`Δy = 0 px`, `60/60` Roborazzi, `@compiler`, live API 37 green). |
| `2026-12-16` | `auth-backgrounds-edge-to-edge` | `merged (PR #41)` | `e312adc` | Full-bleed Login/SignUp edge-to-edge backdrop (`applyContentPadding = false`), IME-safe snackbar, clearer KDoc, and stronger morning-mist radial glow; `60/60` Roborazzi, `@compiler`, live API 37 green. |
| `2026-12-15` | `splash-logo-fix` | `merged (PR #40)` | `3773f06` | Restored authentic MeteoMarto sun-cloud-lightning logo (`ic_logo.webp`) and `20%` SplashScreen inset; `100/100` tests, `60/60` Roborazzi, live API 37 cold launch green. |
| `2026-12-15` | `target-sdk-37-migration` | `merged (PR #39)` | `72e00fb` | Migrated `compileSdk`/`targetSdk` to Android 17 (API 37) on AGP `8.12.2`; `107/107` tests, `60/60` Roborazzi, live API 37 + tablet + Probes 4A/4B green. |
