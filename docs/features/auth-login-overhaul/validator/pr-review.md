# Post-PR Review Log: auth-login-overhaul

> **PR**: `#20` (`feature/auth-login-overhaul` -> `feature/MM-02-design-system`)
> **Spec Contract**: `docs/features/auth-login-overhaul/spec.md` *(immutable during `review-fix`)*

---

## PR Review Round #1

- **Date**: `2026-12-01`
- **Source**: GitHub PR `#20` inline review comments (`6134413493`, `6134427049`, `6134446840`, `6134455354`, `6134472795`) + developer confirmation in chat.
- **Confirmed Non-Actionable Thread**:
  - `app/src/main/java/com/martorell/albert/meteomartocompose/ui/navigation/authSubGraph.kt:24` (`modifier = Modifier.fillMaxSize()`) — Confirmed best practice ("caller owns root sizing" per `compose-modifier-and-layout-style`). Keep unchanged.

### Findings to Implement

1. **Finding 1 — Remove Redundant `@Immutable` Annotations (`LoginViewModel.kt`)**
   - **Location**: `app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/auth/LoginViewModel.kt` (`LoginUiState` and `LoginEvent`).
   - **Instruction**: Remove `@Immutable` from both `LoginUiState` (all primitive `val` fields, automatically inferred stable by Kotlin `2.2.20` Compose compiler) and `LoginEvent` (one-shot `Channel` event never passed into composition), and remove the unused `androidx.compose.runtime.Immutable` import. Preserve existing KDoc untouched.

2. **Finding 2 — Simplify `isLoading` Reset in `onLoginClick()` with `try / finally` (`LoginViewModel.kt`)**
   - **Location**: `app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/auth/LoginViewModel.kt#L155-L185`.
   - **Instruction**: Replace `try { ... } catch (cancellation: CancellationException) { _state.update { ... }; throw cancellation }` and duplicated `_state.update { current -> current.copy(isLoading = false) }` calls across `Result.Success` and `Result.Error` with a single `try { ... } finally { _state.update { current -> current.copy(isLoading = false) } }` block inside `viewModelScope.launch` (removing the unused `kotlinx.coroutines.CancellationException` import). Note: `finally` automatically propagates `CancellationException` while guaranteeing `isLoading = false` on success, error, and cancellation.

3. **Finding 3 — Make `KEY_EMAIL` and `KEY_SHOW_EMAIL_ERROR` `private` & Decouple `LoginViewModelTest` (`LoginViewModel.kt`, `LoginViewModelTest.kt`)**
   - **Location**: `app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/auth/LoginViewModel.kt#L202-L205` and `app/src/test/java/com/martorell/albert/meteomartocompose/ui/screens/auth/LoginViewModelTest.kt`.
   - **Instruction**: Change `internal const val KEY_EMAIL` and `internal const val KEY_SHOW_EMAIL_ERROR` to `private const val` in `LoginViewModel.companion object`. Refactor `LoginViewModelTest.kt` (keeping strictly `3` cohesive pure-JVM `@Test` methods, `<= 3`/class, `0` MockK, `0` Robolectric) so Process Death restoration is verified cleanly by passing the populated `SavedStateHandle` from one `LoginViewModel` instance into a freshly constructed `LoginViewModel(loginInteractors, savedStateHandle)` (testing both invalid-email + error restoration and valid-email restoration, verifying no persisted value in `savedStateHandle` ever contains the password or `isPasswordVisible`, and verifying `LoginSuccess` clears the restored email draft on a subsequent `createViewModel(savedStateHandle)`).

4. **Finding 4 — Dismiss Active Snackbar on `onLoginClick` (`LoginScreen.kt`)**
   - **Location**: `app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/auth/LoginScreen.kt#L121`.
   - **Instruction**: Update `onLoginClick` in `LoginScreen` to call `snackbarHostState.currentSnackbarData?.dismiss()` before `viewModel.onLoginClick()` so immediate retry after a transient error snackbar (e.g., `"Connectivity error"`) does not stall `LoginEvent.LoginSuccess` until the snackbar auto-dismisses.

### Constraints for Round #1
- Do **NOT** modify `docs/features/auth-login-overhaul/spec.md`, `ui/designsystem/**`, `app/src/test/snapshots/**` (`60/60` PNGs untouched), `authSubGraph.kt`, `strings.xml`, `FakeAuthSources.kt`, `:domain`, `:data`, `:usecases`, or durable Markdown docs.
- Keep existing KDoc on `LoginViewModel.kt` and `LoginScreen.kt` untouched (any KDoc sync is verified by `workflow-documenter`).
- Keep strictly `3` `@Test` methods in `LoginViewModelTest.kt` (`0` new `@Test` methods).
