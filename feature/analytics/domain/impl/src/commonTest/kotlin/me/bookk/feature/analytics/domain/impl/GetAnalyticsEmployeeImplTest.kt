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
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.GetAnalyticsClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsEmployee
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsAccountGroup
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsEmployeeOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.domain.api.entity.AnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class GetAnalyticsEmployeeImplTest {

    private val today = LocalDate(2026, 12, 10)
    private val december = AnalyticsPeriod.Month(2026, Month.DECEMBER)
    private val november = AnalyticsPeriod.Month(2026, Month.NOVEMBER)
    private val employeeId = Uuid.parse("00000000-0000-0000-0000-0000000000e1")
    private val employeeScope = AnalyticsScope.Employee(employeeId)

    private inner class Fixture {
        val selection = MutableStateFlow(AnalyticsPeriodSelection(december, today))
        val report = MutableStateFlow(stubReport())
        val team = MutableStateFlow(AnalyticsTeamReport(isSynced = true, team = null))
        val clients = MutableStateFlow(stubClientReport())
        val observeAnalyticsPeriod = mock<ObserveAnalyticsPeriod> {
            every { flow(stubBusinessId) } returns selection
        }
        val getAnalyticsReport = mock<GetAnalyticsReport> {
            every { flow(stubBusinessId, any(), employeeScope) } returns report
            everySuspend { refresh(any(), any(), any()) } returns Unit
        }
        val getAnalyticsTeam = mock<GetAnalyticsTeam> {
            every { flow(stubBusinessId, any()) } returns team
        }
        val getAnalyticsClients = mock<GetAnalyticsClients> {
            every { flow(stubBusinessId, any(), employeeScope) } returns clients
            everySuspend { refresh(any(), any()) } returns Unit
        }
        val sut = GetAnalyticsEmployeeImpl(
            observeAnalyticsPeriod,
            getAnalyticsReport,
            getAnalyticsTeam,
            getAnalyticsClients,
        )
    }

    private fun stubReport(isSynced: Boolean = true): AnalyticsReport {
        return AnalyticsReport(isSynced = isSynced, figures = null, isRefreshable = true)
    }

    private fun stubClientReport(
        isSynced: Boolean = true,
        firstVisits: Int = 0,
    ): AnalyticsClientReport {
        return AnalyticsClientReport(
            isSynced = isSynced,
            figures = AnalyticsClientFigures(
                period = december,
                current = stubClientTotals(firstVisits),
                previous = stubClientTotals(0),
                topClients = emptyList(),
                repeatedNoShows = emptyList(),
            ),
        )
    }

    private fun stubClientTotals(firstVisits: Int): AnalyticsClientTotals {
        val noGroup = AnalyticsAccountGroup(completed = 0, noShows = 0, clients = 0)
        return AnalyticsClientTotals(
            firstVisits = firstVisits,
            active = 0,
            activeAtStart = 0,
            lost = 0,
            wonBack = 0,
            completedVisits = 0,
            returningVisits = 0,
            returnsWithin60Days = 0,
            medianDaysBetweenVisits = null,
            withAccount = noGroup,
            withoutAccount = noGroup,
        )
    }

    @Test
    fun `emits the employee's report of the selected period`() = runUnitTest {
        given()
        val fixture = Fixture()
        val report = stubReport()
        every { fixture.getAnalyticsReport.flow(stubBusinessId, december, employeeScope) } returns
            MutableStateFlow(report)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId, employeeId).first()

        then()
        assertEquals(report, overview.report)
    }

    @Test
    fun `emits the whole team of the selected period`() = runUnitTest {
        given()
        val fixture = Fixture()
        val team = AnalyticsTeamReport(isSynced = false, team = null)
        every { fixture.getAnalyticsTeam.flow(stubBusinessId, december) } returns
            MutableStateFlow(team)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId, employeeId).first()

        then()
        assertEquals(team, overview.team)
    }

    @Test
    fun `emits the employee's client figures`() = runUnitTest {
        given()
        val fixture = Fixture()
        val clients = stubClientReport(firstVisits = 4)
        every { fixture.getAnalyticsClients.flow(stubBusinessId, december, employeeScope) } returns
            MutableStateFlow(clients)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId, employeeId).first()

        then()
        assertEquals(clients.figures, overview.clients.figures)
    }

    @Test
    fun `counts the employee's first visits as new clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value = stubClientReport(firstVisits = 2)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId, employeeId).first()

        then()
        assertEquals(2, overview.clients.newClients)
    }

    @Test
    fun `leaves the clients unsynced while the visits are not synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value = stubClientReport(isSynced = false)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId, employeeId).first()

        then()
        assertFalse(overview.clients.isSynced)
    }

    @Test
    fun `is synced when the report, the team and the clients are synced`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val overview = fixture.sut.flow(stubBusinessId, employeeId).first()

        then()
        assertTrue(overview.isSynced)
    }

    @Test
    fun `follows a newly selected period`() = runUnitTest {
        given()
        val fixture = Fixture()
        val novemberReport = stubReport(isSynced = false)
        every { fixture.getAnalyticsReport.flow(stubBusinessId, november, employeeScope) } returns
            MutableStateFlow(novemberReport)

        val overviews = mutableListOf<AnalyticsEmployeeOverview>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            fixture.sut.flow(stubBusinessId, employeeId).toList(overviews)
        }

        whenn()
        fixture.selection.value = AnalyticsPeriodSelection(november, today)

        then()
        assertEquals(novemberReport, overviews.last().report)
    }

    @Test
    fun `refreshes the report and the visits`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(stubBusinessId, november, force = true)

        then()
        verifySuspend { fixture.getAnalyticsReport.refresh(stubBusinessId, november, true) }
        verifySuspend { fixture.getAnalyticsClients.refresh(stubBusinessId, true) }
    }

    @Test
    fun `refreshes the report and then fails when the visits refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsClients.refresh(any(), any()) } throws TestError()

        whenn()
        val error = runCatching { fixture.sut.refresh(stubBusinessId, november, force = false) }
            .exceptionOrNull()

        then()
        assertNotNull(error as? TestError)
        verifySuspend { fixture.getAnalyticsReport.refresh(stubBusinessId, november, false) }
    }

    @Test
    fun `maps a denied report to access denied`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsReport.refresh(any(), any(), any()) } throws
            GetAnalyticsReport.Error.AccessDenied()

        whenn()
        val refresh = suspend { fixture.sut.refresh(stubBusinessId, november, force = false) }

        then()
        assertFailsWith<GetAnalyticsEmployee.Error.AccessDenied> { refresh() }
    }

    @Test
    fun `maps denied visits to access denied`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsClients.refresh(any(), any()) } throws
            GetAnalyticsClients.Error.AccessDenied()

        whenn()
        val refresh = suspend { fixture.sut.refresh(stubBusinessId, november, force = false) }

        then()
        assertFailsWith<GetAnalyticsEmployee.Error.AccessDenied> { refresh() }
    }

    private class TestError : Exception()
}
