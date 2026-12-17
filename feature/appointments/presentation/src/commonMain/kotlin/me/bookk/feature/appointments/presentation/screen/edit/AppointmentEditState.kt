package me.bookk.feature.appointments.presentation.screen.edit

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.DatePickerFieldState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.QuantitySelectPickerState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.TimePickerFieldState
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
import me.bookk.feature.appointments.presentation.screen.create.ServicePickerPresentation
import kotlin.uuid.Uuid

interface AppointmentEditState {
    val appBar: AppBarState

    val clientField: TextFieldState
    val servicePicker: QuantitySelectPickerState<ServicePickerPresentation>
    var onServicesPicked: (List<Uuid>) -> Unit
    var totalLabel: StringDesc
    var totalPrice: String
    val employeePicker: SingleSelectFieldState<EmployeePickerPresentation>
    val datePicker: DatePickerFieldState
    val timePicker: TimePickerFieldState
    val note: TextFieldState

    val save: ButtonState
    val cancelButton: ButtonState

    val notifications: PresentationNotificationState
    val navigation: NavigationState<AppointmentEditDestination>
}

typealias EmployeePickerPresentation = SimplePickerPresentation<EmployeeSnapshot>
