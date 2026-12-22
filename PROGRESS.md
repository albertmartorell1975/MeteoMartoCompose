# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `b494c7f`, PR #53 merged @ `d881c59`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `forecast-ux-and-screen-transitions` (`in_progress`, PR #54 `review-fix` Round #1 — "Brisa i Boira" transitions + CodeRabbit fixes)
- Open PRs / blockers: PR #54 open vs `feature/MM-02-design-system` (blocks queued `favorites-nocturnal-shell-theme` until merged)
- Last verified: `2026-12-22 @ 50d0fa5`

## Active Handoff

- Goal: Execute Stage 6 `review-fix` Round #1 on PR #54 in `.worktrees/impl-forecast-ux-and-screen-transitions` (no Planner; `Implementer -> Validator -> push -> @coderabbitai review`).
- In-flight notes / pending decisions: Applying "Brisa i Boira" motion tokens (`NavTransitions`/`FndMotion`), keyboard/focus lock during `isShellLoading`, `rememberSaveable` `hasEntered` on `HighTemperatureAlertScreen`, and `LogoutConfirmationDialog` loading guard. Queued `favorites-nocturnal-shell-theme` (`depends_on` PR #54) with approved Nano Banana mockups.
- Next step: Wait for `workflow-implementer` Round #1 commit, then run `workflow-validator` (Phase 3A `bug-hunt` -> Phase 3B `qa-verify`).

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-22` | `forecast-ux-and-screen-transitions` | `accepted (PR #54)` | `50d0fa5` | Gated forecast scroll (`derivedStateOf` + deferred `isTopBarCollapsed` lambda), hoisted edge-to-edge `MmLoadingOverlay` over TopAppBar in `NavigationShell`, unified `MmNavigation` via `NavigationSuiteType.None`, and added RTL `FndMotion` screen transitions (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-22` | `simplify-auth-ui-and-speculative-scaling` | `merged (PR #53)` | `d881c59` | Extracted shared `AuthFormContent` into `AuthFormSupport.kt` and removed unused `UserPreferences`/`FndDesignSystemViewModel`/`FndDensityProvider` + `androidx-datastore-preferences` (`+300/-596`, `131/131` tests, `72/72` Roborazzi, API 37 Probes 4A/4B across 5 screens). |
| `2026-12-22` | `simplify-di-usecases-and-data-contracts` | `merged (PR #52)` | `e08834f` | Deleted 13 dead/single-use UseCase, Interactor, Hilt module, and `SavedState*Store` files; renamed `LocationRoomDataImpl.kt`; pruned dead DAO/DataSource/Repository methods (`+87/-418`, `131/131` JVM tests, PITest `0 SURVIVED`, Room v5 intact). |
| `2026-12-21` | `cleanup-dead-code-and-unused-resources` | `merged (PR #51)` | `af74ba0` | Deleted legacy `ui/theme/*`, 13 obsolete `ic_launcher*` assets, 3 dead `Extensions.kt` helpers, unused `MmSnackbar(...)`, 3 unused EN/CA strings, and 7 legacy colors; trimmed forbidden-zone KDocs (`+5/-442` lines, `72/72` Roborazzi unchanged, `0` blockers). |
| `2026-12-20` | `catalan-i18n-localization` | `merged (PR #50)` | `c0fbe59` | Added `values-ca/strings.xml` (`87/87` Catalan keys incl. `"Ciutats Favorites"`), `translatable="false"` on brand/config strings, Android 13+ `locales_config.xml`, Round #1 `FavoritesDetailViewModel` locale re-format + `SKILL.md` CodeRabbit post-push rule, and Round #2 OpenWeather `@Query("lang")` (`ca`/`en`). |
