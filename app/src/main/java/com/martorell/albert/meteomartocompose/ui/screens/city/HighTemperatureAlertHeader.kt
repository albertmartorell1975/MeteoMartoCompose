package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import java.util.Locale

@Composable
internal fun HighTemperatureAlertHeader(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MeteoMartoTheme.colors

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MmText.LabelMedium(
            text = stringResource(R.string.city_top_bar_title).uppercase(Locale.getDefault()),
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurfaceVariant,
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize(),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = colors.errorContainer,
                contentColor = colors.onSurface,
            ),
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.close_high_temp_alert),
            )
        }
    }
}
