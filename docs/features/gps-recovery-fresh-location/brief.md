# Feature Brief: gps-recovery-fresh-location

## Goal & Expected User-Visible Behavior
When GPS was disabled and the user enables it and taps `"Update forecast"`, the app acquires a fresh current location and loads the forecast instead of looping back to the `"GPS is Required"` screen.

## Technical Context & Constraints
- Pixel 7a finding #6a: `LocationServerDataSourceImpl` only reads `fusedLocationProviderManager.lastLocation`, which returns `null` immediately after enabling GPS and triggers `DomainError.Location.Unavailable` -> `CityWeatherViewModel` mistakenly re-shows `showGPSDialog = true` (`"GPS is Required"`).
- Upgrade `LocationServerDataSourceImpl` to request a fresh fix via `getCurrentLocation(...)` with `CancellationTokenSource` wired to `suspendCancellableCoroutine` cancellation (falling back cleanly to `lastLocation` or `Unavailable`).
- Differentiate `DomainError.Location.Unavailable` from `Disabled` in `CityWeatherViewModel`.

## Key Verification Expectations
- Pure JVM unit tests verify fresh-location fallback when `lastLocation` is `null`, cancellation propagation, and accurate `DomainError.Location.Unavailable` handling without re-opening the GPS-disabled dialog when GPS is already enabled.
