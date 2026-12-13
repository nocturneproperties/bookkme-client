package me.bookk.feature.analytics.presentation.screen.employee

import me.bookk.core.presentation.navigation.NavigationDestination
import me.bookk.feature.analytics.presentation.AnalyticsDestinations

sealed class AnalyticsEmployeeDestinations : NavigationDestination() {
    data object Back : AnalyticsEmployeeDestinations()

    data class Clients(
        val destination: AnalyticsDestinations.Clients,
    ) : AnalyticsEmployeeDestinations()
}
