package me.bookk.feature.analytics.presentation.screen.overview

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.startOfWeek
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.icon.chevronLeft
import me.bookk.designsystem.resources.icon.chevronRight
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.presentation.FakeAnalyticsStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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
            everySuspend { invoke(any(), any()) } returns Unit
        }

        fun sut() = AnalyticsOverviewViewModel(
            businessId = businessId,
            observeAnalyticsPeriod = observeAnalyticsPeriod,
            selectAnalyticsPeriod = selectAnalyticsPeriod,
            dateLocalizer = FakeDateLocalizer(),
            stateFactory = FakeAnalyticsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )

        fun show(period: AnalyticsPeriod) {
            selection.value = AnalyticsPeriodSelection(period, today)
        }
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
}
