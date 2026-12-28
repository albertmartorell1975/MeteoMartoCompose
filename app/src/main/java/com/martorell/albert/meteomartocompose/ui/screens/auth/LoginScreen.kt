package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.MeteoMartoComposeLayout
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.showMmSnackbar
import com.martorell.albert.meteomartocompose.ui.mappers.toUiText

/**
 * Stateful login route hosting [LoginViewModel] state collection, lifecycle-aware one-shot event handling,
 * and transient error snackbar feedback.
 */
@Composable
fun LoginScreen(
    snackbarHostState: SnackbarHostState,
    goToDashboard: () -> Unit,
    goToSignUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val loginFailureAction = stringResource(R.string.action_login_snack_bar)
    val latestGoToDashboard by rememberUpdatedState(goToDashboard)
    val latestLoginFailureAction by rememberUpdatedState(loginFailureAction)

    LaunchedEffect(viewModel.events, lifecycleOwner, snackbarHostState) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    LoginEvent.LoginSuccess -> latestGoToDashboard()
                    is LoginEvent.LoginError -> {
                        snackbarHostState.showMmSnackbar(
                            message = event.error.toUiText().asString(context),
                            actionLabel = latestLoginFailureAction,
                        )
                    }
                }
            }
        }
    }

    LoginContent(
        state = state,
        onEmailChange = { email ->
            snackbarHostState.currentSnackbarData?.dismiss()
            viewModel.onEmailChange(email)
        },
        onEmailFocus = viewModel::onEmailFocus,
        onEmailBlur = viewModel::onEmailBlur,
        onPasswordChange = { password ->
            snackbarHostState.currentSnackbarData?.dismiss()
            viewModel.onPasswordChange(password)
        },
        onPasswordFocus = viewModel::onPasswordFocus,
        onPasswordBlur = viewModel::onPasswordBlur,
        onPasswordVisibilityChange = viewModel::onPasswordVisibilityChange,
        onLoginClick = {
            snackbarHostState.currentSnackbarData?.dismiss()
            viewModel.onLoginClick()
        },
        onSignUpClick = goToSignUp,
        modifier = modifier,
    )
}

/**
 * Stateless login screen layout rendering the atmospheric backdrop, validated email and password fields,
 * primary submit button, secondary sign-up navigation link, and additive loading overlay.
 */
@Composable
fun LoginContent(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onEmailFocus: () -> Unit,
    onEmailBlur: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordFocus: () -> Unit,
    onPasswordBlur: () -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onLoginClick: () -> Unit,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthFormContent(
        titleRes = R.string.login_title,
        submitLabelRes = R.string.login,
        secondaryActionLabelRes = R.string.sign_up_call_to_action,
        email = state.email,
        password = state.password,
        showEmailError = state.showEmailError,
        showPasswordError = state.showPasswordError,
        isPasswordVisible = state.isPasswordVisible,
        isLoading = state.isLoading,
        canSubmit = state.canSubmit,
        onEmailChange = onEmailChange,
        onEmailFocus = onEmailFocus,
        onEmailBlur = onEmailBlur,
        onPasswordChange = onPasswordChange,
        onPasswordFocus = onPasswordFocus,
        onPasswordBlur = onPasswordBlur,
        onPasswordVisibilityChange = onPasswordVisibilityChange,
        onSubmitClick = onLoginClick,
        onSecondaryActionClick = onSignUpClick,
        modifier = modifier,
    )
}

@MmPreview
@MmDevicePreview
@Composable
private fun LoginScreenPreview() {
    MeteoMartoComposeLayout {
        LoginContent(
            state = LoginUiState(
                email = "albert@meteomarto.com",
                password = "password123",
                isSubmitEnabled = true,
            ),
            onEmailChange = {},
            onEmailFocus = {},
            onEmailBlur = {},
            onPasswordChange = {},
            onPasswordFocus = {},
            onPasswordBlur = {},
            onPasswordVisibilityChange = {},
            onLoginClick = {},
            onSignUpClick = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@MmPreview
@Composable
private fun LoginScreenValidationErrorPreview() {
    MeteoMartoComposeLayout {
        LoginContent(
            state = LoginUiState(
                email = "invalid-email",
                password = "123",
                showEmailError = true,
                showPasswordError = true,
            ),
            onEmailChange = {},
            onEmailFocus = {},
            onEmailBlur = {},
            onPasswordChange = {},
            onPasswordFocus = {},
            onPasswordBlur = {},
            onPasswordVisibilityChange = {},
            onLoginClick = {},
            onSignUpClick = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@MmPreview
@Composable
private fun LoginScreenLoadingPreview() {
    MeteoMartoComposeLayout {
        LoginContent(
            state = LoginUiState(
                email = "albert@meteomarto.com",
                password = "password123",
                isLoading = true,
                isSubmitEnabled = true,
            ),
            onEmailChange = {},
            onEmailFocus = {},
            onEmailBlur = {},
            onPasswordChange = {},
            onPasswordFocus = {},
            onPasswordBlur = {},
            onPasswordVisibilityChange = {},
            onLoginClick = {},
            onSignUpClick = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}
