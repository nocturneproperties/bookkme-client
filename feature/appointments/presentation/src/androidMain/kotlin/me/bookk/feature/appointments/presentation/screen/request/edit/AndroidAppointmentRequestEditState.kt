package me.bookk.feature.appointments.presentation.screen.request.edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidDatePickerFieldState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AndroidQuantitySelectPickerState
import me.bookk.designsystem.uistate.AndroidSingleSelectFieldState
import me.bookk.designsystem.uistate.AndroidTextFieldState
import me.bookk.designsystem.uistate.AndroidTimePickerFieldState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.DatePickerFieldState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.TimePickerFieldState
import me.bookk.feature.appointments.presentation.screen.create.ServicePickerPresentation
import kotlin.uuid.Uuid

internal class AndroidAppointmentRequestEditState : AppointmentRequestEditState {
    override val appBar: AppBarState = AndroidAppBarState()

    override val clientField: TextFieldState = AndroidTextFieldState()
    override var onClientClick: () -> Unit = {}
    override val servicePicker = AndroidQuantitySelectPickerState<ServicePickerPresentation>()
    override var onServicesPicked: (List<Uuid>) -> Unit = {}
    override var totalLabel: StringDesc by mutableStateOf("".desc())
    override var totalPrice: String by mutableStateOf("")
    override val employeePicker: SingleSelectFieldState<EmployeePickerPresentation> =
        AndroidSingleSelectFieldState()
    override val datePicker: DatePickerFieldState = AndroidDatePickerFieldState()
    override val timePicker: TimePickerFieldState = AndroidTimePickerFieldState()

    override var blockedTime: BlockedTimeNoticePresentation? by mutableStateOf(null)

    override var clientNote: StringDesc? by mutableStateOf(null)

    override val approveButton: ButtonState = AndroidButtonState()
    override val declineButton: ButtonState = AndroidButtonState()

    override val notifications: PresentationNotificationState = AndroidNotificationState()
    override val navigation: NavigationState<AppointmentRequestEditDestination> =
        AndroidNavigationState()
}
