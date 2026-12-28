package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmAtmosphericBackdrop
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmErrorState
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

/** Renders the forecast error or location-recovery state forced to [DayBaselinePalette] over an optional atmospheric backdrop. */
@Composable
internal fun ForecastErrorContent(
    title: String,
    description: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    drawOwnBackdrop: Boolean = true,
    isTopBarCollapsed: () -> Boolean = { false },
) {
    MeteoMartoTheme(palette = DayBaselinePalette) {
        Box(
            modifier = modifier.then(
                if (drawOwnBackdrop) {
                    Modifier.background(MeteoMartoTheme.colors.background)
                } else {
                    Modifier
                },
            ),
        ) {
            if (drawOwnBackdrop) {
                MmAtmosphericBackdrop(modifier = Modifier.matchParentSize())
            }

            val scrollState = rememberScrollState()
            val canScroll by remember(scrollState, isTopBarCollapsed) {
                derivedStateOf {
                    isTopBarCollapsed() || scrollState.maxValue in 1 until Int.MAX_VALUE
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(state = scrollState, enabled = canScroll),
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
