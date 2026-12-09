package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDialog
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmErrorState
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmSecondaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmTertiaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmWeatherInfo
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel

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

/** Renders layered radial atmospheric glows behind forecast content using [MeteoMartoTheme] container colors. */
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

/** Scrollable forecast body constrained to `maxContentWidth` with optional action slot and bottom FAB clearance. */
@Composable
internal fun ForecastSuccessBody(
    forecast: CityForecastUiModel,
    modifier: Modifier = Modifier,
    titleFontWeight: FontWeight = FontWeight.Normal,
    showBottomFabClearance: Boolean = false,
    actionButton: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = MeteoMartoTheme.spacing.medium,
                vertical = MeteoMartoTheme.spacing.large,
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = MeteoMartoTheme.dimensions.maxContentWidth)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MmWeatherInfo(
                forecast = forecast,
                titleFontWeight = titleFontWeight,
                modifier = Modifier.fillMaxWidth(),
            )

            if (actionButton != null) {
                Spacer(Modifier.height(MeteoMartoTheme.spacing.small))
                actionButton()
            }

            if (showBottomFabClearance) {
                Spacer(
                    Modifier.height(
                        MeteoMartoTheme.dimensions.buttonHeight + MeteoMartoTheme.spacing.large,
                    ),
                )
            }
        }
    }
}

/** Neutral [DayBaselinePalette] error and retry screen combining [ForecastAtmosphericBackdrop] with scrollable [MmErrorState]. */
@Composable
internal fun ForecastErrorContent(
    title: String,
    description: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MeteoMartoTheme(palette = DayBaselinePalette) {
        Box(
            modifier = modifier.background(MeteoMartoTheme.colors.background),
        ) {
            ForecastAtmosphericBackdrop(modifier = Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MmErrorState(
                    message = title,
                    description = description,
                    retryLabel = retryLabel,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** Logout confirmation [MmDialog] inheriting the active screen palette for both day and dark weather themes. */
@Composable
internal fun LogoutConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MmDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = {
            MmText.HeadlineSmall(
                text = stringResource(R.string.logout_title),
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            MmText.BodyMedium(
                text = stringResource(R.string.logout_explanation),
            )
        },
        confirmButton = {
            MmSecondaryButton(onClick = onConfirm) {
                MmText.LabelLarge(text = stringResource(R.string.logout_accept))
            }
        },
        dismissButton = {
            MmTertiaryButton(onClick = onDismiss) {
                MmText.LabelLarge(text = stringResource(R.string.logout_cancel))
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
            ForecastAtmosphericBackdrop(modifier = Modifier.fillMaxSize())
        }
    }
}

@MmPreview
@Composable
private fun ForecastErrorContentPreview() {
    ForecastErrorContent(
        title = stringResource(R.string.forecast_error_title),
        description = stringResource(R.string.error_connectivity),
        retryLabel = stringResource(R.string.update_forecast),
        onRetry = {},
        modifier = Modifier.fillMaxSize(),
    )
}
