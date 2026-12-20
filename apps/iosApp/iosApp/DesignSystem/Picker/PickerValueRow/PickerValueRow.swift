import SwiftUI
import shared

struct PickerValueRow<Value: View>: View {

	let label: String
	@ViewBuilder let value: () -> Value

	var body: some View {
		HStack(spacing: 8) {
			Text(label)
				.foregroundStyle(AppColors.primary)
				.frame(maxWidth: .infinity, alignment: .leading)
			value()
		}
	}
}

struct DatePickerRow: View {

	@Bindable private var state: IOSDatePickerFieldState

	init(state: any DatePickerFieldState) {
		self._state = Bindable(wrappedValue: IOSDatePickerFieldState.cast(state))
	}

	var body: some View {
		PickerValueRow(label: state.textField.label.localized()) {
			DatePickerChip(state: state)
		}
	}
}

struct DatePickerChip: View {

	@Bindable private var state: IOSDatePickerFieldState

	init(state: any DatePickerFieldState) {
		self._state = Bindable(wrappedValue: IOSDatePickerFieldState.cast(state))
	}

	var body: some View {
		let text = state.textField.text
		PickerChip(
			text: text.isEmpty ? DesignSystem.strings().common_select_date.desc().localized() : text,
			isPlaceholder: text.isEmpty,
			isEnabled: state.textField.enabled,
			minWidth: 120
		) {
			state.datePicker.isDatePickerVisible = true
		}
		.sheet(isPresented: Binding(
			get: { state.datePicker.isDatePickerVisible },
			set: { state.datePicker.isDatePickerVisible = $0 }
		)) {
			AppDatePicker(state: state.datePicker)
		}
	}
}

struct TimePickerChip: View {

	@Bindable private var state: IOSTimePickerFieldState

	init(state: any TimePickerFieldState) {
		self._state = Bindable(wrappedValue: IOSTimePickerFieldState.cast(state))
	}

	var body: some View {
		let text = state.textField.text
		PickerChip(
			text: text.isEmpty ? state.textField.placeholder.localized() : text,
			isPlaceholder: text.isEmpty,
			isEnabled: state.textField.enabled,
			minWidth: 48
		) {
			state.timePicker.isTimePickerVisible = true
		}
		.sheet(isPresented: Binding(
			get: { state.timePicker.isTimePickerVisible },
			set: { state.timePicker.isTimePickerVisible = $0 }
		)) {
			AppTimePicker(state: state.timePicker)
		}
	}
}

private struct PickerChip: View {

	let text: String
	let isPlaceholder: Bool
	let isEnabled: Bool
	let minWidth: CGFloat
	let action: () -> Void

	var body: some View {
		Button(action: action) {
			Text(text)
				.foregroundStyle(isPlaceholder ? AppColors.secondary : AppColors.primary)
				.lineLimit(1)
				.frame(minWidth: minWidth)
				.padding(.horizontal, 10)
				.padding(.vertical, 6)
				.background(AppColors.background, in: RoundedRectangle(cornerRadius: 8))
		}
		.buttonStyle(.plain)
		.disabled(!isEnabled)
	}
}

struct RemoveRowButton: View {

	let action: () -> Void

	var body: some View {
		Button(action: action) {
			Image(systemName: "minus.circle.fill")
				.symbolRenderingMode(.palette)
				.foregroundStyle(.white, AppColors.error)
				.font(.title3)
		}
		.buttonStyle(.plain)
		.accessibilityLabel(DesignSystem.strings().action_delete.desc().localized())
	}
}

extension View {
	func sheetActions(
		confirmLabel: String,
		isConfirmEnabled: Bool = true,
		onCancel: @escaping () -> Void,
		onConfirm: @escaping () -> Void
	) -> some View {
		toolbar {
			ToolbarItem(placement: .cancellationAction) {
				Button(role: ActionType.cancel.buttonRole, action: onCancel) {
					Label(DesignSystem.strings().action_cancel.desc().localized(), systemImage: "xmark")
				}
			}
			ToolbarItem(placement: .confirmationAction) {
				Button(role: ActionType.confirm.buttonRole, action: onConfirm) {
					Label(confirmLabel, systemImage: "checkmark")
				}
				.disabled(!isConfirmEnabled)
			}
		}
	}
}
