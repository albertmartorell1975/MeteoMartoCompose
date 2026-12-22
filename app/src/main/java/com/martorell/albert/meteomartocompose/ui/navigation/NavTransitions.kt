package com.martorell.albert.meteomartocompose.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.navigation.NavBackStackEntry
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndMotion
import kotlin.math.roundToInt

/**
 * Centralized navigation transitions backed by [FndMotion] spring tokens, providing Material 3
 * fade-through for peer/root switches and RTL-aware horizontal shared-axis slides for push/pop flows.
 */
internal fun AnimatedContentTransitionScope<NavBackStackEntry>.fadeThroughEnter(): EnterTransition =
    fadeIn(animationSpec = FndMotion.SpringNavigationFloat) +
        scaleIn(
            initialScale = FndMotion.NAVIGATION_ENTER_SCALE,
            animationSpec = FndMotion.SpringNavigationFloat,
        )

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.fadeThroughExit(): ExitTransition =
    fadeOut(animationSpec = FndMotion.SpringNavigationFloat)

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.forwardSlideEnter(): EnterTransition =
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = FndMotion.SpringNavigationOffset,
        initialOffset = { fullWidth ->
            (fullWidth * FndMotion.NAVIGATION_SLIDE_FRACTION).roundToInt()
        },
    ) + fadeIn(animationSpec = FndMotion.SpringNavigationFloat)

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.forwardSlideExit(): ExitTransition =
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = FndMotion.SpringNavigationOffset,
        targetOffset = { fullWidth ->
            (fullWidth * FndMotion.NAVIGATION_EXIT_SLIDE_FRACTION).roundToInt()
        },
    ) + fadeOut(animationSpec = FndMotion.SpringNavigationFloat)

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.popSlideEnter(): EnterTransition =
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = FndMotion.SpringNavigationOffset,
        initialOffset = { fullWidth ->
            (fullWidth * FndMotion.NAVIGATION_EXIT_SLIDE_FRACTION).roundToInt()
        },
    ) + fadeIn(animationSpec = FndMotion.SpringNavigationFloat)

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.popSlideExit(): ExitTransition =
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = FndMotion.SpringNavigationOffset,
        targetOffset = { fullWidth ->
            (fullWidth * FndMotion.NAVIGATION_SLIDE_FRACTION).roundToInt()
        },
    ) + fadeOut(animationSpec = FndMotion.SpringNavigationFloat)
