import shared
import SwiftUI

@Observable
@MainActor
class IOSAppointmentRequestEditState: @MainActor AppointmentRequestEditState, NativeStateRepresentation {

    typealias SwiftType = IOSAppointmentRequestEditState
    typealias KotlinType = AppointmentRequestEditState

    let appBar: any AppBarState

    let clientField: any TextFieldState
    var onClientClick: () -> Void
    let servicePicker: any QuantitySelectPickerState
    var onServicesPicked: ([KotlinUuid]) -> Void
    var totalLabel: any StringDesc
    var totalPrice: String
    let employeePicker: any SingleSelectFieldState
    let datePicker: any DatePickerFieldState
    let timePicker: any TimePickerFieldState

    var blockedTime: BlockedTimeNoticePresentation?
    var clientNote: (any StringDesc)?

    let approveButton: any ButtonState
    let declineButton: any ButtonState

    let navigation: any NavigationState
    let notifications: any PresentationNotificationState

    init() {
        appBar = IOSAppBarState()
        clientField = IOSTextFieldState()
        onClientClick = {}
        servicePicker = IOSQuantitySelectPickerState()
        onServicesPicked = { _ in }
        totalLabel = RawStringDesc(string: "")
        totalPrice = ""
        employeePicker = IOSSingleSelectFieldState()
        datePicker = IOSDatePickerFieldState()
        timePicker = IOSTimePickerFieldState()
        approveButton = IOSButtonState()
        declineButton = IOSButtonState()
        navigation = IOSNavigationState()
        notifications = IOSNotificationState()
    }
}
