package me.bookk.feature.appointments.domain.impl

import kotlinx.coroutines.flow.Flow
import me.bookk.core.domain.fetch.PublicDataFetchAction
import me.bookk.feature.appointments.domain.api.GetAppointmentFeatureFlags
import me.bookk.feature.appointments.domain.api.entity.AppointmentFeatureFlag
import me.bookk.feature.appointments.domain.datasource.AppointmentFeatureFlagDataSource

internal class GetAppointmentFeatureFlagsImpl(
    private val dataSource: AppointmentFeatureFlagDataSource,
) : GetAppointmentFeatureFlags,
    PublicDataFetchAction {
    override fun flow(): Flow<Set<AppointmentFeatureFlag>> {
        return dataSource.observeStoredEnabledFlags()
    }

    override suspend fun refresh(): Set<AppointmentFeatureFlag> {
        return dataSource.getEnabledFlags().also { dataSource.saveEnabledFlags(it) }
    }

    override suspend fun doOnPublicDataFetch() {
        refresh()
    }
}
