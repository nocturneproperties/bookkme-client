package me.bookk.feature.analytics.presentation.screen.team

import me.bookk.core.presentation.navigation.NavigationDestination
import me.bookk.feature.analytics.presentation.AnalyticsDestinations

sealed class AnalyticsTeamDestinations : NavigationDestination() {
    data object Back : AnalyticsTeamDestinations()

    data class Employee(
        val destination: AnalyticsDestinations.Employee,
    ) : AnalyticsTeamDestinations()
}
