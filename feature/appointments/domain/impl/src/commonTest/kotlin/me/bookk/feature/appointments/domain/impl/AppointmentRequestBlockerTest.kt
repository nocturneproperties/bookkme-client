package me.bookk.feature.appointments.domain.impl

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import me.bookk.feature.appointments.domain.api.entity.BookingBlocker
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlin.uuid.Uuid

class AppointmentRequestBlockerTest {

    private class Fixture {
        val timeZone = TimeZone.UTC
        val breakTime = 15.minutes
        private val employeeId = Uuid.random()

        fun requestAt(time: LocalTime, vararg conflicts: Appointment): AppointmentRequest {
            val request = stubAppointmentRequest()
            return request.copy(
                employee = request.employee.copy(id = employeeId),
                date = on(time).toInstant(timeZone),
                conflicts = conflicts.toList(),
            )
        }

        fun appointmentAt(time: LocalTime): Appointment {
            val appointment = stubAppointment()
            return appointment.copy(
                employee = appointment.employee.copy(id = employeeId),
                date = on(time),
            )
        }

        private fun on(time: LocalTime): LocalDateTime {
            return LocalDateTime(2026, 12, 24, time.hour, time.minute)
        }
    }

    @Test
    fun `a request without conflicts is not blocked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = fixture.requestAt(LocalTime(14, 0))

        whenn()
        val blocker = request.blocker(fixture.breakTime, fixture.timeZone)

        then()
        assertNull(blocker)
    }

    @Test
    fun `an overlapping appointment takes the time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val appointment = fixture.appointmentAt(LocalTime(14, 15))
        val request = fixture.requestAt(LocalTime(14, 0), appointment)

        whenn()
        val blocker = request.blocker(fixture.breakTime, fixture.timeZone)

        then()
        assertEquals(
            BookingBlocker(appointment, BookingBlocker.Reason.TIME_TAKEN, 15.minutes),
            blocker,
        )
    }

    @Test
    fun `an appointment ending within the break before the request is too close`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = fixture.requestAt(LocalTime(14, 0), fixture.appointmentAt(LocalTime(13, 30)))

        whenn()
        val blocker = request.blocker(fixture.breakTime, fixture.timeZone)

        then()
        assertEquals(BookingBlocker.Reason.TOO_CLOSE_AFTER, blocker?.reason)
    }

    @Test
    fun `an appointment starting within the break after the request is too close`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = fixture.requestAt(LocalTime(14, 0), fixture.appointmentAt(LocalTime(14, 40)))

        whenn()
        val blocker = request.blocker(fixture.breakTime, fixture.timeZone)

        then()
        assertEquals(BookingBlocker.Reason.TOO_CLOSE_BEFORE, blocker?.reason)
    }

    @Test
    fun `an appointment moved exactly the break away no longer blocks`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = fixture.requestAt(LocalTime(14, 0), fixture.appointmentAt(LocalTime(14, 45)))

        whenn()
        val blocker = request.blocker(fixture.breakTime, fixture.timeZone)

        then()
        assertNull(blocker)
    }

    @Test
    fun `an appointment next to the request blocks while the break is unknown`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = fixture.requestAt(LocalTime(14, 0), fixture.appointmentAt(LocalTime(14, 30)))

        whenn()
        val blocker = request.blocker(breakTime = null, fixture.timeZone)

        then()
        assertEquals(BookingBlocker.Reason.TOO_CLOSE_BEFORE, blocker?.reason)
    }

    @Test
    fun `the appointment that takes the time goes before an earlier one too close`() = runUnitTest {
        given()
        val fixture = Fixture()
        val tooClose = fixture.appointmentAt(LocalTime(13, 30))
        val taking = fixture.appointmentAt(LocalTime(14, 0))
        val request = fixture.requestAt(LocalTime(14, 0), tooClose, taking)

        whenn()
        val blocker = request.blocker(fixture.breakTime, fixture.timeZone)

        then()
        assertEquals(taking, blocker?.appointment)
    }

    @Test
    fun `a cancelled appointment does not block`() = runUnitTest {
        given()
        val fixture = Fixture()
        val cancelled =
            fixture.appointmentAt(LocalTime(14, 0)).copy(status = AppointmentStatus.CANCELLED)
        val request = fixture.requestAt(LocalTime(14, 0), cancelled)

        whenn()
        val blocker = request.blocker(fixture.breakTime, fixture.timeZone)

        then()
        assertNull(blocker)
    }

    @Test
    fun `an appointment of another employee does not block`() = runUnitTest {
        given()
        val fixture = Fixture()
        val moved = fixture.appointmentAt(LocalTime(14, 0)).copy(employee = stubEmployeeSnapshot())
        val request = fixture.requestAt(LocalTime(14, 0), moved)

        whenn()
        val blocker = request.blocker(fixture.breakTime, fixture.timeZone)

        then()
        assertNull(blocker)
    }
}
