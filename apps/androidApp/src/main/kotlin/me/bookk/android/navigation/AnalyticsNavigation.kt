package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.analytics.presentation.AnalyticsNavigation

internal fun analyticsNavigation(backStack: BackStack): AnalyticsNavigation {
    return AnalyticsNavigation(
        onBack = backStack::pop,
    )
}
