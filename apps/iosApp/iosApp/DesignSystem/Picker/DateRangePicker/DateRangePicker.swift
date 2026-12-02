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
        VStack(spacing: 16) {
            Text(state.title.localized())
				.padding(.top)
                .font(.headline)
                .frame(maxWidth: .infinity, alignment: .leading)

			Spacer()
            HStack(spacing: 8) {
                DatePickerField(state: state.startDate)
					.textFieldStyle(.onElevated)
                DatePickerField(state: state.endDate)
					.textFieldStyle(.onElevated)
            }
			Spacer()
			Spacer()

            Button(action: {
				withAnimation {
					state.onDateRangeSelected()
					onDismiss()
				}
            }) {
                Text(DesignSystem.strings.shared.action_select.desc().localized())
                    .frame(maxWidth: .infinity, minHeight: 36)
            }
            .buttonStyle(.borderedProminent)
            .tint(AppColors.buttonActive)
        }
        .padding(16)
        .presentationBackground(AppColors.elevated)
		.presentationDetents([.height(300)])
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
