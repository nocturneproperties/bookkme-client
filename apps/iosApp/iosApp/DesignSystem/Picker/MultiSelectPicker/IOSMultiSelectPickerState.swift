import shared

@Observable
@MainActor
class IOSMultiSelectPickerState: @MainActor MultiSelectPickerState, NativeStateRepresentation {

	typealias SwiftType = IOSMultiSelectPickerState
	typealias KotlinType = MultiSelectPickerState

	var pickerTitle: any StringDesc
	var options: [PickerPresentation]
	var selectedItems: [PickerPresentation]
	var onItemToggled: (PickerPresentation) -> Void
	let applyButton: any ButtonState
	let resetButton: any ButtonState
	var isPickerVisible: Bool

	init() {
		pickerTitle = RawStringDesc(string: "")
		options = []
		selectedItems = []
		onItemToggled = { _ in }
		applyButton = IOSButtonState()
		resetButton = IOSButtonState()
		isPickerVisible = false
	}

	func replaceOptions(options: [PickerPresentation]) {
		self.options = options
	}

	func replaceSelected(items: [PickerPresentation]) {
		self.selectedItems = items
	}
}
