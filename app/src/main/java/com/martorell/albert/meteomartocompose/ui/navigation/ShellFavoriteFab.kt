package com.martorell.albert.meteomartocompose.ui.navigation

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

/** Renders the shell favorite toggle floating action button styled with the active theme's primary container tokens. */
@Composable
internal fun ShellFavoriteFab(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(MeteoMartoTheme.spacing.medium),
        containerColor = MeteoMartoTheme.colors.primaryContainer,
        contentColor = MeteoMartoTheme.colors.onPrimaryContainer,
    ) {
        Icon(
            imageVector = if (isFavorite) {
                Icons.Default.Favorite
            } else {
                Icons.Default.FavoriteBorder
            },
            contentDescription = stringResource(
                if (isFavorite) {
                    R.string.remove_from_favorites
                } else {
                    R.string.add_to_favorites
                },
            ),
        )
    }
}
