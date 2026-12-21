package me.bookk.database.business

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.first
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.business.migration.prepareSqliteTestDriver
import me.bookk.database.entity.AppointmentEntity
import me.bookk.database.entity.AppointmentRequestEntity
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

class UpcomingBookingsDaoTest {

    @BeforeTest
    fun setUp() {
        prepareSqliteTestDriver()
    }

    private class Fixture {
        val database = Room.inMemoryDatabaseBuilder<BusinessDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
        val appointmentDao = database.appointmentDao()
        val requestDao = database.appointmentRequestDao()

        suspend fun saveAppointment(date: Instant): Uuid {
            val appointment = appointment(date)
            appointmentDao.upsertAppointments(listOf(appointment))
            return appointment.id
        }

        suspend fun saveRequest(date: Instant): Uuid {
            val request = request(date)
            requestDao.upsertWithServices(requests = listOf(request), services = emptyList())
            return request.id
        }

        suspend fun observeAppointmentIds(startsAfter: Instant?): Set<Uuid> {
            val appointments = appointmentDao.observeByStatuses(listOf("SCHEDULED"), startsAfter)
                .first()
            database.close()
            return appointments.map { it.entity.id }.toSet()
        }

        suspend fun observeRequestIds(startsAfter: Instant?): Set<Uuid> {
            val requests = requestDao.observeByStatuses(listOf("PENDING"), startsAfter).first()
            database.close()
            return requests.map { it.entity.id }.toSet()
        }

        private fun appointment(date: Instant): AppointmentEntity {
            return AppointmentEntity(
                id = Uuid.random(),
                userId = Uuid.random(),
                businessId = Uuid.random(),
                employeeId = Uuid.random(),
                employeeUserId = Uuid.random(),
                employeeFullName = "Olga Nowak",
                date = date,
                status = "SCHEDULED",
                note = "",
                cancellationReason = "",
                clientId = Uuid.random(),
                clientFullName = "Anna Kowalska",
                clientPhone = null,
                clientEmail = null,
            )
        }

        private fun request(date: Instant): AppointmentRequestEntity {
            return AppointmentRequestEntity(
                id = Uuid.random(),
                userId = Uuid.random(),
                businessId = Uuid.random(),
                employeeId = Uuid.random(),
                employeeUserId = Uuid.random(),
                employeeFullName = "Olga Nowak",
                status = "PENDING",
                date = date,
                note = "",
                declineReason = "",
                clientId = Uuid.random(),
                clientFullName = "Anna Kowalska",
                clientPhone = null,
                clientEmail = null,
            )
        }
    }

    private val now = Instant.parse("2026-12-21T10:00:00Z")

    @Test
    fun `lists only the appointments that start after the given time`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.saveAppointment(now - 10.minutes)
        fixture.saveAppointment(now)
        val ahead = fixture.saveAppointment(now + 10.minutes)

        whenn()
        val result = fixture.observeAppointmentIds(startsAfter = now)

        then()
        assertEquals(setOf(ahead), result)
    }

    @Test
    fun `lists every appointment of the statuses without a start bound`() = runUnitTest {
        given()
        val fixture = Fixture()
        val started = fixture.saveAppointment(now - 10.minutes)
        val ahead = fixture.saveAppointment(now + 10.minutes)

        whenn()
        val result = fixture.observeAppointmentIds(startsAfter = null)

        then()
        assertEquals(setOf(started, ahead), result)
    }

    @Test
    fun `lists only the requests that start after the given time`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.saveRequest(now - 10.minutes)
        fixture.saveRequest(now)
        val ahead = fixture.saveRequest(now + 10.minutes)

        whenn()
        val result = fixture.observeRequestIds(startsAfter = now)

        then()
        assertEquals(setOf(ahead), result)
    }
}
