package com.martorell.albert.meteomartocompose.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePreviewHandler

// Overrides Coil's AsyncImage preview handler so network URLs render a solid placeholder color.
@OptIn(ExperimentalCoilApi::class)
val previewAsyncImageCoil = AsyncImagePreviewHandler {
    ColorImage(Color.Green.toArgb())
}