package com.martorell.albert.meteomartocompose.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndColors
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SimpleWeatherPalette

private const val LIGHT_TOP_GLOW_ALPHA = 0.85f
private const val LIGHT_SECONDARY_GLOW_ALPHA = 0.65f
private const val NOCTURNAL_TOP_GLOW_ALPHA = 0.95f
private const val NOCTURNAL_SECONDARY_GLOW_ALPHA = 0.22f
private const val EXTREME_ALERT_TOP_GLOW_ALPHA = 0.85f
private const val EXTREME_ALERT_SECONDARY_GLOW_ALPHA = 0.85f

private const val TOP_GLOW_CENTER_X_FRACTION = 0.18f
private const val TOP_GLOW_CENTER_Y_FRACTION = 0.14f
private const val TOP_GLOW_RADIUS_FRACTION = 0.88f

private const val SECONDARY_GLOW_CENTER_X_FRACTION = 0.86f
private const val SECONDARY_GLOW_CENTER_Y_FRACTION = 0.56f
private const val SECONDARY_GLOW_RADIUS_FRACTION = 0.78f

private const val MIN_DIMENSION_PX = 1f

internal data class AtmosphericGlowColors(
    val primaryGlow: Color,
    val secondaryGlow: Color,
)

/**
 * Resolves cached radial glow colors using polarity-calibrated tokens and alphas (`0.85f`/`0.65f`
 * for light palettes, `0.95f` `primaryContainer` + `0.22f` `secondary` for nocturnal dark polarity,
 * and `0.85f` `surfaceContainerHigh` + `0.85f` `secondaryContainer` for [ExtremeAlertPalette]).
 */
internal fun resolveAtmosphericGlowColors(
    palette: SimpleWeatherPalette,
    colors: FndColors,
): AtmosphericGlowColors = when {
    colors.isLight -> AtmosphericGlowColors(
        primaryGlow = colors.primaryContainer.copy(alpha = LIGHT_TOP_GLOW_ALPHA),
        secondaryGlow = colors.secondaryContainer.copy(alpha = LIGHT_SECONDARY_GLOW_ALPHA),
    )

    palette == ExtremeAlertPalette -> AtmosphericGlowColors(
        primaryGlow = colors.surfaceContainerHigh.copy(alpha = EXTREME_ALERT_TOP_GLOW_ALPHA),
        secondaryGlow = colors.secondaryContainer.copy(alpha = EXTREME_ALERT_SECONDARY_GLOW_ALPHA),
    )

    else -> AtmosphericGlowColors(
        primaryGlow = colors.primaryContainer.copy(alpha = NOCTURNAL_TOP_GLOW_ALPHA),
        secondaryGlow = colors.secondary.copy(alpha = NOCTURNAL_SECONDARY_GLOW_ALPHA),
    )
}

/**
 * Draws a cached dual-radial atmospheric glow using the active [MeteoMartoTheme] semantic tokens
 * and light/dark polarity calibration behind screens, top app bars, and bottom navigation bars.
 *
 * @param modifier Layout modifier supplied by the caller to size and position the backdrop.
 */
@Composable
fun MmAtmosphericBackdrop(
    modifier: Modifier = Modifier,
) {
    val glowColors = resolveAtmosphericGlowColors(
        palette = MeteoMartoTheme.palette,
        colors = MeteoMartoTheme.colors,
    )

    Box(
        modifier = modifier.drawWithCache {
            val minSide = size.minDimension.coerceAtLeast(MIN_DIMENSION_PX)
            val topCenter = Offset(
                x = size.width * TOP_GLOW_CENTER_X_FRACTION,
                y = size.height * TOP_GLOW_CENTER_Y_FRACTION,
            )
            val secondaryCenter = Offset(
                x = size.width * SECONDARY_GLOW_CENTER_X_FRACTION,
                y = size.height * SECONDARY_GLOW_CENTER_Y_FRACTION,
            )
            val topBrush = Brush.radialGradient(
                colors = listOf(glowColors.primaryGlow, Color.Transparent),
                center = topCenter,
                radius = minSide * TOP_GLOW_RADIUS_FRACTION,
            )
            val secondaryBrush = Brush.radialGradient(
                colors = listOf(glowColors.secondaryGlow, Color.Transparent),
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

@MmPreview
@MmDevicePreview
@Composable
private fun MmAtmosphericBackdropPreview() {
    MeteoMartoTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MeteoMartoTheme.colors.background),
        ) {
            MmAtmosphericBackdrop(modifier = Modifier.matchParentSize())
        }
    }
}

@MmDynamicPalettesPreview
@Composable
private fun MmAtmosphericBackdropPalettesPreview() {
    MmDynamicPalettesShowcase {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(MeteoMartoTheme.dimensions.errorIconSize),
        ) {
            MmAtmosphericBackdrop(modifier = Modifier.matchParentSize())
        }
    }
}
