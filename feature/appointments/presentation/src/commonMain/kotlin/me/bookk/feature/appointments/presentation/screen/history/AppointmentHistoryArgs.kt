package me.bookk.feature.appointments.presentation.screen.history

import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

data class AppointmentHistoryArgs(
    val businessId: Uuid,
    val clientId: Uuid? = null,
    val unresolvedOnly: Boolean = false,
    val from: LocalDate? = null,
    val to: LocalDate? = null,
)
