# Feature Brief: forecast-ux-and-screen-transitions

## Goal & Expected User-Visible Behavior
Address three concrete UX and visual polish gaps reported by the developer during live device/emulator review:
1. **Eliminate unnecessary scroll on forecast screens when content fits:** `CityWeatherScreen` (current city forecast) and `FavoritesDetailScreen` (favorite city detail) currently exhibit unwanted vertical scroll even when all content fits comfortably on screen. Keep scroll strictly as a fallback for small screens / large font accessibility (`200%` font scale) without spurious scroll bounce/overflow on standard phone viewports.
2. **Full-screen loading overlay on "Update forecast":** When triggering *"Update forecast"* (`Actualitzar la previsió`), the loading spinner/overlay currently covers only the body content below the top bar, leaving the `MeteoMarto` top bar uncovered/interactive. Extend the loading overlay cleanly so the entire screen (including the top bar area) is covered consistently during refresh.
3. **Screen transition animations:** Add cohesive, Material 3 / Compose Navigation screen transition effects between app destinations (auth transitions, top-level tab switches, and push/pop transitions to detail/alert screens) aligned with `DESIGN.md` motion tokens.

## Technical Context & Constraints
- Follow `DESIGN.md`, `FndMotion` tokens, `edge-to-edge`, `compose-navigation-architecture`, and `design-system-governance` (`CONSTRAINTS.md` invariants preserved).
- Preserve `200%` large-font accessibility and small-viewport usability on `CityWeatherScreen` and `FavoritesDetailScreen` (do not clip content when it genuinely exceeds viewport height).
- Ensure `MmLoadingOverlay` (or shell-level loading state) handles edge-to-edge system bars and prevents top bar interaction while refreshing.
- `UI Involved: yes` — verify Roborazzi golden parity and live emulator Level 4 probes across standard and accessibility/small-screen states.

## Key Verification Expectations
- `node .agents/skills/workflow-validator/scripts/static-audit.mjs --base feature/forecast-ux-and-screen-transitions`
- `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`
- `./gradlew assemblePreDebug` and `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Live emulator Level 4 visual & navigation transition verification.
