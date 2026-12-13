package me.bookk.feature.appointments.presentation.screen.create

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
import me.bookk.designsystem.uistate.AndroidTextFieldState
import me.bookk.designsystem.uistate.AndroidTimePickerFieldState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.DatePickerFieldState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.TimePickerFieldState
import kotlin.uuid.Uuid

internal class AndroidAppointmentCreateState : AppointmentCreateState {
    override val appBar: AppBarState = AndroidAppBarState()

    override val clientField = AndroidTextFieldState()
    override var isClientPickerVisible: Boolean by mutableStateOf(false)
    override var onClientFieldClick: () -> Unit = {}
    override var onClientPicked: (Uuid) -> Unit = {}
    override val servicePicker = AndroidQuantitySelectPickerState<ServicePickerPresentation>()
    override var onServicesPicked: (List<Uuid>) -> Unit = {}
    override var subtotalLabel: StringDesc by mutableStateOf("".desc())
    override var subtotalPrice: String by mutableStateOf("")
    override val datePicker: DatePickerFieldState = AndroidDatePickerFieldState()
    override val timePicker: TimePickerFieldState = AndroidTimePickerFieldState()
    override val note: TextFieldState = AndroidTextFieldState()
    override val create: ButtonState = AndroidButtonState()

    override val notifications: PresentationNotificationState = AndroidNotificationState()
    override val navigation: NavigationState<AppointmentCreateDestination> =
        AndroidNavigationState()
}
