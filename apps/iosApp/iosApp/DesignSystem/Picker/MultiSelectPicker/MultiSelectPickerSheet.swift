import SwiftUI
import shared

struct MultiSelectPickerSheet: View {

	@Bindable var state: IOSMultiSelectPickerState

	init(_ state: any MultiSelectPickerState) {
		self._state = Bindable(wrappedValue: IOSMultiSelectPickerState.cast(state))
	}

	var body: some View {
		NavigationStack {
			List(state.options, id: \.pickerItemId) { option in
				Button {
					state.onItemToggled(option)
				} label: {
					HStack {
						Text(option.displayName.localized())
							.foregroundStyle(AppColors.primary)
						Spacer()
						if isSelected(option) {
							Image(systemName: "checkmark")
								.foregroundStyle(AppColors.actionText)
						}
					}
					.contentShape(Rectangle())
				}
				.buttonStyle(.plain)
			}
			.screenBackground()
			.navigationTitle(state.pickerTitle.localized())
			.navigationBarTitleDisplayMode(.inline)
			.toolbar {
				if state.resetButton.isVisible {
					ToolbarItem(placement: .topBarLeading) {
						TextButton(state.resetButton)
					}
				}
			}
			.safeAreaInset(edge: .bottom) {
				if state.applyButton.isVisible {
					StateButton(state.applyButton)
						.padding(16)
				}
			}
		}
		.presentationDetents([.medium, .large])
	}

	private func isSelected(_ option: PickerPresentation) -> Bool {
		state.selectedItems.contains { $0.pickerItemId == option.pickerItemId }
	}
}

extension View {
	func multiSelectPicker(_ state: any MultiSelectPickerState) -> some View {
		modifier(MultiSelectPickerPresenter(state: IOSMultiSelectPickerState.cast(state)))
	}
}

private struct MultiSelectPickerPresenter: ViewModifier {
	@Bindable var state: IOSMultiSelectPickerState

	func body(content: Content) -> some View {
		content.sheet(isPresented: $state.isPickerVisible) {
			MultiSelectPickerSheet(state)
		}
	}
}
