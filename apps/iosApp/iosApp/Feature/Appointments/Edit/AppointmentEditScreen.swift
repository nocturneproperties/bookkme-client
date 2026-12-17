import SwiftUI
import shared

struct AppointmentEditScreen: View {

    @EnvironmentObject var navigationStack: NavigationStackHolder
    @StateViewModel var viewModel: AppointmentEditViewModel

    init(appointmentId: KotlinUuid) {
        _viewModel = StateViewModel(
            wrappedValue: IosAppointmentsPresentationDiKt.appointmentEditVM(appointmentId: appointmentId)
        )
    }

    var body: some View {
        let state = IOSAppointmentEditState.cast(viewModel.uiState)
        List {
			Section {
				StateTextField(state.clientField)
					.textFieldStyle(.inListTrailing)
					.allowsHitTesting(false)
			} header: {
				Text("")
			}
			Section {
				QuantitySelectSingleSelectField(
					state.servicePicker,
					screenPicker: { dismiss in
						AnyView(
							SelectServicesScreen(
								selectedIds: AppointmentCreateStateKt.pickedServiceIds(state.servicePicker),
								onSelected: { ids in
									withAnimation { state.onServicesPicked(ids) }
									dismiss()
								},
								onDismiss: dismiss
							)
						)
					}
				) { item, onRemove in
					AppointmentServiceItem(
						service: item as! ServicePickerPresentation,
						onRemove: onRemove
					)
				}
				.listRowInsets(EdgeInsets())
			} header: {
				Text(state.servicePicker.pickerTitle.localized())
			} footer: {
				if !state.totalPrice.isEmpty {
					AppointmentSubtotalRow(label: state.totalLabel, price: state.totalPrice)
						.listRowInsets(EdgeInsets())
						.listRowBackground(Color.clear)
				}
			}
			if state.employeePicker.isVisible {
				Section {
					SingleSelectField(state.employeePicker)
						.textFieldStyle(.inList)
				}
			}
			Section {
				DatePickerField(state: state.datePicker)
					.textFieldStyle(.inList)
				TimePickerField(state: state.timePicker)
					.textFieldStyle(.inList)
			} footer: {
				if let error = state.datePicker.textField.supportingTextRes {
					Text(error.localized())
						.foregroundStyle(AppColors.error)
				}
				if let error = state.timePicker.textField.supportingTextRes {
					Text(error.localized())
						.foregroundStyle(AppColors.error)
				}
			}
			Section {
				StateTextField(state.note, textEditor: true)
					.lineLimit(3...5)
					.textFieldStyle(.inList)
			}
			if state.cancelButton.isVisible {
				Section {
					TextButton(state.cancelButton)
						.buttonStyle(.negativeAction)
						.frame(maxWidth: .infinity)
				}
			}
        }
		.toolbar {
			TextButton(state.save)
		}
		.listSectionSpacing(.compact)
        .scrollDismissesKeyboard(.immediately)
        .withNavigationBar(state.appBar)
        .sendLifecycleEventsTo(viewModel)
        .handleNotifications(state.notifications)
        .handleNavigation(state.navigation) { destination in
            switch destination {
            case is AppointmentEditDestination.Back:
                navigationStack.popLast()
            default:
                break
            }
        }
    }
}
