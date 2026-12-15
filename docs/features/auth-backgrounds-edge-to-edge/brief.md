# Feature Brief: auth-backgrounds-edge-to-edge

## Goal & Expected User-Visible Behavior
`Login` and `SignUp` render their soft atmospheric backdrop seamlessly edge-to-edge behind both the status bar and navigation bar with zero white horizontal status-bar strip while preserving safe form and snackbar insets.

## Technical Context & Constraints
- Pixel 7a visual review findings #2 & #3: `MmNavigation` (when `items.isEmpty()`) wraps content with `Scaffold` `innerPadding`, cutting off `AuthAtmosphericBackdrop` below the status bar and leaving a stark white strip at the top.
- Make the empty-items shell path edge-to-edge (preserving `snackbarHost` and `safeDrawingPadding` inside Auth screens) and verify Design System Roborazzi snapshots remain clean.

## Key Verification Expectations
- `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Verify live on emulator in OS Light and Dark mode that `LoginScreen` and `SignUpScreen` draw `AuthAtmosphericBackdrop` behind the status bar and navigation bar with zero top white strip and zero IME/snackbar overlap.
