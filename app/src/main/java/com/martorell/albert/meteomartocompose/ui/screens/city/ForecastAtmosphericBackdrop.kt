package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

private const val TOP_GLOW_ALPHA = 0.38f
private const val TOP_GLOW_CENTER_X_FRACTION = 0.22f
private const val TOP_GLOW_CENTER_Y_FRACTION = 0.16f
private const val TOP_GLOW_RADIUS_FRACTION = 0.78f
private const val SECONDARY_GLOW_ALPHA = 0.26f
private const val SECONDARY_GLOW_CENTER_X_FRACTION = 0.84f
private const val SECONDARY_GLOW_CENTER_Y_FRACTION = 0.48f
private const val SECONDARY_GLOW_RADIUS_FRACTION = 0.66f
private const val LOWER_GLOW_ALPHA = 0.20f
private const val LOWER_GLOW_CENTER_X_FRACTION = 0.28f
private const val LOWER_GLOW_CENTER_Y_FRACTION = 0.86f
private const val LOWER_GLOW_RADIUS_FRACTION = 0.58f

/** Draws cached multi-stop atmospheric radial glows behind forecast and error content using active palette container tokens. */
@Composable
internal fun ForecastAtmosphericBackdrop(
    modifier: Modifier = Modifier,
) {
    val primaryGlow = MeteoMartoTheme.colors.primaryContainer.copy(alpha = TOP_GLOW_ALPHA)
    val secondaryGlow = MeteoMartoTheme.colors.secondaryContainer.copy(alpha = SECONDARY_GLOW_ALPHA)
    val lowerGlow = MeteoMartoTheme.colors.primaryContainer.copy(alpha = LOWER_GLOW_ALPHA)

    Box(
        modifier = modifier.drawWithCache {
            val minSide = size.minDimension.coerceAtLeast(1f)
            val topBrush = Brush.radialGradient(
                colors = listOf(primaryGlow, Color.Transparent),
                center = Offset(
                    x = size.width * TOP_GLOW_CENTER_X_FRACTION,
                    y = size.height * TOP_GLOW_CENTER_Y_FRACTION,
                ),
                radius = minSide * TOP_GLOW_RADIUS_FRACTION,
            )
            val secondaryBrush = Brush.radialGradient(
                colors = listOf(secondaryGlow, Color.Transparent),
                center = Offset(
                    x = size.width * SECONDARY_GLOW_CENTER_X_FRACTION,
                    y = size.height * SECONDARY_GLOW_CENTER_Y_FRACTION,
                ),
                radius = minSide * SECONDARY_GLOW_RADIUS_FRACTION,
            )
            val lowerBrush = Brush.radialGradient(
                colors = listOf(lowerGlow, Color.Transparent),
                center = Offset(
                    x = size.width * LOWER_GLOW_CENTER_X_FRACTION,
                    y = size.height * LOWER_GLOW_CENTER_Y_FRACTION,
                ),
                radius = minSide * LOWER_GLOW_RADIUS_FRACTION,
            )

            onDrawBehind {
                drawRect(brush = topBrush)
                drawRect(brush = secondaryBrush)
                drawRect(brush = lowerBrush)
            }
        },
    )
}

@MmPreview
@Composable
private fun ForecastAtmosphericBackdropPreview() {
    MeteoMartoTheme(palette = DayBaselinePalette) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MeteoMartoTheme.colors.background),
        ) {
            ForecastAtmosphericBackdrop(modifier = Modifier.matchParentSize())
        }
    }
}
