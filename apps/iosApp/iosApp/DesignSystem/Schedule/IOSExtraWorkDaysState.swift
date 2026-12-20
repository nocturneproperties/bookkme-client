import shared

@MainActor
@Observable
final class IOSExtraWorkDaysState: @MainActor ExtraWorkDaysState, NativeStateRepresentation {

	typealias SwiftType = IOSExtraWorkDaysState
	typealias KotlinType = ExtraWorkDaysState

	var rows: [ExtraWorkDayItem]
	let addButton: any ButtonState
	var isEditable: Bool
	var notes: [any StringDesc]
	let editor: any ExtraWorkDayEditorState

	init() {
		rows = []
		addButton = IOSButtonState()
		isEditable = true
		notes = []
		editor = IOSExtraWorkDayEditorState()
	}
}

@MainActor
@Observable
final class IOSExtraWorkDayEditorState: @MainActor ExtraWorkDayEditorState, NativeStateRepresentation {

	typealias SwiftType = IOSExtraWorkDayEditorState
	typealias KotlinType = ExtraWorkDayEditorState

	var isVisible: Bool
	let date: any DatePickerFieldState
	let daySettings: any DaySettingsState
	let saveButton: any ButtonState

	init() {
		isVisible = false
		date = IOSDatePickerFieldState()
		daySettings = IOSDaySettingsState()
		saveButton = IOSButtonState()
	}
}
