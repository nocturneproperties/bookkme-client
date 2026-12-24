package me.bookk.feature.appointments.presentation.navigation

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

sealed class AppointmentsDestination {
    @Serializable
    data object List : AppointmentsDestination()

    @Serializable
    data object Requests : AppointmentsDestination()

    @Serializable
    data class History(
        val businessId: Uuid,
        val clientId: Uuid? = null,
        val unresolvedOnly: Boolean = false,
        val from: LocalDate? = null,
        val to: LocalDate? = null,
    ) : AppointmentsDestination()

    @Serializable
    data class Create(
        val businessId: Uuid,
    ) : AppointmentsDestination()

    @Serializable
    data class Details(
        val appointmentId: Uuid,
        val reference: Int? = null,
        val canEdit: Boolean = false,
    ) : AppointmentsDestination()

    @Serializable
    data class EditRequest(
        val requestId: Uuid,
    ) : AppointmentsDestination()

    @Serializable
    data class Edit(
        val appointmentId: Uuid,
    ) : AppointmentsDestination()

    @Serializable
    data class Settings(
        val businessId: Uuid,
    ) : AppointmentsDestination()
}
