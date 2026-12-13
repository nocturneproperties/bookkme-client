package me.bookk.feature.analytics.presentation.screen.clients

import me.bookk.core.presentation.navigation.NavigationDestination
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import kotlin.uuid.Uuid

sealed class AnalyticsClientsDestinations : NavigationDestination() {
    data object Back : AnalyticsClientsDestinations()

    data class LostClients(
        val destination: AnalyticsDestinations.LostClients,
    ) : AnalyticsClientsDestinations()

    data class Client(
        val id: Uuid,
        val name: String,
    ) : AnalyticsClientsDestinations()
}
