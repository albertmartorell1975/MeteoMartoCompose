# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `1956960`, PR #54 merged)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `favorites-nocturnal-shell-theme` (`in_progress` on `feature/favorites-nocturnal-shell-theme` @ `1956960`; Stage 2 `workflow-implementer` running in `.worktrees/impl-favorites-nocturnal-shell-theme`)
- Open PRs / blockers: None (PR #54 merged into `feature/MM-02-design-system`)
- Last verified: `2026-12-23 @ 1956960`

## Active Handoff

- Goal: Implement `favorites-nocturnal-shell-theme` in `.worktrees/impl-favorites-nocturnal-shell-theme` per approved `spec.md`, then pause at `"implementer"` checkpoint before Stage 3 (`workflow-validator`).
- In-flight notes / pending decisions: `complexity: medium`, `UI Involved: yes`, `0` raster assets, `72/72` Roborazzi preserved (`MmNavigation` untouched).
- Next step: Await `workflow-implementer` completion, set status `"passing"`, and present `"implementer"` checkpoint.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-23` | `forecast-ux-and-screen-transitions` | `merged (PR #54)` | `1956960` | Gated forecast scroll, hoisted edge-to-edge `MmLoadingOverlay` (pointer + keyboard focus lock), unified `MmNavigation` (`NavigationSuiteType.None`), and tuned RTL "Brisa i Boira" transitions + `HighTemperatureAlert` `rememberSaveable` guard (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-22` | `simplify-auth-ui-and-speculative-scaling` | `merged (PR #53)` | `d881c59` | Extracted shared `AuthFormContent` into `AuthFormSupport.kt` and removed unused `UserPreferences`/`FndDesignSystemViewModel`/`FndDensityProvider` + `androidx-datastore-preferences` (`+300/-596`, `131/131` tests, `72/72` Roborazzi, API 37 Probes 4A/4B across 5 screens). |
| `2026-12-22` | `simplify-di-usecases-and-data-contracts` | `merged (PR #52)` | `e08834f` | Deleted 13 dead/single-use UseCase, Interactor, Hilt module, and `SavedState*Store` files; renamed `LocationRoomDataImpl.kt`; pruned dead DAO/DataSource/Repository methods (`+87/-418`, `131/131` JVM tests, PITest `0 SURVIVED`, Room v5 intact). |
| `2026-12-21` | `cleanup-dead-code-and-unused-resources` | `merged (PR #51)` | `af74ba0` | Deleted legacy `ui/theme/*`, 13 obsolete `ic_launcher*` assets, 3 dead `Extensions.kt` helpers, unused `MmSnackbar(...)`, 3 unused EN/CA strings, and 7 legacy colors; trimmed forbidden-zone KDocs (`+5/-442` lines, `72/72` Roborazzi unchanged, `0` blockers). |
| `2026-12-20` | `catalan-i18n-localization` | `merged (PR #50)` | `c0fbe59` | Added `values-ca/strings.xml` (`87/87` Catalan keys incl. `"Ciutats Favorites"`), `translatable="false"` on brand/config strings, Android 13+ `locales_config.xml`, Round #1 `FavoritesDetailViewModel` locale re-format + `SKILL.md` CodeRabbit post-push rule, and Round #2 OpenWeather `@Query("lang")` (`ca`/`en`). |
