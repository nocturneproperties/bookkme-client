import SwiftUI
import shared

struct CustomMultiSelectPicker<ItemContent: View, SheetContent: View>: View {
    @Bindable private var state: IOSCustomMultiSelectPickerState

    private let pickerContent: () -> SheetContent
    private let itemContent: (PickerPresentation, @escaping () -> Void) -> ItemContent

    init(
        _ state: CustomMultiSelectPickerState,
        @ViewBuilder pickerContent: @escaping () -> SheetContent,
        @ViewBuilder itemContent: @escaping (PickerPresentation, @escaping () -> Void) -> ItemContent
    ) {
        self._state = Bindable(wrappedValue: IOSCustomMultiSelectPickerState.cast(state))
        self.pickerContent = pickerContent
        self.itemContent = itemContent
    }

    var body: some View {
		if state.selectedItems.isEmpty, let placeholder = state.placeholder {
			Text(placeholder.localized())
				.font(.body)
				.foregroundStyle(AppColors.secondary)
				.multilineTextAlignment(.center)
				.frame(maxWidth: .infinity)
				.padding(.vertical, 16)
				.alignmentGuide(.listRowSeparatorLeading) { d in d[.leading] }
				.alignmentGuide(.listRowSeparatorTrailing) { d in d[.trailing] }
		}
		ForEach(state.selectedItems, id: \.pickerItemId) { item in
			itemContent(item) {
				withAnimation {
					state.onItemsRemoveRequested([item])
				}
			}
		}
		if state.isEditable {
			TextButton(state.addItemButton) {
				state.isPickerVisible = true
			}
			.buttonStyle(.textInList)
			.contentShape(Rectangle())
			.sheet(isPresented: Binding(
				get: { state.isPickerVisible },
				set: { state.isPickerVisible = $0 }
			)) {
				pickerContent()
			}
		}
    }
}
