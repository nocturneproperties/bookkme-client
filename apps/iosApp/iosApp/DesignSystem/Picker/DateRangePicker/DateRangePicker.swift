import SwiftUI
import shared

struct DateRangePicker: View {
    @Bindable private var state: IOSDateRangePickerState
    let onDismiss: () -> Void

    init(state: any DateRangePickerState, onDismiss: @escaping () -> Void) {
        self._state = Bindable(wrappedValue: IOSDateRangePickerState.cast(state))
        self.onDismiss = onDismiss
    }

    var body: some View {
		NavigationStack {
			List {
				Section {
					DatePickerRow(state: state.startDate)
					DatePickerRow(state: state.endDate)
				}
			}
			.screenBackground()
			.navigationTitle(state.title.localized())
			.navigationBarTitleDisplayMode(.inline)
			.sheetActions(
				confirmLabel: DesignSystem.strings.shared.action_select.desc().localized(),
				onCancel: onDismiss
			) {
				withAnimation {
					state.onDateRangeSelected()
					onDismiss()
				}
			}
		}
		.presentationDetents([.height(280)])
		.presentationBackground(AppColors.background)
    }
}

extension View {
	func dateRangePicker(_ state: any DateRangePickerState) -> some View {
		modifier(DateRangePickerPresenter(state: IOSDateRangePickerState.cast(state)))
	}
}

private struct DateRangePickerPresenter: ViewModifier {
	@Bindable var state: IOSDateRangePickerState

	func body(content: Content) -> some View {
		content.sheet(isPresented: $state.isPickerVisible) {
			DateRangePicker(state: state) {
				state.isPickerVisible = false
			}
		}
	}
}
