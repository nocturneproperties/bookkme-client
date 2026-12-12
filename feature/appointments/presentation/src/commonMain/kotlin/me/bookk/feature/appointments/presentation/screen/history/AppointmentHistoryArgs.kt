package me.bookk.feature.appointments.presentation.screen.history

import kotlin.uuid.Uuid

data class AppointmentHistoryArgs(
    val businessId: Uuid,
    val clientId: Uuid? = null,
    val unresolvedOnly: Boolean = false,
)
