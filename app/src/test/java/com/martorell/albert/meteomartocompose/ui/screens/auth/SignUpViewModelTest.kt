package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.martorell.albert.meteomartocompose.domain.auth.UserDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.testutil.MainDispatcherRule
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeAuthRepository
import com.martorell.albert.meteomartocompose.usecases.signup.SignUpInteractors
import com.martorell.albert.meteomartocompose.usecases.signup.SignUpUseCase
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
class SignUpViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val signUpInteractors = SignUpInteractors(
        validateEmailUseCase = ValidateEmailUseCase(),
        validatePasswordUseCase = ValidatePasswordUseCase(),
        signUpUseCase = SignUpUseCase(authRepository),
    )

    private fun createViewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): SignUpViewModel = SignUpViewModel(
        signUpInteractors = signUpInteractors,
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
        assertTrue(authRepository.signUpCalls.isEmpty())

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

        viewModel.onSignUpClick()
        advanceUntilIdle()
        assertTrue(authRepository.signUpCalls.isEmpty())
        assertTrue(viewModel.state.value.showEmailError)
        assertTrue(viewModel.state.value.showPasswordError)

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
        validDraftVm.onEmailChange("newuser@meteomarto.com")
        validDraftVm.onPasswordChange("secret123")
        validDraftVm.onPasswordVisibilityChange(true)
        assertTrue(validDraftVm.state.value.canSubmit)

        val validPersistedValues = validDraftHandle.keys().map { validDraftHandle.get<Any?>(it) }
        assertFalse(validPersistedValues.contains("secret123"))
        assertFalse(validPersistedValues.contains(true))

        val restoredValid = createViewModel(validDraftHandle).state.value
        assertEquals("newuser@meteomarto.com", restoredValid.email)
        assertEquals("", restoredValid.password)
        assertFalse(restoredValid.showEmailError)
        assertFalse(restoredValid.isPasswordVisible)
        assertFalse(restoredValid.canSubmit)
    }

    @Test
    fun `onSignUpClick guards against double submission while loading and emits SignUpSuccess clearing saved draft`() = runTest {
        val email = "newuser@meteomarto.com"
        val password = "password123"
        val deferredResult = CompletableDeferred<Result<UserDomain?, DomainError>>()
        authRepository.onSignUp = { _, _ -> deferredResult.await() }

        val savedStateHandle = SavedStateHandle()
        val viewModel = createViewModel(savedStateHandle)
        viewModel.onEmailChange(email)
        viewModel.onPasswordChange(password)
        assertTrue(viewModel.state.value.canSubmit)

        viewModel.events.test {
            viewModel.onSignUpClick()
            runCurrent()

            assertTrue(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.canSubmit)
            assertEquals(1, authRepository.signUpCalls.size)

            viewModel.onSignUpClick()
            runCurrent()
            assertEquals(1, authRepository.signUpCalls.size)

            deferredResult.complete(Result.Success(UserDomain("1", email, "New User")))
            advanceUntilIdle()

            assertEquals(SignUpEvent.SignUpSuccess, awaitItem())
            assertFalse(viewModel.state.value.isLoading)
            assertEquals(listOf(email to password), authRepository.signUpCalls)
            assertTrue(savedStateHandle.keys().isEmpty())

            val restoredAfterSuccess = createViewModel(savedStateHandle).state.value
            assertEquals("", restoredAfterSuccess.email)
            assertFalse(restoredAfterSuccess.showEmailError)
        }
    }

    @Test
    fun `onSignUpClick emits SignUpError event and re-enables submission when registration fails`() = runTest {
        val email = "newuser@meteomarto.com"
        val password = "password123"
        val error = DomainError.Auth.EmailAlreadyInUse
        authRepository.signUpResult = Result.Error(error)

        val savedStateHandle = SavedStateHandle()
        val viewModel = createViewModel(savedStateHandle)
        viewModel.onEmailChange(email)
        viewModel.onPasswordChange(password)

        viewModel.events.test {
            viewModel.onSignUpClick()
            advanceUntilIdle()

            assertEquals(SignUpEvent.SignUpError(error), awaitItem())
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
