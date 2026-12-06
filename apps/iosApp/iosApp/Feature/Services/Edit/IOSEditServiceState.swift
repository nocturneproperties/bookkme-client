import shared

@Observable
@MainActor
class IOSEditServiceState: @MainActor EditServiceState, NativeStateRepresentation {

	typealias SwiftType = IOSEditServiceState
	typealias KotlinType = EditServiceState

	var appBar: any AppBarState

	var group: any SingleSelectFieldState
	var name: any TextFieldState
	var duration: any TextFieldState
	var price: any TextFieldState
	var available: any BooleanState
	var employees: any QuantitySelectPickerState

	var submit: any ButtonState
	var deleteButton: any ButtonState

	var navigation: any NavigationState
	var notifications: any PresentationNotificationState

	init() {
		appBar = IOSAppBarState()
		group = IOSSingleSelectFieldState()
		name = IOSTextFieldState()
		duration = IOSTextFieldState()
		price = IOSTextFieldState()
		available = IOSBooleanState()
		employees = IOSQuantitySelectPickerState()
		submit = IOSButtonState()
		deleteButton = IOSButtonState()
		navigation = IOSNavigationState()
		notifications = IOSNotificationState()
	}
}
