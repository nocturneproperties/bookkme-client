package me.bookk.feature.analytics.presentation.screen.figures

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring

internal fun <T> analyticsMotion(): FiniteAnimationSpec<T> {
    return spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow)
}
