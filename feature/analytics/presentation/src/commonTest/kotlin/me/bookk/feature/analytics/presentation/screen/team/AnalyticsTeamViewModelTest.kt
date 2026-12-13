package me.bookk.feature.analytics.presentation.screen.team

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Month
import kotlinx.datetime.plus
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.FakeAnalyticsStateFactory
import me.bookk.feature.analytics.presentation.ids
import me.bookk.feature.analytics.presentation.members
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsFootnote
import me.bookk.feature.analytics.presentation.section
import me.bookk.feature.analytics.presentation.stubAnalyticsEmployee
import me.bookk.feature.analytics.presentation.stubMember
import me.bookk.feature.analytics.presentation.stubMonth
import me.bookk.feature.analytics.presentation.stubTeam
import me.bookk.feature.analytics.presentation.stubToday
import me.bookk.feature.analytics.presentation.stubTotals
import me.bookk.feature.analytics.presentation.teamTotal
import me.bookk.feature.analytics.presentation.uah
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class AnalyticsTeamViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()
    private val businessId = Uuid.random()
    private val olena = stubAnalyticsEmployee(name = "Olena", lastName = "Kovalenko", position = 0)
    private val andrii = stubAnalyticsEmployee(name = "Andrii", lastName = "Melnyk", position = 1)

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
        val team = MutableStateFlow(
            AnalyticsTeamReport(
                isSynced = true,
                team = stubTeam(
                    members = listOf(
                        stubMember(olena, stubTotals(earned = 600), revenueShare = 0.6),
                        stubMember(andrii, stubTotals(earned = 400), revenueShare = 0.4),
                    ),
                    total = stubTotals(earned = 1000),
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
        val getAnalyticsTeam = mock<GetAnalyticsTeam> {
            every { flow(businessId, any()) } returns team
            everySuspend { refresh(any(), any(), any()) } returns Unit
        }

        fun sut() = AnalyticsTeamViewModel(
            businessId = businessId,
            observeAnalyticsPeriod = observeAnalyticsPeriod,
            selectAnalyticsPeriod = selectAnalyticsPeriod,
            getAnalyticsTeam = getAnalyticsTeam,
            dateLocalizer = FakeDateLocalizer(),
            stateFactory = FakeAnalyticsStateFactory(),
            vmArgs = VmArgs(FakeErrorMapper()),
        )

        fun holdRefresh(period: AnalyticsPeriod): CompletableDeferred<Unit> {
            val refresh = CompletableDeferred<Unit>()
            everySuspend { getAnalyticsTeam.refresh(businessId, period, false) } calls
                { refresh.await() }
            return refresh
        }
    }

    @Test
    fun `shows team title in app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AnalyticsRes.strings.analytics_team_title.desc(), sut.uiState.appBar.title)
    }

    @Test
    fun `shows the team revenue`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(uah(1000).toString().desc(), sut.uiState.sections.teamTotal?.value)
    }

    @Test
    fun `lists people in the order of their revenue`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf("Olena Kovalenko", "Andrii Melnyk"),
            sut.uiState.sections.members.map {
                it.name
            },
        )
    }

    @Test
    fun `shows each person's share of the revenue`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(
                AnalyticsRes.strings.analytics_share_of_revenue.format(
                    AnalyticsRes.strings.analytics_percent.format(60),
                ),
                AnalyticsRes.strings.analytics_share_of_revenue.format(
                    AnalyticsRes.strings.analytics_percent.format(40),
                ),
            ),
            sut.uiState.sections.members.map { it.share },
        )
    }

    @Test
    fun `rounds the shares so that they add up to 100 percent`() = runUnitTest {
        given()
        val fixture = Fixture()
        val iryna = stubAnalyticsEmployee(name = "Iryna", lastName = "Bondar", position = 2)
        fixture.team.value = AnalyticsTeamReport(
            true,
            stubTeam(
                members = listOf(
                    stubMember(olena, stubTotals(earned = 100), revenueShare = 1.0 / 3),
                    stubMember(andrii, stubTotals(earned = 100), revenueShare = 1.0 / 3),
                    stubMember(iryna, stubTotals(earned = 100), revenueShare = 1.0 / 3),
                ),
            ),
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(34, 33, 33).map {
                share(it)
            },
            sut.uiState.sections.members.map { it.share },
        )
    }

    @Test
    fun `rounds the shares down when rounding each one would pass 100 percent`() = runUnitTest {
        given()
        val fixture = Fixture()
        val iryna = stubAnalyticsEmployee(name = "Iryna", lastName = "Bondar", position = 2)
        fixture.team.value = AnalyticsTeamReport(
            true,
            stubTeam(
                members = listOf(
                    stubMember(iryna, stubTotals(earned = 750), revenueShare = 0.75),
                    stubMember(olena, stubTotals(earned = 125), revenueShare = 0.125),
                    stubMember(andrii, stubTotals(earned = 125), revenueShare = 0.125),
                ),
            ),
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(75, 13, 12).map {
                share(it)
            },
            sut.uiState.sections.members.map { it.share },
        )
    }

    @Test
    fun `splits the revenue bar by what each person earned`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(600f, 400f),
            sut.uiState.sections.teamTotal?.segments.orEmpty().map {
                it.weight
            },
        )
    }

    @Test
    fun `leaves people without revenue out of the revenue bar`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.team.value = AnalyticsTeamReport(
            true,
            stubTeam(
                members = listOf(
                    stubMember(olena, stubTotals(earned = 600), revenueShare = 1.0),
                    stubMember(andrii, stubTotals(earned = 0), revenueShare = 0.0),
                ),
            ),
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(olena.id.toString()),
            sut.uiState.sections.teamTotal?.segments.orEmpty().map {
                it.id
            },
        )
    }

    @Test
    fun `keeps each person's colour when their order changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.team.value = AnalyticsTeamReport(
            true,
            stubTeam(
                members = listOf(
                    stubMember(andrii, stubTotals(earned = 900), revenueShare = 0.9),
                    stubMember(olena, stubTotals(earned = 100), revenueShare = 0.1),
                ),
            ),
        )

        then()
        assertEquals(
            mapOf(
                "Andrii Melnyk" to ColorToken.ChartOrange,
                "Olena Kovalenko" to ColorToken.ChartBlue,
            ),
            sut.uiState.sections.members.associate { it.name to it.color },
        )
    }

    @Test
    fun `keeps each person's colour when the period changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val previous = stubMonth.previous()
        every { fixture.getAnalyticsTeam.flow(businessId, previous) } returns MutableStateFlow(
            AnalyticsTeamReport(
                true,
                stubTeam(
                    members = listOf(
                        stubMember(andrii, stubTotals(earned = 700), revenueShare = 0.7),
                        stubMember(olena, stubTotals(earned = 300), revenueShare = 0.3),
                    ),
                ),
            ),
        )
        val sut = fixture.sut()

        whenn()
        fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)

        then()
        assertEquals(
            listOf(
                "Andrii Melnyk" to ColorToken.ChartOrange,
                "Olena Kovalenko" to ColorToken.ChartBlue,
            ),
            sut.uiState.sections.members.map { it.name to it.color },
        )
    }

    @Test
    fun `opens a person's analytics on tap`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.sections.members.first().onClick()

        then()
        assertEquals(
            listOf<AnalyticsTeamDestinations>(
                AnalyticsTeamDestinations.Employee(
                    AnalyticsDestinations.Employee(
                        businessId,
                        olena.id,
                        "Olena Kovalenko",
                        label = null,
                    ),
                ),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `lists every person with zeros for a synced period without appointments`() = runUnitTest {
        given()
        val fixture = Fixture()
        val zero = stubTotals(completed = 0, earned = 0)
        fixture.team.value = AnalyticsTeamReport(
            true,
            stubTeam(
                members = listOf(stubMember(current = zero, revenueShare = 0.0)),
                total = zero,
            ),
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(uah(0).toString().desc(), sut.uiState.sections.teamTotal?.value)
        assertEquals(1, sut.uiState.sections.members.size)
        assertFalse(sut.uiState.sections.isInitialLoading)
    }

    @Test
    fun `shows loading until the period is synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.team.value = AnalyticsTeamReport(false, team = null)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.sections.isInitialLoading)
    }

    @Test
    fun `does not refresh again when a new day keeps the shown period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut()

        whenn()
        fixture.selection.value = AnalyticsPeriodSelection(
            stubMonth,
            stubToday.plus(1, DateTimeUnit.DAY),
        )

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAnalyticsTeam.refresh(any(), any(), any())
        }
    }

    @Test
    fun `refreshes the shown period on open`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getAnalyticsTeam.refresh(businessId, stubMonth, false) }
    }

    @Test
    fun `refreshes a newly picked period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut()

        whenn()
        fixture.selection.value =
            AnalyticsPeriodSelection(AnalyticsPeriod.Month(2026, Month.NOVEMBER), stubToday)

        then()
        verifySuspend {
            fixture.getAnalyticsTeam.refresh(
                businessId,
                AnalyticsPeriod.Month(2026, Month.NOVEMBER),
                false,
            )
        }
    }

    @Test
    fun `shows access denied in the error strip when the team figures are not allowed`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.getAnalyticsTeam.refresh(any(), any(), any()) } throws
                GetAnalyticsTeam.Error.AccessDenied()

            whenn()
            val sut = fixture.sut()

            then()
            assertEquals(
                AnalyticsRes.strings.analytics_error_access_denied.desc(),
                sut.uiState.sections.bannerError?.text,
            )
        }

    @Test
    fun `shows the refresh failed strip when the team refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsTeam.refresh(any(), any(), any()) } throws
            TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            DesignSystem.strings.error_refresh_failed.desc(),
            sut.uiState.sections.bannerError?.text,
        )
    }

    @Test
    fun `retries a forced team refresh from the error strip`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsTeam.refresh(any(), any(), false) } throws
            TestException()
        val sut = fixture.sut()

        whenn()
        assertNotNull(sut.uiState.sections.bannerError).onRetryClick()

        then()
        verifySuspend { fixture.getAnalyticsTeam.refresh(businessId, any(), true) }
        assertNull(sut.uiState.sections.bannerError)
    }

    @Test
    fun `pushes back destination on back click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<AnalyticsTeamDestinations>(AnalyticsTeamDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows zero team when a picked period misses data`() = runUnitTest {
        given()
        val fixture = Fixture()
        val previous = stubMonth.previous()
        fixture.holdRefresh(previous)
        val sut = fixture.sut()
        fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)

        whenn()
        fixture.team.value = notSyncedTeam()

        then()
        assertEquals(uah(0).toString().desc(), sut.uiState.sections.teamTotal?.value)
    }

    @Test
    fun `shows the loading pill over the zero team while the refresh runs`() = runUnitTest {
        given()
        val fixture = Fixture()
        val previous = stubMonth.previous()
        fixture.holdRefresh(previous)
        val sut = fixture.sut()
        fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)

        whenn()
        fixture.team.value = notSyncedTeam()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_loading.desc(),
            sut.uiState.period.loading,
        )
    }

    @Test
    fun `updates the zero team once the refresh of a picked period brings the data`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val previous = stubMonth.previous()
            val refresh = fixture.holdRefresh(previous)
            val sut = fixture.sut()
            fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)
            fixture.team.value = notSyncedTeam()
            refresh.complete(Unit)

            whenn()
            fixture.team.value = syncedTeam(777)

            then()
            assertEquals(uah(777).toString().desc(), sut.uiState.sections.teamTotal?.value)
            assertNull(sut.uiState.period.loading)
        }

    @Test
    fun `shows zero team with the error strip when the refresh of a picked period fails`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val previous = stubMonth.previous()
            val refresh = fixture.holdRefresh(previous)
            val sut = fixture.sut()
            fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)
            fixture.team.value = notSyncedTeam()

            whenn()
            refresh.completeExceptionally(TestException())

            then()
            assertEquals(uah(0).toString().desc(), sut.uiState.sections.teamTotal?.value)
            assertNotNull(sut.uiState.sections.bannerError)
            assertNull(sut.uiState.period.loading)
        }

    @Test
    fun `shows the synced team of a picked period without the loading pill`() = runUnitTest {
        given()
        val fixture = Fixture()
        val previous = stubMonth.previous()
        fixture.holdRefresh(previous)
        val sut = fixture.sut()
        fixture.selection.value = AnalyticsPeriodSelection(previous, stubToday)

        whenn()
        fixture.team.value = syncedTeam(777)

        then()
        assertEquals(uah(777).toString().desc(), sut.uiState.sections.teamTotal?.value)
        assertFalse(sut.uiState.sections.isInitialLoading)
    }

    @Test
    fun `shows zero team when opening a period with missing data`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.holdRefresh(stubMonth)
        fixture.team.value = notSyncedTeam()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(uah(0).toString().desc(), sut.uiState.sections.teamTotal?.value)
        assertFalse(sut.uiState.sections.isInitialLoading)
    }

    private fun syncedTeam(earned: Long): AnalyticsTeamReport {
        return AnalyticsTeamReport(
            isSynced = true,
            team = stubTeam(
                members = listOf(
                    stubMember(olena, stubTotals(earned = earned), revenueShare = 1.0),
                ),
                total = stubTotals(earned = earned),
            ),
        )
    }

    private fun notSyncedTeam(): AnalyticsTeamReport {
        return AnalyticsTeamReport(
            isSynced = false,
            team = stubTeam(
                members = listOf(stubMember(olena, stubTotals(earned = 999), revenueShare = 1.0)),
                total = stubTotals(earned = 999),
            ),
        )
    }

    @Test
    fun `shows the total first and the footnote after the members`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf("total", olena.id.toString(), andrii.id.toString(), "footnote"),
            sut.uiState.sections.ids,
        )
    }

    @Test
    fun `shows the team footnote`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_team_footnote.desc(),
            sut.uiState.sections.section<UIAnalyticsFootnote>()?.text,
        )
    }

    @Test
    fun `shows no sections for a team without members`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.team.value =
            AnalyticsTeamReport(isSynced = true, team = stubTeam(members = emptyList()))

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.sections.items.isEmpty())
    }

    private fun share(percent: Int): StringDesc {
        return AnalyticsRes.strings.analytics_share_of_revenue.format(
            AnalyticsRes.strings.analytics_percent.format(percent),
        )
    }
}
