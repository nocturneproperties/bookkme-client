package me.bookk.feature.analytics.presentation.screen.period

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.DateRangePickerState
import me.bookk.designsystem.uistate.RadioButtonState

interface AnalyticsPeriodState {
    var label: StringDesc
    val week: RadioButtonState
    val month: RadioButtonState
    val custom: RadioButtonState
    val previous: ButtonState
    val next: ButtonState
    var title: StringDesc
    var kind: StringDesc
    var comparedWith: StringDesc
    val customRange: DateRangePickerState
}
