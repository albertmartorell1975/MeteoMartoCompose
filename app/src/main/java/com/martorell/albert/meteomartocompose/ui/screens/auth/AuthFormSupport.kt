package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText

private const val HIDDEN_ERROR_ALPHA = 0f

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
