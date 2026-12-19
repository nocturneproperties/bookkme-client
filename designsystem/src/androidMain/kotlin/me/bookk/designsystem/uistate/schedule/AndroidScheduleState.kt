package me.bookk.designsystem.uistate.schedule

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.AndroidCustomMultiSelectPickerState
import me.bookk.designsystem.uistate.AndroidDateRangePickerState
import me.bookk.designsystem.uistate.AndroidListState
import me.bookk.designsystem.uistate.CustomMultiSelectPickerState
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
}
