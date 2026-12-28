package com.martorell.albert.meteomartocompose.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavBackStackEntry
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndMotion
import kotlin.math.roundToInt

/**
 * Centralized navigation transitions backed by [FndMotion] "Brisa i Boira" v2 tokens, providing
 * rising/settling mist fade-through for peer/root switches, RTL-aware `FastOutSlowIn` horizontal
 * shared-axis glides for auth flows, and synchronized crossfades for hero container transforms.
 */
internal fun AnimatedContentTransitionScope<NavBackStackEntry>.fadeThroughEnter(): EnterTransition =
    fadeIn(animationSpec = FndMotion.FadeThroughEnterSpec) +
        slideIntoContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Up,
            animationSpec = FndMotion.FadeThroughDriftSpec,
            initialOffset = { fullHeight ->
                (fullHeight * FndMotion.NAVIGATION_DRIFT_FRACTION).roundToInt()
            },
        )

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.fadeThroughExit(): ExitTransition =
    fadeOut(animationSpec = FndMotion.FadeThroughExitSpec) +
        slideOutOfContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Down,
            animationSpec = FndMotion.FadeThroughExitDriftSpec,
            targetOffset = { fullHeight ->
                (fullHeight * FndMotion.NAVIGATION_EXIT_DRIFT_FRACTION).roundToInt()
            },
        )

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.forwardSlideEnter(): EnterTransition =
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = FndMotion.SlideOffsetSpec,
        initialOffset = { fullWidth ->
            (fullWidth * FndMotion.NAVIGATION_SLIDE_FRACTION).roundToInt()
        },
    ) + fadeIn(animationSpec = FndMotion.SlideFadeEnterSpec)

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.forwardSlideExit(): ExitTransition =
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = FndMotion.SlideOffsetSpec,
        targetOffset = { fullWidth ->
            (fullWidth * FndMotion.NAVIGATION_EXIT_SLIDE_FRACTION).roundToInt()
        },
    ) + fadeOut(animationSpec = FndMotion.SlideFadeExitSpec)

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.popSlideEnter(): EnterTransition =
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = FndMotion.SlideOffsetSpec,
        initialOffset = { fullWidth ->
            (fullWidth * FndMotion.NAVIGATION_EXIT_SLIDE_FRACTION).roundToInt()
        },
    ) + fadeIn(animationSpec = FndMotion.SlideFadeEnterSpec)

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.popSlideExit(): ExitTransition =
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = FndMotion.SlideOffsetSpec,
        targetOffset = { fullWidth ->
            (fullWidth * FndMotion.NAVIGATION_SLIDE_FRACTION).roundToInt()
        },
    ) + fadeOut(animationSpec = FndMotion.SlideFadeExitSpec)

internal fun heroContainerEnter(): EnterTransition =
    fadeIn(animationSpec = FndMotion.HeroFadeEnterSpec)

internal fun heroContainerExit(): ExitTransition =
    fadeOut(animationSpec = FndMotion.HeroFadeExitSpec)
