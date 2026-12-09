package me.bookk.feature.booking.demo

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.booking.domain.api.entity.SentBookingRequest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class DemoNavigationTest {

    private class Fixture {
        val businessId = Uuid.random()
        val request = SentBookingRequest(
            businessId = businessId,
            specialistId = Uuid.random(),
            startsAt = Instant.parse("2026-12-10T10:00:00Z"),
        )
        val stack = BackStack<DemoScreen>(DemoScreen.Services)
        val sut = demoBookingNavigation(stack)
    }

    @Test
    fun `moves through the booking steps in order`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.toSpecialist(fixture.businessId)
        fixture.sut.toDateTime(fixture.businessId)

        whenn()
        fixture.sut.toReview(fixture.businessId)

        then()
        assertEquals(DemoScreen.Review, fixture.stack.current)
    }

    @Test
    fun `returns to the previous step on back`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.toSpecialist(fixture.businessId)
        fixture.sut.toDateTime(fixture.businessId)

        whenn()
        fixture.sut.onBack()

        then()
        assertEquals(DemoScreen.Specialist, fixture.stack.current)
    }

    @Test
    fun `shows request sent in place of the steps that led to it`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.toSpecialist(fixture.businessId)
        fixture.sut.toDateTime(fixture.businessId)
        fixture.sut.toReview(fixture.businessId)

        whenn()
        fixture.sut.toSent(fixture.request)

        then()
        assertEquals(DemoScreen.Sent(fixture.request), fixture.stack.current)
    }

    @Test
    fun `starts over on the services step when the sent request is left`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.toSent(fixture.request)

        whenn()
        fixture.sut.onLeave()

        then()
        assertEquals(DemoScreen.Services, fixture.stack.current)
        assertFalse(fixture.stack.canGoBack)
    }

    @Test
    fun `starts over on the services step for another booking`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.toSent(fixture.request)

        whenn()
        fixture.sut.toNewBooking(fixture.businessId)

        then()
        assertEquals(DemoScreen.Services, fixture.stack.current)
        assertFalse(fixture.stack.canGoBack)
    }

    @Test
    fun `shows the services step without a transition when another sample opens`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.toSpecialist(fixture.businessId)
        fixture.sut.toDateTime(fixture.businessId)

        whenn()
        fixture.stack.restartWithoutTransition()

        then()
        assertEquals(listOf(DemoScreen.Services), fixture.stack.visibleEntries.map { it.route })
        assertFalse(fixture.stack.canGoBack)
        assertNull(fixture.stack.transition)
    }
}
