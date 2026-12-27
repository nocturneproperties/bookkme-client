package me.bookk.feature.booking.demo.usecase

import kotlinx.datetime.toLocalDateTime
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.demo.stubPreparedService
import me.bookk.feature.booking.demo.stubPrice
import me.bookk.feature.booking.demo.stubSample
import me.bookk.feature.booking.domain.api.SendBookingRequest
import me.bookk.feature.booking.domain.api.entity.BookingPreparation
import me.bookk.feature.booking.domain.api.entity.SentBooking
import me.bookk.feature.booking.domain.api.entity.SentBooking.BookedService
import me.bookk.feature.booking.domain.api.entity.SentBooking.ServiceGroup
import me.bookk.feature.booking.domain.api.entity.SentBookingRequest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

class DemoSendBookingRequestTest {

    private class Fixture {
        val specialistId = Uuid.random()
        val start = Instant.parse("2026-12-10T10:00:00Z")
        val store = BookingDemoStore()
        val sut = DemoSendBookingRequest(store)

        fun prepare(slotStart: Instant? = start) {
            store.preparation.value = BookingPreparation(
                services = listOf(stubPreparedService()),
                specialistId = specialistId,
                slotStart = slotStart,
            )
        }
    }

    @Test
    fun `returns the request for the approved specialist and time`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.prepare()

        whenn()
        val request = fixture.sut(fixture.store.businessId, "")

        then()
        assertEquals(
            SentBookingRequest(fixture.store.businessId, fixture.specialistId, fixture.start),
            request,
        )
    }

    @Test
    fun `keeps the sent booking waiting for confirmation`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.prepare()

        whenn()
        fixture.sut(fixture.store.businessId, "")

        then()
        val sent = fixture.store.sentBooking.value
        assertEquals(SentBooking.Status.WAITING_FOR_CONFIRMATION, sent?.status)
        assertEquals(
            listOf(ServiceGroup("", listOf(BookedService("Haircut", 2)))),
            sent?.serviceGroups,
        )
        assertEquals(stubPrice(7000), sent?.total)
    }

    @Test
    fun `keeps the sample's specialist and service group on the sent booking`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.store.open(stubSample())
        val services = fixture.store.catalog.value.groups.single().services
        fixture.store.preparation.value = BookingPreparation(
            services = services.map { BookingPreparation.PreparedService(it, quantity = 1) },
            specialistId = fixture.store.specialists.value.first().id,
            slotStart = fixture.start,
        )

        whenn()
        fixture.sut(fixture.store.businessId, "")

        then()
        val sent = fixture.store.sentBooking.value
        assertEquals("Lina Kovalenko", sent?.specialistName)
        assertEquals(
            listOf(
                ServiceGroup(
                    "Hair",
                    listOf(BookedService("Haircut", 1), BookedService("Coloring", 1)),
                ),
            ),
            sent?.serviceGroups,
        )
    }

    @Test
    fun `ends the sent booking after every approved service`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.prepare()

        whenn()
        fixture.sut(fixture.store.businessId, "")

        then()
        assertEquals(
            (fixture.start + 90.minutes).toLocalDateTime(fixture.store.timeZone),
            fixture.store.sentBooking.value?.endsAt,
        )
    }

    @Test
    fun `clears the booking preparation once the request is sent`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.prepare()

        whenn()
        fixture.sut(fixture.store.businessId, "")

        then()
        assertEquals(BookingPreparation(services = emptyList()), fixture.store.preparation.value)
    }

    @Test
    fun `fails as incomplete when no time is approved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.prepare(slotStart = null)

        whenn()
        val error = assertFailsWith<SendBookingRequest.Error.SelectionIncomplete> {
            fixture.sut(fixture.store.businessId, "")
        }

        then()
        assertNull(error.message)
        assertNull(fixture.store.sentBooking.value)
    }
}
