package me.bookk.feature.analytics.domain.impl

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import library.money.api.Money
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.entity.AnalyticsAccountGroup
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsNoShowClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTopClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitStatus.NO_SHOW
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitStatus.SCHEDULED
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class AnalyticsClientCalculationTest {

    private val november = AnalyticsPeriod.Month(2026, Month.NOVEMBER)
    private val december = AnalyticsPeriod.Month(2026, Month.DECEMBER)
    private val afterDecember = LocalDate(2027, 1, 10)
    private val anna = stubClientId(1)
    private val boris = stubClientId(2)
    private val clara = stubClientId(3)

    private fun date(month: Int, day: Int): LocalDate {
        return LocalDate(2026, month, day)
    }

    private fun totals(
        period: AnalyticsPeriod,
        vararg visits: AnalyticsVisit,
        scheduledClientIds: Set<Uuid> = emptySet(),
        today: LocalDate = afterDecember,
    ): AnalyticsClientTotals {
        return AnalyticsClientCalculation(visits.toList(), scheduledClientIds, today)
            .figures(period)
            .current
    }

    @Test
    fun `counts the clients whose first completed visit is in the period`() = runUnitTest {
        given()
        val visits = arrayOf(
            stubVisit(anna, date(12, 3)),
            stubVisit(anna, date(12, 20)),
            stubVisit(boris, date(11, 5)),
            stubVisit(boris, date(12, 4)),
        )

        whenn()
        val result = totals(december, *visits)

        then()
        assertEquals(1, result.firstVisits)
    }

    @Test
    fun `does not count a no-show as an earlier visit`() = runUnitTest {
        given()
        val visits = arrayOf(
            stubVisit(anna, date(11, 5), NO_SHOW),
            stubVisit(anna, date(12, 3)),
        )

        whenn()
        val result = totals(december, *visits)

        then()
        assertEquals(1, result.firstVisits)
        assertEquals(0, result.returningVisits)
    }

    @Test
    fun `counts completed visits with an earlier completed visit as returning`() = runUnitTest {
        given()
        val visits = arrayOf(
            stubVisit(anna, date(11, 5)),
            stubVisit(anna, date(12, 3)),
            stubVisit(anna, date(12, 17)),
            stubVisit(boris, date(12, 4)),
        )

        whenn()
        val result = totals(december, *visits)

        then()
        assertEquals(3, result.completedVisits)
        assertEquals(2, result.returningVisits)
        assertEquals(2.0 / 3, result.returningShare)
    }

    @Test
    fun `counts a return exactly 60 days after the previous visit as within 60 days`() =
        runUnitTest {
            given()
            val visits = arrayOf(
                stubVisit(anna, date(10, 2)),
                stubVisit(anna, date(12, 1)),
                stubVisit(boris, date(10, 2)),
                stubVisit(boris, date(12, 2)),
            )

            whenn()
            val result = totals(december, *visits)

            then()
            assertEquals(2, result.returningVisits)
            assertEquals(1, result.returnsWithin60Days)
        }

    @Test
    fun `takes the median of the days between visits from the lower middle`() = runUnitTest {
        given()
        val visits = arrayOf(
            stubVisit(anna, date(11, 21)),
            stubVisit(anna, date(12, 1)),
            stubVisit(boris, date(11, 1)),
            stubVisit(boris, date(12, 1)),
            stubVisit(boris, date(12, 21)),
            stubVisit(clara, date(10, 2)),
            stubVisit(clara, date(12, 1)),
        )

        whenn()
        val result = totals(december, *visits)

        then()
        assertEquals(20, result.medianDaysBetweenVisits)
    }

    @Test
    fun `has no median without a returning visit`() = runUnitTest {
        given()
        val visit = stubVisit(anna, date(12, 3))

        whenn()
        val result = totals(december, visit)

        then()
        assertEquals(null, result.medianDaysBetweenVisits)
    }

    @Test
    fun `counts a client active up to 90 days after the last completed visit`() = runUnitTest {
        given()
        val visits = arrayOf(
            stubVisit(anna, date(9, 1)),
            stubVisit(boris, date(8, 31)),
            stubVisit(clara, date(11, 30), NO_SHOW),
        )

        whenn()
        val result = totals(november, *visits)

        then()
        assertEquals(1, result.active)
    }

    @Test
    fun `counts the active clients of the current period as of today`() = runUnitTest {
        given()
        val visit = stubVisit(anna, date(9, 15))

        whenn()
        val result = totals(december, visit, today = date(12, 10))

        then()
        assertEquals(1, result.active)
    }

    @Test
    fun `loses a client the day after 90 days without a completed visit`() = runUnitTest {
        given()
        val visit = stubVisit(anna, date(9, 1))

        whenn()
        val inNovember = totals(november, visit)
        val inDecember = totals(december, visit)

        then()
        assertEquals(0, inNovember.lost)
        assertEquals(1, inDecember.lost)
    }

    @Test
    fun `does not lose a client with an appointment scheduled`() = runUnitTest {
        given()
        val visit = stubVisit(anna, date(9, 1))

        whenn()
        val result = totals(december, visit, scheduledClientIds = setOf(anna))

        then()
        assertEquals(0, result.lost)
    }

    @Test
    fun `loses a client in the period they lapsed in although they came back later`() =
        runUnitTest {
            given()
            val visits = arrayOf(
                stubVisit(anna, date(8, 15)),
                stubVisit(anna, date(12, 5)),
            )

            whenn()
            val result = totals(november, *visits, scheduledClientIds = setOf(anna))

            then()
            assertEquals(1, result.lost)
        }

    @Test
    fun `does not lose a client before their 90 days have passed`() = runUnitTest {
        given()
        val visit = stubVisit(anna, date(9, 20))

        whenn()
        val result = totals(december, visit, today = date(12, 12))

        then()
        assertEquals(0, result.lost)
    }

    @Test
    fun `wins back a client who returns more than 90 days after the previous visit`() =
        runUnitTest {
            given()
            val visits = arrayOf(
                stubVisit(anna, date(9, 1)),
                stubVisit(anna, date(12, 1)),
                stubVisit(boris, date(9, 1)),
                stubVisit(boris, date(11, 30)),
                stubVisit(boris, date(12, 20)),
            )

            whenn()
            val result = totals(december, *visits)

            then()
            assertEquals(1, result.wonBack)
        }

    @Test
    fun `divides the lost clients by the clients active at the period start`() = runUnitTest {
        given()
        val visits = arrayOf(
            stubVisit(anna, date(9, 1)),
            stubVisit(boris, date(10, 15)),
            stubVisit(clara, date(11, 30)),
            stubVisit(stubClientId(4), date(12, 2)),
        )

        whenn()
        val result = totals(december, *visits)

        then()
        assertEquals(3, result.activeAtStart)
        assertEquals(1, result.lost)
        assertEquals(1.0 / 3, result.churnRate)
    }

    @Test
    fun `lists the clients lost in the period by last visit, most recent first`() = runUnitTest {
        given()
        val calculation = AnalyticsClientCalculation(
            visits = listOf(
                stubVisit(anna, date(8, 20)),
                stubVisit(anna, date(9, 1)),
                stubVisit(boris, date(9, 15)),
                stubVisit(clara, date(9, 20)),
            ),
            scheduledClientIds = setOf(clara),
            today = afterDecember,
        )

        whenn()
        val result = calculation.lostClients(december)

        then()
        assertEquals(
            listOf(
                AnalyticsLostClient(boris, name = null, lastVisit = date(9, 15), visits = 1),
                AnalyticsLostClient(anna, name = null, lastVisit = date(9, 1), visits = 2),
            ),
            result,
        )
    }

    @Test
    fun `lists a client who came back later with the visit they lapsed after`() = runUnitTest {
        given()
        val calculation = AnalyticsClientCalculation(
            visits = listOf(
                stubVisit(anna, date(8, 15)),
                stubVisit(anna, date(12, 5)),
            ),
            scheduledClientIds = emptySet(),
            today = afterDecember,
        )

        whenn()
        val result = calculation.lostClients(november)

        then()
        assertEquals(
            listOf(AnalyticsLostClient(anna, name = null, lastVisit = date(8, 15), visits = 1)),
            result,
        )
    }

    @Test
    fun `counts no completed visits after the lapse in the listed visits`() = runUnitTest {
        given()
        val calculation = AnalyticsClientCalculation(
            visits = listOf(
                stubVisit(anna, date(8, 1)),
                stubVisit(anna, date(8, 15)),
                stubVisit(anna, date(8, 20), status = NO_SHOW),
                stubVisit(anna, date(12, 5)),
            ),
            scheduledClientIds = emptySet(),
            today = afterDecember,
        )

        whenn()
        val result = calculation.lostClients(november).single()

        then()
        assertEquals(2, result.visits)
    }

    @Test
    fun `splits the period's visits by the account flag of each visit`() = runUnitTest {
        given()
        val visits = arrayOf(
            stubVisit(anna, date(12, 1), hasAccount = false),
            stubVisit(anna, date(12, 8), hasAccount = true),
            stubVisit(anna, date(12, 15), NO_SHOW, hasAccount = true),
            stubVisit(boris, date(12, 2), hasAccount = false),
            stubVisit(boris, date(12, 9), NO_SHOW, hasAccount = false),
            stubVisit(clara, date(12, 3), SCHEDULED, hasAccount = true),
        )

        whenn()
        val result = totals(december, *visits)

        then()
        assertEquals(
            AnalyticsAccountGroup(completed = 1, noShows = 1, clients = 1),
            result.withAccount,
        )
        assertEquals(
            AnalyticsAccountGroup(completed = 2, noShows = 1, clients = 2),
            result.withoutAccount,
        )
        assertEquals(1.0 / 3, result.withoutAccount.noShowRate)
        assertEquals(1.0, result.withoutAccount.visitsPerClient)
    }

    @Test
    fun `ranks the top clients by visits, then by revenue`() = runUnitTest {
        given()
        val visits = listOf(
            stubVisit(anna, date(12, 1), finalPrice = 3000L),
            stubVisit(boris, date(12, 2), finalPrice = 4000L, hasAccount = false),
            stubVisit(boris, date(12, 9), finalPrice = 4500L, hasAccount = true),
            stubVisit(clara, date(12, 3), finalPrice = 9000L),
            stubVisit(clara, date(11, 3), finalPrice = 9000L),
            stubVisit(anna, date(12, 4), NO_SHOW),
        )

        whenn()
        val result = AnalyticsClientCalculation(visits, emptySet(), afterDecember)
            .figures(december)
            .topClients

        then()
        assertEquals(
            listOf(
                AnalyticsTopClient(boris, 2, Money(8500L, Money.SupportedCurrency.EUR), true, null),
                AnalyticsTopClient(
                    clara,
                    1,
                    Money(9000L, Money.SupportedCurrency.EUR),
                    false,
                    null,
                ),
                AnalyticsTopClient(anna, 1, Money(3000L, Money.SupportedCurrency.EUR), false, null),
            ),
            result,
        )
    }

    @Test
    fun `lists clients with two or more no-shows in their whole history`() = runUnitTest {
        given()
        val visits = listOf(
            stubVisit(anna, date(3, 1), NO_SHOW),
            stubVisit(anna, date(12, 3), NO_SHOW),
            stubVisit(boris, date(10, 1), NO_SHOW),
            stubVisit(boris, date(11, 1), NO_SHOW),
            stubVisit(boris, date(11, 20), NO_SHOW),
            stubVisit(clara, date(12, 5), NO_SHOW),
        )

        whenn()
        val result = AnalyticsClientCalculation(visits, emptySet(), afterDecember)
            .figures(december)
            .repeatedNoShows

        then()
        assertEquals(
            listOf(
                AnalyticsNoShowClient(boris, 3, date(11, 20), null),
                AnalyticsNoShowClient(anna, 2, date(12, 3), null),
            ),
            result,
        )
    }

    @Test
    fun `adds up the previous period from the same visits`() = runUnitTest {
        given()
        val visits = listOf(
            stubVisit(anna, date(11, 3)),
            stubVisit(boris, date(11, 4)),
            stubVisit(anna, date(12, 3)),
        )

        whenn()
        val result = AnalyticsClientCalculation(visits, emptySet(), afterDecember)
            .figures(december)
            .previous

        then()
        assertEquals(2, result.firstVisits)
        assertEquals(2, result.completedVisits)
    }

    @Test
    fun `counts zero of everything without visits`() = runUnitTest {
        given()
        val empty = AnalyticsAccountGroup(completed = 0, noShows = 0, clients = 0)

        whenn()
        val result = totals(december)

        then()
        assertEquals(
            AnalyticsClientTotals(
                firstVisits = 0,
                active = 0,
                activeAtStart = 0,
                lost = 0,
                wonBack = 0,
                completedVisits = 0,
                returningVisits = 0,
                returnsWithin60Days = 0,
                medianDaysBetweenVisits = null,
                withAccount = empty,
                withoutAccount = empty,
            ),
            result,
        )
    }
}
