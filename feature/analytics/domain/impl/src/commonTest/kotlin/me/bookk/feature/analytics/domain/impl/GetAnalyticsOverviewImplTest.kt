package me.bookk.feature.analytics.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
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
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.GetAnalyticsClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsOverview
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.GetAnalyticsViewer
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsAccountGroup
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.domain.api.entity.AnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsViewer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class GetAnalyticsOverviewImplTest {

    private val today = LocalDate(2026, 12, 10)
    private val december = AnalyticsPeriod.Month(2026, Month.DECEMBER)
    private val november = AnalyticsPeriod.Month(2026, Month.NOVEMBER)
    private val employeeId = Uuid.parse("00000000-0000-0000-0000-0000000000e1")
    private val owner = AnalyticsViewer(AnalyticsScope.Business, isOwner = true)
    private val employee = AnalyticsViewer(AnalyticsScope.Employee(employeeId), isOwner = false)

    private inner class Fixture {
        val selection = MutableStateFlow(AnalyticsPeriodSelection(december, today))
        val report = MutableStateFlow(stubReport())
        val team = MutableStateFlow(AnalyticsTeamReport(isSynced = true, team = null))
        val clients = MutableStateFlow(stubClientReport())
        val counts = MutableStateFlow<AnalyticsClientCounts?>(stubCounts())
        val observeAnalyticsPeriod = mock<ObserveAnalyticsPeriod> {
            every { flow(stubBusinessId) } returns selection
        }
        val getAnalyticsViewer = mock<GetAnalyticsViewer> {
            everySuspend { invoke(stubBusinessId) } returns owner
        }
        val getAnalyticsReport = mock<GetAnalyticsReport> {
            every { flow(stubBusinessId, any(), any()) } returns report
            everySuspend { refresh(any(), any(), any()) } returns Unit
        }
        val getAnalyticsTeam = mock<GetAnalyticsTeam> {
            every { flow(stubBusinessId, any()) } returns team
        }
        val getAnalyticsClients = mock<GetAnalyticsClients> {
            every { flow(stubBusinessId, any(), any()) } returns clients
            everySuspend { refresh(any(), any()) } returns Unit
        }
        val getAnalyticsClientCounts = mock<GetAnalyticsClientCounts> {
            every { flow(stubBusinessId, any()) } returns counts
            everySuspend { refresh(any(), any(), any()) } returns Unit
        }
        val sut = GetAnalyticsOverviewImpl(
            observeAnalyticsPeriod,
            getAnalyticsViewer,
            getAnalyticsReport,
            getAnalyticsTeam,
            getAnalyticsClients,
            getAnalyticsClientCounts,
        )

        fun viewAs(viewer: AnalyticsViewer) {
            everySuspend { getAnalyticsViewer(stubBusinessId) } returns viewer
        }
    }

    private fun stubReport(isSynced: Boolean = true): AnalyticsReport {
        return AnalyticsReport(isSynced = isSynced, figures = null, isRefreshable = true)
    }

    private fun stubCounts(newOnline: Int = 0, newByTeam: Int = 0): AnalyticsClientCounts {
        return AnalyticsClientCounts(
            newOnline = newOnline,
            newByTeam = newByTeam,
            withAccount = 0,
            withoutAccount = 0,
        )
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
    fun `emits the business report of the selected period to the owner`() = runUnitTest {
        given()
        val fixture = Fixture()
        val report = stubReport()
        every {
            fixture.getAnalyticsReport.flow(stubBusinessId, december, AnalyticsScope.Business)
        } returns
            MutableStateFlow(report)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId).first()

        then()
        assertEquals(report, overview.report)
    }

    @Test
    fun `emits an employee their own report`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.viewAs(employee)
        val report = stubReport()
        every {
            fixture.getAnalyticsReport.flow(
                stubBusinessId,
                december,
                AnalyticsScope.Employee(employeeId),
            )
        } returns MutableStateFlow(report)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId).first()

        then()
        assertEquals(report, overview.report)
    }

    @Test
    fun `emits the team to the owner`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val overview = fixture.sut.flow(stubBusinessId).first()

        then()
        assertEquals(fixture.team.value, overview.team)
    }

    @Test
    fun `emits no team to an employee`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.viewAs(employee)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId).first()

        then()
        assertNull(overview.team)
    }

    @Test
    fun `emits the client figures of the viewer's scope`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.viewAs(employee)
        val clients = stubClientReport(firstVisits = 4)
        every {
            fixture.getAnalyticsClients.flow(
                stubBusinessId,
                december,
                AnalyticsScope.Employee(employeeId),
            )
        } returns MutableStateFlow(clients)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId).first()

        then()
        assertEquals(clients.figures, overview.clients.figures)
    }

    @Test
    fun `counts the owner's new clients added online and by the team`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.counts.value = stubCounts(newOnline = 3, newByTeam = 4)
        fixture.clients.value = stubClientReport(firstVisits = 9)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId).first()

        then()
        assertEquals(7, overview.clients.newClients)
    }

    @Test
    fun `counts an employee's first visits as new clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.viewAs(employee)
        fixture.counts.value = stubCounts(newOnline = 3, newByTeam = 4)
        fixture.clients.value = stubClientReport(firstVisits = 2)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId).first()

        then()
        assertEquals(2, overview.clients.newClients)
    }

    @Test
    fun `leaves the clients unsynced while the owner's client counts were never fetched`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.counts.value = null

            whenn()
            val overview = fixture.sut.flow(stubBusinessId).first()

            then()
            assertFalse(overview.clients.isSynced)
            assertEquals(0, overview.clients.newClients)
        }

    @Test
    fun `leaves the clients unsynced while the visits are not synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value = stubClientReport(isSynced = false)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId).first()

        then()
        assertFalse(overview.clients.isSynced)
    }

    @Test
    fun `is synced when the report, the team and the clients are synced`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val overview = fixture.sut.flow(stubBusinessId).first()

        then()
        assertTrue(overview.isSynced)
    }

    @Test
    fun `is not synced while the team is not synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.team.value = AnalyticsTeamReport(isSynced = false, team = null)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId).first()

        then()
        assertFalse(overview.isSynced)
    }

    @Test
    fun `is not synced while the report is not synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value = stubReport(isSynced = false)

        whenn()
        val overview = fixture.sut.flow(stubBusinessId).first()

        then()
        assertFalse(overview.isSynced)
    }

    @Test
    fun `follows a newly selected period`() = runUnitTest {
        given()
        val fixture = Fixture()
        val novemberReport = stubReport(isSynced = false)
        every { fixture.getAnalyticsReport.flow(stubBusinessId, november, any()) } returns
            MutableStateFlow(novemberReport)

        val overviews = mutableListOf<AnalyticsOverview>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            fixture.sut.flow(stubBusinessId).toList(overviews)
        }

        whenn()
        fixture.selection.value = AnalyticsPeriodSelection(november, today)

        then()
        assertEquals(novemberReport, overviews.last().report)
    }

    @Test
    fun `refreshes the report, the visits and the client counts for the owner`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(stubBusinessId, november, force = true)

        then()
        verifySuspend { fixture.getAnalyticsReport.refresh(stubBusinessId, november, true) }
        verifySuspend { fixture.getAnalyticsClients.refresh(stubBusinessId, true) }
        verifySuspend { fixture.getAnalyticsClientCounts.refresh(stubBusinessId, november, true) }
    }

    @Test
    fun `does not refresh the client counts for an employee`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.viewAs(employee)

        whenn()
        fixture.sut.refresh(stubBusinessId, november, force = false)

        then()
        verifySuspend(VerifyMode.not) {
            fixture.getAnalyticsClientCounts.refresh(any(), any(), any())
        }
    }

    @Test
    fun `refreshes the rest and then fails when one refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsClients.refresh(any(), any()) } throws TestError()

        whenn()
        val error = runCatching { fixture.sut.refresh(stubBusinessId, november, force = false) }
            .exceptionOrNull()

        then()
        assertNotNull(error as? TestError)
        verifySuspend { fixture.getAnalyticsReport.refresh(stubBusinessId, november, false) }
        verifySuspend { fixture.getAnalyticsClientCounts.refresh(stubBusinessId, november, false) }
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
        assertFailsWith<GetAnalyticsOverview.Error.AccessDenied> { refresh() }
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
        assertFailsWith<GetAnalyticsOverview.Error.AccessDenied> { refresh() }
    }

    @Test
    fun `maps denied client counts to access denied`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsClientCounts.refresh(any(), any(), any()) } throws
            GetAnalyticsClientCounts.Error.AccessDenied()

        whenn()
        val refresh = suspend { fixture.sut.refresh(stubBusinessId, november, force = false) }

        then()
        assertFailsWith<GetAnalyticsOverview.Error.AccessDenied> { refresh() }
    }

    private class TestError : Exception()
}
