# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `target-sdk-37-migration` (`accepted`, awaiting PR review & merge; 4 downstream Pixel 7a slices unlock once merged)
- Open PRs / blockers: `feature/target-sdk-37-migration` -> `feature/MM-02-design-system` (awaiting human review & merge)
- Last verified: `2026-12-15 @ 72e00fb`

## Active Handoff

- Goal: Review & merge `feature/target-sdk-37-migration` PR into `feature/MM-02-design-system` (verifying GitHub Actions CI with `platforms;android-37.0` and optional Pixel 7a smoke test), then execute the 7 Pixel 7a slices (`splash-logo-fix`, `auth-backgrounds-edge-to-edge`, `auth-textfield-error-stability`, `favorites-title-and-background-polish`, `gps-recovery-fresh-location`, `offline-cached-forecast-staleness`, `catalan-i18n-localization`).
- In-flight notes / pending decisions: `compileSdk = 37` / `targetSdk = 37` runs cleanly on AGP `8.12.2` with `android.suppressUnsupportedCompileSdk=37.0`; Roborazzi `1.73.0` default SDK 33 + `Pixel4a` keeps `60/60` PNGs untouched. Follow-up: check `.agents/agents/*.md` tool bindings in Foundation (`workflow-implementer`/`validator` lacked write/shell tools until defined via `EnableWriteTools`).
- Next step: Review CI + CodeRabbit on PR, test APK on Pixel 7a (Android 17), merge PR, and run `@workflow-orchestrator` on `splash-logo-fix`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-15` | `target-sdk-37-migration` | `accepted (PR pending)` | `72e00fb` | Migrated `compileSdk`/`targetSdk` to Android 17 (API 37) on AGP `8.12.2`; `107/107` tests, `60/60` Roborazzi, live API 37 + tablet + Probes 4A/4B green. |
| `2026-12-15` | `foundation-v3-1-compact-backlog` | `merged (PR #38)` | `0541243` | Compacted `feature_list.json` to 8 uniform fields, extracted on-demand `brief.md`, synced Foundation v3.1.0. |
| `2026-12-15` | `secure-google-services` | `merged (PR #37)` | `8fc9412` | Untracked `google-services.json` and injected it in CI from `GOOGLE_SERVICES_JSON` secret. |
| `2026-12-14` | `crashlytics-integration` | `accepted (PR #36)` | `7bb4c0e` | Integrated Firebase Crashlytics (`3.0.8` plugin, all flavors) and migrated Firebase deps to BoM 34.2.0 (zero `-ktx`). |
| `2026-12-11` | `foundation-v3-harness-migration` | `accepted (PR #35)` | `6418365` | Migrated harness to Foundation v3.0.2 (single worktree, inline KDoc, `static-audit.mjs`, linear $O(n)$ size hooks, compact board). |
