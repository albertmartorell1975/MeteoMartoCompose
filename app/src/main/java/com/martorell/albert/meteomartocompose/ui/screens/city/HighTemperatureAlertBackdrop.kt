package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndColors
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

private const val THERMAL_GLOW_CENTER_X_FRACTION = 0.5f
private const val THERMAL_GLOW_CENTER_Y_FRACTION = 0.30f
private const val THERMAL_GLOW_RADIUS_FRACTION = 0.85f
private const val THERMAL_STOP_INNER = 0.0f
private const val THERMAL_STOP_MID = 0.50f
private const val THERMAL_STOP_OUTER = 1.0f
private const val ICON_HALO_ALPHA = 0.45f
private const val ICON_HALO_RADIUS_FRACTION = 0.5f

/** Applies a cached crimson radial thermal gradient backdrop using [colors] tokens. */
internal fun Modifier.thermalAlertBackdrop(
    colors: FndColors,
): Modifier = this
    .background(colors.background)
    .drawWithCache {
        val thermalCenter = Offset(
            x = size.width * THERMAL_GLOW_CENTER_X_FRACTION,
            y = size.height * THERMAL_GLOW_CENTER_Y_FRACTION,
        )
        val thermalRadius = size.maxDimension.coerceAtLeast(1f) * THERMAL_GLOW_RADIUS_FRACTION
        val thermalBrush = Brush.radialGradient(
            colorStops = arrayOf(
                THERMAL_STOP_INNER to colors.surfaceContainerHigh,
                THERMAL_STOP_MID to colors.background,
                THERMAL_STOP_OUTER to colors.errorContainer,
            ),
            center = thermalCenter,
            radius = thermalRadius,
        )
        onDrawBehind {
            drawRect(brush = thermalBrush)
        }
    }

@Composable
internal fun HighTemperatureAlertWarningIcon(
    modifier: Modifier = Modifier,
) {
    val colors = MeteoMartoTheme.colors
    val spacing = MeteoMartoTheme.spacing
    val dimensions = MeteoMartoTheme.dimensions

    Box(
        modifier = modifier
            .drawWithCache {
                val haloCenter = size.center
                val haloRadius = size.maxDimension.coerceAtLeast(1f) * ICON_HALO_RADIUS_FRACTION
                val haloBrush = Brush.radialGradient(
                    colors = listOf(
                        colors.surfaceContainerHigh.copy(alpha = ICON_HALO_ALPHA),
                        Color.Transparent,
                    ),
                    center = haloCenter,
                    radius = haloRadius,
                )
                onDrawBehind {
                    drawCircle(
                        brush = haloBrush,
                        radius = haloRadius,
                        center = haloCenter,
                    )
                }
            }
            .padding(spacing.medium),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_warning),
            contentDescription = stringResource(R.string.high_temp_alert_icon_description),
            modifier = Modifier.size(dimensions.alertIconSize),
        )
    }
}
