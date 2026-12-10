package me.bookk.feature.analytics.presentation

import androidx.compose.runtime.compositionLocalOf

class AnalyticsNavigation(
    val onBack: () -> Unit,
)

internal val LocalNavigation = compositionLocalOf {
    AnalyticsNavigation(onBack = {})
}
