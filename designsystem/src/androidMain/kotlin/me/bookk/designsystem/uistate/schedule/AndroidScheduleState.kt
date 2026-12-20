package me.bookk.designsystem.uistate.schedule

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidCustomMultiSelectPickerState
import me.bookk.designsystem.uistate.AndroidDatePickerFieldState
import me.bookk.designsystem.uistate.AndroidDateRangePickerState
import me.bookk.designsystem.uistate.AndroidListState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.CustomMultiSelectPickerState
import me.bookk.designsystem.uistate.DatePickerFieldState
import me.bookk.designsystem.uistate.DateRangePickerState
import me.bookk.designsystem.uistate.ListState

class AndroidScheduleState : ScheduleState {
    override val monday: DaySettingsState = AndroidDaySettingsState()
    override val tuesday: DaySettingsState = AndroidDaySettingsState()
    override val wednesday: DaySettingsState = AndroidDaySettingsState()
    override val thursday: DaySettingsState = AndroidDaySettingsState()
    override val friday: DaySettingsState = AndroidDaySettingsState()
    override val saturday: DaySettingsState = AndroidDaySettingsState()
    override val sunday: DaySettingsState = AndroidDaySettingsState()

    override val list: ListState<DaySettingsState> = AndroidListState()

    override val dayOffs: CustomMultiSelectPickerState<DateRangePickerPresentation> =
        AndroidCustomMultiSelectPickerState()
    override val dateRange: DateRangePickerState = AndroidDateRangePickerState()
    override var isEditable: Boolean by mutableStateOf(true)
    override var isWeeklyHoursVisible: Boolean by mutableStateOf(true)
    override var weeklyHoursNote: StringDesc? by mutableStateOf(null)
    override val extraWorkDays: ExtraWorkDaysState = AndroidExtraWorkDaysState()
}

class AndroidExtraWorkDaysState : ExtraWorkDaysState {
    override var rows: List<ExtraWorkDayItem> by mutableStateOf(emptyList())
    override val addButton: ButtonState = AndroidButtonState()
    override var isEditable: Boolean by mutableStateOf(true)
    override var notes: List<StringDesc> by mutableStateOf(emptyList())
    override val editor: ExtraWorkDayEditorState = AndroidExtraWorkDayEditorState()
}

class AndroidExtraWorkDayEditorState : ExtraWorkDayEditorState {
    override var isVisible: Boolean by mutableStateOf(false)
    override val date: DatePickerFieldState = AndroidDatePickerFieldState()
    override val daySettings: DaySettingsState = AndroidDaySettingsState()
    override val saveButton: ButtonState = AndroidButtonState()
}
