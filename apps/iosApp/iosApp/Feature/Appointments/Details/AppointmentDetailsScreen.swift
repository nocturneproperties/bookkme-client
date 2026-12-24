//
//  AppointmentDetailsScreen.swift
//  iosApp
//
//  Created by BookkMe on 16.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct AppointmentDetailsScreen: View {

	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: AppointmentDetailsViewModel

	init(appointmentId: KotlinUuid, reference: KotlinInt?, canEdit: Bool) {
		_viewModel = StateViewModel(
			wrappedValue: IosAppointmentsPresentationDiKt.appointmentDetailsVM(
				appointmentId: appointmentId,
				reference: reference,
				canEdit: canEdit
			)
		)
	}

	var body: some View {
		let uiState = viewModel.uiState
		let listState = IOSListState<InfoLine>.cast(uiState.infoSections)
		ListGroup(listState: listState, listStyle: .insetGrouped, content: { section in
			InfoLineRow(line: section)
		}, header: {
			if uiState.isContentVisible {
				StatusSection(uiState: uiState)
				if let clientNote = uiState.clientNote {
					ClientNoteSection(note: clientNote)
				}
			}
		}, footer: {
			if uiState.isContentVisible {
				if uiState.servicePicker.isVisible {
					ServicesSection(servicePicker: uiState.servicePicker)
				}
				PriceAdjustmentSection(state: uiState.priceAdjustment)
				TotalSection(label: uiState.totalLabel, price: uiState.totalPrice, originalPrice: uiState.originalPrice)
				CompleteAction(completeButton: uiState.completeButton)
			}
		})
		.contentMargins(.top, 0, for: .scrollContent)
		.sheet(isPresented: Binding(
			get: { uiState.dateTimePicker.isDatePickerVisible },
			set: { uiState.dateTimePicker.isDatePickerVisible = $0 }
		)) { DateTimePicker(uiState.dateTimePicker) }
		.sheet(isPresented: Binding(
			get: { uiState.completion.isSheetVisible },
			set: { uiState.completion.isSheetVisible = $0 }
		)) { AppointmentCompletionSheet(uiState.completion) }
		.withNavigationBar(uiState.appBar)
		.handleNotifications(uiState.notifications)
		.sendLifecycleEventsTo(viewModel)
		.handleNavigation(uiState.navigation) { dest in
			switch dest {
			case is AppointmentDetailsDestination.Back:
				navigationStack.popLast()
			case let dest as AppointmentDetailsDestination.ClientDetails:
				navigationStack.push(ClientsDestinations.ClientDetails(id: dest.clientId, name: dest.clientName))
			case let dest as AppointmentDetailsDestination.EmployeeDetails:
				navigationStack.push(EmployeesDestinations.EditEmployee(id: dest.employeeId, name: dest.employeeName))
			case let dest as AppointmentDetailsDestination.Edit:
				navigationStack.push(AppointmentsDestination.Edit(appointmentId: dest.appointmentId))
			default :
				break
			}
		}
	}
}

private struct ClientNoteSection: View {
	let note: any StringDesc

	var body: some View {
		Section {
			InfoNote(
				text: note.localized(),
				title: AppointmentsRes.strings().appointments_details_client_note.desc().localized()
			)
			.listRowInsets(EdgeInsets())
			.listRowBackground(Color.clear)
		}
	}
}

private struct StatusSection: View {
	let uiState: any AppointmentDetailsState

	var body: some View {
		Section {
			HStack {
				StatusLabel(status: uiState.status)
				if let statusNote = uiState.statusNote {
					Text(statusNote.localized())
						.font(.subheadline)
						.foregroundStyle(AppColors.secondary)
				}
				Spacer()
				if uiState.noShowButton.isVisible {
					TextButton(uiState.noShowButton, textAlignment: .trailing)
						.buttonStyle(.negativeAction)
						.fixedSize()
				}
				if uiState.rescheduleButton.isVisible {
					TextButton(uiState.rescheduleButton, textAlignment: .trailing)
						.buttonStyle(.textAction)
						.fixedSize()
				}
			}
			.frame(minHeight: 44)
			.listRowBackground(Color.clear)
			.listRowInsets(EdgeInsets())
		}
		.listSectionSeparator(.hidden)
		.listSectionSpacing(0)
	}
}

private struct CompleteAction: View {
	let completeButton: ButtonState

	var body: some View {
		if completeButton.isVisible {
			Section {
				StateButton(completeButton)
					.listRowInsets(EdgeInsets())
					.listRowBackground(Color.clear)
			}
		}
	}
}

private struct InfoLineRow: View {
	let line: InfoLine

	var body: some View {
		if let onClick = line.onClick {
			Button(action: onClick) {
				content
					.contentShape(Rectangle())
			}
			.buttonStyle(.plain)
		} else {
			content
		}
	}

	private var content: some View {
		HStack(spacing: 12) {
			LabeledContent(line.title.localized(), value: line.value.localized())
			if line.showsChevron {
				Image(systemName: "chevron.right")
					.font(.subheadline)
					.bold()
					.foregroundStyle(.tertiary)
			}
		}
	}
}

private struct ServicesSection: View {
	let servicePicker: any QuantitySelectPickerState

	var body: some View {
		Section {
			QuantitySelectSingleSelectField(servicePicker) { item, _ in
				AppointmentServiceItem(service: item as! ServicePickerPresentation)
			}
			.listRowInsets(EdgeInsets())
		} header: {
			Text(servicePicker.pickerTitle.localized())
		}
		.listSectionSpacing(.compact)
	}
}

private struct PriceAdjustmentSection: View {
	let state: IOSPriceAdjustmentSectionState

	init(state: PriceAdjustmentSectionState) {
		self.state = IOSPriceAdjustmentSectionState.cast(state)
	}

	var body: some View {
		if state.isVisible {
			Section {
				QuantitySelectSingleSelectField(state.servicePicker) { item, _ in
					AppointmentServiceItem(service: item as! ServicePickerPresentation)
				}
				.listRowInsets(EdgeInsets())
			} header: {
				Text(state.servicePicker.pickerTitle.localized())
			}
			.listSectionSpacing(.compact)
		}
		if let reason = state.reason {
			Section {
				Text(reason.localized())
			} header: {
				Text(state.reasonTitle.localized())
			}
			.listSectionSpacing(.compact)
		}
	}
}

private struct TotalSection: View {
	let label: any StringDesc
	let price: String
	let originalPrice: String?

	var body: some View {
		Section {
			HStack {
				Text(label.localized())
					.font(.title3.weight(.semibold))
					.foregroundStyle(AppColors.primary)
				Spacer()
				VStack(alignment: .trailing, spacing: 2) {
					Text(price)
						.font(.title3.weight(.semibold))
						.foregroundStyle(AppColors.primary)
					if let originalPrice {
						Text(originalPrice)
							.font(.caption)
							.strikethrough()
							.foregroundStyle(AppColors.secondary)
					}
				}
			}
			.padding(.horizontal, 16)
			.listRowInsets(EdgeInsets())
			.listRowBackground(Color.clear)
		}
	}
}
