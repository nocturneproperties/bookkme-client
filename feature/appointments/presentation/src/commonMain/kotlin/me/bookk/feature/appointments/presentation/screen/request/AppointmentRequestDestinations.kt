package me.bookk.feature.appointments.presentation.screen.request

import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class AppointmentRequestDestinations : NavigationDestination() {
    data object Back : AppointmentRequestDestinations()
    data class Request(
        val requestId: Uuid,
    ) : AppointmentRequestDestinations()
}
