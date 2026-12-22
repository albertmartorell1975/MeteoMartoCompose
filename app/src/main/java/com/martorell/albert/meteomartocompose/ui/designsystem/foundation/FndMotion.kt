package com.martorell.albert.meteomartocompose.ui.designsystem.foundation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset

/**
 * Motion tokens separating expressive interactive spring feedback from calm "Brisa i Boira"
 * atmospheric easing specs for navigation and surface transitions.
 */
object FndMotion {
    const val SPRING_DAMPING = Spring.DampingRatioMediumBouncy
    const val SPRING_STIFFNESS = Spring.StiffnessMediumLow
    const val NAVIGATION_SLIDE_FRACTION = 0.12f
    const val NAVIGATION_EXIT_SLIDE_FRACTION = 0.06f
    const val NAVIGATION_DRIFT_FRACTION = 0.02f
    const val NAVIGATION_ENTER_SCALE = 0.96f

    // Brisa i Boira choreography: swift exit clears mist before delayed rising-enter fades in.
    private const val FADE_THROUGH_EXIT_DURATION_MS = 110 // Quick clear-out avoids overlapping ghosting.
    private const val FADE_THROUGH_ENTER_DURATION_MS = 260 // Soft dawn-like alpha arrival after exit starts.
    private const val FADE_THROUGH_DRIFT_DURATION_MS = 280 // Slightly longer vertical mist settle than alpha.
    private const val FADE_THROUGH_ENTER_DELAY_MS = 90 // Sequential stagger leaves brief breathing room.
    private const val SLIDE_OFFSET_DURATION_MS = 340 // Unhurried horizontal shared-axis glide (EaseOutQuart).
    private const val SLIDE_FADE_ENTER_DURATION_MS = 320 // Enter crossfade resolves just before glide settles.
    private const val SLIDE_FADE_EXIT_DURATION_MS = 260 // Exiting screen recedes slightly faster than incoming.
    private const val SURFACE_COLOR_DURATION_MS = 420 // Calm dusk/dawn palette wash on shell background.
    private const val SURFACE_FADE_DURATION_MS = 300 // Smooth fade for backdrop, loading scrim, and alert modal.

    val NavigationEasing = CubicBezierEasing(0.25f, 1f, 0.5f, 1f)

    val SpringExpressiveInt = spring<Int>(
        dampingRatio = SPRING_DAMPING,
        stiffness = SPRING_STIFFNESS,
    )

    val FadeThroughExitSpec = tween<Float>(
        durationMillis = FADE_THROUGH_EXIT_DURATION_MS,
        easing = LinearEasing,
    )

    val FadeThroughEnterSpec = tween<Float>(
        durationMillis = FADE_THROUGH_ENTER_DURATION_MS,
        delayMillis = FADE_THROUGH_ENTER_DELAY_MS,
        easing = FastOutSlowInEasing,
    )

    val FadeThroughDriftSpec = tween<IntOffset>(
        durationMillis = FADE_THROUGH_DRIFT_DURATION_MS,
        delayMillis = FADE_THROUGH_ENTER_DELAY_MS,
        easing = FastOutSlowInEasing,
    )

    val SlideOffsetSpec = tween<IntOffset>(
        durationMillis = SLIDE_OFFSET_DURATION_MS,
        easing = NavigationEasing,
    )

    val SlideFadeEnterSpec = tween<Float>(
        durationMillis = SLIDE_FADE_ENTER_DURATION_MS,
        easing = FastOutSlowInEasing,
    )

    val SlideFadeExitSpec = tween<Float>(
        durationMillis = SLIDE_FADE_EXIT_DURATION_MS,
        easing = FastOutSlowInEasing,
    )

    val SurfaceColorSpec = tween<Color>(
        durationMillis = SURFACE_COLOR_DURATION_MS,
        easing = FastOutSlowInEasing,
    )

    val SurfaceFadeSpec = tween<Float>(
        durationMillis = SURFACE_FADE_DURATION_MS,
        easing = FastOutSlowInEasing,
    )

    object Labels {
        const val BUTTON_WEIGHT = "ButtonWeightAnimation"
        const val SHELL_BACKGROUND = "ShellBackgroundAnimation"
        const val SHELL_BACKDROP = "ShellBackdropAnimation"
        const val SHELL_LOADING_OVERLAY = "ShellLoadingOverlayAnimation"
        const val ALERT_ENTRANCE = "AlertEntranceAnimation"
    }
}
