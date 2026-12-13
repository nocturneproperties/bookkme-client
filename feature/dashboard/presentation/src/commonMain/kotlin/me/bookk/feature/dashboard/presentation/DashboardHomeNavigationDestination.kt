package me.bookk.feature.dashboard.presentation

import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class DashboardHomeNavigationDestination : NavigationDestination() {
    data class EnablePlugins(
        val businessId: Uuid,
    ) : DashboardHomeNavigationDestination()
    data class AddService(
        val businessId: Uuid,
    ) : DashboardHomeNavigationDestination()
    data object SetWorkHours : DashboardHomeNavigationDestination()
    data class ChooseBookingLink(
        val businessId: Uuid,
    ) : DashboardHomeNavigationDestination()
    data object AppointmentRequests : DashboardHomeNavigationDestination()
    data object Schedule : DashboardHomeNavigationDestination()
    data class AppointmentDetails(
        val appointmentId: Uuid,
    ) : DashboardHomeNavigationDestination()
    data class EmployeeDetails(
        val employeeId: Uuid,
    ) : DashboardHomeNavigationDestination()
    data class BusinessDataExport(
        val businessId: Uuid,
    ) : DashboardHomeNavigationDestination()
    data object PersonalDataExport : DashboardHomeNavigationDestination()
    data object DeleteAccount : DashboardHomeNavigationDestination()
    data object Privacy : DashboardHomeNavigationDestination()
}
