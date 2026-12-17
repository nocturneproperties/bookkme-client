package me.bookk.feature.appointments.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.appointments.domain.api.entity.Appointment
import kotlin.uuid.Uuid

interface GetAppointment {
    fun flow(id: Uuid): Flow<Appointment?>

    suspend fun refresh(id: Uuid)

    sealed interface Error {
        class NotFound : Exception()
    }
}
