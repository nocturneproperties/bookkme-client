package me.bookk.feature.analytics.presentation.screen.period

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidDateRangePickerState
import me.bookk.designsystem.uistate.AndroidRadioButtonState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.DateRangePickerState
import me.bookk.designsystem.uistate.RadioButtonState

internal class AndroidAnalyticsPeriodState : AnalyticsPeriodState {
    override var label: StringDesc by mutableStateOf("".desc())
    override val week: RadioButtonState = AndroidRadioButtonState()
    override val month: RadioButtonState = AndroidRadioButtonState()
    override val custom: RadioButtonState = AndroidRadioButtonState()
    override val previous: ButtonState = AndroidButtonState()
    override val next: ButtonState = AndroidButtonState()
    override var title: StringDesc by mutableStateOf("".desc())
    override var kind: StringDesc by mutableStateOf("".desc())
    override var comparedWith: StringDesc by mutableStateOf("".desc())
    override val customRange: DateRangePickerState = AndroidDateRangePickerState()
    override var loading: StringDesc? by mutableStateOf(null)
}
