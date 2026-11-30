package me.bookk.feature.appointments.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import library.notifications.api.LocalNotificationManager
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.uuid.Uuid

class DismissAppointmentRequestNotificationImplTest {

    private class Fixture {
        val notificationManager = mock<LocalNotificationManager> {
            every { cancel(any()) } returns Unit
        }
        val sut = DismissAppointmentRequestNotificationImpl(notificationManager)
    }

    @Test
    fun `removes push of request`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()

        whenn()
        fixture.sut(requestId)

        then()
        verify { fixture.notificationManager.cancel("appointment_request:$requestId") }
    }
}
