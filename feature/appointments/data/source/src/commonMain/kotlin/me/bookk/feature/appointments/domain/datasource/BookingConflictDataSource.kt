package me.bookk.feature.appointments.domain.datasource

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import kotlin.uuid.Uuid

interface BookingConflictDataSource {
    fun observeConflictsInDb(businessId: Uuid): Flow<Map<Uuid, List<Appointment>>>

    fun observeRequestConflictsInDb(requestId: Uuid): Flow<List<Appointment>>

    suspend fun replaceConflictsInDb(requests: List<AppointmentRequest>)
}
