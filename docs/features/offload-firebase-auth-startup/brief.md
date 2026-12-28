# Feature Brief: offload-firebase-auth-startup

## Problem Observed & Root Cause
During PR #55 (`favorites-nocturnal-shell-theme`) Level 4 Probe 4B cold-start verification on the API 37 emulator, `dumpsys dropbox --print data_app_anr` captured a pre-existing cold-start ANR (`data_app_anr`) whose main-thread stack pointed to `AccountServiceImpl$authState$1.invokeSuspend(AccountServiceImpl.kt:24)` calling `Firebase.auth` (`FirebaseAuth.getInstance()`) synchronously on the main thread during Splash / `BindApp` (~20–25s under emulator CPU load due to disk I/O + Firebase Auth crypto `<clinit>`).

Two startup paths currently touch `Firebase.auth` on the main thread:
1. `AccountServiceImpl.authState` (`callbackFlow` calling `Firebase.auth` without `.flowOn(ioDispatcher)`), collected during app startup by `WorkScheduler.schedulePeriodicTemperatureCheck()` via `@ApplicationScope`.
2. `AccountServiceImpl.hasUser()` (`Firebase.auth.currentUser != null`), invoked on cold start by `MainViewModel.state` (`viewModelScope` / `Dispatchers.Main.immediate`) via `UserLoggedUseCase` while `installSplashScreen().setKeepOnScreenCondition` holds the splash screen.

## Goal & Expected User-Visible Behavior
- Eliminate synchronous main-thread `FirebaseAuth.getInstance()` / disk & crypto `<clinit>` initialization during cold start and Process Death recovery.
- Keep `MainViewModel` passive (`SharingStarted.Lazily`), native Android 12+ SplashScreen gating intact, and `WorkScheduler` session-reactive WorkManager scheduling intact.
- Provide deterministic verification (pure JVM dispatcher tests with Manual Fakes/TestDispatcher + main-thread blocking check / `StrictMode` / Probe 4B cold-start verification on API 37 emulator with zero new DropBox ANRs).

## Technical Context & Complexity Note
- **Planner note on `complexity`:** Do **NOT** assume `low` complexity — cold-start ANR reproduction, threading across `AccountServiceImpl`, `MainViewModel`, `WorkScheduler` / `@ApplicationScope`, Hilt dispatcher injection (`@IoDispatcher` or equivalent), and verifying zero main-thread blocking under Probe 4B / `StrictMode` require thorough analysis and Level 4 validation.
- Aligns directly with `CONSTRAINTS.md` rule #20: `Firebase.auth` first-access initialization is a genuinely blocking/non-main-safe SDK call that justifies explicit `withContext(ioDispatcher)` / `.flowOn(ioDispatcher)` using an injected `CoroutineDispatcher`.
- Check all other callers of `Firebase.auth` (`logIn`, `singUp`, `signOut`) and `@ApplicationScope` dispatcher configuration in `di/` to ensure no hidden main-thread blocking or thread-safety regressions.
