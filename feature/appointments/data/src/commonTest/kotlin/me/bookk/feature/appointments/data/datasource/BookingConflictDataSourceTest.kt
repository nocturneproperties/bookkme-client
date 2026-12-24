package me.bookk.feature.appointments.data.datasource

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.capture.Capture
import dev.mokkery.matcher.capture.capture
import dev.mokkery.matcher.capture.get
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDateTime
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.dao.AppointmentRequestConflictDao
import me.bookk.database.entity.AppointmentRequestConflictEntity
import me.bookk.database.relation.AppointmentLocal
import me.bookk.database.relation.AppointmentRequestConflictLocal
import me.bookk.feature.appointments.data.mapping.toAdjustmentServiceEntities
import me.bookk.feature.appointments.data.mapping.toEntity
import me.bookk.feature.appointments.data.mapping.toServiceEntities
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class BookingConflictDataSourceTest {

    private class Fixture {
        val businessId = Uuid.random()
        val dao = mock<AppointmentRequestConflictDao>()
        val sut = CommonBookingConflictDataSource(dao)

        fun link(requestId: Uuid, appointment: Appointment): AppointmentRequestConflictLocal {
            return AppointmentRequestConflictLocal(
                entity = AppointmentRequestConflictEntity(requestId, appointment.id, businessId),
                appointment = AppointmentLocal(
                    appointment.toEntity(),
                    appointment.toServiceEntities(),
                    appointment.toAdjustmentServiceEntities(),
                ),
            )
        }

        fun appointmentAt(hour: Int): Appointment {
            return Appointment.stub(
                businessId = businessId,
                date = LocalDateTime(2026, 12, 24, hour, 0),
            )
        }
    }

    @Test
    fun `stores one link per conflict of each request`() = runUnitTest {
        given()
        val fixture = Fixture()
        val ids = Capture.slot<List<Uuid>>()
        val links = Capture.slot<List<AppointmentRequestConflictEntity>>()
        everySuspend { fixture.dao.replaceForRequests(capture(ids), capture(links)) } returns Unit
        val conflicts = listOf(fixture.appointmentAt(10), fixture.appointmentAt(11))
        val blocked = AppointmentRequest.stub(businessId = fixture.businessId)
            .copy(conflicts = conflicts)
        val free = AppointmentRequest.stub(businessId = fixture.businessId)

        whenn()
        fixture.sut.replaceConflictsInDb(listOf(blocked, free))

        then()
        assertEquals(listOf(blocked.id, free.id), ids.get())
        assertEquals(
            conflicts.map { Triple(blocked.id, it.id, fixture.businessId) },
            links.get().map { Triple(it.requestId, it.appointmentId, it.businessId) },
        )
    }

    @Test
    fun `reads the conflicts of a business by request, earliest first`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        val otherId = Uuid.random()
        val early = fixture.appointmentAt(10)
        val late = fixture.appointmentAt(11)
        every { fixture.dao.observeForBusiness(fixture.businessId) } returns flowOf(
            listOf(
                fixture.link(requestId, late),
                fixture.link(otherId, late),
                fixture.link(requestId, early),
            ),
        )

        whenn()
        val conflicts = fixture.sut.observeConflictsInDb(fixture.businessId).first()

        then()
        assertEquals(mapOf(requestId to listOf(early, late), otherId to listOf(late)), conflicts)
    }

    @Test
    fun `skips a link whose appointment is no longer stored`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        val link = AppointmentRequestConflictEntity(requestId, Uuid.random(), fixture.businessId)
        every { fixture.dao.observeForRequest(requestId) } returns
            flowOf(listOf(AppointmentRequestConflictLocal(link, appointment = null)))

        whenn()
        val conflicts = fixture.sut.observeRequestConflictsInDb(requestId).first()

        then()
        assertEquals(emptyList(), conflicts)
    }

    @Test
    fun `clears the stored conflicts on log out`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dao.clear() } returns Unit

        whenn()
        fixture.sut.doOnLogOut()

        then()
        verifySuspend { fixture.dao.clear() }
    }
}
