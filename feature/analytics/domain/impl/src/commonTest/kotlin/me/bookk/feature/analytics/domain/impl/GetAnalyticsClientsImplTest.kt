package me.bookk.feature.analytics.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.GetAnalyticsClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsVisits
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisits
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class GetAnalyticsClientsImplTest {

    private val now = Instant.parse("2026-12-19T23:30:00Z")
    private val december = AnalyticsPeriod.Month(2026, Month.DECEMBER)
    private val anna = stubClientId(1)
    private val boris = stubClientId(2)
    private val otherEmployeeId = Uuid.parse("00000000-0000-0000-0000-0000000000e2")

    private inner class Fixture {
        val visits = MutableStateFlow(AnalyticsVisits(emptyList(), emptySet(), isSynced = true))
        val settings = MutableStateFlow<AppointmentSettings?>(
            AppointmentSettings.stub(stubBusinessId).copy(timeZone = TimeZone.UTC),
        )
        val getAnalyticsVisits = mock<GetAnalyticsVisits> {
            every { flow(stubBusinessId) } returns visits
        }
        val getAppointmentSettings = mock<GetAppointmentSettings> {
            every { flow(stubBusinessId) } returns settings
        }
        val clock = object : Clock {
            override fun now(): Instant {
                return this@GetAnalyticsClientsImplTest.now
            }
        }
        val sut = GetAnalyticsClientsImpl(getAnalyticsVisits, getAppointmentSettings, clock)

        suspend fun figures(
            scope: AnalyticsScope = AnalyticsScope.Business,
        ): AnalyticsClientFigures {
            return sut.flow(stubBusinessId, december, scope).first().figures
        }
    }

    private fun date(month: Int, day: Int): LocalDate {
        return LocalDate(2026, month, day)
    }

    @Test
    fun `computes the period's client figures from the stored visits`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.visits.value = AnalyticsVisits(
            listOf(stubVisit(anna, date(12, 3)), stubVisit(boris, date(11, 3))),
            emptySet(),
            isSynced = true,
        )

        whenn()
        val result = fixture.sut.flow(stubBusinessId, december, AnalyticsScope.Business).first()

        then()
        assertTrue(result.isSynced)
        assertEquals(december, result.figures.period)
        assertEquals(1, result.figures.current.firstVisits)
        assertEquals(1, result.figures.previous.firstVisits)
    }

    @Test
    fun `emits zero figures as not synced before the first download`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.visits.value = AnalyticsVisits(emptyList(), emptySet(), isSynced = false)

        whenn()
        val result = fixture.sut.flow(stubBusinessId, december, AnalyticsScope.Business).first()

        then()
        assertFalse(result.isSynced)
        assertEquals(0, result.figures.current.completedVisits)
    }

    @Test
    fun `counts only one employee's visits for the employee scope`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.visits.value = AnalyticsVisits(
            listOf(
                stubVisit(anna, date(11, 3), employeeId = otherEmployeeId),
                stubVisit(anna, date(12, 3)),
                stubVisit(boris, date(12, 4), employeeId = otherEmployeeId),
            ),
            emptySet(),
            isSynced = true,
        )

        whenn()
        val result = fixture.figures(AnalyticsScope.Employee(stubEmployeeId))

        then()
        assertEquals(1, result.current.completedVisits)
        assertEquals(1, result.current.firstVisits)
        assertEquals(0, result.current.returningVisits)
    }

    @Test
    fun `takes today in the business time zone`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.visits.value = AnalyticsVisits(
            listOf(stubVisit(anna, date(9, 20))),
            emptySet(),
            isSynced = true,
        )
        fixture.settings.value = fixture.settings.value?.copy(timeZone = TimeZone.of("Europe/Kyiv"))

        whenn()
        val result = fixture.figures()

        then()
        assertEquals(1, result.current.lost)
    }

    @Test
    fun `refreshes the visits`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsVisits.refresh(any(), any()) } returns Unit

        whenn()
        fixture.sut.refresh(stubBusinessId, force = true)

        then()
        verifySuspend { fixture.getAnalyticsVisits.refresh(stubBusinessId, true) }
    }

    @Test
    fun `fails with access denied when the visits are denied`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.getAnalyticsVisits.refresh(any(), any())
        } throws GetAnalyticsVisits.Error.AccessDenied()

        whenn()
        val result = runCatching { fixture.sut.refresh(stubBusinessId, force = false) }

        then()
        assertFailsWith<GetAnalyticsClients.Error.AccessDenied> { result.getOrThrow() }
    }
}
