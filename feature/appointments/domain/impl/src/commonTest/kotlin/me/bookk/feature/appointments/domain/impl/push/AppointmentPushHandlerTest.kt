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

class AppointmentPushHandlerTest {

    private class Fixture {
        val sut = AppointmentPushHandler()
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
        assertEquals(
            setOf("appointment.cancelled_for_deleted_client", "appointment.employee_reminder"),
            types,
        )
    }

    @Test
    fun `opens the appointment of the push`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(
            mapOf(
                "appointmentId" to entityId.toString(),
                "businessId" to businessId.toString(),
            ),
        )

        then()
        assertEquals(
            PushTarget.Appointment(businessId = businessId, appointmentId = entityId),
            target,
        )
    }

    @Test
    fun `opens nothing without appointment id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(mapOf("businessId" to businessId.toString()))

        then()
        assertNull(target)
    }

    @Test
    fun `opens nothing with malformed appointment id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(
            mapOf(
                "appointmentId" to "not-a-uuid",
                "businessId" to businessId.toString(),
            ),
        )

        then()
        assertNull(target)
    }

    @Test
    fun `opens nothing without business id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(mapOf("appointmentId" to entityId.toString()))

        then()
        assertNull(target)
    }
}
