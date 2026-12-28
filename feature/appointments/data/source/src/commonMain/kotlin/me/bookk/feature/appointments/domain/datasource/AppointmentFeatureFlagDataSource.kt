package me.bookk.feature.appointments.domain.datasource

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.appointments.domain.api.entity.AppointmentFeatureFlag

interface AppointmentFeatureFlagDataSource {
    suspend fun getEnabledFlags(): Set<AppointmentFeatureFlag>
    fun observeStoredEnabledFlags(): Flow<Set<AppointmentFeatureFlag>>
    suspend fun saveEnabledFlags(flags: Set<AppointmentFeatureFlag>)
}
