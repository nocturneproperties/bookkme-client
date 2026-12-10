package me.bookk.feature.analytics.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ObserveAnalyticsPeriodImplTest {

    private val businessId = Uuid.random()

    private class Fixture(
        now: Instant,
    ) {
        val dataSource = FakeAnalyticsPeriodDataSource()
        val getAppointmentSettings = mock<GetAppointmentSettings>()
        val clock = object : Clock {
            override fun now(): Instant {
                return now
            }
        }
        val sut = ObserveAnalyticsPeriodImpl(dataSource, getAppointmentSettings, clock)
    }

    private fun Fixture.businessIn(timeZone: String?) {
        val settings = timeZone?.let {
            AppointmentSettings.stub(businessId).copy(timeZone = TimeZone.of(it))
        }
        every { getAppointmentSettings.flow(businessId) } returns flowOf(settings)
    }

    @Test
    fun `shows the current month of the business when no period was chosen`() = runUnitTest {
        given()
        val fixture = Fixture(Instant.parse("2026-11-30T23:30:00Z"))
        fixture.businessIn("Europe/Kyiv")

        whenn()
        val selection = fixture.sut.flow(businessId).first()

        then()
        assertEquals(
            AnalyticsPeriodSelection(
                period = AnalyticsPeriod.Month(2026, Month.DECEMBER),
                today = LocalDate(2026, 12, 1),
            ),
            selection,
        )
    }

    @Test
    fun `takes today from the time zone of the business`() = runUnitTest {
        given()
        val fixture = Fixture(Instant.parse("2026-12-10T03:00:00Z"))
        fixture.businessIn("America/New_York")

        whenn()
        val selection = fixture.sut.flow(businessId).first()

        then()
        assertEquals(LocalDate(2026, 12, 9), selection.today)
    }

    @Test
    fun `shows the chosen period`() = runUnitTest {
        given()
        val fixture = Fixture(Instant.parse("2026-12-10T12:00:00Z"))
        fixture.businessIn("Europe/Warsaw")
        val week = AnalyticsPeriod.Week(LocalDate(2026, 11, 30))
        fixture.dataSource.savePeriod(businessId, week)

        whenn()
        val selection = fixture.sut.flow(businessId).first()

        then()
        assertEquals(AnalyticsPeriodSelection(week, LocalDate(2026, 12, 10)), selection)
    }

    @Test
    fun `ignores the period chosen for another business`() = runUnitTest {
        given()
        val fixture = Fixture(Instant.parse("2026-12-10T12:00:00Z"))
        fixture.businessIn("Europe/Warsaw")
        fixture.dataSource.savePeriod(Uuid.random(), AnalyticsPeriod.Month(2026, Month.MAY))

        whenn()
        val selection = fixture.sut.flow(businessId).first()

        then()
        assertEquals(AnalyticsPeriod.Month(2026, Month.DECEMBER), selection.period)
    }

    @Test
    fun `shows the current month when the business settings are not cached yet`() = runUnitTest {
        given()
        val fixture = Fixture(Instant.parse("2026-12-15T12:00:00Z"))
        fixture.businessIn(null)

        whenn()
        val selection = fixture.sut.flow(businessId).first()

        then()
        assertEquals(AnalyticsPeriod.Month(2026, Month.DECEMBER), selection.period)
    }
}
