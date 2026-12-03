package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.martorell.albert.meteomartocompose.domain.auth.UserDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.testutil.MainDispatcherRule
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeAuthRepository
import com.martorell.albert.meteomartocompose.usecases.login.LogInUseCase
import com.martorell.albert.meteomartocompose.usecases.login.LoginInteractors
import com.martorell.albert.meteomartocompose.usecases.login.ValidateLoginUseCase
import com.martorell.albert.meteomartocompose.usecases.utils.ValidateEmailUseCase
import com.martorell.albert.meteomartocompose.usecases.utils.ValidatePasswordUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val validateEmailUseCase = ValidateEmailUseCase()
    private val validatePasswordUseCase = ValidatePasswordUseCase()
    private val loginInteractors = LoginInteractors(
        validateLoginUseCase = ValidateLoginUseCase(validateEmailUseCase, validatePasswordUseCase),
        validateEmailUseCase = validateEmailUseCase,
        validatePasswordUseCase = validatePasswordUseCase,
        logInUseCase = LogInUseCase(authRepository),
    )

    private fun createViewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): LoginViewModel = LoginViewModel(
        loginInteractors = loginInteractors,
        emailDraftStore = SavedStateAuthEmailDraftStore(savedStateHandle),
    )

    @Test
    fun `passive initialization, local field validation, and SavedStateHandle cold restoration enforce email persistence without storing passwords`() = runTest {
        val savedStateHandle = SavedStateHandle()
        val viewModel = createViewModel(savedStateHandle)

        val initial = viewModel.state.value
        assertEquals("", initial.email)
        assertEquals("", initial.password)
        assertFalse(initial.showEmailError)
        assertFalse(initial.showPasswordError)
        assertFalse(initial.isPasswordVisible)
        assertFalse(initial.isLoading)
        assertFalse(initial.isSubmitEnabled)
        assertFalse(initial.canSubmit)
        assertTrue(authRepository.logInCalls.isEmpty())

        viewModel.onEmailChange("invalid")
        viewModel.onEmailBlur()
        assertTrue(viewModel.state.value.showEmailError)

        viewModel.onEmailFocus()
        assertFalse(viewModel.state.value.showEmailError)

        viewModel.onPasswordChange("123")
        viewModel.onPasswordBlur()
        assertTrue(viewModel.state.value.showPasswordError)
        viewModel.onPasswordFocus()
        assertFalse(viewModel.state.value.showPasswordError)
        viewModel.onPasswordVisibilityChange(true)
        assertTrue(viewModel.state.value.isPasswordVisible)
        assertFalse(viewModel.state.value.canSubmit)

        viewModel.onLoginClick()
        advanceUntilIdle()
        assertTrue(authRepository.logInCalls.isEmpty())
        assertTrue(viewModel.state.value.showEmailError)
        assertTrue(viewModel.state.value.showPasswordError)

        // Security invariant: savedStateHandle never persists password
        val invalidPersistedValues = savedStateHandle.keys().map { savedStateHandle.get<Any?>(it) }
        assertFalse(invalidPersistedValues.contains("123"))

        val restoredInvalid = createViewModel(savedStateHandle).state.value
        assertEquals("invalid", restoredInvalid.email)
        assertEquals("", restoredInvalid.password)
        assertTrue(restoredInvalid.showEmailError)
        assertFalse(restoredInvalid.isPasswordVisible)
        assertFalse(restoredInvalid.canSubmit)

        val validDraftHandle = SavedStateHandle()
        val validDraftVm = createViewModel(validDraftHandle)
        validDraftVm.onEmailChange("albert@meteomarto.com")
        validDraftVm.onPasswordChange("secret123")
        validDraftVm.onPasswordVisibilityChange(true)
        assertTrue(validDraftVm.state.value.canSubmit)

        // Security invariant: savedStateHandle never persists password or visibility flag
        val validPersistedValues = validDraftHandle.keys().map { validDraftHandle.get<Any?>(it) }
        assertFalse(validPersistedValues.contains("secret123"))
        assertFalse(validPersistedValues.contains(true))

        val restoredValid = createViewModel(validDraftHandle).state.value
        assertEquals("albert@meteomarto.com", restoredValid.email)
        assertEquals("", restoredValid.password)
        assertFalse(restoredValid.showEmailError)
        assertFalse(restoredValid.isPasswordVisible)
        assertFalse(restoredValid.canSubmit)
    }

    @Test
    fun `onLoginClick guards against double submission while loading and emits LoginSuccess clearing saved draft`() = runTest {
        val email = "albert@meteomarto.com"
        val password = "password123"
        val deferredResult = CompletableDeferred<Result<UserDomain?, DomainError>>()
        authRepository.onLogIn = { _, _ -> deferredResult.await() }

        val savedStateHandle = SavedStateHandle()
        val viewModel = createViewModel(savedStateHandle)
        viewModel.onEmailChange(email)
        viewModel.onPasswordChange(password)
        assertTrue(viewModel.state.value.canSubmit)

        viewModel.events.test {
            viewModel.onLoginClick()
            runCurrent()

            assertTrue(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.canSubmit)
            assertEquals(1, authRepository.logInCalls.size)

            // Duplicate tap while request is in flight must be rejected
            viewModel.onLoginClick()
            runCurrent()
            assertEquals(1, authRepository.logInCalls.size)

            deferredResult.complete(Result.Success(UserDomain("1", email, "Albert")))
            advanceUntilIdle()

            assertEquals(LoginEvent.LoginSuccess, awaitItem())
            assertFalse(viewModel.state.value.isLoading)
            assertEquals(listOf(email to password), authRepository.logInCalls)
            assertTrue(savedStateHandle.keys().isEmpty())

            val restoredAfterSuccess = createViewModel(savedStateHandle).state.value
            assertEquals("", restoredAfterSuccess.email)
            assertFalse(restoredAfterSuccess.showEmailError)
        }
    }

    @Test
    fun `onLoginClick emits LoginError event and re-enables submission when authentication fails`() = runTest {
        val email = "albert@meteomarto.com"
        val password = "password123"
        val error = DomainError.Auth.InvalidCredentials
        authRepository.logInResult = Result.Error(error)

        val savedStateHandle = SavedStateHandle()
        val viewModel = createViewModel(savedStateHandle)
        viewModel.onEmailChange(email)
        viewModel.onPasswordChange(password)

        viewModel.events.test {
            viewModel.onLoginClick()
            advanceUntilIdle()

            assertEquals(LoginEvent.LoginError(error), awaitItem())
            val finalState = viewModel.state.value
            assertFalse(finalState.isLoading)
            assertTrue(finalState.canSubmit)
            assertEquals(email, finalState.email)

            val restoredAfterError = createViewModel(savedStateHandle).state.value
            assertEquals(email, restoredAfterError.email)
            assertFalse(restoredAfterError.showEmailError)
        }
    }
}
