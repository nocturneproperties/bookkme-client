package me.bookk.feature.appointments.domain.impl.push

import library.notifications.api.PushTarget
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class AppointmentRequestCreatedPushHandlerTest {

    private class Fixture {
        val sut = AppointmentRequestCreatedPushHandler()
    }

    private val businessId = Uuid.random()
    private val entityId = Uuid.random()

    @Test
    fun `opens pushes of its types`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val types = fixture.sut.types

        then()
        assertEquals(setOf("appointment.request_created"), types)
    }

    @Test
    fun `opens requests of the push business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(
            mapOf(
                "type" to "appointment.request_created",
                "appointmentRequestId" to entityId.toString(),
                "businessId" to businessId.toString(),
            ),
        )

        then()
        assertEquals(PushTarget.AppointmentRequests(businessId), target)
    }

    @Test
    fun `opens nothing without business id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(
            mapOf(
                "type" to "appointment.request_created",
                "appointmentRequestId" to entityId.toString(),
            ),
        )

        then()
        assertNull(target)
    }

    @Test
    fun `opens nothing with malformed business id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(
            mapOf(
                "type" to "appointment.request_created",
                "businessId" to "not-a-uuid",
            ),
        )

        then()
        assertNull(target)
    }
}
