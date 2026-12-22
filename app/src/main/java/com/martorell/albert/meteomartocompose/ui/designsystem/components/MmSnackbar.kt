package com.martorell.albert.meteomartocompose.ui.designsystem.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

/**
 * Themed Material 3 `SnackbarHost` using high-contrast inverted surface tokens and
 * [MeteoMartoTheme.shapes] input corners.
 *
 * @param hostState `SnackbarHostState` driving displayed snackbar entries.
 * @param modifier Modifier applied to the `SnackbarHost`.
 */
@Composable
fun MmSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier,
    ) { snackbarData ->
        Snackbar(
            snackbarData = snackbarData,
            shape = MeteoMartoTheme.shapes.input,
            containerColor = MeteoMartoTheme.colors.onSurface,
            contentColor = MeteoMartoTheme.colors.background,
            actionColor = MeteoMartoTheme.colors.primaryContainer,
            actionContentColor = MeteoMartoTheme.colors.primaryContainer,
            dismissActionContentColor = MeteoMartoTheme.colors.background,
        )
    }
}

/**
 * Suspends to display a snackbar on this `SnackbarHostState` with MeteoMarto defaults.
 *
 * @param message Text message displayed inside the snackbar.
 * @param actionLabel Optional action button label.
 * @param duration Display duration before automatic dismissal.
 * @return `SnackbarResult` indicating whether the action was performed or the snackbar was dismissed.
 */
suspend fun SnackbarHostState.showMmSnackbar(
    message: String,
    actionLabel: String? = null,
    duration: SnackbarDuration = SnackbarDuration.Short,
): SnackbarResult {
    return showSnackbar(
        message = message,
        actionLabel = actionLabel,
        duration = duration,
    )
}

@Composable
private fun MmSnackbarSample() {
    Snackbar(
        modifier = Modifier.padding(MeteoMartoTheme.spacing.medium),
        action = {
            TextButton(
                onClick = {},
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MeteoMartoTheme.colors.primaryContainer,
                ),
            ) {
                MmText.LabelLarge(text = "Accept")
            }
        },
        shape = MeteoMartoTheme.shapes.input,
        containerColor = MeteoMartoTheme.colors.onSurface,
        contentColor = MeteoMartoTheme.colors.background,
        actionContentColor = MeteoMartoTheme.colors.primaryContainer,
    ) {
        MmText.BodyMedium(text = "Unable to connect. Please check your network.")
    }
}

@MmPreview
@Composable
private fun MmSnackbarPreview() {
    MeteoMartoTheme {
        Surface(color = MeteoMartoTheme.colors.background) {
            MmSnackbarSample()
        }
    }
}

@MmDynamicPalettesPreview
@Composable
private fun MmSnackbarPalettesPreview() {
    MmDynamicPalettesShowcase {
        MmSnackbarSample()
    }
}
