package me.bookk.designsystem.uistate.schedule

import dev.icerock.moko.resources.desc.StringDesc
import kotlinx.datetime.LocalDate
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.CustomMultiSelectPickerState
import me.bookk.designsystem.uistate.DatePickerFieldState
import me.bookk.designsystem.uistate.DateRangePickerState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.TimePickerFieldState
import me.bookk.designsystem.uistate.ViewState

interface ScheduleState {
    val monday: DaySettingsState
    val tuesday: DaySettingsState
    val wednesday: DaySettingsState
    val thursday: DaySettingsState
    val friday: DaySettingsState
    val saturday: DaySettingsState
    val sunday: DaySettingsState

    val list: ListState<DaySettingsState>

    val dayOffs: CustomMultiSelectPickerState<DateRangePickerPresentation>
    val dateRange: DateRangePickerState
    var isEditable: Boolean
    var isWeeklyHoursVisible: Boolean
    var weeklyHoursNote: StringDesc?
    val extraWorkDays: ExtraWorkDaysState
}

interface ExtraWorkDaysState {
    var rows: List<ExtraWorkDayItem>
    val addButton: ButtonState
    var isEditable: Boolean
    var notes: List<StringDesc>
    val editor: ExtraWorkDayEditorState
}

class ExtraWorkDayItem(
    val date: LocalDate,
    val title: StringDesc,
    val hours: StringDesc,
    val notice: StringDesc?,
    val onClick: (() -> Unit)?,
    val onRemoveClick: (() -> Unit)?,
) {
    val id: String = date.toString()
}

interface ExtraWorkDayEditorState {
    var isVisible: Boolean
    val date: DatePickerFieldState
    val daySettings: DaySettingsState
    val saveButton: ButtonState
}

interface DaySettingsState : ViewState {
    var isActive: BooleanState
    var dayIndicator: StringDesc
    var title: StringDesc
    val intervals: List<TimeSettingState>
    val addTimeButton: ButtonState
    var onDeleteInterval: (TimeSettingState) -> Unit

    fun replaceIntervals(newIntervals: List<TimeSettingState>)
    fun createTimeSettingState(): TimeSettingState
}

interface TimeSettingState : ViewState {
    val timeFromPicker: TimePickerFieldState
    val timeToPicker: TimePickerFieldState
}
