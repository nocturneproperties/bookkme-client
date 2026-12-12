package me.bookk.feature.analytics.presentation.screen.clients

import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class AnalyticsClientsDestinations : NavigationDestination() {
    data object Back : AnalyticsClientsDestinations()

    data class LostClients(
        val businessId: Uuid,
        val employeeId: Uuid?,
        val employeeName: String?,
    ) : AnalyticsClientsDestinations()

    data class Client(
        val id: Uuid,
        val name: String,
    ) : AnalyticsClientsDestinations()
}
