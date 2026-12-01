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
        savedStateHandle = savedStateHandle,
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
        assertEquals("invalid", savedStateHandle.get<String>(LoginViewModel.KEY_EMAIL))
        assertEquals(true, savedStateHandle.get<Boolean>(LoginViewModel.KEY_SHOW_EMAIL_ERROR))

        viewModel.onEmailFocus()
        assertFalse(viewModel.state.value.showEmailError)
        assertEquals(false, savedStateHandle.get<Boolean>(LoginViewModel.KEY_SHOW_EMAIL_ERROR))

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

        // Security invariant: only email & email-error flag are persisted; never password or visibility
        assertEquals(
            setOf(LoginViewModel.KEY_EMAIL, LoginViewModel.KEY_SHOW_EMAIL_ERROR),
            savedStateHandle.keys(),
        )

        val restoredValidVm = createViewModel(
            SavedStateHandle(
                mapOf(
                    LoginViewModel.KEY_EMAIL to "albert@meteomarto.com",
                    LoginViewModel.KEY_SHOW_EMAIL_ERROR to true,
                ),
            ),
        )
        val restoredValid = restoredValidVm.state.value
        assertEquals("albert@meteomarto.com", restoredValid.email)
        assertEquals("", restoredValid.password)
        assertFalse(restoredValid.showEmailError)
        assertFalse(restoredValid.isPasswordVisible)
        assertFalse(restoredValid.canSubmit)

        val restoredInvalidVm = createViewModel(
            SavedStateHandle(
                mapOf(
                    LoginViewModel.KEY_EMAIL to "invalid-draft",
                    LoginViewModel.KEY_SHOW_EMAIL_ERROR to true,
                ),
            ),
        )
        val restoredInvalid = restoredInvalidVm.state.value
        assertEquals("invalid-draft", restoredInvalid.email)
        assertEquals("", restoredInvalid.password)
        assertTrue(restoredInvalid.showEmailError)
        assertFalse(restoredInvalid.isPasswordVisible)
        assertFalse(restoredInvalid.canSubmit)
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
            assertEquals("", savedStateHandle.get<String>(LoginViewModel.KEY_EMAIL))
            assertEquals(false, savedStateHandle.get<Boolean>(LoginViewModel.KEY_SHOW_EMAIL_ERROR))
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
            assertEquals(email, savedStateHandle.get<String>(LoginViewModel.KEY_EMAIL))
        }
    }
}
