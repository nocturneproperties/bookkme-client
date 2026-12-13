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
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class DemoSetBookingSpecialistTest {

    private class Fixture {
        val approvedSpecialistId = Uuid.random()
        val start = Instant.parse("2026-12-10T10:00:00Z")
        val store = BookingDemoStore().also {
            it.preparation.value = BookingPreparation(
                services = listOf(stubPreparedService()),
                specialistId = approvedSpecialistId,
                slotStart = start,
            )
        }
        val sut = DemoSetBookingSpecialist(store)
    }

    @Test
    fun `keeps the approved time when the same specialist is approved again`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut(fixture.store.businessId, fixture.approvedSpecialistId)

        then()
        assertEquals(fixture.start, fixture.store.preparation.value.slotStart)
    }

    @Test
    fun `forgets the approved time when another specialist is approved`() = runUnitTest {
        given()
        val fixture = Fixture()
        val anotherSpecialistId = Uuid.random()

        whenn()
        fixture.sut(fixture.store.businessId, anotherSpecialistId)

        then()
        assertEquals(anotherSpecialistId, fixture.store.preparation.value.specialistId)
        assertNull(fixture.store.preparation.value.slotStart)
    }
}
