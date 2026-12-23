# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `1956960`, PR #54 merged)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `favorites-nocturnal-shell-theme` (`accepted` on `feature/favorites-nocturnal-shell-theme` @ `1b3ba7c`; PR #55 Round #1 pushed vs `feature/MM-02-design-system`)
- Open PRs / blockers: PR #55 open vs `feature/MM-02-design-system` (Round #1 complete, awaiting human review & merge)
- Last verified: `2026-12-23 @ 1b3ba7c`

## Active Handoff

- Goal: Human review & merge of `favorites-nocturnal-shell-theme` PR #55 (Round #1 complete) vs `feature/MM-02-design-system`.
- In-flight notes / pending decisions: Round #1 Full 4-Level Validator `ACCEPT` (`5` files, `+28/-3`, `0` blockers/warnings, `122/122` tests, `72/72` Roborazzi unchanged, API 37 zero-flash `DetailContent.Initial` + Logout + Probes 4A/4B, `0` new DropBox ANRs).
- Next step: Review & merge PR #55, then start a clean session for Foundation ANR-visibility hardening + `offload-firebase-auth-startup` / `favorites-detail-hero-transition`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-23` | `favorites-nocturnal-shell-theme` | `accepted (PR #55 · R1)` | `1b3ba7c` | Ambient nocturnal `FavoritesScreen` shell (`AMBIENT_DAY_NIGHT` + `KEY_IS_NIGHT` `SavedStateHandle`), elevated dark `FavoriteItem` cards, "Brisa i Boira" v2 motion, and Round #1 zero-flash `DetailContent.Initial` + live logout `isNight` reset (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-23` | `forecast-ux-and-screen-transitions` | `merged (PR #54)` | `1956960` | Gated forecast scroll, hoisted edge-to-edge `MmLoadingOverlay` (pointer + keyboard focus lock), unified `MmNavigation` (`NavigationSuiteType.None`), and tuned RTL "Brisa i Boira" transitions + `HighTemperatureAlert` `rememberSaveable` guard (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-22` | `simplify-auth-ui-and-speculative-scaling` | `merged (PR #53)` | `d881c59` | Extracted shared `AuthFormContent` into `AuthFormSupport.kt` and removed unused `UserPreferences`/`FndDesignSystemViewModel`/`FndDensityProvider` + `androidx-datastore-preferences` (`+300/-596`, `131/131` tests, `72/72` Roborazzi, API 37 Probes 4A/4B across 5 screens). |
| `2026-12-22` | `simplify-di-usecases-and-data-contracts` | `merged (PR #52)` | `e08834f` | Deleted 13 dead/single-use UseCase, Interactor, Hilt module, and `SavedState*Store` files; renamed `LocationRoomDataImpl.kt`; pruned dead DAO/DataSource/Repository methods (`+87/-418`, `131/131` JVM tests, PITest `0 SURVIVED`, Room v5 intact). |
| `2026-12-21` | `cleanup-dead-code-and-unused-resources` | `merged (PR #51)` | `af74ba0` | Deleted legacy `ui/theme/*`, 13 obsolete `ic_launcher*` assets, 3 dead `Extensions.kt` helpers, unused `MmSnackbar(...)`, 3 unused EN/CA strings, and 7 legacy colors; trimmed forbidden-zone KDocs (`+5/-442` lines, `72/72` Roborazzi unchanged, `0` blockers). |
