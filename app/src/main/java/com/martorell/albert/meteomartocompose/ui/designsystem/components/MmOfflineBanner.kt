package com.martorell.albert.meteomartocompose.ui.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

/**
 * Discreet palette-adaptive banner indicating that the displayed forecast is served from
 * local cache while the device is offline.
 *
 * @param message Localized offline status and optional last-updated timestamp text.
 * @param modifier Modifier applied to the root banner surface.
 */
@Composable
fun MmOfflineBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    val colors = MeteoMartoTheme.colors
    val spacing = MeteoMartoTheme.spacing

    Surface(
        modifier = modifier,
        shape = MeteoMartoTheme.shapes.card,
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurfaceVariant,
        border = BorderStroke(
            width = MeteoMartoTheme.dimensions.borderStrokeWidth,
            color = colors.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = spacing.medium, vertical = spacing.small)
                .semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.spacedBy(spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                modifier = Modifier.size(spacing.medium),
                tint = colors.onSurfaceVariant,
            )
            MmText.LabelMedium(
                text = message,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

private const val PREVIEW_OFFLINE_MESSAGE = "Offline · Last updated: 11/14/23, 10:13 AM"

@MmPreview
@Composable
private fun MmOfflineBannerPreview() {
    MeteoMartoTheme {
        Surface(color = MeteoMartoTheme.colors.background) {
            MmOfflineBanner(
                message = PREVIEW_OFFLINE_MESSAGE,
                modifier = Modifier.padding(MeteoMartoTheme.spacing.medium),
            )
        }
    }
}

@MmDynamicPalettesPreview
@Composable
private fun MmOfflineBannerPalettesPreview() {
    MmDynamicPalettesShowcase {
        MmOfflineBanner(
            message = PREVIEW_OFFLINE_MESSAGE,
            modifier = Modifier.padding(MeteoMartoTheme.spacing.medium),
        )
    }
}
