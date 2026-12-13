package me.bookk.feature.business.domain.impl.business

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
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
import kotlin.uuid.Uuid

class ObservePushTargetImplTest {

    private class Fixture {
        val pendingTarget = PendingPushTarget()
        val sut = ObservePushTargetImpl(pendingTarget)
    }

    @Test
    fun `emits target of opened push`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.pendingTarget.open(PushTarget.AccountDeletion)

        whenn()
        val target = fixture.sut().first()

        then()
        assertEquals(PushTarget.AccountDeletion, target)
    }

    @Test
    fun `does not emit a target again once the dashboard consumed it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val target = PushTarget.AppointmentDay(Uuid.random(), LocalDate(2026, 12, 8))
        val emitted = mutableListOf<PushTarget>()
        fixture.pendingTarget.open(target)
        fixture.pendingTarget.consume(target, PushTargetConsumer.DASHBOARD)

        whenn()
        val collected = launch(UnconfinedTestDispatcher(testScheduler)) {
            fixture.sut().toList(emitted)
        }
        fixture.pendingTarget.open(PushTarget.AccountDeletion)
        collected.cancel()

        then()
        assertEquals(listOf<PushTarget>(PushTarget.AccountDeletion), emitted)
    }
}
