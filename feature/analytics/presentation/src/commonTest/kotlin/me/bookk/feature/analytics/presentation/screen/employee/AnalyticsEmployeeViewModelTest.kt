package me.bookk.feature.analytics.presentation.screen.employee

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.domain.api.entity.AnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsService
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import me.bookk.feature.analytics.presentation.FakeAnalyticsStateFactory
import me.bookk.feature.analytics.presentation.headlines
import me.bookk.feature.analytics.presentation.ids
import me.bookk.feature.analytics.presentation.outcomes
import me.bookk.feature.analytics.presentation.revenue
import me.bookk.feature.analytics.presentation.stubAnalyticsEmployee
import me.bookk.feature.analytics.presentation.stubFigures
import me.bookk.feature.analytics.presentation.stubMember
import me.bookk.feature.analytics.presentation.stubMonth
import me.bookk.feature.analytics.presentation.stubTeam
import me.bookk.feature.analytics.presentation.stubToday
import me.bookk.feature.analytics.presentation.stubTotals
import me.bookk.feature.analytics.presentation.uah
import me.bookk.feature.analytics.presentation.workingTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class AnalyticsEmployeeViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()
    private val businessId = Uuid.random()
    private val employee = stubAnalyticsEmployee(name = "Olena", lastName = "Kovalenko")
    private val args =
        AnalyticsEmployeeArgs(businessId, employee.id, "Olena Kovalenko", "Senior barber")

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private inner class Fixture {
        val selection = MutableStateFlow(AnalyticsPeriodSelection(stubMonth, stubToday))
        val report =
            MutableStateFlow(
                AnalyticsReport(
                    true,
                    stubFigures(current = stubTotals(earned = 600)),
                    isRefreshable = true,
                ),
            )
        val team = MutableStateFlow(
            AnalyticsTeamReport(
                true,
                stubTeam(
                    members = listOf(
                        stubMember(employee, stubTotals(completed = 12), revenueShare = 0.6),
                        stubMember(
                            stubAnalyticsEmployee(position = 1),
                            stubTotals(completed = 8),
                            revenueShare = 0.4,
                        ),
                    ),
                    total = stubTotals(
                        completed = 18,
                        noShow = 2,
                        bookedMinutes = 300,
                        workingMinutes = 600,
                    ),
                ),
            ),
        )
        val observeAnalyticsPeriod = mock<ObserveAnalyticsPeriod> {
            every { flow(businessId) } returns selection
        }
        val selectAnalyticsPeriod = mock<SelectAnalyticsPeriod> {
            everySuspend { invoke(any(), any()) } calls { (_: Uuid, period: AnalyticsPeriod) ->
                selection.value = AnalyticsPeriodSelection(period, stubToday)
            }
        }
        val getAnalyticsReport = mock<GetAnalyticsReport> {
            every { flow(businessId, any(), AnalyticsScope.Employee(employee.id)) } returns report
            everySuspend { refresh(any(), any(), any()) } returns Unit
        }
        val getAnalyticsTeam = mock<GetAnalyticsTeam> {
            every { flow(businessId, any()) } returns team
        }

        fun sut() = AnalyticsEmployeeViewModel(
            args = args,
            observeAnalyticsPeriod = observeAnalyticsPeriod,
            selectAnalyticsPeriod = selectAnalyticsPeriod,
            getAnalyticsReport = getAnalyticsReport,
            getAnalyticsTeam = getAnalyticsTeam,
            dateLocalizer = FakeDateLocalizer(),
            stateFactory = FakeAnalyticsStateFactory(),
            vmArgs = VmArgs(FakeErrorMapper()),
        )

        fun holdRefresh(period: AnalyticsPeriod): CompletableDeferred<Unit> {
            val refresh = CompletableDeferred<Unit>()
            everySuspend { getAnalyticsReport.refresh(businessId, period, false) } calls
                { refresh.await() }
            return refresh
        }
    }

    @Test
    fun `shows the person's name and label in the app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("Olena Kovalenko".desc(), sut.uiState.appBar.title)
        assertEquals("Senior barber".desc(), sut.uiState.appBar.subtitle)
    }

    @Test
    fun `shows the person's own revenue`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            uah(600).toString().desc(),
            sut.uiState.sections.headlines.first {
                it.id == "revenue"
            }.value,
        )
    }

    @Test
    fun `notes the person's share of the business revenue`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val note = fixture.sut().uiState.sections.headlines.first { it.id == "revenue" }.note

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_share_of_business.format(
                AnalyticsRes.strings.analytics_percent.format(60),
            ),
            note,
        )
    }

    @Test
    fun `notes the same rounded share as the team screen`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.team.value = AnalyticsTeamReport(
            true,
            stubTeam(
                members = listOf(
                    stubMember(stubAnalyticsEmployee(position = 1), revenueShare = 0.75),
                    stubMember(stubAnalyticsEmployee(position = 2), revenueShare = 0.125),
                    stubMember(employee, revenueShare = 0.125),
                ),
            ),
        )

        whenn()
        val note = fixture.sut().uiState.sections.headlines.first { it.id == "revenue" }.note

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_share_of_business.format(
                AnalyticsRes.strings.analytics_percent.format(12),
            ),
            note,
        )
    }

    @Test
    fun `notes the team average of completed appointments`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val note = fixture.sut().uiState.sections.headlines.first { it.id == "completed" }.note

        then()
        assertEquals(AnalyticsRes.strings.analytics_team_average.format("9".desc()), note)
    }

    @Test
    fun `notes the team occupancy`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val note = fixture.sut().uiState.sections.headlines.first { it.id == "occupancy" }.note

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_team_value.format(
                AnalyticsRes.strings.analytics_percent.format(50),
            ),
            note,
        )
    }

    @Test
    fun `shows working time when the schedule is known`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(
                true,
                stubFigures(current = stubTotals(bookedMinutes = 120, workingMinutes = 480)),
                isRefreshable = true,
            )

        whenn()
        val sut = fixture.sut()

        then()
        assertNotNull(sut.uiState.sections.workingTime)
    }

    @Test
    fun `hides working time when the schedule is unknown`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.uiState.sections.workingTime)
    }

    @Test
    fun `shows zero figures for a synced period without appointments`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(
                true,
                stubFigures(current = stubTotals(completed = 0, earned = 0)),
                isRefreshable = true,
            )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            uah(0).toString().desc(),
            sut.uiState.sections.headlines.first { it.id == "revenue" }.value,
        )
        assertNotNull(sut.uiState.sections.revenue)
        assertNotNull(sut.uiState.sections.outcomes)
        assertFalse(sut.uiState.sections.isInitialLoading)
    }

    @Test
    fun `refreshes the shown period on open`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getAnalyticsReport.refresh(businessId, stubMonth, false) }
    }

    @Test
    fun `pushes back destination on back click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<AnalyticsEmployeeDestinations>(AnalyticsEmployeeDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows zero figures when a picked period misses data`() = runUnitTest {
        given()
        val fixture = Fixture()
        val previous = stubMonth.previous()
        fixture.holdRefresh(previous)
        val sut = fixture.sut()
        fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)

        whenn()
        fixture.report.value = notSyncedReport()

        then()
        assertEquals(
            uah(0).toString().desc(),
            sut.uiState.sections.headlines.first {
                it.id ==
                    "revenue"
            }.value,
        )
    }

    @Test
    fun `shows the loading pill over the zero figures while the refresh runs`() = runUnitTest {
        given()
        val fixture = Fixture()
        val previous = stubMonth.previous()
        fixture.holdRefresh(previous)
        val sut = fixture.sut()
        fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)

        whenn()
        fixture.report.value = notSyncedReport()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_loading.desc(),
            sut.uiState.period.loading,
        )
    }

    @Test
    fun `updates the zero figures once the refresh of a picked period brings the data`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val previous = stubMonth.previous()
            val refresh = fixture.holdRefresh(previous)
            val sut = fixture.sut()
            fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)
            fixture.report.value = notSyncedReport()
            refresh.complete(Unit)

            whenn()
            fixture.report.value = syncedReport(777)

            then()
            assertEquals(
                uah(777).toString().desc(),
                sut.uiState.sections.headlines.first {
                    it.id ==
                        "revenue"
                }.value,
            )
            assertNull(sut.uiState.period.loading)
        }

    @Test
    fun `shows zero figures with the error strip when the refresh of a picked period fails`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val previous = stubMonth.previous()
            val refresh = fixture.holdRefresh(previous)
            val sut = fixture.sut()
            fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)
            fixture.report.value = notSyncedReport()

            whenn()
            refresh.completeExceptionally(TestException())

            then()
            assertEquals(
                uah(0).toString().desc(),
                sut.uiState.sections.headlines.first {
                    it.id ==
                        "revenue"
                }.value,
            )
            assertNotNull(sut.uiState.sections.bannerError)
            assertNull(sut.uiState.period.loading)
        }

    @Test
    fun `shows the synced figures of a picked period without the loading pill`() = runUnitTest {
        given()
        val fixture = Fixture()
        val previous = stubMonth.previous()
        fixture.holdRefresh(previous)
        val sut = fixture.sut()
        fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)

        whenn()
        fixture.report.value = syncedReport(777)

        then()
        assertEquals(
            uah(777).toString().desc(),
            sut.uiState.sections.headlines.first {
                it.id ==
                    "revenue"
            }.value,
        )
        assertFalse(sut.uiState.sections.isInitialLoading)
    }

    @Test
    fun `shows zero figures when opening a period with missing data`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.holdRefresh(stubMonth)
        fixture.report.value = notSyncedReport()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            uah(0).toString().desc(),
            sut.uiState.sections.headlines.first {
                it.id ==
                    "revenue"
            }.value,
        )
        assertFalse(sut.uiState.sections.isInitialLoading)
    }

    @Test
    fun `shows the loading pill when the team of a picked period misses data`() = runUnitTest {
        given()
        val fixture = Fixture()
        val previous = stubMonth.previous()
        fixture.holdRefresh(previous)
        val sut = fixture.sut()
        fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)

        whenn()
        fixture.team.value = fixture.team.value.copy(isSynced = false)

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_loading.desc(),
            sut.uiState.period.loading,
        )
    }

    private fun syncedReport(earned: Long): AnalyticsReport {
        return AnalyticsReport(
            isSynced = true,
            figures = stubFigures(current = stubTotals(earned = earned)),
            isRefreshable = true,
        )
    }

    @Test
    fun `shows the refresh failed strip beside the person's cached figures`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsReport.refresh(any(), any(), any()) } throws
            TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            DesignSystem.strings.error_refresh_failed.desc(),
            sut.uiState.sections.bannerError?.text,
        )
        assertTrue(sut.uiState.sections.revenue != null)
    }

    @Test
    fun `retries a forced refresh of the person's figures from the error strip`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsReport.refresh(any(), any(), false) } throws
            TestException()
        val sut = fixture.sut()

        whenn()
        assertNotNull(sut.uiState.sections.bannerError).onRetryClick()

        then()
        verifySuspend { fixture.getAnalyticsReport.refresh(any(), any(), true) }
        assertNull(sut.uiState.sections.bannerError)
    }

    private fun notSyncedReport(): AnalyticsReport {
        return AnalyticsReport(
            isSynced = false,
            figures = stubFigures(current = stubTotals(earned = 999)),
            isRefreshable = true,
        )
    }

    @Test
    fun `shows the sections in order`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(
                true,
                stubFigures(current = stubTotals(workingMinutes = 600))
                    .copy(servicesNotBooked = listOf(AnalyticsService(Uuid.random(), "Cut"))),
                isRefreshable = true,
            )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf("headlines", "revenue", "working_time", "outcomes", "services"),
            sut.uiState.sections.ids,
        )
    }
}
