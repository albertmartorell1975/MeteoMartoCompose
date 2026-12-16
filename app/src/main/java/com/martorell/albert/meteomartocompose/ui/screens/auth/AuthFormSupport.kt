package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.martorell.albert.meteomartocompose.ui.MeteoMartoComposeLayout
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

private const val HIDDEN_ERROR_ALPHA = 0f

private const val TOP_GLOW_ALPHA = 0.85f
private const val TOP_GLOW_CENTER_X_FRACTION = 0.18f
private const val TOP_GLOW_CENTER_Y_FRACTION = 0.14f
private const val TOP_GLOW_RADIUS_FRACTION = 0.88f
private const val SECONDARY_GLOW_ALPHA = 0.65f
private const val SECONDARY_GLOW_CENTER_X_FRACTION = 0.86f
private const val SECONDARY_GLOW_CENTER_Y_FRACTION = 0.56f
private const val SECONDARY_GLOW_RADIUS_FRACTION = 0.78f

/**
 * Draws the shared soft radial morning-mist glow backdrop behind authentication screens using
 * [MeteoMartoTheme] container tokens.
 */
@Composable
internal fun AuthAtmosphericBackdrop(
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

@MmPreview
@Composable
private fun AuthAtmosphericBackdropPreview() {
    MeteoMartoComposeLayout {
        AuthAtmosphericBackdrop(
            modifier = Modifier.fillMaxSize(),
        )
    }
}
