package library.notifications.api

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class PendingPushTargetTest {

    private class Fixture {
        val sut = PendingPushTarget()
    }

    @Test
    fun `replaces target with the one opened last`() = runUnitTest {
        given()
        val fixture = Fixture()
        val latest = PushTarget.AccountDeletion
        fixture.sut.open(PushTarget.PersonalDataExport)

        whenn()
        fixture.sut.open(latest)

        then()
        assertEquals(latest, fixture.sut.observe().value)
    }

    @Test
    fun `clears target once it is shown`() = runUnitTest {
        given()
        val fixture = Fixture()
        val target = PushTarget.AppointmentRequests(Uuid.random())
        fixture.sut.open(target)

        whenn()
        fixture.sut.consume(target)

        then()
        assertNull(fixture.sut.observe().value)
    }

    @Test
    fun `keeps target opened while an earlier one was shown`() = runUnitTest {
        given()
        val fixture = Fixture()
        val earlier = PushTarget.AppointmentRequests(Uuid.random())
        val latest = PushTarget.PersonalDataExport
        fixture.sut.open(earlier)
        fixture.sut.open(latest)

        whenn()
        fixture.sut.consume(earlier)

        then()
        assertEquals(latest, fixture.sut.observe().value)
    }

    @Test
    fun `clears target on log out`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.open(PushTarget.PersonalDataExport)

        whenn()
        fixture.sut.doOnLogOut()

        then()
        assertNull(fixture.sut.observe().value)
    }
}
