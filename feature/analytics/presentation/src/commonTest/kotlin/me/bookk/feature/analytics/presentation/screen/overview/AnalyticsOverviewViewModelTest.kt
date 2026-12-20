package me.bookk.feature.analytics.presentation.screen.overview

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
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
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.plus
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.startOfWeek
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.icon.chevronLeft
import me.bookk.designsystem.resources.icon.chevronRight
import me.bookk.designsystem.resources.icon.refresh
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.feature.analytics.domain.api.GetAnalyticsOverview
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBookedAhead
import me.bookk.feature.analytics.domain.api.entity.AnalyticsOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.domain.api.entity.AnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsRequests
import me.bookk.feature.analytics.domain.api.entity.AnalyticsService
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.FakeAnalyticsStateFactory
import me.bookk.feature.analytics.presentation.clientsSummary
import me.bookk.feature.analytics.presentation.headlines
import me.bookk.feature.analytics.presentation.ids
import me.bookk.feature.analytics.presentation.online
import me.bookk.feature.analytics.presentation.outcomes
import me.bookk.feature.analytics.presentation.revenue
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsFormat
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsFootnote
import me.bookk.feature.analytics.presentation.section
import me.bookk.feature.analytics.presentation.stubClientTotals
import me.bookk.feature.analytics.presentation.stubClientsOverview
import me.bookk.feature.analytics.presentation.stubFigures
import me.bookk.feature.analytics.presentation.stubTeam
import me.bookk.feature.analytics.presentation.stubTotals
import me.bookk.feature.analytics.presentation.teamSummary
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

class AnalyticsOverviewViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()
    private val businessId = Uuid.random()
    private val today = LocalDate(2026, 12, 10)

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private inner class Fixture {
        val selection = MutableStateFlow(
            AnalyticsPeriodSelection(AnalyticsPeriod.Month(2026, Month.DECEMBER), today),
        )
        val errorMapper = FakeErrorMapper()
        val observeAnalyticsPeriod = mock<ObserveAnalyticsPeriod> {
            every { flow(businessId) } returns selection
        }
        val selectAnalyticsPeriod = mock<SelectAnalyticsPeriod> {
            everySuspend { invoke(any(), any()) } calls { (_: Uuid, period: AnalyticsPeriod) ->
                selection.value = AnalyticsPeriodSelection(period, today)
            }
        }
        val report =
            MutableStateFlow(
                AnalyticsReport(isSynced = true, figures = stubFigures(), isRefreshable = true),
            )
        val team = MutableStateFlow<AnalyticsTeamReport?>(
            AnalyticsTeamReport(isSynced = true, team = stubTeam()),
        )
        val clients = MutableStateFlow(stubClientsOverview())
        val getAnalyticsOverview = mock<GetAnalyticsOverview> {
            every { flow(businessId) } returns combine(report, team, clients, ::AnalyticsOverview)
            everySuspend { refresh(any(), any(), any()) } returns Unit
        }

        fun sut() = AnalyticsOverviewViewModel(
            businessId = businessId,
            observeAnalyticsPeriod = observeAnalyticsPeriod,
            selectAnalyticsPeriod = selectAnalyticsPeriod,
            getAnalyticsOverview = getAnalyticsOverview,
            dateLocalizer = FakeDateLocalizer(),
            stateFactory = FakeAnalyticsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )

        fun show(period: AnalyticsPeriod) {
            selection.value = AnalyticsPeriodSelection(period, today)
        }

        fun holdRefresh(period: AnalyticsPeriod): CompletableDeferred<Unit> {
            val refresh = CompletableDeferred<Unit>()
            everySuspend { getAnalyticsOverview.refresh(businessId, period, false) } calls
                { refresh.await() }
            return refresh
        }
    }

    private val november = AnalyticsPeriod.Month(2026, Month.NOVEMBER)

    private fun notSyncedReport(): AnalyticsReport {
        return AnalyticsReport(
            isSynced = false,
            figures = stubFigures(current = stubTotals(earned = 999)),
            isRefreshable = true,
        )
    }

    @Test
    fun `shows analytics title in app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AnalyticsRes.strings.analytics_title.desc(), sut.uiState.appBar.title)
    }

    @Test
    fun `pushes back destination on back click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<AnalyticsOverviewDestinations>(AnalyticsOverviewDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `labels the period options`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val period = fixture.sut().uiState.period

        then()
        assertEquals(AnalyticsRes.strings.analytics_period.desc(), period.label)
        assertEquals(AnalyticsRes.strings.analytics_period_week.desc(), period.week.text)
        assertEquals(AnalyticsRes.strings.analytics_period_month.desc(), period.month.text)
        assertEquals(AnalyticsRes.strings.analytics_period_custom.desc(), period.custom.text)
    }

    @Test
    fun `shows arrows for the previous and next period`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val period = fixture.sut().uiState.period

        then()
        assertEquals(ImageDesc.chevronLeft, period.previous.icon)
        assertEquals(AnalyticsRes.strings.analytics_period_previous.desc(), period.previous.text)
        assertEquals(ImageDesc.chevronRight, period.next.icon)
        assertEquals(AnalyticsRes.strings.analytics_period_next.desc(), period.next.text)
    }

    @Test
    fun `shows a month with its name and the month before to compare`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val period = fixture.sut().uiState.period

        then()
        assertTrue(period.month.isSelected)
        assertFalse(period.week.isSelected)
        assertFalse(period.custom.isSelected)
        assertEquals("2026-12-01".desc(), period.title)
        assertEquals(
            AnalyticsRes.strings.analytics_period_compared_month.desc(),
            period.comparedWith,
        )
    }

    @Test
    fun `shows a week of this year as its days without the year`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.show(AnalyticsPeriod.Week(LocalDate(2026, 12, 7)))

        then()
        val period = sut.uiState.period
        assertTrue(period.week.isSelected)
        assertFalse(period.month.isSelected)
        assertEquals("2026-12-07–2026-12-13".desc(), period.title)
        assertEquals(
            AnalyticsRes.strings.analytics_period_compared_week.desc(),
            period.comparedWith,
        )
    }

    @Test
    fun `shows a week that reaches into another year with the year`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.show(AnalyticsPeriod.Week(LocalDate(2025, 12, 29)))

        then()
        assertEquals("2025-12-29–2026-01-04 y".desc(), sut.uiState.period.title)
    }

    @Test
    fun `shows a custom range with the range before it to compare`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.show(AnalyticsPeriod.Custom(LocalDate(2026, 11, 1), LocalDate(2026, 12, 15)))

        then()
        val period = sut.uiState.period
        assertTrue(period.custom.isSelected)
        assertEquals("2026-11-01–2026-12-15 y".desc(), period.title)
        assertEquals(
            AnalyticsRes.strings.analytics_period_compared_custom.format(
                "2026-09-17–2026-10-31 y",
            ),
            period.comparedWith,
        )
    }

    @Test
    fun `names month as the type of a shown month`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AnalyticsRes.strings.analytics_period_month.desc(), sut.uiState.period.kind)
    }

    @Test
    fun `names week as the type of a shown week`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.show(AnalyticsPeriod.Week(LocalDate(2026, 12, 7)))

        then()
        assertEquals(AnalyticsRes.strings.analytics_period_week.desc(), sut.uiState.period.kind)
    }

    @Test
    fun `names custom as the type of a shown custom range`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.show(AnalyticsPeriod.Custom(LocalDate(2026, 11, 1), LocalDate(2026, 12, 15)))

        then()
        assertEquals(AnalyticsRes.strings.analytics_period_custom.desc(), sut.uiState.period.kind)
    }

    @Test
    fun `disables next for the period that holds today`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.period.next.isEnabled)
    }

    @Test
    fun `enables next for a period that ended before today`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.show(AnalyticsPeriod.Month(2026, Month.NOVEMBER))

        then()
        assertTrue(sut.uiState.period.next.isEnabled)
    }

    @Test
    fun `selects the period before on previous`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.period.previous.onClick?.invoke()

        then()
        verifySuspend {
            fixture.selectAnalyticsPeriod(businessId, AnalyticsPeriod.Month(2026, Month.NOVEMBER))
        }
    }

    @Test
    fun `selects the period after on next`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.show(AnalyticsPeriod.Week(LocalDate(2026, 11, 23)))

        whenn()
        sut.uiState.period.next.onClick?.invoke()

        then()
        verifySuspend {
            fixture.selectAnalyticsPeriod(businessId, AnalyticsPeriod.Week(LocalDate(2026, 11, 30)))
        }
    }

    @Test
    fun `moves one period back per tap before the first pick is shown`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.period.previous.onClick?.invoke()

        whenn()
        sut.uiState.period.previous.onClick?.invoke()

        then()
        verifySuspend {
            fixture.selectAnalyticsPeriod(businessId, AnalyticsPeriod.Month(2026, Month.OCTOBER))
        }
    }

    @Test
    fun `shows a picked period right away`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.period.previous.onClick?.invoke()

        then()
        assertEquals("2026-11-01".desc(), sut.uiState.period.title)
    }

    @Test
    fun `selects the current week on week`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.period.week.onClick?.invoke()

        then()
        verifySuspend {
            fixture.selectAnalyticsPeriod(businessId, AnalyticsPeriod.Week(today.startOfWeek()))
        }
    }

    @Test
    fun `keeps the shown week when week is tapped again`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.show(AnalyticsPeriod.Week(LocalDate(2026, 11, 2)))

        whenn()
        sut.uiState.period.week.onClick?.invoke()

        then()
        verifySuspend(VerifyMode.not) { fixture.selectAnalyticsPeriod(any(), any()) }
    }

    @Test
    fun `selects the current month on month`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.show(AnalyticsPeriod.Week(LocalDate(2026, 11, 2)))

        whenn()
        sut.uiState.period.month.onClick?.invoke()

        then()
        verifySuspend {
            fixture.selectAnalyticsPeriod(businessId, AnalyticsPeriod.Month(2026, Month.DECEMBER))
        }
    }

    @Test
    fun `opens the range picker on custom with the shown period filled in`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.period.custom.onClick?.invoke()

        then()
        val range = sut.uiState.period.customRange
        assertTrue(range.isPickerVisible)
        assertEquals(AnalyticsRes.strings.analytics_period_custom_title.desc(), range.title)
        assertEquals(DesignSystem.strings.common_from.desc(), range.startDate.textField.label)
        assertEquals(DesignSystem.strings.common_to.desc(), range.endDate.textField.label)
        assertEquals(LocalDate(2026, 12, 1), range.startDate.datePicker.pickedDate)
        assertEquals(LocalDate(2026, 12, 31), range.endDate.datePicker.pickedDate)
        assertEquals("2026-12-01", range.startDate.textField.text)
        assertEquals("2026-12-31", range.endDate.textField.text)
    }

    @Test
    fun `does not select a period until the range is confirmed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.period.custom.onClick?.invoke()

        then()
        verifySuspend(VerifyMode.not) { fixture.selectAnalyticsPeriod(any(), any()) }
    }

    @Test
    fun `selects the picked range when it is confirmed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        val range = sut.uiState.period.customRange
        sut.uiState.period.custom.onClick?.invoke()
        range.startDate.datePicker.onDatePicked?.invoke(LocalDate(2026, 10, 5))
        range.endDate.datePicker.onDatePicked?.invoke(LocalDate(2026, 11, 20))

        whenn()
        range.onDateRangeSelected()

        then()
        verifySuspend {
            fixture.selectAnalyticsPeriod(
                businessId,
                AnalyticsPeriod.Custom(LocalDate(2026, 10, 5), LocalDate(2026, 11, 20)),
            )
        }
    }

    @Test
    fun `keeps the end on or after the picked start`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        val range = sut.uiState.period.customRange
        sut.uiState.period.custom.onClick?.invoke()

        whenn()
        range.startDate.datePicker.onDatePicked?.invoke(LocalDate(2026, 10, 5))

        then()
        assertEquals(LocalDate(2026, 10, 5), range.endDate.datePicker.minDate)
        assertEquals("2026-10-05", range.startDate.textField.text)
    }

    @Test
    fun `keeps the start on or before the picked end`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        val range = sut.uiState.period.customRange
        sut.uiState.period.custom.onClick?.invoke()

        whenn()
        range.endDate.datePicker.onDatePicked?.invoke(LocalDate(2026, 11, 20))

        then()
        assertEquals(LocalDate(2026, 11, 20), range.startDate.datePicker.maxDate)
        assertEquals("2026-11-20", range.endDate.textField.text)
    }

    @Test
    fun `shows an error when the period cannot be selected`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.selectAnalyticsPeriod(any(), any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.uiState.period.previous.onClick?.invoke()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `shows the team card when the overview has a team`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_team_title.desc(),
            sut.uiState.sections.teamSummary?.title,
        )
    }

    @Test
    fun `hides the team card when the overview has no team`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.team.value = null

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.uiState.sections.teamSummary)
    }

    @Test
    fun `opens the team screen from the team card`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        assertNotNull(sut.uiState.sections.teamSummary).onClick()

        then()
        assertEquals(
            listOf<AnalyticsOverviewDestinations>(AnalyticsOverviewDestinations.Team(businessId)),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows what the running period is on track for`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value = AnalyticsReport(
            true,
            stubFigures(
                current = stubTotals(earned = 1000),
                bookedAhead = AnalyticsBookedAhead(uah(500), appointments = 3),
            ),
            isRefreshable = true,
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_revenue_on_track.format(uah(1500).toString().desc()),
            sut.uiState.sections.revenue?.title,
        )
    }

    @Test
    fun `shows what a finished period earned`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value = AnalyticsReport(
            true,
            stubFigures(
                period = AnalyticsPeriod.Month(2026, Month.NOVEMBER),
                current = stubTotals(earned = 1000),
            ),
            isRefreshable = true,
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_revenue_earned.format(uah(1000).toString().desc()),
            sut.uiState.sections.revenue?.title,
        )
    }

    @Test
    fun `lists the appointments booked ahead in a running period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value = AnalyticsReport(
            true,
            stubFigures(bookedAhead = AnalyticsBookedAhead(uah(500), appointments = 3)),
            isRefreshable = true,
        )

        whenn()
        val bookedAhead = fixture.sut().uiState.sections.revenue?.bookedAhead

        then()
        assertEquals(AnalyticsRes.strings.analytics_booked_ahead.format(3), bookedAhead?.label)
        assertEquals(uah(500).toString().desc(), bookedAhead?.value)
    }

    @Test
    fun `lists nothing booked ahead in a finished period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(
                true,
                stubFigures(current = stubTotals(earned = 1000)),
                isRefreshable = true,
            )

        whenn()
        val revenue = fixture.sut().uiState.sections.revenue

        then()
        assertNull(revenue?.bookedAhead)
        assertEquals(uah(1000).toString().desc(), revenue?.earned?.value)
    }

    @Test
    fun `keeps every outcome in the bar with no weight for outcomes that did not happen`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.report.value =
                AnalyticsReport(
                    true,
                    stubFigures(current = stubTotals(completed = 4, noShow = 1)),
                    isRefreshable = true,
                )

            whenn()
            val segments = fixture.sut().uiState.sections.outcomes?.segments

            then()
            assertEquals(
                listOf(
                    "completed" to 4f,
                    "cancelled" to 0f,
                    "no_show" to 1f,
                    "unresolved" to 0f,
                    "scheduled" to 0f,
                ),
                segments?.map { it.id to it.weight },
            )
        }

    @Test
    fun `leaves upcoming out of the outcomes legend when nothing is upcoming`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(
                true,
                stubFigures(current = stubTotals(completed = 4)),
                isRefreshable = true,
            )

        whenn()
        val legend = fixture.sut().uiState.sections.outcomes?.legend

        then()
        assertEquals(
            listOf("completed", "cancelled", "no_show", "unresolved"),
            legend?.map {
                it.id
            },
        )
    }

    @Test
    fun `colours a revenue rise as good`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value = AnalyticsReport(
            true,
            stubFigures(current = stubTotals(earned = 1200), previous = stubTotals(earned = 1000)),
            isRefreshable = true,
        )

        whenn()
        val change = fixture.sut().uiState.sections.headlines.first { it.id == "revenue" }.change

        then()
        assertEquals(ColorToken.Success, change?.color)
    }

    @Test
    fun `colours a revenue fall as bad`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value = AnalyticsReport(
            true,
            stubFigures(current = stubTotals(earned = 800), previous = stubTotals(earned = 1000)),
            isRefreshable = true,
        )

        whenn()
        val change = fixture.sut().uiState.sections.headlines.first { it.id == "revenue" }.change

        then()
        assertEquals(ColorToken.Error, change?.color)
    }

    @Test
    fun `colours a falling no-show rate as good`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value = AnalyticsReport(
            true,
            stubFigures(
                current = stubTotals(completed = 9, noShow = 1),
                previous = stubTotals(completed = 8, noShow = 2),
            ),
            isRefreshable = true,
        )

        whenn()
        val change = fixture.sut().uiState.sections.headlines.first {
            it.id == "no_show_rate"
        }.change

        then()
        assertEquals(ColorToken.Success, change?.color)
    }

    @Test
    fun `shows no change without a period before to compare`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value = AnalyticsReport(
            true,
            stubFigures(
                current = stubTotals(earned = 800),
                previous = stubTotals(completed = 0, earned = 0),
            ),
            isRefreshable = true,
        )

        whenn()
        val change = fixture.sut().uiState.sections.headlines.first { it.id == "revenue" }.change

        then()
        assertNull(change)
    }

    @Test
    fun `hides resolve when every appointment is resolved`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(false, sut.uiState.sections.outcomes?.resolve?.isVisible)
    }

    @Test
    fun `shows resolve with the number of unresolved appointments`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(
                true,
                stubFigures(current = stubTotals(unresolved = 4)),
                isRefreshable = true,
            )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(true, sut.uiState.sections.outcomes?.resolve?.isVisible)
        assertEquals(
            AnalyticsRes.strings.analytics_resolve.format(4),
            sut.uiState.sections.outcomes?.resolve?.text,
        )
    }

    @Test
    fun `opens unresolved appointments of the shown period on resolve`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.show(AnalyticsPeriod.Week(LocalDate(2026, 12, 7)))
        fixture.report.value =
            AnalyticsReport(
                true,
                stubFigures(current = stubTotals(unresolved = 4)),
                isRefreshable = true,
            )
        val sut = fixture.sut()

        whenn()
        assertNotNull(sut.uiState.sections.outcomes?.resolve).onClick()

        then()
        assertEquals(
            listOf<AnalyticsOverviewDestinations>(
                AnalyticsOverviewDestinations.UnresolvedAppointments(
                    businessId,
                    from = LocalDate(2026, 12, 7),
                    to = LocalDate(2026, 12, 13),
                ),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows expired requests when some expired`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(
                true,
                stubFigures(requests = AnalyticsRequests(created = 12, expired = 2)),
                isRefreshable = true,
            )

        whenn()
        val lines = fixture.sut().uiState.sections.online?.lines

        then()
        assertEquals(
            listOf(
                AnalyticsRes.strings.analytics_requests.format(12),
                AnalyticsRes.strings.analytics_requests_expired.format(2),
            ),
            lines,
        )
    }

    @Test
    fun `hides expired requests when none expired`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(
                true,
                stubFigures(requests = AnalyticsRequests(created = 12, expired = 0)),
                isRefreshable = true,
            )

        whenn()
        val lines = fixture.sut().uiState.sections.online?.lines

        then()
        assertEquals(listOf(AnalyticsRes.strings.analytics_requests.format(12)), lines)
    }

    @Test
    fun `hides expired requests while requests are approved automatically`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(
                true,
                stubFigures(requests = AnalyticsRequests(created = 12, expired = null)),
                isRefreshable = true,
            )

        whenn()
        val lines = fixture.sut().uiState.sections.online?.lines

        then()
        assertEquals(listOf(AnalyticsRes.strings.analytics_requests.format(12)), lines)
    }

    @Test
    fun `explains missing request figures for an old period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(true, stubFigures(requests = null), isRefreshable = true)

        whenn()
        val lines = fixture.sut().uiState.sections.online?.lines

        then()
        assertEquals(listOf(AnalyticsRes.strings.analytics_requests_unavailable.desc()), lines)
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
    fun `shows loading until the period is synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value = AnalyticsReport(false, figures = null, isRefreshable = true)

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
            AnalyticsPeriod.Month(2026, Month.DECEMBER),
            today.plus(1, DateTimeUnit.DAY),
        )

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAnalyticsOverview.refresh(any(), any(), any())
        }
    }

    @Test
    fun `refreshes the shown period on open`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend {
            fixture.getAnalyticsOverview.refresh(
                businessId,
                AnalyticsPeriod.Month(2026, Month.DECEMBER),
                false,
            )
        }
    }

    @Test
    fun `refreshes a newly picked period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut()

        whenn()
        fixture.show(AnalyticsPeriod.Month(2026, Month.NOVEMBER))

        then()
        verifySuspend {
            fixture.getAnalyticsOverview.refresh(
                businessId,
                AnalyticsPeriod.Month(2026, Month.NOVEMBER),
                false,
            )
        }
    }

    @Test
    fun `forces a refresh on pull to refresh`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.refresh.onRefresh()

        then()
        verifySuspend {
            fixture.getAnalyticsOverview.refresh(
                businessId,
                AnalyticsPeriod.Month(2026, Month.DECEMBER),
                true,
            )
        }
    }

    @Test
    fun `shows the title in a small top bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val appBar = fixture.sut().uiState.appBar

        then()
        assertEquals(TopBarSize.SMALL, appBar.size)
        assertEquals(AnalyticsRes.strings.analytics_title.desc(), appBar.title)
    }

    @Test
    fun `offers a refresh action in the top bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val action = fixture.sut().uiState.appBar.actions.items.single()

        then()
        assertEquals(ImageDesc.refresh, action.icon)
        assertEquals(AnalyticsRes.strings.analytics_refresh.desc(), action.contentDescription)
    }

    @Test
    fun `shows the refresh action while the period can be refreshed`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val action = fixture.sut().uiState.appBar.actions.items.single()

        then()
        assertTrue(action.isVisible)
    }

    @Test
    fun `hides the refresh action when the period cannot be refreshed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(isSynced = true, figures = stubFigures(), isRefreshable = false)

        whenn()
        val action = fixture.sut().uiState.appBar.actions.items.single()

        then()
        assertFalse(action.isVisible)
    }

    @Test
    fun `forces a refresh when the refresh action is clicked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.appBar.actions.items.single().onClick()

        then()
        verifySuspend {
            fixture.getAnalyticsOverview.refresh(
                businessId,
                AnalyticsPeriod.Month(2026, Month.DECEMBER),
                true,
            )
        }
    }

    @Test
    fun `shows loading on the refresh action while it refreshes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        everySuspend { fixture.getAnalyticsOverview.refresh(any(), any(), true) } calls
            { awaitCancellation() }
        val action = sut.uiState.appBar.actions.items.single()

        whenn()
        action.onClick()

        then()
        assertTrue(action.isLoading)
        assertFalse(sut.uiState.refresh.isRefreshing)
    }

    @Test
    fun `stops loading on the refresh action when the refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        everySuspend { fixture.getAnalyticsOverview.refresh(any(), any(), true) } throws
            TestException()
        val action = sut.uiState.appBar.actions.items.single()

        whenn()
        action.onClick()

        then()
        assertFalse(action.isLoading)
        assertTrue(action.isEnabled)
    }

    @Test
    fun `leaves the refresh action idle on pull to refresh`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        everySuspend { fixture.getAnalyticsOverview.refresh(any(), any(), true) } calls
            { awaitCancellation() }

        whenn()
        sut.uiState.refresh.onRefresh()

        then()
        assertTrue(sut.uiState.refresh.isRefreshing)
        assertFalse(sut.uiState.appBar.actions.items.single().isLoading)
    }

    @Test
    fun `shows access denied in the error strip when the figures are not allowed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsOverview.refresh(any(), any(), any()) } throws
            GetAnalyticsOverview.Error.AccessDenied()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_error_access_denied.desc(),
            sut.uiState.sections.bannerError?.text,
        )
    }

    @Test
    fun `keeps cached figures beside the refresh failed strip`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsOverview.refresh(any(), any(), any()) } throws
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
    fun `retries a forced refresh from the error strip`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsOverview.refresh(any(), any(), false) } throws
            TestException()
        val sut = fixture.sut()

        whenn()
        assertNotNull(sut.uiState.sections.bannerError).onRetryClick()

        then()
        verifySuspend {
            fixture.getAnalyticsOverview.refresh(
                businessId,
                AnalyticsPeriod.Month(2026, Month.DECEMBER),
                true,
            )
        }
    }

    @Test
    fun `shows the error strip as retrying while the retry runs`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsOverview.refresh(any(), any(), false) } throws
            TestException()
        everySuspend { fixture.getAnalyticsOverview.refresh(any(), any(), true) } calls
            { awaitCancellation() }
        val sut = fixture.sut()

        whenn()
        assertNotNull(sut.uiState.sections.bannerError).onRetryClick()

        then()
        assertTrue(assertNotNull(sut.uiState.sections.bannerError).isRetrying)
    }

    @Test
    fun `hides the error strip when the retry succeeds`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsOverview.refresh(any(), any(), false) } throws
            TestException()
        val sut = fixture.sut()

        whenn()
        assertNotNull(sut.uiState.sections.bannerError).onRetryClick()

        then()
        assertNull(sut.uiState.sections.bannerError)
    }

    @Test
    fun `shows the error strip again when the retry fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsOverview.refresh(any(), any(), any()) } throws
            TestException()
        val sut = fixture.sut()

        whenn()
        assertNotNull(sut.uiState.sections.bannerError).onRetryClick()

        then()
        assertFalse(assertNotNull(sut.uiState.sections.bannerError).isRetrying)
    }

    @Test
    fun `shows a centered loader instead of the error strip while nothing is cached`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.report.value =
                AnalyticsReport(isSynced = false, figures = null, isRefreshable = true)
            fixture.holdRefresh(AnalyticsPeriod.Month(2026, Month.DECEMBER))

            whenn()
            val sut = fixture.sut()

            then()
            assertTrue(sut.uiState.sections.isInitialLoading)
            assertNull(sut.uiState.sections.bannerError)
        }

    @Test
    fun `shows zero figures when a picked period misses data`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.holdRefresh(november)
        val sut = fixture.sut()
        fixture.show(november)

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
    fun `hides the refresh action while the loading pill is shown`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.holdRefresh(november)
        val sut = fixture.sut()
        fixture.show(november)

        whenn()
        fixture.report.value = notSyncedReport()

        then()
        assertFalse(sut.uiState.appBar.actions.items.single().isVisible)
    }

    @Test
    fun `shows the refresh action again once the loading pill is gone`() = runUnitTest {
        given()
        val fixture = Fixture()
        val refresh = fixture.holdRefresh(november)
        val sut = fixture.sut()
        fixture.show(november)
        fixture.report.value = notSyncedReport()
        refresh.complete(Unit)

        whenn()
        fixture.report.value = syncedReport(777)

        then()
        assertTrue(sut.uiState.appBar.actions.items.single().isVisible)
    }

    @Test
    fun `shows the loading pill over the zero figures while the refresh runs`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.holdRefresh(november)
        val sut = fixture.sut()
        fixture.show(november)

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
            val refresh = fixture.holdRefresh(november)
            val sut = fixture.sut()
            fixture.show(november)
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
            val refresh = fixture.holdRefresh(november)
            val sut = fixture.sut()
            fixture.show(november)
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
        fixture.holdRefresh(november)
        val sut = fixture.sut()
        fixture.show(november)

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
        fixture.holdRefresh(AnalyticsPeriod.Month(2026, Month.DECEMBER))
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
    fun `shows a zero team card when the team of a picked period misses data`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.holdRefresh(november)
        val sut = fixture.sut()
        fixture.show(november)

        whenn()
        fixture.team.value =
            AnalyticsTeamReport(isSynced = false, team = stubTeam(total = stubTotals(earned = 999)))

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_team_no_revenue.desc(),
            sut.uiState.sections.teamSummary?.headline,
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
    fun `shows the sections in order with the footnote last`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.report.value =
            AnalyticsReport(
                true,
                stubFigures().copy(
                    servicesNotBooked = listOf(AnalyticsService(Uuid.random(), "Cut")),
                ),
                isRefreshable = true,
            )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(
                "headlines",
                "revenue",
                "outcomes",
                "online",
                "team",
                "clients",
                "services",
                "footnote",
            ),
            sut.uiState.sections.ids,
        )
    }

    @Test
    fun `shows the team and clients cards without the footnote while there are no figures`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.report.value =
                AnalyticsReport(isSynced = true, figures = null, isRefreshable = true)

            whenn()
            val sut = fixture.sut()

            then()
            assertEquals(listOf("team", "clients"), sut.uiState.sections.ids)
        }

    @Test
    fun `shows the revenue footnote`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_revenue_footnote.desc(),
            sut.uiState.sections.section<UIAnalyticsFootnote>()?.text,
        )
    }

    private fun AnalyticsOverviewViewModel.clientStat(id: String): StringDesc {
        return assertNotNull(uiState.sections.clientsSummary).stats.first { it.id == id }.value
    }

    @Test
    fun `opens the clients screen from the clients card`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        assertNotNull(sut.uiState.sections.clientsSummary).onClick()

        then()
        assertEquals(
            listOf<AnalyticsOverviewDestinations>(
                AnalyticsOverviewDestinations.Clients(
                    AnalyticsDestinations.Clients(
                        businessId,
                        employeeId = null,
                        employeeName = null,
                    ),
                ),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows the clients card titled clients`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_clients_title.desc(),
            sut.uiState.sections.clientsSummary?.title,
        )
    }

    @Test
    fun `shows the share of returning visits`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value = stubClientsOverview(
            current = stubClientTotals(completedVisits = 10, returningVisits = 9),
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AnalyticsFormat.percent(0.9), sut.clientStat("returning"))
    }

    @Test
    fun `shows no returning share without completed visits`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value = stubClientsOverview(current = stubClientTotals(completedVisits = 0))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AnalyticsFormat.missing, sut.clientStat("returning"))
    }

    @Test
    fun `shows lost clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value = stubClientsOverview(current = stubClientTotals(lost = 11))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("11".desc(), sut.clientStat("lost"))
    }

    @Test
    fun `shows the new clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value = stubClientsOverview(newClients = 7)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("7".desc(), sut.clientStat("new"))
    }

    @Test
    fun `shows zero client figures while the clients are not synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value = stubClientsOverview(
            isSynced = false,
            current = stubClientTotals(lost = 11, completedVisits = 10, returningVisits = 9),
            newClients = 7,
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("0".desc(), sut.clientStat("new"))
        assertEquals("0".desc(), sut.clientStat("lost"))
        assertEquals(AnalyticsFormat.missing, sut.clientStat("returning"))
    }

    @Test
    fun `shows the loading pill while the clients are not synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.holdRefresh(AnalyticsPeriod.Month(2026, Month.DECEMBER))
        fixture.clients.value = stubClientsOverview(isSynced = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_loading.desc(),
            sut.uiState.period.loading,
        )
    }
}
