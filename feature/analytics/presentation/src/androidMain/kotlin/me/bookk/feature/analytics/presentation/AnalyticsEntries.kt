package me.bookk.feature.analytics.presentation

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.feature.analytics.presentation.screen.overview.analyticsOverviewScreen

fun EntryProviderScope<Any>.analyticsEntries(navigation: AnalyticsNavigation) {
    analyticsOverviewScreen(navigation)
}
