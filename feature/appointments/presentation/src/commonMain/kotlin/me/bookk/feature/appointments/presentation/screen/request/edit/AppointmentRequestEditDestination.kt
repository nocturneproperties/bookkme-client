package me.bookk.feature.appointments.presentation.screen.request.edit

import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class AppointmentRequestEditDestination : NavigationDestination() {
    data object Back : AppointmentRequestEditDestination()

    data class ClientDetails(
        val clientId: Uuid,
        val clientName: String,
    ) : AppointmentRequestEditDestination()

    data class AppointmentDetails(
        val appointmentId: Uuid,
        val reference: Int?,
        val canEdit: Boolean,
    ) : AppointmentRequestEditDestination()
}
