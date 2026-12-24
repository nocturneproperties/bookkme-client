package me.bookk.feature.appointments.domain.impl

import kotlinx.coroutines.flow.Flow
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.onNotFound
import me.bookk.feature.appointments.domain.api.GetAppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource
import kotlin.uuid.Uuid

internal class GetAppointmentRequestImpl(
    private val dataSource: AppointmentRequestDataSource,
    private val requestCache: AppointmentRequestCache,
) : GetAppointmentRequest {

    override fun flow(id: Uuid): Flow<AppointmentRequest?> {
        return requestCache.observeById(id)
    }

    override suspend fun refresh(id: Uuid) {
        val request = fetch(id)
        requestCache.save(listOf(request))
    }

    private suspend fun fetch(id: Uuid): AppointmentRequest {
        return runSuspendCatching {
            dataSource.getAppointmentRequestFromRemote(id)
        }.onNotFound {
            throw GetAppointmentRequest.Error.NotFound()
        }.getOrThrow()
    }
}
