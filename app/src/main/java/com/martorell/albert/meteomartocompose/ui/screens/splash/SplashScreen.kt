package com.martorell.albert.meteomartocompose.ui.screens.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.drawWithCache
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
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyFndColors

private val OUTER_HALO_SIZE = 208.dp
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
private const val HALO_CENTER_ALPHA = 0.38f
private const val HALO_MID_ALPHA = 0.22f
private const val HALO_MID_STOP = 0.42f
private const val HALO_EDGE_STOP = 0.82f
private const val CENTER_WASH_X_RATIO = 0.5f
private const val CENTER_WASH_Y_RATIO = 0.45f
private const val CENTER_WASH_RADIUS_RATIO = 0.75f
private const val CENTER_WASH_MID_STOP = 0.55f
private const val TOP_GLOW_CENTER_X_RATIO = 0.12f
private const val TOP_GLOW_CENTER_Y_RATIO = 0.08f
private const val TOP_GLOW_RADIUS_RATIO = 0.55f
private const val TOP_GLOW_ALPHA = 0.38f
private const val TOP_GLOW_MID_ALPHA = 0.16f
private const val TOP_GLOW_MID_STOP = 0.5f
private const val MID_GLOW_CENTER_X_RATIO = 0.96f
private const val MID_GLOW_CENTER_Y_RATIO = 0.38f
private const val MID_GLOW_RADIUS_RATIO = 0.52f
private const val MID_GLOW_ALPHA = 0.28f
private const val BOTTOM_GLOW_CENTER_X_RATIO = 0.35f
private const val BOTTOM_GLOW_CENTER_Y_RATIO = 0.96f
private const val BOTTOM_GLOW_RADIUS_RATIO = 0.55f
private const val BOTTOM_GLOW_ALPHA = 0.30f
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
    val surfaceColor = MeteoMartoTheme.colors.surface
    val backgroundColor = MeteoMartoTheme.colors.background
    val coolGlowColor = MeteoMartoTheme.colors.primaryContainer
    val warmPrimaryGlowColor = SunnyFndColors.primaryContainer
    val warmSecondaryGlowColor = SunnyFndColors.secondaryContainer
    val loadingDescription = stringResource(R.string.loading_content_description)

    MmScaffold(modifier = modifier) {
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .drawWithCache {
                    if (size.minDimension <= 0f) {
                        return@drawWithCache onDrawBehind {}
                    }

                    val centerWashCenter = Offset(
                        x = size.width * CENTER_WASH_X_RATIO,
                        y = size.height * CENTER_WASH_Y_RATIO,
                    )
                    val centerWashRadius = size.maxDimension * CENTER_WASH_RADIUS_RATIO
                    val centerWashBrush = Brush.radialGradient(
                        0f to surfaceColor,
                        CENTER_WASH_MID_STOP to surfaceColor,
                        1f to backgroundColor,
                        center = centerWashCenter,
                        radius = centerWashRadius,
                    )

                    val topCenter = Offset(
                        x = size.width * TOP_GLOW_CENTER_X_RATIO,
                        y = size.height * TOP_GLOW_CENTER_Y_RATIO,
                    )
                    val topRadius = size.maxDimension * TOP_GLOW_RADIUS_RATIO
                    val topGlowBrush = Brush.radialGradient(
                        0f to warmPrimaryGlowColor.copy(alpha = TOP_GLOW_ALPHA),
                        TOP_GLOW_MID_STOP to warmSecondaryGlowColor.copy(alpha = TOP_GLOW_MID_ALPHA),
                        1f to Color.Transparent,
                        center = topCenter,
                        radius = topRadius,
                    )

                    val midCenter = Offset(
                        x = size.width * MID_GLOW_CENTER_X_RATIO,
                        y = size.height * MID_GLOW_CENTER_Y_RATIO,
                    )
                    val midRadius = size.maxDimension * MID_GLOW_RADIUS_RATIO
                    val midGlowBrush = Brush.radialGradient(
                        colors = listOf(
                            coolGlowColor.copy(alpha = MID_GLOW_ALPHA),
                            Color.Transparent,
                        ),
                        center = midCenter,
                        radius = midRadius,
                    )

                    val bottomCenter = Offset(
                        x = size.width * BOTTOM_GLOW_CENTER_X_RATIO,
                        y = size.height * BOTTOM_GLOW_CENTER_Y_RATIO,
                    )
                    val bottomRadius = size.maxDimension * BOTTOM_GLOW_RADIUS_RATIO
                    val bottomGlowBrush = Brush.radialGradient(
                        colors = listOf(
                            warmSecondaryGlowColor.copy(alpha = BOTTOM_GLOW_ALPHA),
                            Color.Transparent,
                        ),
                        center = bottomCenter,
                        radius = bottomRadius,
                    )

                    onDrawBehind {
                        drawRect(brush = centerWashBrush)
                        drawCircle(
                            brush = topGlowBrush,
                            radius = topRadius,
                            center = topCenter,
                        )
                        drawCircle(
                            brush = midGlowBrush,
                            radius = midRadius,
                            center = midCenter,
                        )
                        drawCircle(
                            brush = bottomGlowBrush,
                            radius = bottomRadius,
                            center = bottomCenter,
                        )
                    }
                },
        )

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
                                    0f to warmPrimaryGlowColor.copy(alpha = HALO_CENTER_ALPHA),
                                    HALO_MID_STOP to warmSecondaryGlowColor.copy(alpha = HALO_MID_ALPHA),
                                    HALO_EDGE_STOP to Color.Transparent,
                                    1f to Color.Transparent,
                                ),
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
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
            }

            LinearProgressIndicator(
                modifier = Modifier
                    .padding(
                        top = MeteoMartoTheme.spacing.medium,
                        bottom = MeteoMartoTheme.spacing.medium,
                    )
                    .width(PROGRESS_INDICATOR_WIDTH)
                    .height(PROGRESS_INDICATOR_HEIGHT)
                    .clip(MeteoMartoTheme.shapes.pill)
                    .semantics {
                        contentDescription = loadingDescription
                    },
                color = MeteoMartoTheme.colors.onSurface,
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
