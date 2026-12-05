package me.bookk.feature.appointments.presentation.screen.details

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.QuantitySelectPickerState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.feature.appointments.presentation.screen.create.ServicePickerPresentation

interface AppointmentCompletionState {
    var isSheetVisible: Boolean
    var title: StringDesc
    val servicePicker: QuantitySelectPickerState<ServicePickerPresentation>
    var servicesHint: StringDesc
    val price: TextFieldState
    val note: TextFieldState
    val confirmButton: ButtonState
}
