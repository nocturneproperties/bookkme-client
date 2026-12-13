package me.bookk.feature.appointments.domain.impl.push

import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.datetime.LocalDate
import library.notifications.api.PendingPushTarget
import library.notifications.api.PushTarget
import library.notifications.api.PushTargetConsumer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class ObservePushedScheduleDayImplTest {

    private class Fixture {
        val pendingTarget = PendingPushTarget()
        val sut = ObservePushedScheduleDayImpl(pendingTarget)
    }

    private val businessId = Uuid.random()
    private val date = LocalDate(2026, 12, 8)

    @Test
    fun `emits the pushed day of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.pendingTarget.open(PushTarget.AppointmentDay(businessId, date))

        whenn()
        val result = fixture.sut(businessId).first()

        then()
        assertEquals(date, result)
    }

    @Test
    fun `ignores a pushed day of another business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val otherDate = LocalDate(2026, 12, 9)
        fixture.pendingTarget.open(PushTarget.AppointmentDay(Uuid.random(), date))
        val emitted = mutableListOf<LocalDate>()

        whenn()
        val collected = backgroundCollect(fixture, emitted)
        fixture.pendingTarget.open(PushTarget.AppointmentDay(businessId, otherDate))
        collected.join()

        then()
        assertEquals(listOf(otherDate), emitted)
    }

    @Test
    fun `ignores other push targets`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.pendingTarget.open(PushTarget.AppointmentRequests(businessId))
        val emitted = mutableListOf<LocalDate>()

        whenn()
        val collected = backgroundCollect(fixture, emitted)
        fixture.pendingTarget.open(PushTarget.AppointmentDay(businessId, date))
        collected.join()

        then()
        assertEquals(listOf(date), emitted)
    }

    @Test
    fun `stops emitting the pushed day once it is consumed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.pendingTarget.open(PushTarget.AppointmentDay(businessId, date))

        whenn()
        fixture.sut.consume(businessId, date)

        then()
        assertNull(fixture.pendingTarget.observe(PushTargetConsumer.SCHEDULE).first())
    }

    @Test
    fun `leaves the pushed day for the dashboard when the schedule consumes it first`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val target = PushTarget.AppointmentDay(businessId, date)
            fixture.pendingTarget.open(target)

            whenn()
            fixture.sut.consume(businessId, date)

            then()
            assertEquals(
                target,
                fixture.pendingTarget.observe(PushTargetConsumer.DASHBOARD).first(),
            )
        }

    @Test
    fun `keeps a newer pushed day when an older one is consumed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val newer = PushTarget.AppointmentDay(businessId, LocalDate(2026, 12, 9))
        fixture.pendingTarget.open(newer)

        whenn()
        fixture.sut.consume(businessId, date)

        then()
        assertEquals(newer, fixture.pendingTarget.observe(PushTargetConsumer.SCHEDULE).first())
    }

    private fun TestScope.backgroundCollect(
        fixture: Fixture,
        emitted: MutableList<LocalDate>,
    ): Job {
        return launch(UnconfinedTestDispatcher(testScheduler)) {
            fixture.sut(businessId).take(1).toList(emitted)
        }
    }
}
