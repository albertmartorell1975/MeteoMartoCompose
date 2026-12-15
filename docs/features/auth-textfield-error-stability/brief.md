# Feature Brief: auth-textfield-error-stability

## Goal & Expected User-Visible Behavior
Focusing or blurring an invalid Email or Password field on `Login` and `SignUp` never shifts the form vertically or triggers repetitive horizontal shaking.

## Technical Context & Constraints
- Pixel 7a visual review finding #4a (user decision): reserve fixed supporting-text space on `LoginScreen` and `SignUpScreen` so showing/hiding inline validation errors causes zero vertical layout jump.
- Remove the focus-driven horizontal shake animation on `MmTextField` (regenerate Design System Roborazzi snapshots only if `MmTextField` previews change).

## Key Verification Expectations
- `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Pure JVM `LoginViewModelTest` / `SignUpViewModelTest` and live emulator focus/blur traversal produce zero vertical layout shift and zero focus-triggered horizontal shake.
