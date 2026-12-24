package me.bookk.feature.appointments.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.datasource.AppointmentDataSource
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource
import me.bookk.feature.appointments.domain.datasource.BookingConflictDataSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class AppointmentRequestCacheTest {

    private class Fixture {
        val businessId = Uuid.random()
        val appointment = stubAppointment(businessId = businessId)
        val requests = MutableStateFlow<List<AppointmentRequest>>(emptyList())
        val request = MutableStateFlow<AppointmentRequest?>(null)
        val conflicts = MutableStateFlow<Map<Uuid, List<Appointment>>>(emptyMap())
        val requestDataSource = mock<AppointmentRequestDataSource> {
            every { observeAppointmentRequestsDBChanges(any()) } returns requests
            every { observeAppointmentRequestInDb(any()) } returns request
            everySuspend { saveAppointmentRequestsInDB(any()) } returns Unit
        }
        val appointmentDataSource = mock<AppointmentDataSource> {
            everySuspend { saveAppointmentsInDB(any()) } returns Unit
        }
        val conflictDataSource = mock<BookingConflictDataSource> {
            every { observeConflictsInDb(any()) } returns conflicts
            every { observeRequestConflictsInDb(any()) } returns
                MutableStateFlow(listOf(appointment))
            everySuspend { replaceConflictsInDb(any()) } returns Unit
        }
        val sut =
            AppointmentRequestCache(requestDataSource, appointmentDataSource, conflictDataSource)

        fun request() = stubAppointmentRequest(businessId = businessId)
    }

    @Test
    fun `gives each stored request its own conflicts`() = runUnitTest {
        given()
        val fixture = Fixture()
        val blocked = fixture.request()
        val free = fixture.request()
        fixture.requests.value = listOf(free, blocked)
        fixture.conflicts.value = mapOf(blocked.id to listOf(fixture.appointment))

        whenn()
        val result = fixture.sut.observe(fixture.businessId).first()

        then()
        assertEquals(
            listOf(free, blocked.copy(conflicts = listOf(fixture.appointment))),
            result,
        )
    }

    @Test
    fun `gives a single stored request its conflicts`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = fixture.request()
        fixture.request.value = request

        whenn()
        val result = fixture.sut.observeById(request.id).first()

        then()
        assertEquals(request.copy(conflicts = listOf(fixture.appointment)), result)
    }

    @Test
    fun `has no request while it is not stored`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.sut.observeById(Uuid.random()).first()

        then()
        assertNull(result)
    }

    @Test
    fun `saves the appointments and the requests before linking them`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requests = List(2) {
            fixture.request().copy(conflicts = listOf(fixture.appointment))
        }

        whenn()
        fixture.sut.save(requests)

        then()
        verifySuspend(VerifyMode.order) {
            fixture.appointmentDataSource.saveAppointmentsInDB(listOf(fixture.appointment))
            fixture.requestDataSource.saveAppointmentRequestsInDB(requests)
            fixture.conflictDataSource.replaceConflictsInDb(requests)
        }
    }
}
