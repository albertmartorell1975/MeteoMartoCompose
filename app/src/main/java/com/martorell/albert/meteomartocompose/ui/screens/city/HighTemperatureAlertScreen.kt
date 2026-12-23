package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPrimaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndMotion
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.navigation.SystemBarAppearanceEffect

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
    val isInspectionMode = LocalInspectionMode.current
    var hasEntered by rememberSaveable { mutableStateOf(isInspectionMode) }
    val visibleState = remember {
        MutableTransitionState(hasEntered).apply {
            targetState = true
        }
    }
    LaunchedEffect(Unit) {
        hasEntered = true
    }

    MeteoMartoTheme(palette = ExtremeAlertPalette) {
        SystemBarAppearanceEffect(isLight = MeteoMartoTheme.colors.isLight)
        AnimatedVisibility(
            visibleState = visibleState,
            enter = fadeIn(animationSpec = FndMotion.SurfaceFadeSpec) +
                scaleIn(
                    initialScale = FndMotion.NAVIGATION_ENTER_SCALE,
                    animationSpec = FndMotion.SurfaceFadeSpec,
                ),
            exit = fadeOut(animationSpec = FndMotion.SurfaceFadeSpec),
            label = FndMotion.Labels.ALERT_ENTRANCE,
        ) {
            HighTemperatureAlertContent(
                temperature = temperature,
                onDismiss = onDismiss,
                modifier = modifier,
            )
        }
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
                .thermalAlertBackdrop(colors = colors),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
            ) {
                HighTemperatureAlertHeader(
                    onDismiss = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = spacing.large,
                            top = spacing.medium,
                            end = spacing.large,
                            bottom = spacing.small,
                        ),
                )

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
                        HighTemperatureAlertWarningIcon()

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
