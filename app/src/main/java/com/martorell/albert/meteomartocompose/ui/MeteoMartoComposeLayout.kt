package com.martorell.albert.meteomartocompose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

/**
 * Root app layout wrapper applying MeteoMartoTheme with DayBaselinePalette over a full-screen
 * background surface.
 */
@Composable
fun MeteoMartoComposeLayout(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {

    MeteoMartoTheme(
        palette = DayBaselinePalette,
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MeteoMartoTheme.colors.background),
        ) {
            content()
        }
    }

}
