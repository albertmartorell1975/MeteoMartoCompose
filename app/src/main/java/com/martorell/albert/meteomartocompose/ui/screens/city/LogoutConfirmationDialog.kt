package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDialog
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmSecondaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmTertiaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText

/** Displays the logout confirmation dialog inheriting the active screen palette. */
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
