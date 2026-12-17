package me.bookk.feature.appointments.presentation.screen.details

import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class AppointmentDetailsDestination : NavigationDestination() {
    data object Back : AppointmentDetailsDestination()

    data class ClientDetails(
        val clientId: Uuid,
        val clientName: String,
    ) : AppointmentDetailsDestination()

    data class EmployeeDetails(
        val employeeId: Uuid,
        val employeeName: String,
    ) : AppointmentDetailsDestination()

    data class Edit(
        val appointmentId: Uuid,
    ) : AppointmentDetailsDestination()
}
