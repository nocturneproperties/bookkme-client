import shared
import SwiftUI

@Observable
@MainActor
class IOSAppointmentCreateState: @MainActor AppointmentCreateState, NativeStateRepresentation {

    typealias SwiftType = IOSAppointmentCreateState
    typealias KotlinType = AppointmentCreateState

    let appBar: any AppBarState

    let clientField: any TextFieldState
    var isClientPickerVisible: Bool
    var onClientFieldClick: () -> Void
    var onClientPicked: (KotlinUuid) -> Void
    let servicePicker: any QuantitySelectPickerState
    var onServicesPicked: ([KotlinUuid]) -> Void
    var subtotalLabel: any StringDesc
    var subtotalPrice: String
    let datePicker: any DatePickerFieldState
    let timePicker: any TimePickerFieldState
    let note: any TextFieldState
    let create: any ButtonState

    let navigation: any NavigationState
    let notifications: any PresentationNotificationState

    init() {
        appBar = IOSAppBarState()
        clientField = IOSTextFieldState()
        isClientPickerVisible = false
        onClientFieldClick = {}
        onClientPicked = { _ in }
        servicePicker = IOSQuantitySelectPickerState()
        onServicesPicked = { _ in }
        subtotalLabel = RawStringDesc(string: "")
        subtotalPrice = ""
        datePicker = IOSDatePickerFieldState()
        timePicker = IOSTimePickerFieldState()
        note = IOSTextFieldState()
        create = IOSButtonState()
        navigation = IOSNavigationState()
        notifications = IOSNotificationState()
    }
}
