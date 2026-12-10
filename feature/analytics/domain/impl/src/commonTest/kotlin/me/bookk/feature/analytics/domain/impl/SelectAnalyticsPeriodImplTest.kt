package me.bookk.feature.analytics.domain.impl

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class SelectAnalyticsPeriodImplTest {

    private val businessId = Uuid.random()

    private class Fixture {
        val dataSource = FakeAnalyticsPeriodDataSource()
        val sut = SelectAnalyticsPeriodImpl(dataSource)
    }

    @Test
    fun `saves the chosen period for the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val week = AnalyticsPeriod.Week(LocalDate(2026, 12, 7))

        whenn()
        fixture.sut(businessId, week)

        then()
        assertEquals(week, fixture.dataSource.periodOf(businessId))
    }

    @Test
    fun `replaces the period chosen before`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.savePeriod(businessId, AnalyticsPeriod.Month(2026, Month.NOVEMBER))
        val custom = AnalyticsPeriod.Custom(LocalDate(2026, 11, 1), LocalDate(2026, 12, 15))

        whenn()
        fixture.sut(businessId, custom)

        then()
        assertEquals(custom, fixture.dataSource.periodOf(businessId))
    }

    @Test
    fun `leaves the period of other businesses alone`() = runUnitTest {
        given()
        val fixture = Fixture()
        val otherBusinessId = Uuid.random()
        val otherPeriod = AnalyticsPeriod.Month(2026, Month.OCTOBER)
        fixture.dataSource.savePeriod(otherBusinessId, otherPeriod)

        whenn()
        fixture.sut(businessId, AnalyticsPeriod.Week(LocalDate(2026, 12, 7)))

        then()
        assertEquals(otherPeriod, fixture.dataSource.periodOf(otherBusinessId))
    }
}
