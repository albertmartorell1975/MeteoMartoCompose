package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

/** Scrollable, `maxContentWidth`-centered empty state displayed when no cities are marked as favorite. */
@Composable
fun FavoriteEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    val spacing = MeteoMartoTheme.spacing
    val colors = MeteoMartoTheme.colors
    val dimensions = MeteoMartoTheme.dimensions

    Box(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(spacing.large),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = dimensions.maxContentWidth)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            Surface(
                shape = CircleShape,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                modifier = Modifier.size(dimensions.alertIconSize),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(spacing.extraLarge),
                    )
                }
            }

            MmText.TitleLarge(
                text = title,
                color = colors.onSurface,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )

            description?.takeIf { it.isNotBlank() }?.let { supportingText ->
                MmText.BodyMedium(
                    text = supportingText,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@MmPreview
@MmDevicePreview
@Composable
private fun FavoriteEmptyStatePreview() {
    MeteoMartoTheme(palette = DayBaselinePalette) {
        Surface(color = MeteoMartoTheme.colors.background) {
            FavoriteEmptyState(
                title = stringResource(R.string.no_favorites_cities),
                description = stringResource(R.string.no_favorites_cities_description),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
