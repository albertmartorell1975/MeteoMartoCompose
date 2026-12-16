package com.martorell.albert.meteomartocompose.ui.designsystem.foundation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring

object FndMotion {
    const val SPRING_DAMPING = Spring.DampingRatioMediumBouncy
    const val SPRING_STIFFNESS = Spring.StiffnessMediumLow

    val SpringExpressiveInt = spring<Int>(
        dampingRatio = SPRING_DAMPING,
        stiffness = SPRING_STIFFNESS,
    )

    object Labels {
        const val BUTTON_WEIGHT = "ButtonWeightAnimation"
    }
}
