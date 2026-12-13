package me.bookk.feature.booking.demo.usecase

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.demo.stubPreparedService
import me.bookk.feature.booking.domain.api.entity.BookingPreparation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class DemoSetBookingServicesTest {

    private class Fixture {
        val store = BookingDemoStore()
        val sut = DemoSetBookingServices(store)
    }

    @Test
    fun `forgets the specialist and time approved for the previous services`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.store.preparation.value = BookingPreparation(
            services = listOf(stubPreparedService()),
            specialistId = Uuid.random(),
            slotStart = Instant.parse("2026-12-10T10:00:00Z"),
        )
        val services = listOf(stubPreparedService())

        whenn()
        fixture.sut(fixture.store.businessId, services)

        then()
        assertEquals(BookingPreparation(services), fixture.store.preparation.value)
    }
}
