# Feature Brief: codebase-simplification-anti-overengineering

## Goal & Expected User-Visible Behavior
Execute a dedicated, behavior-preserving codebase simplification pass applying Foundation v3's Anti-Slop & Simplification discipline across `:domain`, `:usecases`, `:data`, and `:app` to remove pre-existing over-engineering, dead code, speculative wrappers, and unnecessary indirection before merging `feature/MM-02-design-system` into `develop`.

## Technical Context & Constraints
- Apply the simplification rules codified in `AGENTS.md`, `.agents/skills/workflow-validator/SKILL.md` (*Anti-Slop & Simplification Lens*), and `architecture-solid-audit.md` Trigger `#15` to pre-existing code (which per-feature diff audits intentionally skip as `[PRE-EXISTING INFO]`):
  - Delete unused symbols, dead helpers, obsolete flags/parameters, and unreferenced resources.
  - Collapse speculative abstractions, single-consumer wrappers, and redundant boilerplate where direct reuse is simpler and clearer.
  - Consolidate genuinely duplicated UI or helper code only when it strictly lowers total complexity.
  - Trim KDoc bloat in forbidden zones (`private`, `@Preview`, `*Test.kt`, DTOs, 1:1 wrappers) while keeping concise (1–3 line) accurate KDoc on public contracts.
- Preserve all Clean Architecture and `CONSTRAINTS.md` invariants (pure `:domain`/`:usecases`, Hilt `@Binds` DIP, `DomainError`/`Result`, passive ViewModel `stateIn`, Process Death `SavedStateHandle`, and zero functional/visual regressions).
- During planning, `workflow-planner` MUST audit the codebase for concrete removable targets and, if independent cleanup areas would create an overly broad PR, slice them into sequential sub-features chained via `depends_on`.

## Captured Audit Candidates (From Prior Feature Reviews)
- **`CityWeatherViewModel` responsibility & size audit (`PR #48` review):** Currently ~536 lines coordinating 6 responsibilities (permissions/GPS dialogs, weather load + offline fallback, connectivity observation, Room/favorites observation, high-temp alert monitoring, logout dialog); evaluate safe simplification or cohesive delegation without risking behavior regressions.
- **`ForecastSuccessBody` / `CityWeatherScreen` unnecessary scroll on Pixel 7a (`PR #48` review):** Audit `showBottomFabClearance` (`72.dp` spacer) + `24.dp` vertical padding so forecast content that fits comfortably on Pixel 7a portrait does not trigger unnecessary vertical scroll, while preserving scrollability for small screens, landscape, and `200%` font scale.
- **Dead code & unused resources spotted in prior validations:** Unused `CityWeatherLocalDataSource.updateCity(...)` / `CityRoomDataSource.updateCity(...)` (zero production callers) and pre-existing unused string resources (`weather_warnings_tab`, `location_rationale_action`, `train_again`).

## Key Verification Expectations
- `node .agents/skills/workflow-validator/scripts/static-audit.mjs --base feature/codebase-simplification-anti-overengineering`
- `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`
- `./gradlew assemblePreDebug` and `./gradlew :app:verifyRoborazziPreDebug --no-daemon` (zero unintended snapshot drift and zero behavioral regressions).
