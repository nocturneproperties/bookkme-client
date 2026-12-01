import SwiftUI
import shared

struct SingleSelectFilter: View {

	private let chip: any FilterChipState
	private let picker: IOSSingleSelectFieldState
	private let isPickerVisible: Binding<Bool>

	init(_ state: any SingleSelectFilterState) {
		chip = state.chip
		picker = state.picker.impl()
		isPickerVisible = Binding(
			get: { state.isPickerVisible },
			set: { state.isPickerVisible = $0 }
		)
	}

	var body: some View {
		FilterChip(chip)
			.sheet(isPresented: isPickerVisible) {
				PickerBottomSheet(
					title: picker.pickerTitle.localized(),
					options: picker.options,
					selectedId: picker.selectedItem?.pickerItemId,
					requiresConfirmation: picker.requiresConfirmation,
					onPick: { picker.onItemPicked($0) }
				)
			}
	}
}

struct MultiSelectFilter: View {

	private let state: any MultiSelectFilterState
	private let isPickerVisible: Binding<Bool>

	init(_ state: any MultiSelectFilterState) {
		self.state = state
		isPickerVisible = Binding(
			get: { state.isPickerVisible },
			set: { state.isPickerVisible = $0 }
		)
	}

	var body: some View {
		FilterChip(state.chip)
			.sheet(isPresented: isPickerVisible) {
				MultiSelectPickerSheet(state.picker)
			}
	}
}
