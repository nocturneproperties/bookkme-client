package me.bookk.feature.analytics.presentation.screen.period

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import kotlinx.datetime.LocalDate
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.date.startOfWeek
import me.bookk.core.presentation.memory.weakSelfClosure
import me.bookk.designsystem.resources.icon.chevronLeft
import me.bookk.designsystem.resources.icon.chevronRight
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection

internal class AnalyticsPeriodControl(
    private val state: AnalyticsPeriodState,
    private val dateLocalizer: DateLocalizer,
    private val onPeriodPicked: (AnalyticsPeriod) -> Unit,
) {
    private val labels = AnalyticsPeriodLabels(dateLocalizer)
    private var selection: AnalyticsPeriodSelection? = null

    val period: AnalyticsPeriod?
        get() {
            return selection?.period
        }

    init {
        setupOptions()
        setupArrows()
        setupCustomRange()
    }

    fun render(selection: AnalyticsPeriodSelection) {
        this.selection = selection
        val period = selection.period
        state.week.isSelected = period is AnalyticsPeriod.Week
        state.month.isSelected = period is AnalyticsPeriod.Month
        state.custom.isSelected = period is AnalyticsPeriod.Custom
        state.title = labels.title(period, selection.today)
        state.kind = labels.kind(period)
        state.comparedWith = labels.comparedWith(period)
        state.next.isEnabled = selection.canGoForward
    }

    private fun setupOptions() {
        state.label = AnalyticsRes.strings.analytics_period.desc()
        state.week.text = AnalyticsRes.strings.analytics_period_week.desc()
        state.month.text = AnalyticsRes.strings.analytics_period_month.desc()
        state.custom.text = AnalyticsRes.strings.analytics_period_custom.desc()
        state.week.onClick = weakSelfClosure { it.onWeekPicked() }
        state.month.onClick = weakSelfClosure { it.onMonthPicked() }
        state.custom.onClick = weakSelfClosure { it.openCustomRange() }
    }

    private fun setupArrows() {
        state.previous.icon = ImageDesc.chevronLeft
        state.previous.text = AnalyticsRes.strings.analytics_period_previous.desc()
        state.previous.onClick = weakSelfClosure { control ->
            control.selection?.let { control.onPeriodPicked(it.period.previous()) }
        }
        state.next.icon = ImageDesc.chevronRight
        state.next.text = AnalyticsRes.strings.analytics_period_next.desc()
        state.next.onClick = weakSelfClosure { control ->
            control.selection?.let { control.onPeriodPicked(it.period.next()) }
        }
    }

    private fun setupCustomRange() {
        val range = state.customRange
        range.title = AnalyticsRes.strings.analytics_period_custom_title.desc()
        range.startDate.textField.placeholder = DesignSystem.strings.common_from.desc()
        range.endDate.textField.placeholder = DesignSystem.strings.common_to.desc()
        range.startDate.datePicker.onDatePicked =
            weakSelfClosure { control, date: LocalDate -> control.pickStart(date) }
        range.endDate.datePicker.onDatePicked =
            weakSelfClosure { control, date: LocalDate -> control.pickEnd(date) }
        range.onDateRangeSelected = weakSelfClosure { it.onCustomRangeSelected() }
    }

    private fun onWeekPicked() {
        val selection = selection ?: return
        if (selection.period is AnalyticsPeriod.Week) return
        onPeriodPicked(AnalyticsPeriod.Week(selection.today.startOfWeek()))
    }

    private fun onMonthPicked() {
        val selection = selection ?: return
        if (selection.period is AnalyticsPeriod.Month) return
        onPeriodPicked(AnalyticsPeriod.Month.of(selection.today))
    }

    private fun openCustomRange() {
        val period = selection?.period ?: return
        pickStart(period.start)
        pickEnd(period.end)
        state.customRange.isPickerVisible = true
    }

    private fun pickStart(date: LocalDate) {
        state.customRange.startDate.apply {
            datePicker.pickedDate = date
            textField.text = formatDate(date)
        }
        state.customRange.endDate.datePicker.minDate = date
    }

    private fun pickEnd(date: LocalDate) {
        state.customRange.endDate.apply {
            datePicker.pickedDate = date
            textField.text = formatDate(date)
        }
        state.customRange.startDate.datePicker.maxDate = date
    }

    private fun onCustomRangeSelected() {
        val start = state.customRange.startDate.datePicker.pickedDate ?: return
        val end = state.customRange.endDate.datePicker.pickedDate ?: return
        onPeriodPicked(AnalyticsPeriod.Custom(start, end))
    }

    private fun formatDate(date: LocalDate): String {
        return dateLocalizer.forStyle(DateStyle.SHORT).format(date)
    }
}
