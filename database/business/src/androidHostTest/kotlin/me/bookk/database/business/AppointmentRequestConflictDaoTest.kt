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
import me.bookk.database.entity.AppointmentRequestConflictEntity
import me.bookk.database.entity.AppointmentRequestEntity
import me.bookk.database.relation.AppointmentRequestConflictLocal
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AppointmentRequestConflictDaoTest {

    @BeforeTest
    fun setUp() {
        prepareSqliteTestDriver()
    }

    private class Fixture {
        val businessId = Uuid.random()
        val requestId = Uuid.random()
        val appointmentId = Uuid.random()
        val database = Room.inMemoryDatabaseBuilder<BusinessDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
        val sut = database.appointmentRequestConflictDao()

        suspend fun saveRequestAndAppointment() {
            database.appointmentRequestDao().upsertRequests(listOf(request(requestId)))
            database.appointmentDao().upsertAppointments(listOf(appointment()))
        }

        suspend fun observed(businessId: Uuid = this.businessId) =
            sut.observeForBusiness(businessId).first()

        suspend fun saveRequests(vararg ids: Uuid) {
            database.appointmentRequestDao().upsertRequests(ids.map { request(it) })
        }

        fun conflict(
            requestId: Uuid = this.requestId,
            businessId: Uuid = this.businessId,
        ): AppointmentRequestConflictEntity {
            return AppointmentRequestConflictEntity(requestId, appointmentId, businessId)
        }

        private fun request(id: Uuid): AppointmentRequestEntity {
            return AppointmentRequestEntity(
                id = id,
                userId = Uuid.random(),
                businessId = businessId,
                employeeId = Uuid.random(),
                employeeUserId = Uuid.random(),
                employeeFullName = "Olga Nowak",
                status = "PENDING",
                date = Instant.parse("2026-12-24T13:00:00Z"),
                note = "",
                declineReason = "",
                clientId = Uuid.random(),
                clientFullName = "Anna Kowalska",
                clientPhone = null,
                clientEmail = null,
            )
        }

        private fun appointment(): AppointmentEntity {
            return AppointmentEntity(
                id = appointmentId,
                userId = Uuid.random(),
                businessId = businessId,
                employeeId = Uuid.random(),
                employeeUserId = Uuid.random(),
                employeeFullName = "Olga Nowak",
                date = Instant.parse("2026-12-24T13:00:00Z"),
                status = "SCHEDULED",
                note = "",
                cancellationReason = "",
                clientId = Uuid.random(),
                clientFullName = "Maria Shevchenko",
                clientPhone = null,
                clientEmail = null,
            )
        }
    }

    private fun List<AppointmentRequestConflictLocal>.requestIds(): List<Uuid> {
        return map { it.entity.requestId }
    }

    @Test
    fun `reads the appointment of a conflict from its table`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.saveRequestAndAppointment()

        whenn()
        fixture.sut.replaceForRequests(listOf(fixture.requestId), listOf(fixture.conflict()))

        then()
        val conflict = fixture.sut.observeForRequest(fixture.requestId).first().single()
        fixture.database.close()
        assertEquals("Maria Shevchenko", conflict.appointment?.entity?.clientFullName)
    }

    @Test
    fun `has no appointment once the appointment was deleted`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.saveRequests(fixture.requestId)

        whenn()
        fixture.sut.replaceForRequests(listOf(fixture.requestId), listOf(fixture.conflict()))

        then()
        val conflict = fixture.observed().single()
        fixture.database.close()
        assertNull(conflict.appointment)
    }

    @Test
    fun `replaces the conflicts of the given requests and keeps those of the others`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val otherId = Uuid.random()
            fixture.saveRequests(fixture.requestId, otherId)
            fixture.sut.replaceForRequests(
                listOf(fixture.requestId, otherId),
                listOf(fixture.conflict(), fixture.conflict(requestId = otherId)),
            )

            whenn()
            fixture.sut.replaceForRequests(listOf(fixture.requestId), emptyList())

            then()
            val left = fixture.observed().requestIds()
            fixture.database.close()
            assertEquals(listOf(otherId), left)
        }

    @Test
    fun `drops the conflicts of a deleted request with the next save`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.saveRequestAndAppointment()
        fixture.sut.replaceForRequests(listOf(fixture.requestId), listOf(fixture.conflict()))
        fixture.database.appointmentRequestDao().deleteByIds(listOf(fixture.requestId))

        whenn()
        fixture.sut.replaceForRequests(emptyList(), emptyList())

        then()
        val left = fixture.observed()
        fixture.database.close()
        assertEquals(emptyList(), left)
    }

    @Test
    fun `observes only the conflicts of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.saveRequestAndAppointment()

        whenn()
        fixture.sut.replaceForRequests(listOf(fixture.requestId), listOf(fixture.conflict()))

        then()
        val other = fixture.observed(businessId = Uuid.random())
        fixture.database.close()
        assertEquals(emptyList(), other)
    }

    @Test
    fun `clears the conflicts of every business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.saveRequestAndAppointment()
        fixture.sut.replaceForRequests(listOf(fixture.requestId), listOf(fixture.conflict()))

        whenn()
        fixture.sut.clear()

        then()
        val left = fixture.observed()
        fixture.database.close()
        assertEquals(emptyList(), left)
    }
}
