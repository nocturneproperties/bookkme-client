package me.bookk.feature.analytics.presentation.screen.overview

import kotlinx.datetime.LocalDate
import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class AnalyticsOverviewDestinations : NavigationDestination() {
    data object Back : AnalyticsOverviewDestinations()

    data class Team(
        val businessId: Uuid,
    ) : AnalyticsOverviewDestinations()

    data class UnresolvedAppointments(
        val businessId: Uuid,
        val from: LocalDate,
        val to: LocalDate,
    ) : AnalyticsOverviewDestinations()
}
