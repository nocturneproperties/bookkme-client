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
import library.money.api.Money
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.GetAnalyticsClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.GetAnalyticsViewer
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsAccountGroup
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsQuery
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsNoShowClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.domain.api.entity.AnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTopClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsViewer
import me.bookk.feature.clients.domain.api.ObserveCachedClients
import me.bookk.feature.clients.domain.api.entity.Client
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class GetAnalyticsClientDetailsImplTest {

    private val today = LocalDate(2026, 12, 10)
    private val december = AnalyticsPeriod.Month(2026, Month.DECEMBER)
    private val november = AnalyticsPeriod.Month(2026, Month.NOVEMBER)
    private val october = AnalyticsPeriod.Month(2026, Month.OCTOBER)
    private val employeeScope = AnalyticsScope.Employee(stubEmployeeId)
    private val owner = AnalyticsViewer(AnalyticsScope.Business, isOwner = true)
    private val employee = AnalyticsViewer(employeeScope, isOwner = false)

    private inner class Fixture {
        val selection = MutableStateFlow(AnalyticsPeriodSelection(december, today))
        val report = MutableStateFlow(stubReport())
        val clients = MutableStateFlow(stubClientReport())
        val counts = MutableStateFlow<AnalyticsClientCounts?>(stubCounts())
        val previousCounts = MutableStateFlow<AnalyticsClientCounts?>(stubCounts())
        val lostClients = MutableStateFlow(emptyList<AnalyticsLostClient>())
        val names = FakeAnalyticsClientNameDataSource()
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
        val getAnalyticsClients = mock<GetAnalyticsClients> {
            every { flow(stubBusinessId, any(), any()) } returns clients
            everySuspend { refresh(any(), any()) } returns Unit
        }
        val getAnalyticsClientCounts = mock<GetAnalyticsClientCounts> {
            every { flow(stubBusinessId, december) } returns counts
            every { flow(stubBusinessId, november) } returns previousCounts
            every { flow(stubBusinessId, october) } returns MutableStateFlow(null)
            everySuspend { refresh(any(), any(), any()) } returns Unit
        }
        val getAnalyticsLostClients = mock<GetAnalyticsLostClients> {
            every { flow(any()) } returns lostClients
            everySuspend { refresh(any()) } returns Unit
        }
        val observeCachedClients = mock<ObserveCachedClients> {
            every { invoke(stubBusinessId) } returns MutableStateFlow(emptyList<Client>())
        }
        val sut = GetAnalyticsClientDetailsImpl(
            observeAnalyticsPeriod,
            getAnalyticsViewer,
            getAnalyticsReport,
            getAnalyticsClients,
            getAnalyticsClientCounts,
            getAnalyticsLostClients,
            AnalyticsClientNames(observeCachedClients, names),
        )

        fun viewAs(viewer: AnalyticsViewer) {
            everySuspend { getAnalyticsViewer(stubBusinessId) } returns viewer
        }

        suspend fun details(employeeId: Uuid? = null): AnalyticsClientDetails {
            return sut.flow(stubBusinessId, employeeId).first()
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
        previousFirstVisits: Int = 0,
        topClients: List<AnalyticsTopClient> = emptyList(),
        repeatedNoShows: List<AnalyticsNoShowClient> = emptyList(),
    ): AnalyticsClientReport {
        return AnalyticsClientReport(
            isSynced = isSynced,
            figures = AnalyticsClientFigures(
                period = december,
                current = stubClientTotals(firstVisits),
                previous = stubClientTotals(previousFirstVisits),
                topClients = topClients,
                repeatedNoShows = repeatedNoShows,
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

    private fun stubTopClient(number: Int): AnalyticsTopClient {
        return AnalyticsTopClient(
            clientId = stubClientId(number),
            visits = 10 - number,
            revenue = Money(1000L, Money.SupportedCurrency.UAH),
            hasAccount = false,
            name = null,
        )
    }

    private fun stubNoShowClient(number: Int): AnalyticsNoShowClient {
        return AnalyticsNoShowClient(
            clientId = stubClientId(number),
            noShows = 2,
            lastNoShow = today,
            name = null,
        )
    }

    private fun stubLostClient(number: Int): AnalyticsLostClient {
        return AnalyticsLostClient(stubClientId(number), name = null, lastVisit = today, visits = 1)
    }

    private fun named(name: String): AnalyticsClientName.Named {
        return AnalyticsClientName.Named(name, "")
    }

    @Test
    fun `emits the owner the business figures of the selected period`() = runUnitTest {
        given()
        val fixture = Fixture()
        val report = stubReport()
        val clients = stubClientReport(firstVisits = 4)
        every {
            fixture.getAnalyticsReport.flow(stubBusinessId, december, AnalyticsScope.Business)
        } returns MutableStateFlow(report)
        every {
            fixture.getAnalyticsClients.flow(stubBusinessId, december, AnalyticsScope.Business)
        } returns MutableStateFlow(clients)

        whenn()
        val details = fixture.details()

        then()
        assertEquals(report, details.report)
        assertEquals(clients.figures, details.figures)
    }

    @Test
    fun `emits an employee their own figures`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.viewAs(employee)
        val report = stubReport()
        val clients = stubClientReport(firstVisits = 4)
        every { fixture.getAnalyticsReport.flow(stubBusinessId, december, employeeScope) } returns
            MutableStateFlow(report)
        every { fixture.getAnalyticsClients.flow(stubBusinessId, december, employeeScope) } returns
            MutableStateFlow(clients)

        whenn()
        val details = fixture.details()

        then()
        assertEquals(report, details.report)
        assertEquals(clients.figures, details.figures)
    }

    @Test
    fun `emits the owner the figures of the employee they opened`() = runUnitTest {
        given()
        val fixture = Fixture()
        val report = stubReport()
        val clients = stubClientReport(firstVisits = 4)
        every { fixture.getAnalyticsReport.flow(stubBusinessId, december, employeeScope) } returns
            MutableStateFlow(report)
        every { fixture.getAnalyticsClients.flow(stubBusinessId, december, employeeScope) } returns
            MutableStateFlow(clients)

        whenn()
        val details = fixture.details(stubEmployeeId)

        then()
        assertEquals(report, details.report)
        assertEquals(clients.figures, details.figures)
    }

    @Test
    fun `counts the business's new clients of both periods from the client counts`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.counts.value = stubCounts(newOnline = 3, newByTeam = 4)
        fixture.previousCounts.value = stubCounts(newOnline = 1, newByTeam = 1)
        fixture.clients.value = stubClientReport(firstVisits = 9, previousFirstVisits = 8)

        whenn()
        val details = fixture.details()

        then()
        assertEquals(7, details.newClients)
        assertEquals(2, details.previousNewClients)
    }

    @Test
    fun `counts first visits of both periods as an employee's new clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.counts.value = stubCounts(newOnline = 3, newByTeam = 4)
        fixture.clients.value = stubClientReport(firstVisits = 2, previousFirstVisits = 5)

        whenn()
        val details = fixture.details(stubEmployeeId)

        then()
        assertEquals(2, details.newClients)
        assertEquals(5, details.previousNewClients)
    }

    @Test
    fun `gives the business counts of the period to the business scope`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.counts.value = stubCounts(newOnline = 3, newByTeam = 4)

        whenn()
        val details = fixture.details()

        then()
        assertEquals(stubCounts(newOnline = 3, newByTeam = 4), details.businessCounts)
    }

    @Test
    fun `gives no business counts to an employee scope`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val details = fixture.details(stubEmployeeId)

        then()
        assertNull(details.businessCounts)
    }

    @Test
    fun `is synced when the report, the visits and the counts of both periods are synced`() =
        runUnitTest {
            given()
            val fixture = Fixture()

            whenn()
            val details = fixture.details()

            then()
            assertTrue(details.isSynced)
        }

    @Test
    fun `is not synced while the previous period's counts were never fetched`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.previousCounts.value = null

        whenn()
        val details = fixture.details()

        then()
        assertFalse(details.isSynced)
        assertEquals(0, details.previousNewClients)
    }

    @Test
    fun `is not synced while the period's counts were never fetched`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.counts.value = null

        whenn()
        val details = fixture.details()

        then()
        assertFalse(details.isSynced)
        assertEquals(stubCounts(), details.businessCounts)
    }

    @Test
    fun `is synced for an employee scope without client counts`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.counts.value = null
        fixture.previousCounts.value = null

        whenn()
        val details = fixture.details(stubEmployeeId)

        then()
        assertTrue(details.isSynced)
    }

    @Test
    fun `is not synced while the visits are not synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value = stubClientReport(isSynced = false)

        whenn()
        val details = fixture.details()

        then()
        assertFalse(details.isSynced)
    }

    @Test
    fun `is not synced while the report is not synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value = stubReport(isSynced = false)

        whenn()
        val details = fixture.details()

        then()
        assertFalse(details.isSynced)
    }

    @Test
    fun `names the first three top clients and leaves removed clients out`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value = stubClientReport(topClients = (1..5).map { stubTopClient(it) })
        fixture.names.store(
            mapOf(
                stubClientId(1) to named("Anna"),
                stubClientId(2) to AnalyticsClientName.Removed,
                stubClientId(4) to named("Dana"),
            ),
        )

        whenn()
        val details = fixture.details()

        then()
        assertEquals(
            listOf(
                stubTopClient(1).copy(name = "Anna"),
                stubTopClient(3),
                stubTopClient(4).copy(name = "Dana"),
            ),
            details.topClients,
        )
    }

    @Test
    fun `names the first three repeated no-shows and leaves removed clients out`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value =
            stubClientReport(repeatedNoShows = (1..5).map { stubNoShowClient(it) })
        fixture.names.store(
            mapOf(
                stubClientId(1) to AnalyticsClientName.Removed,
                stubClientId(3) to named("Clara"),
            ),
        )

        whenn()
        val details = fixture.details()

        then()
        assertEquals(
            listOf(
                stubNoShowClient(2),
                stubNoShowClient(3).copy(name = "Clara"),
                stubNoShowClient(4),
            ),
            details.repeatedNoShows,
        )
    }

    @Test
    fun `previews the first three lost clients of the scope`() = runUnitTest {
        given()
        val fixture = Fixture()
        val query = AnalyticsClientsQuery(stubBusinessId, december, employeeScope)
        every { fixture.getAnalyticsLostClients.flow(query) } returns
            MutableStateFlow((1..5).map { stubLostClient(it) })

        whenn()
        val details = fixture.details(stubEmployeeId)

        then()
        assertEquals((1..3).map { stubLostClient(it) }, details.lostClients)
    }

    @Test
    fun `follows a newly selected period`() = runUnitTest {
        given()
        val fixture = Fixture()
        val novemberReport = stubReport(isSynced = false)
        every { fixture.getAnalyticsReport.flow(stubBusinessId, november, any()) } returns
            MutableStateFlow(novemberReport)
        val emitted = mutableListOf<AnalyticsClientDetails>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            fixture.sut.flow(stubBusinessId, null).toList(emitted)
        }

        whenn()
        fixture.selection.value = AnalyticsPeriodSelection(november, today)

        then()
        assertEquals(novemberReport, emitted.last().report)
    }

    @Test
    fun `refreshes the report, the visits and the counts of both periods for the business`() =
        runUnitTest {
            given()
            val fixture = Fixture()

            whenn()
            fixture.sut.refresh(stubBusinessId, null, november, force = true)

            then()
            verifySuspend { fixture.getAnalyticsReport.refresh(stubBusinessId, november, true) }
            verifySuspend { fixture.getAnalyticsClients.refresh(stubBusinessId, true) }
            verifySuspend {
                fixture.getAnalyticsClientCounts.refresh(stubBusinessId, november, true)
            }
            verifySuspend {
                fixture.getAnalyticsClientCounts.refresh(stubBusinessId, october, true)
            }
        }

    @Test
    fun `does not refresh the client counts for an employee scope`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(stubBusinessId, stubEmployeeId, november, force = false)

        then()
        verifySuspend(VerifyMode.not) {
            fixture.getAnalyticsClientCounts.refresh(any(), any(), any())
        }
    }

    @Test
    fun `refreshes the names of the scope's lost clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.viewAs(employee)

        whenn()
        fixture.sut.refresh(stubBusinessId, null, november, force = false)

        then()
        verifySuspend {
            fixture.getAnalyticsLostClients.refresh(
                AnalyticsClientsQuery(stubBusinessId, november, employeeScope),
            )
        }
    }

    @Test
    fun `fetches the names of the top clients and repeated no-shows without a local name`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.clients.value = stubClientReport(
                topClients = listOf(stubTopClient(1), stubTopClient(2)),
                repeatedNoShows = listOf(stubNoShowClient(3)),
            )
            fixture.names.store(mapOf(stubClientId(1) to named("Anna")))

            whenn()
            fixture.sut.refresh(stubBusinessId, null, december, force = false)

            then()
            assertEquals(listOf(listOf(stubClientId(2), stubClientId(3))), fixture.names.fetches)
        }

    @Test
    fun `refreshes the rest and then fails when one refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsReport.refresh(any(), any(), any()) } throws TestError()

        whenn()
        val error = runCatching {
            fixture.sut.refresh(stubBusinessId, null, november, force = false)
        }.exceptionOrNull()

        then()
        assertNotNull(error as? TestError)
        verifySuspend { fixture.getAnalyticsClients.refresh(stubBusinessId, false) }
        verifySuspend { fixture.getAnalyticsClientCounts.refresh(stubBusinessId, october, false) }
    }

    @Test
    fun `maps a denied report to access denied`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsReport.refresh(any(), any(), any()) } throws
            GetAnalyticsReport.Error.AccessDenied()

        whenn()
        val refresh = suspend { fixture.sut.refresh(stubBusinessId, null, november, false) }

        then()
        assertFailsWith<GetAnalyticsClientDetails.Error.AccessDenied> { refresh() }
    }

    @Test
    fun `maps denied visits to access denied`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsClients.refresh(any(), any()) } throws
            GetAnalyticsClients.Error.AccessDenied()

        whenn()
        val refresh = suspend { fixture.sut.refresh(stubBusinessId, null, november, false) }

        then()
        assertFailsWith<GetAnalyticsClientDetails.Error.AccessDenied> { refresh() }
    }

    @Test
    fun `maps denied client counts to access denied`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsClientCounts.refresh(any(), any(), any()) } throws
            GetAnalyticsClientCounts.Error.AccessDenied()

        whenn()
        val refresh = suspend { fixture.sut.refresh(stubBusinessId, null, november, false) }

        then()
        assertFailsWith<GetAnalyticsClientDetails.Error.AccessDenied> { refresh() }
    }

    private class TestError : Exception()
}
