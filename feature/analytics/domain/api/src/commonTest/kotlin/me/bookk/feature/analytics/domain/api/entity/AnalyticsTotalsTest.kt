package me.bookk.feature.analytics.domain.api.entity

import library.money.api.Money
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AnalyticsTotalsTest {

    private fun totals(): AnalyticsTotals {
        return AnalyticsTotals.empty(Money.SupportedCurrency.UAH, workingMinutes = null)
    }

    @Test
    fun `counts no-shows against the visits that were meant to happen`() = runUnitTest {
        given()
        val totals = totals().copy(completed = 8, noShow = 2, cancelled = 5, unresolved = 3)

        whenn()
        val rate = totals.noShowRate

        then()
        assertEquals(0.2, rate)
    }

    @Test
    fun `has no no-show rate without visits`() = runUnitTest {
        given()
        val totals = totals().copy(cancelled = 2)

        whenn()
        val rate = totals.noShowRate

        then()
        assertNull(rate)
    }

    @Test
    fun `divides the earnings by the completed visits for the average ticket`() = runUnitTest {
        given()
        val totals = totals().copy(
            completed = 4,
            earned = Money(10000L, Money.SupportedCurrency.UAH),
        )

        whenn()
        val ticket = totals.averageTicket

        then()
        assertEquals(Money(2500L, Money.SupportedCurrency.UAH), ticket)
    }

    @Test
    fun `shares the online bookings among every appointment`() = runUnitTest {
        given()
        val totals = totals().copy(completed = 2, cancelled = 1, scheduled = 1, onlineCount = 1)

        whenn()
        val share = totals.onlineShare

        then()
        assertEquals(0.25, share)
    }

    @Test
    fun `measures occupancy as booked minutes against working minutes`() = runUnitTest {
        given()
        val totals = totals().copy(bookedMinutes = 90, workingMinutes = 120)

        whenn()
        val occupancy = totals.occupancy

        then()
        assertEquals(0.75, occupancy)
    }

    @Test
    fun `takes the median lead time from the bucket holding the middle booking`() = runUnitTest {
        given()
        val totals = totals().copy(
            leadTimeDays = listOf(
                AnalyticsBucket(7, 1),
                AnalyticsBucket(0, 2),
                AnalyticsBucket(2, 1),
            ),
        )

        whenn()
        val median = totals.medianLeadTimeDays

        then()
        assertEquals(0, median)
    }

    @Test
    fun `reaches the over-60 bucket when most bookings are made that early`() = runUnitTest {
        given()
        val totals = totals().copy(
            leadTimeDays = listOf(AnalyticsBucket(1, 1), AnalyticsBucket(61, 2)),
        )

        whenn()
        val median = totals.medianLeadTimeDays

        then()
        assertEquals(61, median)
    }
}
