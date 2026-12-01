import shared

@Observable
@MainActor
class IOSSingleSelectFilterState: @MainActor SingleSelectFilterState, NativeStateRepresentation {

	typealias SwiftType = IOSSingleSelectFilterState
	typealias KotlinType = SingleSelectFilterState

	let chip: any FilterChipState
	let picker: any SingleSelectFieldState
	var isPickerVisible: Bool

	init() {
		chip = IOSFilterChipState()
		picker = IOSSingleSelectFieldState()
		isPickerVisible = false
	}
}

@Observable
@MainActor
class IOSMultiSelectFilterState: @MainActor MultiSelectFilterState, NativeStateRepresentation {

	typealias SwiftType = IOSMultiSelectFilterState
	typealias KotlinType = MultiSelectFilterState

	let chip: any FilterChipState
	let picker: any MultiSelectPickerState
	var isPickerVisible: Bool

	init() {
		chip = IOSFilterChipState()
		picker = IOSMultiSelectPickerState()
		isPickerVisible = false
	}
}
