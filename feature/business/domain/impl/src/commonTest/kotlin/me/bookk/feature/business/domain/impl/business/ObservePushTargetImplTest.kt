package me.bookk.feature.business.domain.impl.business

import kotlinx.coroutines.flow.first
import library.notifications.api.PendingPushTarget
import library.notifications.api.PushTarget
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
