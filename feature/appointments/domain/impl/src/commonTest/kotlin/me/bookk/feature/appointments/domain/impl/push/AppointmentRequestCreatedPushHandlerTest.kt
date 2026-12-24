package me.bookk.feature.appointments.domain.impl.push

import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import library.notifications.api.PushTarget
import me.bookk.core.domain.pagination.Page
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.appointments.domain.api.GetAssignedAppointmentRequests
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

class AppointmentRequestCreatedPushHandlerTest {

    private class Fixture(
        applicationScope: CoroutineScope,
    ) {
        val getAssignedAppointmentRequests = mock<GetAssignedAppointmentRequests> {
            everySuspend { refresh(any()) } returns Page(emptyList(), nextCursor = null)
        }
        val sut = AppointmentRequestCreatedPushHandler(
            getAssignedAppointmentRequests,
            applicationScope,
        )
    }

    private val businessId = Uuid.random()
    private val entityId = Uuid.random()

    @Test
    fun `opens pushes of its types`() = runUnitTest {
        given()
        val fixture = Fixture(backgroundScope)

        whenn()
        val types = fixture.sut.types

        then()
        assertEquals(setOf("appointment.request_created"), types)
    }

    @Test
    fun `opens requests of the push business`() = runUnitTest {
        given()
        val fixture = Fixture(backgroundScope)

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
        val fixture = Fixture(backgroundScope)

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
        val fixture = Fixture(backgroundScope)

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

    @Test
    fun `handles appointment request created pushes`() = runUnitTest {
        given()
        val fixture = Fixture(backgroundScope)

        whenn()
        val type = fixture.sut.type

        then()
        assertEquals("appointment.request_created", type)
    }

    @Test
    fun `reloads requests of the push business one second after the push`() = runUnitTest {
        given()
        val fixture = Fixture(backgroundScope)

        whenn()
        fixture.sut.handle(pushOf(businessId))
        pass(1.seconds)

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAssignedAppointmentRequests.refresh(businessId)
        }
    }

    @Test
    fun `does not reload requests before one second has passed`() = runUnitTest {
        given()
        val fixture = Fixture(backgroundScope)

        whenn()
        fixture.sut.handle(pushOf(businessId))
        pass(999.milliseconds)

        then()
        verifySuspend(VerifyMode.not) { fixture.getAssignedAppointmentRequests.refresh(any()) }
    }

    @Test
    fun `restarts the wait when another push of the business arrives`() = runUnitTest {
        given()
        val fixture = Fixture(backgroundScope)

        whenn()
        fixture.sut.handle(pushOf(businessId))
        pass(600.milliseconds)
        fixture.sut.handle(pushOf(businessId))
        pass(600.milliseconds)

        then()
        verifySuspend(VerifyMode.not) { fixture.getAssignedAppointmentRequests.refresh(any()) }
    }

    @Test
    fun `reloads requests once for pushes that arrive together`() = runUnitTest {
        given()
        val fixture = Fixture(backgroundScope)

        whenn()
        repeat(3) { fixture.sut.handle(pushOf(businessId)) }
        pass(5.seconds)

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAssignedAppointmentRequests.refresh(businessId)
        }
    }

    @Test
    fun `reloads requests again for a later push`() = runUnitTest {
        given()
        val fixture = Fixture(backgroundScope)

        whenn()
        fixture.sut.handle(pushOf(businessId))
        pass(2.seconds)
        fixture.sut.handle(pushOf(businessId))
        pass(2.seconds)

        then()
        verifySuspend(VerifyMode.exactly(2)) {
            fixture.getAssignedAppointmentRequests.refresh(businessId)
        }
    }

    @Test
    fun `reloads requests of each business when their pushes arrive together`() = runUnitTest {
        given()
        val fixture = Fixture(backgroundScope)
        val otherBusinessId = Uuid.random()

        whenn()
        fixture.sut.handle(pushOf(businessId))
        fixture.sut.handle(pushOf(otherBusinessId))
        pass(1.seconds)

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAssignedAppointmentRequests.refresh(businessId)
        }
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAssignedAppointmentRequests.refresh(otherBusinessId)
        }
    }

    @Test
    fun `reloads nothing without business id`() = runUnitTest {
        given()
        val fixture = Fixture(backgroundScope)

        whenn()
        fixture.sut.handle(mapOf("type" to "appointment.request_created"))
        pass(1.seconds)

        then()
        verifySuspend(VerifyMode.not) { fixture.getAssignedAppointmentRequests.refresh(any()) }
    }

    private fun pushOf(businessId: Uuid): Map<String, String> {
        return mapOf(
            "type" to "appointment.request_created",
            "appointmentRequestId" to entityId.toString(),
            "businessId" to businessId.toString(),
        )
    }

    private fun TestScope.pass(duration: Duration) {
        advanceTimeBy(duration)
        runCurrent()
    }
}
