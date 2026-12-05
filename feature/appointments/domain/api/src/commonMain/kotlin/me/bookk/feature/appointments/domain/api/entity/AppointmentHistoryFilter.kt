package me.bookk.feature.appointments.domain.api.entity

import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

data class AppointmentHistoryFilter(
    val statuses: Set<AppointmentStatus> = emptySet(),
    val from: LocalDate? = null,
    val to: LocalDate? = null,
    val clientId: Uuid? = null,
    val employeeId: Uuid? = null,
) {

    val isEmpty: Boolean
        get() = this == AppointmentHistoryFilter()
}
