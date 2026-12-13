package library.notifications.api

import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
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

    private val dayTarget = PushTarget.AppointmentDay(Uuid.random(), LocalDate(2026, 12, 8))

    @Test
    fun `replaces target with the one opened last`() = runUnitTest {
        given()
        val fixture = Fixture()
        val latest = PushTarget.AccountDeletion
        fixture.sut.open(PushTarget.PersonalDataExport)

        whenn()
        fixture.sut.open(latest)

        then()
        assertEquals(latest, fixture.sut.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `clears target once its only consumer consumed it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val target = PushTarget.AppointmentRequests(Uuid.random())
        fixture.sut.open(target)

        whenn()
        fixture.sut.consume(target, PushTargetConsumer.DASHBOARD)

        then()
        assertNull(fixture.sut.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `keeps target for a consumer that has not consumed it yet`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.open(dayTarget)

        whenn()
        fixture.sut.consume(dayTarget, PushTargetConsumer.DASHBOARD)

        then()
        assertEquals(dayTarget, fixture.sut.observe(PushTargetConsumer.SCHEDULE).first())
    }

    @Test
    fun `hides target from a consumer that already consumed it`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.open(dayTarget)

        whenn()
        fixture.sut.consume(dayTarget, PushTargetConsumer.DASHBOARD)

        then()
        assertNull(fixture.sut.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `clears target once every consumer consumed it`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.open(dayTarget)
        fixture.sut.consume(dayTarget, PushTargetConsumer.SCHEDULE)

        whenn()
        fixture.sut.consume(dayTarget, PushTargetConsumer.DASHBOARD)

        then()
        assertNull(fixture.sut.observe(PushTargetConsumer.SCHEDULE).first())
        assertNull(fixture.sut.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `hides target from a consumer it does not need`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.open(PushTarget.PersonalDataExport)

        then()
        assertNull(fixture.sut.observe(PushTargetConsumer.SCHEDULE).first())
    }

    @Test
    fun `shows a target again when it is opened again`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.open(dayTarget)
        fixture.sut.consume(dayTarget, PushTargetConsumer.DASHBOARD)

        whenn()
        fixture.sut.open(dayTarget)

        then()
        assertEquals(dayTarget, fixture.sut.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `keeps target opened while an earlier one was consumed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val earlier = PushTarget.AppointmentRequests(Uuid.random())
        val latest = PushTarget.PersonalDataExport
        fixture.sut.open(earlier)
        fixture.sut.open(latest)

        whenn()
        fixture.sut.consume(earlier, PushTargetConsumer.DASHBOARD)

        then()
        assertEquals(latest, fixture.sut.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `clears target for every consumer when it is discarded`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.open(dayTarget)

        whenn()
        fixture.sut.discard(dayTarget)

        then()
        assertNull(fixture.sut.observe(PushTargetConsumer.SCHEDULE).first())
        assertNull(fixture.sut.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `keeps a newer target when an earlier one is discarded`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.open(dayTarget)
        fixture.sut.open(PushTarget.AccountDeletion)

        whenn()
        fixture.sut.discard(dayTarget)

        then()
        assertEquals(
            PushTarget.AccountDeletion,
            fixture.sut.observe(PushTargetConsumer.DASHBOARD).first(),
        )
    }

    @Test
    fun `clears target on log out`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.open(dayTarget)

        whenn()
        fixture.sut.doOnLogOut()

        then()
        assertNull(fixture.sut.observe(PushTargetConsumer.SCHEDULE).first())
        assertNull(fixture.sut.observe(PushTargetConsumer.DASHBOARD).first())
    }
}
