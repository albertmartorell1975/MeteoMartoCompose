package com.martorell.albert.meteomartocompose.ui.designsystem.foundation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset

/**
 * Motion tokens separating expressive interactive spring feedback from calm "Brisa i Boira" v2
 * `FastOutSlowInEasing` atmospheric specs for navigation and surface transitions.
 */
object FndMotion {
    const val SPRING_DAMPING = Spring.DampingRatioMediumBouncy
    const val SPRING_STIFFNESS = Spring.StiffnessMediumLow
    const val NAVIGATION_SLIDE_FRACTION = 0.30f
    const val NAVIGATION_EXIT_SLIDE_FRACTION = 0.15f
    const val NAVIGATION_DRIFT_FRACTION = 0.05f
    const val NAVIGATION_EXIT_DRIFT_FRACTION = 0.04f
    const val NAVIGATION_ENTER_SCALE = 0.96f

    // Brisa i Boira v2 choreography: soft settling exit clears mist before staggered rising-enter fades in.
    private const val FADE_THROUGH_EXIT_DURATION_MS = 220 // Gentle mist fade-out with downward settle before enter peaks.
    private const val FADE_THROUGH_ENTER_DURATION_MS = 360 // Calm dawn-like alpha arrival after exit starts.
    private const val FADE_THROUGH_DRIFT_DURATION_MS = 360 // Matches enter fade for a unified vertical mist rise.
    private const val FADE_THROUGH_ENTER_DELAY_MS = 80 // Brief stagger avoids heavy overlapping ghosting.
    private const val SLIDE_OFFSET_DURATION_MS = 420 // Clearly perceptible FastOutSlowIn horizontal shared-axis glide.
    private const val SLIDE_FADE_ENTER_DURATION_MS = 360 // Enter crossfade resolves smoothly ahead of glide settle.
    private const val SLIDE_FADE_EXIT_DURATION_MS = 300 // Exiting screen softens slightly faster than incoming.
    private const val SURFACE_COLOR_DURATION_MS = 480 // Smooth dusk/dawn palette wash on shell background.
    private const val SURFACE_FADE_DURATION_MS = 340 // Unhurried fade for backdrop, loading scrim, and alert modal.
    private const val HERO_BOUNDS_DURATION_MS = 420 // Calm shared-element container morph synchronized with NavHost fade lifecycle.
    private const val HERO_FADE_ENTER_DURATION_MS = 360 // Staggered enter fade completes with HeroBoundsSpec (60 + 360 == 420ms).
    private const val HERO_FADE_ENTER_DELAY_MS = 60 // Brief stagger prevents heavy overlap before incoming content arrives.
    private const val HERO_FADE_EXIT_DURATION_MS = 200 // Quick fade clears outgoing non-shared details during container morph.

    val SpringExpressiveInt = spring<Int>(
        dampingRatio = SPRING_DAMPING,
        stiffness = SPRING_STIFFNESS,
    )

    val FadeThroughExitSpec = tween<Float>(
        durationMillis = FADE_THROUGH_EXIT_DURATION_MS,
        easing = FastOutSlowInEasing,
    )

    val FadeThroughExitDriftSpec = tween<IntOffset>(
        durationMillis = FADE_THROUGH_EXIT_DURATION_MS,
        easing = FastOutSlowInEasing,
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
        easing = FastOutSlowInEasing,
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

    val HeroBoundsSpec = tween<Rect>(
        durationMillis = HERO_BOUNDS_DURATION_MS,
        easing = FastOutSlowInEasing,
    )

    val HeroFadeEnterSpec = tween<Float>(
        durationMillis = HERO_FADE_ENTER_DURATION_MS,
        delayMillis = HERO_FADE_ENTER_DELAY_MS,
        easing = FastOutSlowInEasing,
    )

    val HeroFadeExitSpec = tween<Float>(
        durationMillis = HERO_FADE_EXIT_DURATION_MS,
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
