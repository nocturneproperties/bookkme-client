package me.bookk.feature.analytics.data.datasource

import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class InMemoryAnalyticsPeriodDataSourceTest {

    private val businessId = Uuid.random()

    private class Fixture {
        val sut = InMemoryAnalyticsPeriodDataSource()
    }

    @Test
    fun `has no period before one is chosen`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val period = fixture.sut.observePeriod(businessId).first()

        then()
        assertNull(period)
    }

    @Test
    fun `keeps the chosen period per business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val week = AnalyticsPeriod.Week(LocalDate(2026, 12, 7))
        fixture.sut.savePeriod(Uuid.random(), AnalyticsPeriod.Month(2026, Month.MAY))

        whenn()
        fixture.sut.savePeriod(businessId, week)

        then()
        assertEquals(week, fixture.sut.observePeriod(businessId).first())
    }

    @Test
    fun `forgets every period on logout`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.savePeriod(businessId, AnalyticsPeriod.Week(LocalDate(2026, 12, 7)))

        whenn()
        fixture.sut.doOnLogOut()

        then()
        assertNull(fixture.sut.observePeriod(businessId).first())
    }
}
