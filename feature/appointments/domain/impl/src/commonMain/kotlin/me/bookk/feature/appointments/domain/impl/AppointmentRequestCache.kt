package me.bookk.feature.appointments.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.datasource.AppointmentDataSource
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource
import me.bookk.feature.appointments.domain.datasource.BookingConflictDataSource
import kotlin.uuid.Uuid

internal class AppointmentRequestCache(
    private val requestDataSource: AppointmentRequestDataSource,
    private val appointmentDataSource: AppointmentDataSource,
    private val conflictDataSource: BookingConflictDataSource,
) {

    fun observe(businessId: Uuid): Flow<List<AppointmentRequest>> {
        return combine(
            requestDataSource.observeAppointmentRequestsDBChanges(businessId),
            conflictDataSource.observeConflictsInDb(businessId),
        ) { requests, conflicts ->
            requests.map { it.copy(conflicts = conflicts[it.id].orEmpty()) }
        }.distinctUntilChanged()
    }

    fun observeById(id: Uuid): Flow<AppointmentRequest?> {
        return combine(
            requestDataSource.observeAppointmentRequestInDb(id),
            conflictDataSource.observeRequestConflictsInDb(id),
        ) { request, conflicts ->
            request?.copy(conflicts = conflicts)
        }.distinctUntilChanged()
    }

    suspend fun save(requests: List<AppointmentRequest>) {
        appointmentDataSource.saveAppointmentsInDB(
            requests.flatMap { it.conflicts }.distinctBy { it.id },
        )
        requestDataSource.saveAppointmentRequestsInDB(requests)
        conflictDataSource.replaceConflictsInDb(requests)
    }
}
