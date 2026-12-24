package me.bookk.feature.appointments.data.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.bookk.core.data.DataSource
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.database.dao.AppointmentRequestConflictDao
import me.bookk.feature.appointments.data.mapping.toAppointments
import me.bookk.feature.appointments.data.mapping.toConflictEntities
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.datasource.BookingConflictDataSource
import kotlin.uuid.Uuid

internal class CommonBookingConflictDataSource(
    private val conflictDao: AppointmentRequestConflictDao,
) : DataSource(),
    BookingConflictDataSource,
    LogOutAction {

    override fun observeConflictsInDb(businessId: Uuid): Flow<Map<Uuid, List<Appointment>>> {
        return conflictDao.observeForBusiness(businessId)
            .map { conflicts ->
                conflicts.groupBy { it.entity.requestId }.mapValues { it.value.toAppointments() }
            }
            .mapErrors()
    }

    override fun observeRequestConflictsInDb(requestId: Uuid): Flow<List<Appointment>> {
        return conflictDao.observeForRequest(requestId)
            .map { it.toAppointments() }
            .mapErrors()
    }

    override suspend fun replaceConflictsInDb(requests: List<AppointmentRequest>) = mapExceptions {
        conflictDao.replaceForRequests(
            requestIds = requests.map { it.id },
            conflicts = requests.flatMap { it.toConflictEntities() },
        )
    }

    override suspend fun doOnLogOut() {
        conflictDao.clear()
    }
}
