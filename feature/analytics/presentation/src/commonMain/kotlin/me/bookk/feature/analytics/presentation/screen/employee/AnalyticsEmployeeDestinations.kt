package me.bookk.feature.analytics.presentation.screen.employee

import me.bookk.core.presentation.navigation.NavigationDestination

sealed class AnalyticsEmployeeDestinations : NavigationDestination() {
    data object Back : AnalyticsEmployeeDestinations()
}
