# Feature Brief: catalan-i18n-localization

## Goal & Expected User-Visible Behavior
Devices configured in Catalan render the entire application in natural Catalan (including `"Ciutats Favorites"` on the Favorites header, auth forms, weather telemetry, offline staleness banner, alerts, and errors) while English remains the default fallback.

## Technical Context & Constraints
- Requested during Pixel 7a review (A3): add `app/src/main/res/values-ca/strings.xml` after all new English strings from the polish and offline staleness slices are finalized.
- Preserve format specifiers (`%s`, `%1$s`, `%.1f`) and accessibility content descriptions across all strings.

## Key Verification Expectations
- Verify zero `MissingTranslation` / `ExtraTranslation` Lint issues and complete key parity between `res/values/strings.xml` and `res/values-ca/strings.xml`.
