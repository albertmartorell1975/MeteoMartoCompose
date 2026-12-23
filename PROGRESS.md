# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `1956960`, PR #54 merged)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `favorites-nocturnal-shell-theme` (`accepted` on `feature/favorites-nocturnal-shell-theme` @ `f3059e8`; pushing & opening PR vs `feature/MM-02-design-system`)
- Open PRs / blockers: None (opening PR for `favorites-nocturnal-shell-theme`)
- Last verified: `2026-12-23 @ f3059e8`

## Active Handoff

- Goal: Human review & merge of `favorites-nocturnal-shell-theme` PR vs `feature/MM-02-design-system`.
- In-flight notes / pending decisions: Full 4-Level Validator `ACCEPT` (`15` files, `+615/-233`, `0` blockers, `122/122` tests, `72/72` Roborazzi unchanged, live API 37 day/night transitions + Probes 4A/4B incl. `KEY_IS_NIGHT` Process Death restoration).
- Next step: Review & merge PR for `favorites-nocturnal-shell-theme` (all queued features in `feature_list.json` are now `accepted`).

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-23` | `favorites-nocturnal-shell-theme` | `accepted` | `f3059e8` | Ambient nocturnal `FavoritesScreen` shell (`AMBIENT_DAY_NIGHT` driven by raw `isNight` + `KEY_IS_NIGHT` `SavedStateHandle`), elevated dark `FavoriteItem` cards (`#242B30`→`#332B66`), and "Brisa i Boira" v2 `FastOutSlowInEasing` motion (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-23` | `forecast-ux-and-screen-transitions` | `merged (PR #54)` | `1956960` | Gated forecast scroll, hoisted edge-to-edge `MmLoadingOverlay` (pointer + keyboard focus lock), unified `MmNavigation` (`NavigationSuiteType.None`), and tuned RTL "Brisa i Boira" transitions + `HighTemperatureAlert` `rememberSaveable` guard (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-22` | `simplify-auth-ui-and-speculative-scaling` | `merged (PR #53)` | `d881c59` | Extracted shared `AuthFormContent` into `AuthFormSupport.kt` and removed unused `UserPreferences`/`FndDesignSystemViewModel`/`FndDensityProvider` + `androidx-datastore-preferences` (`+300/-596`, `131/131` tests, `72/72` Roborazzi, API 37 Probes 4A/4B across 5 screens). |
| `2026-12-22` | `simplify-di-usecases-and-data-contracts` | `merged (PR #52)` | `e08834f` | Deleted 13 dead/single-use UseCase, Interactor, Hilt module, and `SavedState*Store` files; renamed `LocationRoomDataImpl.kt`; pruned dead DAO/DataSource/Repository methods (`+87/-418`, `131/131` JVM tests, PITest `0 SURVIVED`, Room v5 intact). |
| `2026-12-21` | `cleanup-dead-code-and-unused-resources` | `merged (PR #51)` | `af74ba0` | Deleted legacy `ui/theme/*`, 13 obsolete `ic_launcher*` assets, 3 dead `Extensions.kt` helpers, unused `MmSnackbar(...)`, 3 unused EN/CA strings, and 7 legacy colors; trimmed forbidden-zone KDocs (`+5/-442` lines, `72/72` Roborazzi unchanged, `0` blockers). |
