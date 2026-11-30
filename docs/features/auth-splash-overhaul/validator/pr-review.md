# PR Review Log: auth-splash-overhaul (PR #17)

## PR Review Round #1

- **Date:** `2026-11-30`
- **PR:** `#17` (`feature/auth-splash-overhaul` -> `feature/MM-02-design-system`)
- **Reviewed Commits:** `b2ee0d8` / `9b4da58`
- **Reviewer:** `@albertmartorell1975` (GitHub inline review comments + visual screenshot comparison)

### Actionable Code & Visual Findings

#### Finding 1 — Convert `delay(Long)` to idiomatic Kotlin `kotlin.time.Duration`
- **Location:** `app/src/main/java/com/martorell/albert/meteomartocompose/ui/MainViewModel.kt:42` (plus `AppConstants.kt:41` and `MainViewModelTest.kt`)
- **Diff Hunk:**
  ```kotlin
  if (!shouldSkipDelay) {
      delay(AppConstants.SPLASH_DISPLAY_DURATION_MS)
  }
  ```
- **Reviewer Instruction:** `"Legacy Long overload can be converted to Duration"`
- **Required Fix:**
  1. In `AppConstants.kt`: replace `const val SPLASH_DISPLAY_DURATION_MS = 2_000L` with `val SPLASH_DISPLAY_DURATION: Duration = 2.seconds` (using `kotlin.time.Duration` and `kotlin.time.Duration.Companion.seconds`). Leave KDoc update to `workflow-documenter` (do not author new KDoc in `workflow-implementer`, or remove stale `in milliseconds` wording only if `workflow-documenter` updates it in Stage 4 — per Stage 7 rule, keep existing KDoc untouched or let `workflow-documenter` update it cleanly in Stage 4).
  2. In `MainViewModel.kt`: call `delay(AppConstants.SPLASH_DISPLAY_DURATION)` (Kotlin `Duration` overload).
  3. In `MainViewModelTest.kt`: update virtual-time assertions to use `Duration` (`advanceTimeBy(AppConstants.SPLASH_DISPLAY_DURATION - 1.milliseconds)` and `advanceTimeBy(1.milliseconds)`), keeping exact `2` `@Test` methods (`0` new tests).

#### Finding 2 — Align `SplashScreen.kt` Visually With Stitch Reference (`docs/ui/screens/meteomarto_splash_welcome/screen.png`) While Keeping Title-Only Copy
- **Location:** `app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/splash/SplashScreen.kt`
- **Reviewer Instruction (with side-by-side live screenshot vs. Stitch `screen.png`):**
  > *"He fet un screenshot del splash screen i no quadra visualment amb lo que tenim al projecte, deixant de banda que no vull que hi ha cap text sense comptar amb el títol de l'app."*
- **Root Causes Observed in Live Screenshot vs. Stitch `screen.png`:**
  1. **Jarring double-circle bullseye around `ic_logo.webp`:** `SplashContent` currently renders an opaque `160.dp` `CircleShape` white disc (`INNER_DISC_SIZE`, `surfaceGlowColor.copy(alpha = 0.85f)`) behind `ic_logo.webp` (`112.dp`), which already has its own soft `#F4F7FA` circular background — creating an unintended grey-circle-inside-white-donut-inside-grey-backdrop look instead of Stitch's seamless soft floating emblem.
  2. **Flat cool grey backdrop instead of Stitch's bright atmospheric center + warm ambient glow:** Current backdrop uses cool `DayBaselineFndColors.primaryContainer` / `secondaryContainer` (`#D6E4F0` / `#E1E8EF`) with faint alpha, missing Stitch's luminous white-to-off-white radial center, soft warm amber top-left atmospheric glow, and soft warm golden radial halo behind the logo.
  3. **Title weight & visual crispness:** Stitch's `"Welcome to Meteo Marto"` uses bold/extra-bold crisp high-contrast ink (`#1A1C1E`), whereas the live screenshot appeared slightly lighter/softer.
  4. **Washed-out bottom loading indicator:** Current `LinearProgressIndicator` uses muted steel-blue `MeteoMartoTheme.colors.primary` (`#4A627A`), whereas Stitch renders a sleek high-contrast dark pill bar (`MeteoMartoTheme.colors.onSurface` `#1A1C1E`) over a subtle track with generous bottom spacing above the system gesture bar.
- **Required Fix (Strictly Token-Based — Zero `Color(0x...)` Hex Literals, Zero Edits to `ui/designsystem/**` or `strings.xml`):**
  1. **Remove `INNER_DISC_SIZE` white circle completely** (and its unused constants `INNER_DISC_SIZE`, `INNER_DISC_ALPHA`) so there is no white donut ring around `ic_logo.webp`.
  2. **Bright atmospheric radial base + warm ambient glow using official Design System tokens**:
     - Keep `MmScaffold(modifier = modifier)` under static `DayBaselinePalette` (`#F8F9FA`).
     - In the backdrop `Canvas`, paint a bright center-to-edge radial atmospheric wash (`MeteoMartoTheme.colors.surface` `#FFFFFF` -> `MeteoMartoTheme.colors.background` `#F8F9FA`), a soft warm amber top-left radial glow using `SunnyFndColors.primaryContainer` (`#FFE0B2`, already a public Design System token!), a subtle cool sky mid-right radial glow using `MeteoMartoTheme.colors.primaryContainer` (`#D6E4F0`), and a gentle warm bottom wash (`SunnyFndColors.secondaryContainer` `#F5E6D3`).
     - Behind `ic_logo`, paint a soft warm radial pulsing halo (`graphicsLayer`-driven `haloScale` / `haloAlpha`, disabled in `LocalInspectionMode`) transitioning smoothly from `SunnyFndColors.primaryContainer` -> `SunnyFndColors.secondaryContainer` -> `Color.Transparent` (zero hard edges, zero white inner disc).
  3. **Clean emblem & title-only copy**:
     - Keep `Image(painter = painterResource(id = R.drawable.ic_logo), contentDescription = null, modifier = Modifier.size(LOGO_SIZE).clip(CircleShape))` seamlessly centered inside the soft warm radial halo.
     - Keep **ONLY** `R.string.login_title` (`"Welcome to Meteo Marto"`) — zero subtitle text, `strings.xml` strictly untouched — rendered with `MmText.HeadlineMedium(..., color = MeteoMartoTheme.colors.onSurface, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)`.
  4. **High-contrast Stitch-aligned bottom pill loading indicator**:
     - Style `LinearProgressIndicator` with `color = MeteoMartoTheme.colors.onSurface` (`#1A1C1E`), `trackColor = MeteoMartoTheme.colors.surfaceContainerHigh`, `strokeCap = StrokeCap.Round`, pill clip, and bottom breathing room (`padding(top = MeteoMartoTheme.spacing.medium, bottom = MeteoMartoTheme.spacing.medium)` inside `safeDrawingPadding()`).
  5. **Strict Scope Hygiene**: Zero edits to `spec.md`, `ui/designsystem/**`, `strings.xml`, or `app/src/test/snapshots/**` (`60/60` Roborazzi snapshots untouched).

### Clarifying Review Questions (Answered Directly — No Code Change Needed)
- **`MainActivity.kt:24`** (*"hem previst, o encara no està fet, quan entrarem en aquest if?"*): Already active on cold start when tapping a `TemperatureCheckWorker` / `NotificationServiceImpl` high-temperature notification (`meteomarto://alert/high-temperature/<temp>`). Warm `onNewIntent` handling remains deferred to `high-temp-alert-screen-overhaul`.
- **`Navigation.kt:39`** (*"cada quan es comprova en quin punt estem de la navegació (loading, autenticated, unauthenticated)?"*): Evaluated once per process on first subscription to `MainViewModel.state` (`SharingStarted.Lazily`); not re-run on rotation, recomposition, or >5s background return.


---

## PR Review Round #2

- **Date:** `2026-11-30`
- **PR:** `#17` (`feature/auth-splash-overhaul` -> `feature/MM-02-design-system`)
- **Reviewed Commit:** `7008d80`
- **Reviewer:** `@albertmartorell1975` (screen recording of cold launch showing Android 12+ system splash icon `@mipmap/meteo_marto` flashing before Compose `SplashScreen`)

### Actionable Findings

#### Finding 1 — Eliminate Double Splash / Legacy Icon Flash on Android 12+ Cold Launch (Option 1)
- **Location:**
  - `app/src/main/res/values/colors.xml`
  - `app/src/main/res/values/themes.xml`
  - `app/src/main/res/values-v31/themes.xml` *(new)*
- **Reviewer Instruction:**
  > *"No acabo d'entendre per què hi ha dues pantalles o imatge diferents quan iniciem l'app. Hauriem de tenir sempre la mateixa, en aquest cas la segona."* -> Confirmed **Option 1**: neutral `#F8F9FA` (`DayBaselinePalette.background`) OS starting window with transparent system splash icon (`@android:color/transparent`), so the user sees zero legacy `@mipmap/meteo_marto` icon flash and zero size/position jump when Compose `SplashScreen` enters.
- **Required Fix (XML Resources Only — Zero `.kt` Changes, Zero New Dependencies):**
  1. `app/src/main/res/values/colors.xml`: add `<color name="splash_background">#F8F9FA</color>` (matching `DayBaselinePalette.background` `#F8F9FA`).
  2. `app/src/main/res/values/themes.xml`: set `<item name="android:windowBackground">@color/splash_background</item>` inside `Theme.MeteoMartoCompose` so API 30 cold-start also opens on `#F8F9FA`.
  3. `app/src/main/res/values-v31/themes.xml` (create): define `Theme.MeteoMartoCompose` (`parent="android:Theme.Material.Light.NoActionBar"`) with:
     - `<item name="android:windowBackground">@color/splash_background</item>`
     - `<item name="android:windowSplashScreenBackground">@color/splash_background</item>`
     - `<item name="android:windowSplashScreenAnimatedIcon">@android:color/transparent</item>`
     - `<item name="android:windowLightStatusBar">true</item>`
  4. **Strict Scope Boundaries:** Zero edits to `.kt` files, `spec.md`, `AndroidManifest.xml`, `strings.xml`, `ui/designsystem/**`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, or `app/src/test/snapshots/**` (`60/60` PNGs untouched); `0` new `@Test` methods.
