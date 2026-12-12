import shared
import SwiftUI

@Observable
@MainActor
class IOSAnalyticsPeriodState: @MainActor AnalyticsPeriodState, NativeStateRepresentation {

	typealias SwiftType = IOSAnalyticsPeriodState
	typealias KotlinType = AnalyticsPeriodState

	var label: any StringDesc
	let week: any RadioButtonState
	let month: any RadioButtonState
	let custom: any RadioButtonState
	let previous: any ButtonState
	let next: any ButtonState
	var title: any StringDesc
	var kind: any StringDesc
	var comparedWith: any StringDesc
	let customRange: any DateRangePickerState
	var loading: (any StringDesc)?

	init() {
		label = RawStringDesc(string: "")
		week = IOSRadioButtonState()
		month = IOSRadioButtonState()
		custom = IOSRadioButtonState()
		previous = IOSButtonState()
		next = IOSButtonState()
		title = RawStringDesc(string: "")
		kind = RawStringDesc(string: "")
		comparedWith = RawStringDesc(string: "")
		customRange = IOSDateRangePickerState()
	}
}
