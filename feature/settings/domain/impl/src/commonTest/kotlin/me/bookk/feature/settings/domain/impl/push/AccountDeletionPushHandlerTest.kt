package me.bookk.feature.settings.domain.impl.push

import library.notifications.api.PushTarget
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountDeletionPushHandlerTest {

    private class Fixture {
        val sut = AccountDeletionPushHandler()
    }

    @Test
    fun `opens pushes of its types`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val types = fixture.sut.types

        then()
        assertEquals(setOf("account.deletion_scheduled", "account.deletion_reminder"), types)
    }

    @Test
    fun `opens account deletion`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(emptyMap())

        then()
        assertEquals(PushTarget.AccountDeletion, target)
    }
}
