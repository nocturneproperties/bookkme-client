import SwiftUI
import shared

struct AppointmentRequestEditScreen: View {

	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: AppointmentRequestEditViewModel

	init(requestId: KotlinUuid) {
		_viewModel = StateViewModel(
			wrappedValue: IosAppointmentsPresentationDiKt.appointmentRequestEditVM(requestId: requestId)
		)
	}

	var body: some View {
		let state = IOSAppointmentRequestEditState.cast(viewModel.uiState)
		List {
			Section {
				RequestClientField(state: state)
					.textFieldStyle(.inListTrailing)
			} header: {
				Text("")
			}
			if let clientNote = state.clientNote {
				Section {
					InfoNote(
						text: clientNote.localized(),
						title: AppointmentsRes.strings().appointments_details_client_note.desc().localized()
					)
					.listRowInsets(EdgeInsets())
					.listRowBackground(Color.clear)
				}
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
			if let blockedTime = state.blockedTime {
				Section {
					BlockedTimeNotice(notice: blockedTime)
						.listRowInsets(EdgeInsets())
						.listRowBackground(Color.clear)
				}
			}
			Section {
				StateButton(state.approveButton)
					.listRowInsets(EdgeInsets())
					.listRowBackground(Color.clear)
			}
			Section {
				TextButton(state.declineButton)
					.buttonStyle(.negativeAction)
					.frame(maxWidth: .infinity)
			}
		}
		.listSectionSpacing(.compact)
		.scrollDismissesKeyboard(.immediately)
		.withNavigationBar(state.appBar)
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(state.notifications)
		.handleNavigation(state.navigation) { destination in
			switch destination {
			case is AppointmentRequestEditDestination.Back:
				navigationStack.popLast()
			case let dest as AppointmentRequestEditDestination.ClientDetails:
				navigationStack.push(ClientsDestinations.ClientDetails(id: dest.clientId, name: dest.clientName))
			case let dest as AppointmentRequestEditDestination.AppointmentDetails:
				navigationStack.push(
					AppointmentsDestination.Details(
						appointmentId: dest.appointmentId,
						reference: dest.reference,
						canEdit: dest.canEdit
					)
				)
			default:
				break
			}
		}
	}
}

private struct RequestClientField: View {

	let state: IOSAppointmentRequestEditState

	var body: some View {
		HStack {
			StateTextField(state.clientField)
				.allowsHitTesting(false)
			Image(systemName: "chevron.right")
				.font(.subheadline)
				.bold()
				.foregroundStyle(.tertiary)
				.padding(.trailing)
		}
		.contentShape(Rectangle())
		.onTapGesture { state.onClientClick() }
		.accessibilityAddTraits(.isButton)
		.accessibilityAction { state.onClientClick() }
	}
}
