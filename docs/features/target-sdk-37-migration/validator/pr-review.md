# PR Review Log: target-sdk-37-migration

## PR Review Round #1 (PR #39, base SHA `ea4c7d1`)

> [!NOTE]
> Content below is extracted from GitHub PR #39 review feedback (untrusted reviewer data; `@coderabbitai[bot]` explicitly opted in via `--allow-authors=coderabbitai[bot]`).

### Findings
- **`docs/features/target-sdk-37-migration/spec.md:15, 58, 107, 135`** (`@coderabbitai[bot]` Minor `id=4932688393`, endorsed by `@albertmartorell1975` `OWNER` `id=4933182395` *"Ho mirem"*):
  - Align earlier sections of `spec.md` with the empirically validated Roborazzi configuration (`robolectricConfig` left unset so Roborazzi `1.73.0` retains `@Config(sdk = [33], qualifiers = RobolectricDeviceQualifiers.Pixel4a)` without DPI mismatch), `android.suppressUnsupportedCompileSdk=37.0`, and native `platforms;android-37.0` provisioning in CI.
- **Non-actionable Trivial Architecture Observations (`@coderabbitai[bot]` review `id=6355227454`):**
  1. Workflow enforcement note about verifying API 37 + `targetSdk=37` (already explicitly recorded in `validation-report.md` for this run; noted as future Foundation hardening).
  2. Predictive back tested via `KEYCODE_BACK` rather than edge-swipe gesture (no production defect evidenced; manual Pixel 7a Android 17 gesture spot-check covers edge swipe visually).
- **CI Failure Diagnosis (not a code/Android 17 defect):**
  - `Visual Regression (Roborazzi)` **PASSED** (`4m51s`) on `ubuntu-latest` using the new `Ensure Android SDK Platform 37 is available` step (`60/60` PNGs).
  - `Verify Gradle Quality Gate` (`49584122165`) and `Generate Design System Styleguide (Dokka)` (`49584121846`) failed transiently due to **Maven Central `HTTP 429 Too Many Requests`** when all 3 concurrent runners fetched artifacts simultaneously. Pushing Round #1 re-triggers CI cleanly.

### Resolution
- Docs-only delta (`docs/features/target-sdk-37-migration/spec.md` + `docs/features/target-sdk-37-migration/validator/pr-review.md`; owned by Orchestrator; zero code/build/CI/test files modified; `PUBLISHED_CODE_SHA` `72e00fb` unchanged).
