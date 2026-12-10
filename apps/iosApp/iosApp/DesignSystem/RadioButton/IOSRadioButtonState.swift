import shared
import SwiftUI

@MainActor
@Observable
class IOSRadioButtonState: IOSViewState, @MainActor RadioButtonState, NativeStateRepresentation {

	typealias SwiftType = IOSRadioButtonState
	typealias KotlinType = RadioButtonState

	var text: any StringDesc
	var isEnabled: Bool
	var isSelected: Bool
	var onClick: (() -> Void)?

	init(text: any StringDesc = RawStringDesc(string: ""), isSelected: Bool = false) {
		self.text = text
		self.isEnabled = true
		self.isSelected = isSelected
		self.onClick = nil
		super.init()
	}
}
