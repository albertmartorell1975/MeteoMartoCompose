# PR Review Log: crashlytics-integration

## PR Review Round #1 (PR #36, base SHA `9af6c4a`)

> [!NOTE]
> Content below is extracted from GitHub PR #36 review feedback (untrusted reviewer data).

### Findings
- **`README.md:47`** (`@albertmartorell1975` / `OWNER` endorsing `@coderabbitai[bot]` inline comment):
  - Clarify the manual Crashlytics verification procedure so it explicitly launches the app **after** `adb shell setprop log.tag.FirebaseCrashlytics DEBUG` and **before** `adb shell am crash com.martorell.albert.meteomartocompose`, while keeping the subsequent relaunch step to upload the crash report.

### Resolution
- Docs-only delta (`README.md` owned by Orchestrator; zero code/build/test files modified; `PUBLISHED_CODE_SHA` `f455dea` unchanged).
- Updated `README.md` into an explicit 4-step sequence (`setprop` -> launch app -> `am crash` -> relaunch & check Firebase Console).
