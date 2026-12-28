import shared
import SwiftUI

@Observable
@MainActor
class IOSAppointmentSettingsState: @MainActor AppointmentSettingsState, NativeStateRepresentation {

    typealias SwiftType = IOSAppointmentSettingsState
    typealias KotlinType = AppointmentSettingsState

    let appBar: any AppBarState

    let automaticApproval: any BooleanState
    let automaticCompletion: any BooleanState
    let pauseOnlineBooking: any BooleanState
    let bookingLimit: any SingleSelectFieldState
    let minNotice: any SingleSelectFieldState
    let note: any TextFieldState
    let minimalBreak: any TextFieldState
    let reminderOneHour: any BooleanState
    let reminderTwoHours: any BooleanState
    let reminderOneDay: any BooleanState
    let reminderTwoDays: any BooleanState


    let navigation: any NavigationState
    let notifications: any PresentationNotificationState
    var bannerError: BannerErrorState? = nil

    init() {
        appBar = IOSAppBarState()
        automaticApproval = IOSBooleanState()
        automaticCompletion = IOSBooleanState()
        pauseOnlineBooking = IOSBooleanState()
        bookingLimit = IOSSingleSelectFieldState()
        minNotice = IOSSingleSelectFieldState()
        note = IOSTextFieldState()
        minimalBreak = IOSTextFieldState()
        reminderOneHour = IOSBooleanState()
        reminderTwoHours = IOSBooleanState()
        reminderOneDay = IOSBooleanState()
        reminderTwoDays = IOSBooleanState()
        navigation = IOSNavigationState()
        notifications = IOSNotificationState()
    }
}
