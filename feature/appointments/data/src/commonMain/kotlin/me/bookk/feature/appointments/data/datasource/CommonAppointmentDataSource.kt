package me.bookk.feature.appointments.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.get
import io.ktor.client.plugins.resources.post
import io.ktor.client.plugins.resources.put
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import library.cache.api.get
import library.cache.api.set
import me.bookk.core.data.DataSource
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.core.domain.pagination.Page
import me.bookk.database.dao.AppointmentDao
import me.bookk.feature.appointments.data.mapping.toAdjustmentServiceEntities
import me.bookk.feature.appointments.data.mapping.toCompleteRequestRemote
import me.bookk.feature.appointments.data.mapping.toDomain
import me.bookk.feature.appointments.data.mapping.toEntity
import me.bookk.feature.appointments.data.mapping.toRemote
import me.bookk.feature.appointments.data.mapping.toResource
import me.bookk.feature.appointments.data.mapping.toServiceEntities
import me.bookk.feature.appointments.data.mapping.toUpdateRemote
import me.bookk.feature.appointments.data.remote.api.AppointmentRouting.Api
import me.bookk.feature.appointments.data.remote.model.AppointmentPageRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentRemote
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentCancellation
import me.bookk.feature.appointments.domain.api.entity.AppointmentHistoryFilter
import me.bookk.feature.appointments.domain.api.entity.AppointmentHistoryQuery
import me.bookk.feature.appointments.domain.api.entity.InstantAppointmentDraft
import me.bookk.feature.appointments.domain.api.entity.PriceAdjustmentDraft
import me.bookk.feature.appointments.domain.datasource.AppointmentDataSource
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class CommonAppointmentDataSource(
    private val httpClient: HttpClient,
    private val appointmentDao: AppointmentDao,
    preferenceProvider: PreferenceProvider,
) : DataSource(),
    AppointmentDataSource,
    LogOutAction {

    private val preferences = preferenceProvider.get("appointments_prefs")

    override fun observeAppointmentInDb(id: Uuid): Flow<Appointment?> {
        return appointmentDao.observeById(id)
            .map { it?.toDomain() }
            .mapErrors()
    }

    override suspend fun getAppointmentFromRemote(id: Uuid): Appointment = mapExceptions {
        httpClient.get(Api.Appointment.Id(id = id))
            .body<AppointmentRemote>()
            .toDomain()
    }

    override suspend fun getAppointmentsForDate(
        businessId: Uuid,
        forDate: LocalDate,
        employeeId: Uuid?,
    ): List<Appointment> = mapExceptions {
        httpClient.get(
            Api.Appointment.ForDate(
                businessId = businessId,
                date = forDate,
                employeeId = employeeId,
            ),
        )
            .body<List<AppointmentRemote>>()
            .map { it.toDomain() }
    }

    override suspend fun getAppointmentHistory(
        query: AppointmentHistoryQuery,
        cursor: String?,
    ): Page<Appointment> = mapExceptions {
        httpClient.get(query.toResource(cursor))
            .body<AppointmentPageRemote>()
            .toDomain()
    }

    override fun observeAppointmentHistoryInDb(
        businessId: Uuid,
        filter: AppointmentHistoryFilter,
    ): Flow<List<Appointment>> {
        val timeZone = TimeZone.currentSystemDefault()
        return appointmentDao.observeHistory(
            businessId = businessId,
            anyStatus = filter.statuses.isEmpty(),
            statuses = filter.statuses.map { it.name },
            clientId = filter.clientId,
            employeeId = filter.employeeId,
            from = filter.from?.atStartOfDayIn(timeZone),
            until = filter.to?.plus(1, DateTimeUnit.DAY)?.atStartOfDayIn(timeZone),
        )
            .map { appointments -> appointments.map { it.toDomain() } }
            .mapErrors()
    }

    override suspend fun getAppointmentIdsInDb(
        businessId: Uuid,
        from: LocalDateTime?,
        to: LocalDateTime?,
    ): List<Uuid> = mapExceptions {
        val timeZone = TimeZone.currentSystemDefault()
        appointmentDao.getIdsBetween(businessId, from?.toInstant(timeZone), to?.toInstant(timeZone))
    }

    override suspend fun saveAppointmentsInDB(appointments: List<Appointment>) = mapExceptions {
        appointmentDao.upsertWithServices(
            appointments = appointments.map { it.toEntity() },
            services = appointments.flatMap { it.toServiceEntities() },
            adjustmentServices = appointments.flatMap { it.toAdjustmentServiceEntities() },
        )
    }

    override suspend fun createAppointment(draft: InstantAppointmentDraft): Appointment =
        mapBookingExceptions {
            httpClient.post(Api.Appointment.Instant()) {
                setBody(draft.toRemote())
            }
                .body<AppointmentRemote>()
                .toDomain()
        }

    override suspend fun cancelAppointment(cancellation: AppointmentCancellation): Appointment =
        mapExceptions {
            httpClient.post(Api.Appointment.Cancel(id = cancellation.id)) {
                setBody(cancellation.toRemote())
            }
                .body<AppointmentRemote>()
                .toDomain()
        }

    override suspend fun updateAppointment(appointment: Appointment): Appointment =
        mapBookingExceptions {
            httpClient.put(Api.Appointment.Id(id = appointment.id)) {
                setBody(appointment.toUpdateRemote())
            }
                .body<AppointmentRemote>()
                .toDomain()
        }

    override suspend fun completeAppointment(id: Uuid, priceAdjustment: PriceAdjustmentDraft?) =
        mapExceptions {
            httpClient.post(Api.Appointment.Complete(id = id)) {
                setBody(priceAdjustment.toCompleteRequestRemote())
            }
                .body<AppointmentRemote>()
                .toDomain()
        }

    override suspend fun markAppointmentNoShow(id: Uuid) = mapExceptions {
        httpClient.post(Api.Appointment.NoShow(id = id))
            .body<AppointmentRemote>()
            .toDomain()
    }

    override suspend fun saveAppointmentInDB(appointment: Appointment) {
        mapExceptions {
            appointmentDao.upsertWithServices(
                appointments = listOf(appointment.toEntity()),
                services = appointment.toServiceEntities(),
                adjustmentServices = appointment.toAdjustmentServiceEntities(),
            )
        }
    }

    override fun observeAppointmentsForDateDBChanges(
        businessId: Uuid,
        forDate: LocalDate,
        employeeId: Uuid?,
    ): Flow<List<Appointment>> {
        val (startOfDay, endOfDay) = forDate.dayBounds()
        return appointmentDao.observeForDate(businessId, startOfDay, endOfDay, employeeId)
            .map { appointments -> appointments.map { it.toDomain() } }
            .mapErrors()
    }

    override suspend fun getAppointmentIdsForDateInDb(
        businessId: Uuid,
        forDate: LocalDate,
        employeeId: Uuid?,
    ): List<Uuid> = mapExceptions {
        val (startOfDay, endOfDay) = forDate.dayBounds()
        appointmentDao.getIdsForDate(businessId, startOfDay, endOfDay, employeeId)
    }

    override suspend fun deleteAppointmentsInDb(ids: List<Uuid>) {
        mapExceptions {
            ids.chunked(DELETE_CHUNK_SIZE).forEach { chunk -> appointmentDao.deleteByIds(chunk) }
        }
    }

    private fun LocalDate.dayBounds(): Pair<Instant, Instant> {
        val timeZone = TimeZone.currentSystemDefault()
        val startOfDay = atStartOfDayIn(timeZone)
        val endOfDay = plus(1, DateTimeUnit.DAY).atStartOfDayIn(timeZone)
        return startOfDay to endOfDay
    }

    override suspend fun getLastSyncedAt(businessId: Uuid, forDate: LocalDate): Instant? {
        return preferences.get(Key.lastSyncedAt(businessId, forDate))?.let {
            Instant.fromEpochMilliseconds(it)
        }
    }

    override suspend fun saveLastSyncedAt(businessId: Uuid, forDate: LocalDate) {
        preferences.set(
            Key.lastSyncedAt(businessId, forDate),
            Clock.System.now().toEpochMilliseconds(),
        )
    }

    override suspend fun doOnLogOut() {
        preferences.clear()
        appointmentDao.clear()
    }

    private object Key {
        fun lastSyncedAt(businessId: Uuid, forDate: LocalDate) =
            Preferences.Key<Long>("last_synced_at_${businessId}_$forDate")
    }
}
