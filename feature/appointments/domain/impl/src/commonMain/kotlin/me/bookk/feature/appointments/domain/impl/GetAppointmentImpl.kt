package me.bookk.feature.appointments.domain.impl

import kotlinx.coroutines.flow.Flow
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.onNotFound
import me.bookk.feature.appointments.domain.api.GetAppointment
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.datasource.AppointmentDataSource
import kotlin.uuid.Uuid

internal class GetAppointmentImpl(
    private val appointmentDataSource: AppointmentDataSource,
) : GetAppointment {

    override fun flow(id: Uuid): Flow<Appointment?> {
        return appointmentDataSource.observeAppointmentInDb(id)
    }

    override suspend fun refresh(id: Uuid) {
        val appointment = fetch(id)
        appointmentDataSource.saveAppointmentInDB(appointment)
    }

    private suspend fun fetch(id: Uuid): Appointment {
        return runSuspendCatching {
            appointmentDataSource.getAppointmentFromRemote(id)
        }.onNotFound {
            throw GetAppointment.Error.NotFound()
        }.getOrThrow()
    }
}
