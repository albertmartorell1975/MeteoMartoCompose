package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmOfflineBanner
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmWeatherInfo
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel

/** Renders the scrollable centered [MmWeatherInfo] forecast layout with optional offline banner, bottom action button, and FAB clearance. */
@Composable
internal fun ForecastSuccessBody(
    forecast: CityForecastUiModel,
    modifier: Modifier = Modifier,
    isOffline: Boolean = false,
    titleFontWeight: FontWeight = FontWeight.Normal,
    showBottomFabClearance: Boolean = false,
    isTopBarCollapsed: () -> Boolean = { false },
    titleModifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
    temperatureModifier: Modifier = Modifier,
    actionButton: (@Composable () -> Unit)? = null,
) {
    val scrollState = rememberScrollState()
    val canScroll by remember(scrollState, isTopBarCollapsed) {
        derivedStateOf {
            isTopBarCollapsed() || scrollState.maxValue in 1 until Int.MAX_VALUE
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(state = scrollState, enabled = canScroll)
            .padding(
                horizontal = MeteoMartoTheme.spacing.medium,
                vertical = MeteoMartoTheme.spacing.medium,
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
            if (isOffline) {
                val offlineMessage = forecast.lastUpdatedTimestamp?.let { timestamp ->
                    stringResource(R.string.offline_cached_last_updated, timestamp)
                } ?: stringResource(R.string.offline_cached_banner)
                MmOfflineBanner(message = offlineMessage)
                Spacer(Modifier.height(MeteoMartoTheme.spacing.medium))
            }

            MmWeatherInfo(
                forecast = forecast,
                titleFontWeight = titleFontWeight,
                modifier = Modifier.fillMaxWidth(),
                titleModifier = titleModifier,
                iconModifier = iconModifier,
                temperatureModifier = temperatureModifier,
            )

            if (actionButton != null) {
                Spacer(Modifier.height(MeteoMartoTheme.spacing.small))
                actionButton()
            }

            if (showBottomFabClearance) {
                Spacer(
                    Modifier.height(
                        MeteoMartoTheme.dimensions.buttonHeight + MeteoMartoTheme.spacing.small,
                    ),
                )
            }
        }
    }
}
