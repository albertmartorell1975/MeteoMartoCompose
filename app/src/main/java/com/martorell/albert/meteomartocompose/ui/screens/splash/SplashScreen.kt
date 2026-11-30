package com.martorell.albert.meteomartocompose.ui.screens.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.MeteoMartoComposeLayout
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmScaffold
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme

private val OUTER_HALO_SIZE = 208.dp
private val INNER_DISC_SIZE = 160.dp
private val LOGO_SIZE = 112.dp
private val PROGRESS_INDICATOR_WIDTH = 112.dp
private val PROGRESS_INDICATOR_HEIGHT = 4.dp

private const val HERO_WEIGHT = 1f
private const val HALO_PULSE_DURATION_MS = 1_900
private const val HALO_SCALE_MIN = 1.0f
private const val HALO_SCALE_MAX = 1.08f
private const val HALO_ALPHA_MIN = 0.65f
private const val HALO_ALPHA_MAX = 0.95f
private const val DEFAULT_HALO_SCALE = 1.0f
private const val DEFAULT_HALO_ALPHA = 0.8f
private const val HALO_CENTER_ALPHA = 0.45f
private const val HALO_MID_ALPHA = 0.25f
private const val INNER_DISC_ALPHA = 0.85f
private const val TOP_GLOW_CENTER_X_RATIO = 0.15f
private const val TOP_GLOW_CENTER_Y_RATIO = 0.12f
private const val TOP_GLOW_RADIUS_RATIO = 0.65f
private const val TOP_GLOW_ALPHA = 0.35f
private const val MID_GLOW_CENTER_X_RATIO = 0.9f
private const val MID_GLOW_CENTER_Y_RATIO = 0.42f
private const val MID_GLOW_RADIUS_RATIO = 0.6f
private const val MID_GLOW_ALPHA = 0.30f
private const val BOTTOM_GLOW_CENTER_X_RATIO = 0.5f
private const val BOTTOM_GLOW_CENTER_Y_RATIO = 0.88f
private const val BOTTOM_GLOW_RADIUS_RATIO = 0.7f
private const val BOTTOM_GLOW_ALPHA = 0.55f
private const val HALO_TRANSITION_LABEL = "splash_halo_pulse"
private const val HALO_SCALE_LABEL = "splash_halo_scale"
private const val HALO_ALPHA_LABEL = "splash_halo_alpha"

/**
 * Stateful splash welcome screen that drives the ambient logo halo pulse outside inspection mode
 * and delegates rendering to [SplashContent].
 */
@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
) {
    val haloScale: Float
    val haloAlpha: Float
    if (LocalInspectionMode.current) {
        haloScale = DEFAULT_HALO_SCALE
        haloAlpha = DEFAULT_HALO_ALPHA
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = HALO_TRANSITION_LABEL)
        val animatedScale by infiniteTransition.animateFloat(
            initialValue = HALO_SCALE_MIN,
            targetValue = HALO_SCALE_MAX,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = HALO_PULSE_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = HALO_SCALE_LABEL,
        )
        val animatedAlpha by infiniteTransition.animateFloat(
            initialValue = HALO_ALPHA_MIN,
            targetValue = HALO_ALPHA_MAX,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = HALO_PULSE_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = HALO_ALPHA_LABEL,
        )
        haloScale = animatedScale
        haloAlpha = animatedAlpha
    }

    SplashContent(
        modifier = modifier,
        haloScale = haloScale,
        haloAlpha = haloAlpha,
    )
}

/**
 * Stateless splash welcome UI rendering the ambient radial glow, app emblem, welcome title,
 * and bottom loading indicator under edge-to-edge safe drawing insets.
 */
@Composable
fun SplashContent(
    modifier: Modifier = Modifier,
    haloScale: Float = DEFAULT_HALO_SCALE,
    haloAlpha: Float = DEFAULT_HALO_ALPHA,
) {
    val primaryGlowColor = MeteoMartoTheme.colors.primaryContainer
    val secondaryGlowColor = MeteoMartoTheme.colors.secondaryContainer
    val surfaceGlowColor = MeteoMartoTheme.colors.surface
    val loadingDescription = stringResource(R.string.loading_content_description)

    MmScaffold(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            if (size.minDimension <= 0f) return@Canvas

            val topCenter = Offset(
                x = size.width * TOP_GLOW_CENTER_X_RATIO,
                y = size.height * TOP_GLOW_CENTER_Y_RATIO,
            )
            val topRadius = size.maxDimension * TOP_GLOW_RADIUS_RATIO
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryGlowColor.copy(alpha = TOP_GLOW_ALPHA),
                        Color.Transparent,
                    ),
                    center = topCenter,
                    radius = topRadius,
                ),
                radius = topRadius,
                center = topCenter,
            )

            val midCenter = Offset(
                x = size.width * MID_GLOW_CENTER_X_RATIO,
                y = size.height * MID_GLOW_CENTER_Y_RATIO,
            )
            val midRadius = size.maxDimension * MID_GLOW_RADIUS_RATIO
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlowColor.copy(alpha = MID_GLOW_ALPHA),
                        Color.Transparent,
                    ),
                    center = midCenter,
                    radius = midRadius,
                ),
                radius = midRadius,
                center = midCenter,
            )

            val bottomCenter = Offset(
                x = size.width * BOTTOM_GLOW_CENTER_X_RATIO,
                y = size.height * BOTTOM_GLOW_CENTER_Y_RATIO,
            )
            val bottomRadius = size.maxDimension * BOTTOM_GLOW_RADIUS_RATIO
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        surfaceGlowColor.copy(alpha = BOTTOM_GLOW_ALPHA),
                        Color.Transparent,
                    ),
                    center = bottomCenter,
                    radius = bottomRadius,
                ),
                radius = bottomRadius,
                center = bottomCenter,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(
                    horizontal = MeteoMartoTheme.spacing.large,
                    vertical = MeteoMartoTheme.spacing.large,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .weight(HERO_WEIGHT)
                    .widthIn(max = MeteoMartoTheme.dimensions.maxContentWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(OUTER_HALO_SIZE)
                            .graphicsLayer {
                                scaleX = haloScale
                                scaleY = haloScale
                                alpha = haloAlpha
                            }
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        primaryGlowColor.copy(alpha = HALO_CENTER_ALPHA),
                                        secondaryGlowColor.copy(alpha = HALO_MID_ALPHA),
                                        Color.Transparent,
                                    ),
                                ),
                                shape = CircleShape,
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .size(INNER_DISC_SIZE)
                            .background(
                                color = surfaceGlowColor.copy(alpha = INNER_DISC_ALPHA),
                                shape = CircleShape,
                            ),
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo),
                        contentDescription = null,
                        modifier = Modifier.size(LOGO_SIZE).clip(CircleShape),
                    )
                }

                Spacer(modifier = Modifier.height(MeteoMartoTheme.spacing.large))

                MmText.HeadlineMedium(
                    text = stringResource(R.string.login_title),
                    color = MeteoMartoTheme.colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }

            LinearProgressIndicator(
                modifier = Modifier
                    .padding(top = MeteoMartoTheme.spacing.medium)
                    .width(PROGRESS_INDICATOR_WIDTH)
                    .height(PROGRESS_INDICATOR_HEIGHT)
                    .clip(MeteoMartoTheme.shapes.pill)
                    .semantics {
                        contentDescription = loadingDescription
                    },
                color = MeteoMartoTheme.colors.primary,
                trackColor = MeteoMartoTheme.colors.surfaceContainerHigh,
                strokeCap = StrokeCap.Round,
            )
        }
    }
}

@MmPreview
@MmDevicePreview
@Composable
private fun SplashScreenPreview() {
    MeteoMartoComposeLayout {
        SplashContent(modifier = Modifier.fillMaxSize())
    }
}
