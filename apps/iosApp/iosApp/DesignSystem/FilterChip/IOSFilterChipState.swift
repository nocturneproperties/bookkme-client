import shared

@MainActor
@Observable
class IOSFilterChipState: IOSViewState, @MainActor FilterChipState {

	var text: any StringDesc
	var isApplied: Bool
	var onClick: (() -> Void)?
	var onClear: (() -> Void)?

	init(
		text: any StringDesc = RawStringDesc(string: ""),
		isApplied: Bool = false,
		isVisible: Bool = true
	) {
		self.text = text
		self.isApplied = isApplied
		super.init(isVisible: isVisible)
	}
}

extension shared.FilterChipState {
	func impl() -> IOSFilterChipState {
		return self as! IOSFilterChipState
	}
}
