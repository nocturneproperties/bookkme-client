package me.bookk.feature.appointments.presentation.screen.request

import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class AppointmentRequestDestinations : NavigationDestination() {
    data object Back : AppointmentRequestDestinations()
    data class Request(
        val requestId: Uuid,
    ) : AppointmentRequestDestinations()

    data class AppointmentDetails(
        val appointmentId: Uuid,
        val reference: Int?,
        val canEdit: Boolean,
    ) : AppointmentRequestDestinations()
}
