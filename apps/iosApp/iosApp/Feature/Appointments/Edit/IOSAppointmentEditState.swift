import shared
import SwiftUI

@Observable
@MainActor
class IOSAppointmentEditState: @MainActor AppointmentEditState, NativeStateRepresentation {

    typealias SwiftType = IOSAppointmentEditState
    typealias KotlinType = AppointmentEditState

    let appBar: any AppBarState

    let clientField: any TextFieldState
    let servicePicker: any QuantitySelectPickerState
    var onServicesPicked: ([KotlinUuid]) -> Void
    var totalLabel: any StringDesc
    var totalPrice: String
    let employeePicker: any SingleSelectFieldState
    let datePicker: any DatePickerFieldState
    let timePicker: any TimePickerFieldState
    let note: any TextFieldState

    let save: any ButtonState
    let cancelButton: any ButtonState

    let navigation: any NavigationState
    let notifications: any PresentationNotificationState

    init() {
        appBar = IOSAppBarState()
        clientField = IOSTextFieldState()
        servicePicker = IOSQuantitySelectPickerState()
        onServicesPicked = { _ in }
        totalLabel = RawStringDesc(string: "")
        totalPrice = ""
        employeePicker = IOSSingleSelectFieldState()
        datePicker = IOSDatePickerFieldState()
        timePicker = IOSTimePickerFieldState()
        note = IOSTextFieldState()
        save = IOSButtonState()
        cancelButton = IOSButtonState()
        navigation = IOSNavigationState()
        notifications = IOSNotificationState()
    }
}
