package me.bookk.feature.business.presentation.screen.dashboard

import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class DashboardNavigationDestination : NavigationDestination() {
    data object Employees : DashboardNavigationDestination()
    data object Clients : DashboardNavigationDestination()
    data class Analytics(
        val businessId: Uuid,
    ) : DashboardNavigationDestination()
    data object Settings : DashboardNavigationDestination()
    data class BusinessLink(
        val businessId: Uuid,
    ) : DashboardNavigationDestination()
    data class Plugins(
        val id: Uuid,
    ) : DashboardNavigationDestination()
    data class DataExport(
        val businessId: Uuid,
    ) : DashboardNavigationDestination()
    data object Services : DashboardNavigationDestination()
    data class History(
        val businessId: Uuid,
    ) : DashboardNavigationDestination()
    data class AppointmentSettings(
        val businessId: Uuid,
    ) : DashboardNavigationDestination()
    data object Assortment : DashboardNavigationDestination()
    data object Warehouse : DashboardNavigationDestination()
    data object Orders : DashboardNavigationDestination()
    data object Privacy : DashboardNavigationDestination()
}
