package me.bookk.feature.appointments.domain.impl.push

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.appointments.domain.api.DismissAppointmentRequestNotification
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class AppointmentRequestResolvedPushHandlerTest {

    private class Fixture {
        val dismissNotification = mock<DismissAppointmentRequestNotification> {
            every { invoke(any()) } returns Unit
        }
        val sut = AppointmentRequestResolvedPushHandler(dismissNotification)
    }

    @Test
    fun `handles appointment request resolved pushes`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val type = fixture.sut.type

        then()
        assertEquals("appointment.request_resolved", type)
    }

    @Test
    fun `removes push of resolved request`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()

        whenn()
        fixture.sut.handle(
            mapOf(
                "type" to "appointment.request_resolved",
                "appointmentRequestId" to requestId.toString(),
            ),
        )

        then()
        verify { fixture.dismissNotification(requestId) }
    }

    @Test
    fun `ignores push without request id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.handle(mapOf("type" to "appointment.request_resolved"))

        then()
        verify(VerifyMode.not) { fixture.dismissNotification(any()) }
    }

    @Test
    fun `ignores push with malformed request id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.handle(
            mapOf(
                "type" to "appointment.request_resolved",
                "appointmentRequestId" to "not-a-uuid",
            ),
        )

        then()
        verify(VerifyMode.not) { fixture.dismissNotification(any()) }
    }
}
