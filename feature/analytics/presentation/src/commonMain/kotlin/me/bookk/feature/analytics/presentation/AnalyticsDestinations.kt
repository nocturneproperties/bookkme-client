package me.bookk.feature.analytics.presentation

import kotlinx.serialization.Serializable
import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class AnalyticsDestinations : NavigationDestination() {
    @Serializable
    data class Overview(
        val businessId: Uuid,
    ) : AnalyticsDestinations()

    @Serializable
    data class Team(
        val businessId: Uuid,
    ) : AnalyticsDestinations()

    @Serializable
    data class Employee(
        val businessId: Uuid,
        val employeeId: Uuid,
        val name: String,
        val label: String?,
    ) : AnalyticsDestinations()

    @Serializable
    data class Clients(
        val businessId: Uuid,
        val employeeId: Uuid?,
        val employeeName: String?,
    ) : AnalyticsDestinations()

    @Serializable
    data class LostClients(
        val businessId: Uuid,
        val employeeId: Uuid?,
        val employeeName: String?,
    ) : AnalyticsDestinations()
}
