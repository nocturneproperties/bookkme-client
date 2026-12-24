package me.bookk.feature.appointments.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import kotlin.uuid.Uuid

interface GetAppointmentRequest {
    fun flow(id: Uuid): Flow<AppointmentRequest?>

    suspend fun refresh(id: Uuid)

    sealed interface Error {
        class NotFound :
            Throwable(),
            Error
    }
}
