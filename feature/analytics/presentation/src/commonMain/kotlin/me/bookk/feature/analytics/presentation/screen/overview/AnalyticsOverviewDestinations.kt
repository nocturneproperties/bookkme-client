package me.bookk.feature.analytics.presentation.screen.overview

import me.bookk.core.presentation.navigation.NavigationDestination

sealed class AnalyticsOverviewDestinations : NavigationDestination() {
    data object Back : AnalyticsOverviewDestinations()
}
