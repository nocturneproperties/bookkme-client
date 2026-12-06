import shared
import SwiftUI

struct ServiceEmployeesSection: View {
	let state: any QuantitySelectPickerState

	var body: some View {
		if state.isVisible {
			Section {
				QuantitySelectSingleSelectField(state) { item, onRemove in
					ServiceEmployeeRow(
						employee: item as! ServiceEmployeeOption,
						onRemove: state.isEditable ? onRemove : nil
					)
				}
				.listRowInsets(EdgeInsets())
			} header: {
				Text(state.pickerTitle.localized())
			}
		}
	}
}

private struct ServiceEmployeeRow: View {
	let employee: ServiceEmployeeOption
	let onRemove: (() -> Void)?

	var body: some View {
		HStack(spacing: 0) {
			VStack(alignment: .leading, spacing: 2) {
				Text(employee.displayName.localized())
					.font(.headline)
					.foregroundStyle(AppColors.primary)
				if let label = employee.label {
					Text(label.localized())
						.font(.caption)
						.foregroundStyle(AppColors.secondary)
				}
			}
			.padding(.leading, 16)
			Spacer(minLength: 8)
			if let onRemove {
				CircleSymbolButton(symbol: .minus, action: onRemove)
					.padding(.trailing, 8)
			} else {
				Spacer()
					.frame(width: 16)
			}
		}
		.padding(.vertical, 16)
	}
}
