package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPrimaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.navigation.SystemBarAppearanceEffect
import java.util.Locale

private const val THERMAL_GLOW_CENTER_X_FRACTION = 0.5f
private const val THERMAL_GLOW_CENTER_Y_FRACTION = 0.30f
private const val THERMAL_GLOW_RADIUS_FRACTION = 0.85f
private const val THERMAL_STOP_INNER = 0.0f
private const val THERMAL_STOP_MID = 0.50f
private const val THERMAL_STOP_OUTER = 1.0f
private const val ICON_HALO_ALPHA = 0.45f
private const val ICON_HALO_RADIUS_FRACTION = 0.5f

/**
 * Full-screen entry point for the high-temperature warning dialog under [ExtremeAlertPalette].
 * Synchronizes dialog system-bar contrast with the dark crimson backdrop and delegates rendering to [HighTemperatureAlertContent].
 */
@Composable
fun HighTemperatureAlertScreen(
    temperature: Double,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MeteoMartoTheme(palette = ExtremeAlertPalette) {
        SystemBarAppearanceEffect(isLight = MeteoMartoTheme.colors.isLight)
        HighTemperatureAlertContent(
            temperature = temperature,
            onDismiss = onDismiss,
            modifier = modifier,
        )
    }
}

/**
 * Stateless Stitch-aligned alert layout wrapped in `MeteoMartoTheme(palette = ExtremeAlertPalette)`.
 * Renders the atmospheric thermal backdrop, top close header, warning icon, locale-formatted Celsius [temperature] message, and dismissal CTA.
 */
@Composable
fun HighTemperatureAlertContent(
    temperature: Double,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MeteoMartoTheme(palette = ExtremeAlertPalette) {
        val colors = MeteoMartoTheme.colors
        val spacing = MeteoMartoTheme.spacing
        val dimensions = MeteoMartoTheme.dimensions
        val normalizedTemperature = if (temperature == 0.0) 0.0 else temperature

        Box(
            modifier = modifier
                .fillMaxSize()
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
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = spacing.large,
                            top = spacing.medium,
                            end = spacing.large,
                            bottom = spacing.small,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MmText.LabelMedium(
                        text = stringResource(R.string.city_top_bar_title).uppercase(Locale.getDefault()),
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = colors.errorContainer,
                            contentColor = colors.onSurface,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close_high_temp_alert),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = spacing.large,
                            vertical = spacing.medium,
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
                        Box(
                            modifier = Modifier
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

                        Spacer(modifier = Modifier.height(spacing.large))

                        MmText.HeadlineLarge(
                            text = stringResource(R.string.high_temp_notif_title),
                            fontWeight = FontWeight.Medium,
                            color = colors.onSurface,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(spacing.medium))

                        MmText.BodyLarge(
                            text = stringResource(R.string.high_temp_notif_content, normalizedTemperature),
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(spacing.extraLarge))

                        MmPrimaryButton(
                            onClick = onDismiss,
                            modifier = Modifier.widthIn(
                                min = dimensions.buttonMinWidth,
                                max = dimensions.authFormWidth,
                            ),
                        ) {
                            MmText.LabelLarge(text = stringResource(R.string.accept_warning))
                        }
                    }
                }
            }
        }
    }
}

@MmPreview
@MmDevicePreview
@Composable
private fun HighTemperatureAlertContentPreview() {
    HighTemperatureAlertContent(
        temperature = 35.5,
        onDismiss = {},
    )
}
