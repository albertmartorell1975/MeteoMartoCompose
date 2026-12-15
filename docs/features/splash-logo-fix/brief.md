# Feature Brief: splash-logo-fix

## Goal & Expected User-Visible Behavior
Launching the app displays the authentic MeteoMarto sun-cloud-lightning logo centered cleanly inside the Android 12+ `SplashScreen` on `DayBaselinePalette` without clipping or using the deformed Stitch icon.

## Technical Context & Constraints
- Pixel 7a visual review finding #1: `app/src/main/res/drawable/ic_logo.webp` is the deformed Stitch artifact missing the warm orange sun.
- Replace the authoritative asset `docs/ui/resources/ic_logo.webp` with the authentic MeteoMarto sun-cloud-lightning asset (`mipmap-mdpi/meteo_marto.webp`), then copy it to `app/src/main/res/drawable/ic_logo.webp` (preserving the `docs/design-system.md` single-source contract) and tune `ic_logo_splash.xml` inset so the full icon fits comfortably inside the Android 12+ `SplashScreen` circular safe mask.

## Key Verification Expectations
- Verify `app/src/main/res/drawable/ic_logo.webp` and `ic_logo_splash.xml` render the authentic MeteoMarto logo (matching `mipmap-mdpi/meteo_marto.webp`) cleanly within the Android 12+ `SplashScreen` circular mask.
