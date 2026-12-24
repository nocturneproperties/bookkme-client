package me.bookk.designsystem.uistate.schedule

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.isoDayNumber
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.date.atNextWeekDay
import me.bookk.core.presentation.date.startOfWeek
import me.bookk.core.presentation.date.today
import me.bookk.core.presentation.memory.weakSelfClosure
import me.bookk.designsystem.resources.icon.add
import me.bookk.designsystem.uistate.clearError
import me.bookk.designsystem.uistate.showError

class ScheduleBinder(
    private val state: ScheduleState,
    dateLocalizer: DateLocalizer,
    private val onChanged: () -> Unit,
) {
    private val shortWeekdayFormat = dateLocalizer.forStyle(DateStyle.NARROW_WEEKDAY)
    private val fullWeekdayFormat = dateLocalizer.forStyle(DateStyle.FULL_WEEKDAY)
    private val fullDateFormat = dateLocalizer.forStyle(DateStyle.D_MMM_YYYY_RELATIVE)
    private val extraWorkDayDateFormat =
        dateLocalizer.strict(EXTRA_WORK_DAY_DATE_PATTERN, respectUserSettings = true)
    private var extraWorkDays: List<ExtraWorkDayPeriod> = emptyList()
    private var editedExtraWorkDay: LocalDate? = null

    var isEditable: Boolean = true
        set(value) {
            field = value
            applyEditable()
        }

    var areDatesEditable: Boolean = true
        set(value) {
            field = value
            applyEditable()
        }

    var extraWorkDayNotices: Map<LocalDate, ExtraWorkDayNotice> = emptyMap()
        set(value) {
            field = value
            renderExtraWorkDays()
        }

    init {
        setupDayOffs()
        setupExtraWorkDays()
    }

    fun render(schedule: WeekSchedule) {
        state.dayOffs.replaceSelected(
            schedule.dayOffs.map { DateRangePickerPresentation(it.start, it.end, fullDateFormat) },
        )
        state.dayOffs.onItemsRemoveRequested = weakSelfClosure { binder, items ->
            binder.state.dayOffs.replaceSelected(
                binder.state.dayOffs.selectedItems.minus(items.toSet()),
            )
            binder.onChanged()
        }
        val byDay = schedule.days.associateBy { it.dayOfWeek }
        DayOfWeek.entries.forEach { dayOfWeek ->
            renderDay(
                state.dayOf(dayOfWeek),
                byDay[dayOfWeek] ?: WeekdaySchedule(dayOfWeek, false, emptyList()),
            )
        }
        state.list.replace(weekOrderedDays())
        extraWorkDays = schedule.extraWorkDays.sortedBy { it.date }
        applyEditable()
    }

    private fun applyEditable() {
        state.isEditable = isEditable
        state.dayOffs.isEditable = isEditable && areDatesEditable
        DayOfWeek.entries.forEach { dayOfWeek ->
            val day = state.dayOf(dayOfWeek)
            day.isActive.isEnabled = isEditable
            day.intervals.forEach { it.applyEditable() }
        }
        renderExtraWorkDays()
    }

    private fun TimeSettingState.applyEditable() {
        timeFromPicker.textField.enabled = isEditable
        timeToPicker.textField.enabled = isEditable
    }

    fun snapshot(): WeekSchedule {
        return WeekSchedule(
            days = DayOfWeek.entries.map { state.dayOf(it).toWeekdaySchedule(it) },
            dayOffs = state.dayOffs.selectedItems.map { DayOffPeriod(it.dateFrom, it.dateTo) },
            extraWorkDays = extraWorkDays,
        )
    }

    private fun weekOrderedDays(): List<DaySettingsState> {
        val days = DayOfWeek.entries.map { state.dayOf(it) }
        val firstDayOffset = LocalDate.today().startOfWeek().dayOfWeek.isoDayNumber - 1
        return days.drop(firstDayOffset) + days.take(firstDayOffset)
    }

    private fun DaySettingsState.toWeekdaySchedule(dayOfWeek: DayOfWeek): WeekdaySchedule {
        return WeekdaySchedule(
            dayOfWeek = dayOfWeek,
            isActive = isActive.isChecked,
            workingHours = workingHours(),
        )
    }

    private fun DaySettingsState.workingHours(): List<WorkingHours> {
        return intervals.mapNotNull { interval ->
            val from = interval.timeFromPicker.timePicker.pickedTime
            val to = interval.timeToPicker.timePicker.pickedTime
            if (from != null && to != null) WorkingHours(from, to) else null
        }
    }

    private fun renderDay(day: DaySettingsState, daySchedule: WeekdaySchedule) {
        val dayOfWeek = daySchedule.dayOfWeek
        day.id = dayOfWeek.hashCode().toString()
        day.isActive.isChecked = daySchedule.isActive
        day.isActive.onCheckedChange = weakSelfClosure { binder, isChecked: Boolean ->
            val current = binder.state.dayOf(dayOfWeek)
            current.isActive.isChecked = isChecked
            if (isChecked && current.intervals.isEmpty()) {
                current.replaceIntervals(
                    listOf(
                        binder.renderWeekdayInterval(current, DEFAULT_WORKING_HOURS),
                    ),
                )
            }
            binder.onChanged()
        }
        val weekday = LocalDate.atNextWeekDay(dayOfWeek)
        day.dayIndicator = shortWeekdayFormat.format(weekday).desc()
        day.title = fullWeekdayFormat.format(weekday).desc()
        day.addTimeButton.icon = ImageDesc.add
        day.addTimeButton.text = DesignSystem.strings.schedule_add_working_time.desc()
        day.addTimeButton.onClick = weakSelfClosure { binder ->
            val current = binder.state.dayOf(dayOfWeek)
            current.replaceIntervals(
                current.intervals + binder.renderWeekdayInterval(current, null),
            )
            binder.onChanged()
        }
        day.onDeleteInterval = weakSelfClosure { binder, interval: TimeSettingState ->
            val current = binder.state.dayOf(dayOfWeek)
            current.replaceIntervals(current.intervals - interval)
            binder.onChanged()
        }
        day.replaceIntervals(daySchedule.workingHours.map { renderWeekdayInterval(day, it) })
    }

    private fun renderWeekdayInterval(
        day: DaySettingsState,
        hours: WorkingHours?,
    ): TimeSettingState {
        return renderInterval(
            day.createTimeSettingState(),
            hours,
            weakSelfClosure { binder -> binder.onChanged() },
        )
    }

    private fun renderInterval(
        interval: TimeSettingState,
        hours: WorkingHours?,
        onPicked: () -> Unit,
    ): TimeSettingState {
        interval.timeFromPicker.textField.placeholder = DesignSystem.strings.common_from.desc()
        interval.timeToPicker.textField.placeholder = DesignSystem.strings.common_to.desc()
        interval.timeFromPicker.textField.text =
            hours?.let { fullWeekdayFormat.format(it.from) }.orEmpty()
        interval.timeToPicker.textField.text =
            hours?.let { fullWeekdayFormat.format(it.to) }.orEmpty()
        interval.timeFromPicker.timePicker.pickedTime = hours?.from
        interval.timeToPicker.timePicker.pickedTime = hours?.to

        val format = fullWeekdayFormat
        val setFrom = interval.weakSelfClosure { it, time: LocalTime ->
            it.timeFromPicker.textField.text = format.format(time)
            it.timeFromPicker.timePicker.pickedTime = time
        }
        interval.timeFromPicker.timePicker.onTimePicked = { time ->
            setFrom(time)
            onPicked()
        }
        val setTo = interval.weakSelfClosure { it, time: LocalTime ->
            it.timeToPicker.textField.text = format.format(time)
            it.timeToPicker.timePicker.pickedTime = time
        }
        interval.timeToPicker.timePicker.onTimePicked = { time ->
            setTo(time)
            onPicked()
        }
        return interval
    }

    private fun setupDayOffs() {
        state.dayOffs.pickerTitle = DesignSystem.strings.schedule_day_offs.desc()
        state.dayOffs.placeholder = DesignSystem.strings.schedule_no_day_offs.desc()
        state.dayOffs.addItemButton.text = DesignSystem.strings.schedule_add_day_off.desc()
        state.dayOffs.addItemButton.icon = ImageDesc.add

        val dateRange = state.dateRange
        val format = fullDateFormat
        dateRange.title = DesignSystem.strings.schedule_add_day_off.desc()
        dateRange.startDate.textField.label = DesignSystem.strings.common_from.desc()
        dateRange.endDate.textField.label = DesignSystem.strings.common_to.desc()
        dateRange.startDate.datePicker.minDate = LocalDate.today()
        dateRange.startDate.datePicker.onDatePicked = weakSelfClosure { binder, date: LocalDate ->
            val range = binder.state.dateRange
            range.startDate.datePicker.pickedDate = date
            range.startDate.textField.text = format.format(date)
            range.endDate.datePicker.minDate = date
        }
        dateRange.endDate.datePicker.onDatePicked = weakSelfClosure { binder, date: LocalDate ->
            val range = binder.state.dateRange
            range.endDate.datePicker.pickedDate = date
            range.endDate.textField.text = format.format(date)
            range.startDate.datePicker.maxDate = date
        }
        dateRange.onDateRangeSelected = weakSelfClosure { binder -> binder.addPickedDayOff() }
    }

    private fun addPickedDayOff() {
        val range = state.dateRange
        val startDate = range.startDate.datePicker.pickedDate ?: return
        val endDate = range.endDate.datePicker.pickedDate ?: return
        state.dayOffs.replaceSelected(
            state.dayOffs.selectedItems +
                DateRangePickerPresentation(startDate, endDate, fullDateFormat),
        )
        range.startDate.datePicker.pickedDate = null
        range.startDate.textField.text = ""
        range.startDate.datePicker.maxDate = null
        range.endDate.datePicker.pickedDate = null
        range.endDate.textField.text = ""
        range.endDate.datePicker.minDate = null
        onChanged()
    }

    private fun setupExtraWorkDays() {
        val extraDays = state.extraWorkDays
        extraDays.addButton.text = DesignSystem.strings.schedule_add_extra_work_day.desc()
        extraDays.addButton.icon = ImageDesc.add
        extraDays.addButton.onClick = weakSelfClosure { it.openExtraWorkDayEditor(null) }

        val editor = extraDays.editor
        editor.date.textField.label = DesignSystem.strings.schedule_extra_work_day_date.desc()
        editor.date.datePicker.onDatePicked = weakSelfClosure { binder, date: LocalDate ->
            binder.pickExtraWorkDayDate(date)
        }
        editor.daySettings.addTimeButton.icon = ImageDesc.add
        editor.daySettings.addTimeButton.text =
            DesignSystem.strings.schedule_add_working_time.desc()
        editor.daySettings.addTimeButton.onClick = weakSelfClosure { binder ->
            binder.replaceEditorIntervals { it + binder.renderEditorInterval(null) }
        }
        editor.daySettings.onDeleteInterval =
            weakSelfClosure { binder, interval: TimeSettingState ->
                binder.replaceEditorIntervals { it - interval }
            }
        editor.saveButton.text = DesignSystem.strings.action_save.desc()
        editor.saveButton.onClick = weakSelfClosure { it.saveExtraWorkDay() }
    }

    private fun openExtraWorkDayEditor(day: ExtraWorkDayPeriod?) {
        val editor = state.extraWorkDays.editor
        editedExtraWorkDay = day?.date
        editor.date.datePicker.minDate = LocalDate.today()
        editor.date.datePicker.pickedDate = day?.date
        editor.date.textField.text = day?.let { fullDateFormat.format(it.date) }.orEmpty()
        val hours = day?.workingHours ?: listOf(DEFAULT_WORKING_HOURS)
        editor.daySettings.replaceIntervals(hours.map { renderEditorInterval(it) })
        validateExtraWorkDay()
        editor.isVisible = true
    }

    private fun renderEditorInterval(hours: WorkingHours?): TimeSettingState {
        return renderInterval(
            state.extraWorkDays.editor.daySettings.createTimeSettingState(),
            hours,
            weakSelfClosure { binder -> binder.validateExtraWorkDay() },
        )
    }

    private fun pickExtraWorkDayDate(date: LocalDate) {
        val field = state.extraWorkDays.editor.date
        field.datePicker.pickedDate = date
        field.textField.text = fullDateFormat.format(date)
        validateExtraWorkDay()
    }

    private fun replaceEditorIntervals(
        change: (List<TimeSettingState>) -> List<TimeSettingState>,
    ) {
        val hours = state.extraWorkDays.editor.daySettings
        hours.replaceIntervals(change(hours.intervals))
        validateExtraWorkDay()
    }

    private fun validateExtraWorkDay() {
        val editor = state.extraWorkDays.editor
        val date = editor.date.datePicker.pickedDate
        val isTaken = date != null && date != editedExtraWorkDay && hasExtraWorkDayOn(date)
        if (isTaken) {
            editor.date.textField.showError(
                DesignSystem.strings.schedule_extra_work_day_duplicate.desc(),
            )
        } else {
            editor.date.textField.clearError()
        }
        editor.saveButton.isEnabled =
            date != null && !isTaken && editor.daySettings.workingHours().isNotEmpty()
    }

    private fun hasExtraWorkDayOn(date: LocalDate): Boolean {
        return extraWorkDays.any { it.date == date }
    }

    private fun saveExtraWorkDay() {
        val editor = state.extraWorkDays.editor
        val date = editor.date.datePicker.pickedDate ?: return

        val saved = ExtraWorkDayPeriod(date, editor.daySettings.workingHours())
        val others = extraWorkDays.filterNot { it.date == editedExtraWorkDay }
        extraWorkDays = (others + saved).sortedBy { it.date }
        editor.isVisible = false
        renderExtraWorkDays()
        onChanged()
    }

    private fun removeExtraWorkDay(date: LocalDate) {
        extraWorkDays = extraWorkDays.filterNot { it.date == date }
        renderExtraWorkDays()
        onChanged()
    }

    private fun renderExtraWorkDays() {
        val isEditable = isEditable && areDatesEditable
        state.extraWorkDays.isEditable = isEditable
        state.extraWorkDays.rows = extraWorkDays.map { extraWorkDayItem(it, isEditable) }
    }

    private fun extraWorkDayItem(day: ExtraWorkDayPeriod, isEditable: Boolean): ExtraWorkDayItem {
        val notice = extraWorkDayNotices[day.date]
        return ExtraWorkDayItem(
            date = day.date,
            title = extraWorkDayDateFormat.format(day.date).desc(),
            hours = day.hours().desc(),
            notice = notice?.text,
            onClick = if (isEditable) weakSelfClosure { it.openExtraWorkDayEditor(day) } else null,
            onRemoveClick = if (isEditable) {
                weakSelfClosure { it.removeExtraWorkDay(day.date) }
            } else {
                null
            },
        )
    }

    private fun ExtraWorkDayPeriod.hours(): String {
        return workingHours.joinToString(HOURS_SEPARATOR) {
            fullWeekdayFormat.format(it.from) + TIME_RANGE_DASH + fullWeekdayFormat.format(it.to)
        }
    }

    private fun ScheduleState.dayOf(dayOfWeek: DayOfWeek): DaySettingsState {
        return when (dayOfWeek) {
            DayOfWeek.MONDAY -> monday
            DayOfWeek.TUESDAY -> tuesday
            DayOfWeek.WEDNESDAY -> wednesday
            DayOfWeek.THURSDAY -> thursday
            DayOfWeek.FRIDAY -> friday
            DayOfWeek.SATURDAY -> saturday
            DayOfWeek.SUNDAY -> sunday
        }
    }

    private companion object {
        val DEFAULT_WORKING_HOURS = WorkingHours(LocalTime(9, 0), LocalTime(17, 0))
        const val EXTRA_WORK_DAY_DATE_PATTERN = "EEE, d MMM"
        const val HOURS_SEPARATOR = "\n"
        const val TIME_RANGE_DASH = "–"
    }
}
