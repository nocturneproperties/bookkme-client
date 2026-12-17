package me.bookk.feature.appointments.presentation.screen.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidBooleanState
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AndroidSingleSelectFieldState
import me.bookk.designsystem.uistate.AndroidTextFieldState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.simple.BannerErrorState

internal class AndroidAppointmentSettingsState : AppointmentSettingsState {
    override val appBar: AppBarState = AndroidAppBarState()
    override val automaticApproval: BooleanState = AndroidBooleanState()
    override val automaticCompletion: BooleanState = AndroidBooleanState()
    override val pauseOnlineBooking: BooleanState = AndroidBooleanState()
    override val bookingLimit: SingleSelectFieldState<BookingLimitPresentation> =
        AndroidSingleSelectFieldState()
    override val note: TextFieldState = AndroidTextFieldState()
    override val minimalBreak: TextFieldState = AndroidTextFieldState()
    override val reminderOneHour: BooleanState = AndroidBooleanState()
    override val reminderTwoHours: BooleanState = AndroidBooleanState()
    override val reminderOneDay: BooleanState = AndroidBooleanState()
    override val reminderTwoDays: BooleanState = AndroidBooleanState()
    override val save: ButtonState = AndroidButtonState()

    override val notifications: PresentationNotificationState = AndroidNotificationState()

    override var bannerError: BannerErrorState? by mutableStateOf(null)
    override val navigation = AndroidNavigationState<AppointmentSettingsDestination>()
}
