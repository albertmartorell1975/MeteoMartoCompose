package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDialog
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDialogPreviewLayout
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmSecondaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmTertiaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

/** Confirmation dialog asking the user to unmark [cityName] as a favorite city. */
@Composable
internal fun DeleteFavoriteConfirmationDialog(
    cityName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MmDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = {
            MmText.HeadlineSmall(
                text = stringResource(R.string.delete_favority_city_title),
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            MmText.BodyMedium(
                text = stringResource(R.string.delete_favority_city_explanation, cityName),
            )
        },
        confirmButton = {
            MmSecondaryButton(onClick = onConfirm) {
                MmText.LabelLarge(text = stringResource(R.string.delete_favority_city_action))
            }
        },
        dismissButton = {
            MmTertiaryButton(onClick = onDismiss) {
                MmText.LabelLarge(text = stringResource(R.string.delete_favority_city_cancel))
            }
        },
    )
}

@MmPreview
@Composable
private fun DeleteFavoriteConfirmationDialogPreview() {
    MeteoMartoTheme(palette = DayBaselinePalette) {
        Surface(color = MeteoMartoTheme.colors.background) {
            Surface(
                shape = MeteoMartoTheme.shapes.dialog,
                color = MeteoMartoTheme.colors.surface,
                modifier = Modifier.padding(MeteoMartoTheme.spacing.medium),
            ) {
                MmDialogPreviewLayout(
                    modifier = Modifier.padding(MeteoMartoTheme.spacing.large),
                    title = {
                        MmText.HeadlineSmall(
                            text = stringResource(R.string.delete_favority_city_title),
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    text = {
                        MmText.BodyMedium(
                            text = stringResource(
                                R.string.delete_favority_city_explanation,
                                "Barcelona",
                            ),
                        )
                    },
                    confirmButton = {
                        MmSecondaryButton(onClick = {}) {
                            MmText.LabelLarge(
                                text = stringResource(R.string.delete_favority_city_action),
                            )
                        }
                    },
                    dismissButton = {
                        MmTertiaryButton(onClick = {}) {
                            MmText.LabelLarge(
                                text = stringResource(R.string.delete_favority_city_cancel),
                            )
                        }
                    },
                )
            }
        }
    }
}
