package me.bookk.feature.appointments.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.appointments.domain.api.entity.AppointmentFeatureFlag

interface GetAppointmentFeatureFlags {
    fun flow(): Flow<Set<AppointmentFeatureFlag>>
    suspend fun refresh(): Set<AppointmentFeatureFlag>
}
