package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmAtmosphericBackdrop
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmLoadingOverlay
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPrimaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmScaffold
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmTertiaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmTextField
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

private const val HIDDEN_ERROR_ALPHA = 0f

/**
 * Shared stateless layout for authentication screens rendering the atmospheric backdrop, validated
 * email and password fields with focus/IME choreography, submit and secondary action buttons, and
 * an additive loading overlay.
 */
@Composable
internal fun AuthFormContent(
    @StringRes titleRes: Int,
    @StringRes submitLabelRes: Int,
    @StringRes secondaryActionLabelRes: Int,
    email: String,
    password: String,
    showEmailError: Boolean,
    showPasswordError: Boolean,
    isPasswordVisible: Boolean,
    isLoading: Boolean,
    canSubmit: Boolean,
    onEmailChange: (String) -> Unit,
    onEmailFocus: () -> Unit,
    onEmailBlur: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordFocus: () -> Unit,
    onPasswordBlur: () -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onSubmitClick: () -> Unit,
    onSecondaryActionClick: () -> Unit,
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
        MmAtmosphericBackdrop(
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
                    text = stringResource(titleRes),
                    modifier = Modifier.fillMaxWidth(),
                    color = MeteoMartoTheme.colors.primary,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                )

                Spacer(modifier = Modifier.height(spacing.extraLarge))

                MmTextField(
                    value = email,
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
                    supportingText = {
                        AuthFieldSupportingText(
                            errorText = stringResource(R.string.error_invalid_email),
                            visible = showEmailError,
                        )
                    },
                    isError = showEmailError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocusRequester.requestFocus() },
                    ),
                    enabled = !isLoading,
                    singleLine = true,
                )

                Spacer(modifier = Modifier.height(spacing.small))

                MmTextField(
                    value = password,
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
                            checked = isPasswordVisible,
                            onCheckedChange = onPasswordVisibilityChange,
                            enabled = !isLoading,
                        ) {
                            Icon(
                                imageVector = if (isPasswordVisible) {
                                    Icons.Default.Visibility
                                } else {
                                    Icons.Default.VisibilityOff
                                },
                                contentDescription = stringResource(R.string.visibility_password),
                            )
                        }
                    },
                    supportingText = {
                        AuthFieldSupportingText(
                            errorText = stringResource(R.string.error_invalid_password),
                            visible = showPasswordError,
                        )
                    },
                    isError = showPasswordError,
                    visualTransformation = if (isPasswordVisible) {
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
                            onSubmitClick()
                        },
                    ),
                    enabled = !isLoading,
                    singleLine = true,
                )

                Spacer(modifier = Modifier.height(spacing.medium))

                MmPrimaryButton(
                    onClick = {
                        keyboardController?.hide()
                        onSubmitClick()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSubmit,
                ) {
                    MmText.LabelLarge(
                        text = stringResource(submitLabelRes),
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(spacing.extraLarge))

                MmTertiaryButton(
                    onClick = onSecondaryActionClick,
                    modifier = Modifier.widthIn(min = dimensions.buttonMinWidth),
                    enabled = !isLoading,
                ) {
                    MmText.BodyMedium(
                        text = stringResource(secondaryActionLabelRes),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        if (isLoading) {
            MmLoadingOverlay(modifier = Modifier.fillMaxSize())
        }
    }
}

/**
 * Tracks field focus transitions so `onBlur` fires only after the field has actually been focused,
 * preventing spurious validation errors on initial composition.
 */
internal class FocusBlurTracker {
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

/**
 * Renders field validation supporting text while always reserving [errorText]'s measured vertical
 * height to prevent form layout jumps, hiding invisible text from TalkBack and semantics.
 */
@Composable
internal fun AuthFieldSupportingText(
    errorText: String,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    MmText.LabelSmall(
        text = errorText,
        modifier = modifier.then(
            if (visible) {
                Modifier
            } else {
                Modifier
                    .alpha(HIDDEN_ERROR_ALPHA)
                    .clearAndSetSemantics {}
            },
        ),
    )
}
