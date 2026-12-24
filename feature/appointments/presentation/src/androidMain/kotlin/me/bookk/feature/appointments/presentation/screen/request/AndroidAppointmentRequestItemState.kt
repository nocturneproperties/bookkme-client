package me.bookk.feature.appointments.presentation.screen.request

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidViewState
import me.bookk.designsystem.uistate.ButtonState

internal class AndroidAppointmentRequestItemState :
    AndroidViewState(),
    AppointmentRequestItemState {
    override var isFirst: Boolean by mutableStateOf(false)
    override var isLast: Boolean by mutableStateOf(false)
    override var clientName: String by mutableStateOf("")
    override var schedule: StringDesc by mutableStateOf("".desc())
    override var scheduleColor: ColorToken by mutableStateOf(ColorToken.PrimaryText)
    override var total: StringDesc by mutableStateOf("".desc())
    override var note: String? by mutableStateOf(null)
    override var services: String by mutableStateOf("")
    override var blockedTime: BlockedTimePresentation? by mutableStateOf(null)
    override var onClick: () -> Unit by mutableStateOf({})
    override val approveButton: ButtonState = AndroidButtonState()
    override val changeTimeButton: ButtonState = AndroidButtonState()
    override val declineButton: ButtonState = AndroidButtonState()
}
