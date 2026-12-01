package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.MeteoMartoComposeLayout
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmLoadingOverlay
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPrimaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmScaffold
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmTertiaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmTextField
import com.martorell.albert.meteomartocompose.ui.designsystem.components.showMmSnackbar
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.mappers.toUiText

private const val TOP_GLOW_ALPHA = 0.45f
private const val TOP_GLOW_CENTER_X_FRACTION = 0.18f
private const val TOP_GLOW_CENTER_Y_FRACTION = 0.14f
private const val TOP_GLOW_RADIUS_FRACTION = 0.72f
private const val SECONDARY_GLOW_ALPHA = 0.30f
private const val SECONDARY_GLOW_CENTER_X_FRACTION = 0.86f
private const val SECONDARY_GLOW_CENTER_Y_FRACTION = 0.56f
private const val SECONDARY_GLOW_RADIUS_FRACTION = 0.62f

/**
 * Stateful login route hosting [LoginViewModel] state collection, lifecycle-aware one-shot event handling,
 * and transient error snackbar feedback.
 */
@Composable
fun LoginScreen(
    snackbarHostState: SnackbarHostState,
    goToTerms: () -> Unit,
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
        onTermsClick = goToTerms,
        onSignUpClick = goToSignUp,
        modifier = modifier,
    )
}

/**
 * Stateless login screen layout rendering the atmospheric backdrop, validated email and password fields,
 * primary submit button, secondary auth navigation links, and additive loading overlay.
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
    onTermsClick: () -> Unit,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val passwordFocusRequester = remember { FocusRequester() }
    val emailFocusTracker = remember { FocusBlurTracker() }
    val passwordFocusTracker = remember { FocusBlurTracker() }
    val spacing = MeteoMartoTheme.spacing
    val dimensions = MeteoMartoTheme.dimensions

    MmScaffold(
        modifier = modifier,
        containerColor = MeteoMartoTheme.colors.background,
    ) {
        LoginAtmosphericBackdrop(
            modifier = Modifier.matchParentSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = spacing.large,
                    vertical = spacing.large,
                ),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimensions.maxContentWidth)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MmText.HeadlineMedium(
                    text = stringResource(R.string.login_title),
                    modifier = Modifier.fillMaxWidth(),
                    color = MeteoMartoTheme.colors.primary,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                )

                Spacer(modifier = Modifier.height(spacing.extraLarge))

                MmTextField(
                    value = state.email,
                    onValueChange = onEmailChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            emailFocusTracker.onFocusChange(
                                isFocused = focusState.isFocused,
                                onFocus = onEmailFocus,
                                onBlur = onEmailBlur,
                            )
                        },
                    label = { MmText.LabelSmall(stringResource(R.string.label_email_text_field)) },
                    placeholder = { MmText.BodyMedium(stringResource(R.string.placeholder_email_text_field)) },
                    supportingText = if (state.showEmailError) {
                        { MmText.LabelSmall(stringResource(R.string.error_invalid_email)) }
                    } else {
                        null
                    },
                    isError = state.showEmailError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocusRequester.requestFocus() },
                    ),
                    enabled = !state.isLoading,
                    singleLine = true,
                )

                Spacer(modifier = Modifier.height(spacing.medium))

                MmTextField(
                    value = state.password,
                    onValueChange = onPasswordChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(passwordFocusRequester)
                        .onFocusChanged { focusState ->
                            passwordFocusTracker.onFocusChange(
                                isFocused = focusState.isFocused,
                                onFocus = onPasswordFocus,
                                onBlur = onPasswordBlur,
                            )
                        },
                    label = { MmText.LabelSmall(stringResource(R.string.label_password_text_field)) },
                    placeholder = { MmText.BodyMedium(stringResource(R.string.placeholder_password_text_field)) },
                    trailingIcon = {
                        IconToggleButton(
                            checked = state.isPasswordVisible,
                            onCheckedChange = onPasswordVisibilityChange,
                            enabled = !state.isLoading,
                        ) {
                            Icon(
                                imageVector = if (state.isPasswordVisible) {
                                    Icons.Default.Visibility
                                } else {
                                    Icons.Default.VisibilityOff
                                },
                                contentDescription = stringResource(R.string.visibility_password),
                            )
                        }
                    },
                    supportingText = if (state.showPasswordError) {
                        { MmText.LabelSmall(stringResource(R.string.error_invalid_password)) }
                    } else {
                        null
                    },
                    isError = state.showPasswordError,
                    visualTransformation = if (state.isPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            onLoginClick()
                        },
                    ),
                    enabled = !state.isLoading,
                    singleLine = true,
                )

                Spacer(modifier = Modifier.height(spacing.large))

                MmPrimaryButton(
                    onClick = {
                        keyboardController?.hide()
                        onLoginClick()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.canSubmit,
                ) {
                    MmText.LabelLarge(
                        text = stringResource(R.string.login),
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(spacing.extraLarge))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    MmTertiaryButton(
                        onClick = onTermsClick,
                        modifier = Modifier.widthIn(min = dimensions.buttonMinWidth),
                        enabled = !state.isLoading,
                    ) {
                        MmText.BodyMedium(
                            text = stringResource(R.string.terms_and_conditions),
                            textAlign = TextAlign.Center,
                        )
                    }

                    MmTertiaryButton(
                        onClick = onSignUpClick,
                        modifier = Modifier.widthIn(min = dimensions.buttonMinWidth),
                        enabled = !state.isLoading,
                    ) {
                        MmText.BodyMedium(
                            text = stringResource(R.string.sign_up_call_to_action),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        if (state.isLoading) {
            MmLoadingOverlay(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun LoginAtmosphericBackdrop(
    modifier: Modifier = Modifier,
) {
    val primaryGlow = MeteoMartoTheme.colors.primaryContainer.copy(alpha = TOP_GLOW_ALPHA)
    val secondaryGlow = MeteoMartoTheme.colors.secondaryContainer.copy(alpha = SECONDARY_GLOW_ALPHA)

    Box(
        modifier = modifier.drawWithCache {
            val minSide = size.minDimension.coerceAtLeast(1f)
            val topCenter = Offset(
                x = size.width * TOP_GLOW_CENTER_X_FRACTION,
                y = size.height * TOP_GLOW_CENTER_Y_FRACTION,
            )
            val secondaryCenter = Offset(
                x = size.width * SECONDARY_GLOW_CENTER_X_FRACTION,
                y = size.height * SECONDARY_GLOW_CENTER_Y_FRACTION,
            )
            val topBrush = Brush.radialGradient(
                colors = listOf(primaryGlow, Color.Transparent),
                center = topCenter,
                radius = minSide * TOP_GLOW_RADIUS_FRACTION,
            )
            val secondaryBrush = Brush.radialGradient(
                colors = listOf(secondaryGlow, Color.Transparent),
                center = secondaryCenter,
                radius = minSide * SECONDARY_GLOW_RADIUS_FRACTION,
            )

            onDrawBehind {
                drawRect(brush = topBrush)
                drawRect(brush = secondaryBrush)
            }
        },
    )
}

private class FocusBlurTracker {
    private var hasBeenFocused: Boolean = false

    fun onFocusChange(
        isFocused: Boolean,
        onFocus: () -> Unit,
        onBlur: () -> Unit,
    ) {
        if (isFocused) {
            hasBeenFocused = true
            onFocus()
        } else if (hasBeenFocused) {
            hasBeenFocused = false
            onBlur()
        }
    }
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
            onTermsClick = {},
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
            onTermsClick = {},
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
            onTermsClick = {},
            onSignUpClick = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}
