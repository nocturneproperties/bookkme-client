package me.bookk.feature.appointments.presentation.screen.settings

import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.simple.BannerErrorState

interface AppointmentSettingsState {
    val appBar: AppBarState
    val automaticApproval: BooleanState
    val automaticCompletion: BooleanState
    val pauseOnlineBooking: BooleanState
    val bookingLimit: SingleSelectFieldState<BookingLimitPresentation>
    val minNotice: SingleSelectFieldState<MinNoticePresentation>
    val note: TextFieldState
    val minimalBreak: TextFieldState
    val reminderOneHour: BooleanState
    val reminderTwoHours: BooleanState
    val reminderOneDay: BooleanState
    val reminderTwoDays: BooleanState

    val notifications: PresentationNotificationState

    var bannerError: BannerErrorState?
    val navigation: NavigationState<AppointmentSettingsDestination>
}

typealias BookingLimitPresentation = SimplePickerPresentation<Int>

typealias MinNoticePresentation = SimplePickerPresentation<Int>
