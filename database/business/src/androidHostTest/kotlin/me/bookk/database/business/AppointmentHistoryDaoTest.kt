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
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AppointmentHistoryDaoTest {

    @BeforeTest
    fun setUp() {
        prepareSqliteTestDriver()
    }

    private class Fixture {
        val businessId = Uuid.random()
        val database = Room.inMemoryDatabaseBuilder<BusinessDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
        val sut = database.appointmentDao()

        suspend fun save(vararg appointments: AppointmentEntity) {
            sut.upsertAppointments(appointments.toList())
        }

        suspend fun observeIds(
            anyStatus: Boolean = true,
            statuses: List<String> = emptyList(),
            clientId: Uuid? = null,
            employeeId: Uuid? = null,
            from: Instant? = null,
            until: Instant? = null,
        ): List<Uuid> {
            val appointments = sut.observeHistory(
                businessId = businessId,
                anyStatus = anyStatus,
                statuses = statuses,
                clientId = clientId,
                employeeId = employeeId,
                from = from,
                until = until,
            ).first()
            database.close()
            return appointments.map { it.entity.id }
        }

        fun appointment(
            date: Instant = Instant.parse("2026-11-10T10:00:00Z"),
            status: String = "COMPLETED",
            clientId: Uuid = Uuid.random(),
            employeeId: Uuid = Uuid.random(),
            businessId: Uuid = this.businessId,
        ): AppointmentEntity {
            return AppointmentEntity(
                id = Uuid.random(),
                userId = Uuid.random(),
                businessId = businessId,
                employeeId = employeeId,
                employeeUserId = Uuid.random(),
                employeeFullName = "Olga Nowak",
                date = date,
                status = status,
                note = "",
                cancellationReason = "",
                clientId = clientId,
                clientFullName = "Anna Kowalska",
                clientPhone = null,
                clientEmail = null,
            )
        }
    }

    @Test
    fun `history without a filter lists the business's appointments newest first`() = runUnitTest {
        given()
        val fixture = Fixture()
        val older = fixture.appointment(date = Instant.parse("2026-11-01T10:00:00Z"))
        val newer = fixture.appointment(date = Instant.parse("2026-11-02T10:00:00Z"))
        fixture.save(older, newer, fixture.appointment(businessId = Uuid.random()))

        whenn()
        val result = fixture.observeIds()

        then()
        assertEquals(listOf(newer.id, older.id), result)
    }

    @Test
    fun `history with statuses lists the appointments in one of them`() = runUnitTest {
        given()
        val fixture = Fixture()
        val completed = fixture.appointment(status = "COMPLETED")
        val noShow = fixture.appointment(status = "NO_SHOW")
        fixture.save(completed, noShow, fixture.appointment(status = "CANCELLED"))

        whenn()
        val result = fixture.observeIds(
            anyStatus = false,
            statuses = listOf("COMPLETED", "NO_SHOW"),
        )

        then()
        assertEquals(setOf(completed.id, noShow.id), result.toSet())
    }

    @Test
    fun `history with any status ignores the status list`() = runUnitTest {
        given()
        val fixture = Fixture()
        val cancelled = fixture.appointment(status = "CANCELLED")
        fixture.save(cancelled)

        whenn()
        val result = fixture.observeIds(anyStatus = true, statuses = emptyList())

        then()
        assertEquals(listOf(cancelled.id), result)
    }

    @Test
    fun `history with a client lists that client's appointments`() = runUnitTest {
        given()
        val fixture = Fixture()
        val clientId = Uuid.random()
        val ofClient = fixture.appointment(clientId = clientId)
        fixture.save(ofClient, fixture.appointment())

        whenn()
        val result = fixture.observeIds(clientId = clientId)

        then()
        assertEquals(listOf(ofClient.id), result)
    }

    @Test
    fun `history with an employee lists that employee's appointments`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employeeId = Uuid.random()
        val ofEmployee = fixture.appointment(employeeId = employeeId)
        fixture.save(ofEmployee, fixture.appointment())

        whenn()
        val result = fixture.observeIds(employeeId = employeeId)

        then()
        assertEquals(listOf(ofEmployee.id), result)
    }

    @Test
    fun `history with a period includes its start and excludes its end`() = runUnitTest {
        given()
        val fixture = Fixture()
        val from = Instant.parse("2026-11-10T00:00:00Z")
        val until = Instant.parse("2026-11-21T00:00:00Z")
        val atStart = fixture.appointment(date = from)
        val beforeEnd = fixture.appointment(date = Instant.parse("2026-11-20T23:59:00Z"))
        fixture.save(
            fixture.appointment(date = Instant.parse("2026-11-09T23:59:00Z")),
            atStart,
            beforeEnd,
            fixture.appointment(date = until),
        )

        whenn()
        val result = fixture.observeIds(from = from, until = until)

        then()
        assertEquals(listOf(beforeEnd.id, atStart.id), result)
    }
}
