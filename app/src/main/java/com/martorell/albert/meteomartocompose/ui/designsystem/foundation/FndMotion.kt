package com.martorell.albert.meteomartocompose.ui.designsystem.foundation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset

/** Motion spring tokens separating expressive interactive feedback from critically damped navigation and surface transitions. */
object FndMotion {
    const val SPRING_DAMPING = Spring.DampingRatioMediumBouncy
    const val SPRING_STIFFNESS = Spring.StiffnessMediumLow
    const val NAVIGATION_SLIDE_FRACTION = 0.25f
    const val NAVIGATION_EXIT_SLIDE_FRACTION = 0.12f
    const val NAVIGATION_ENTER_SCALE = 0.96f

    val SpringExpressiveInt = spring<Int>(
        dampingRatio = SPRING_DAMPING,
        stiffness = SPRING_STIFFNESS,
    )

    val SpringNavigationOffset = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    val SpringNavigationFloat = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    val SpringNavigationColor = spring<Color>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    object Labels {
        const val BUTTON_WEIGHT = "ButtonWeightAnimation"
        const val SHELL_BACKGROUND = "ShellBackgroundAnimation"
        const val SHELL_BACKDROP = "ShellBackdropAnimation"
        const val SHELL_LOADING_OVERLAY = "ShellLoadingOverlayAnimation"
        const val ALERT_ENTRANCE = "AlertEntranceAnimation"
    }
}
