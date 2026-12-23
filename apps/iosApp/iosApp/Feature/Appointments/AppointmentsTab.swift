//
//  AppointmentsTab.swift
//  iosApp
//
//  Created by BookkMe on 12.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//
import SwiftUI
import shared

struct AppointmentsTab: View {

	@ObservedObject var navigationStack: NavigationStackHolder

	var body: some View {
		NavigationStack(path: $navigationStack.path) {
			AppointmentListScreen()
				.navigationDestination(for: AppointmentsDestination.Create.self) { dest in
					AppointmentCreateScreen(businessId: dest.businessId)
				}
				.navigationDestination(for: AppointmentsDestination.Details.self) { dest in
					AppointmentDetailsScreen(
						appointmentId: dest.appointmentId,
						reference: dest.reference,
						canEdit: dest.canEdit
					)
				}
				.navigationDestination(for: AppointmentsDestination.Edit.self) { dest in
					AppointmentEditScreen(appointmentId: dest.appointmentId)
				}
				.navigationDestination(for: AppointmentsDestination.Requests.self) { _ in
					AppointmentRequestScreen()
				}
				.navigationDestination(for: AppointmentsDestination.EditRequest.self) { dest in
					AppointmentRequestEditScreen(requestId: dest.requestId)
				}
				.navigationDestination(for: AppointmentsDestination.Settings.self) { dest in
					AppointmentSettingsScreen(businessId: dest.businessId)
				}
				.navigationDestination(for: ClientsDestinations.ClientDetails.self) { dest in
					ClientDetailsScreen(id: dest.id, name: dest.name)
				}
				.navigationDestination(for: AppointmentsDestination.History.self) { dest in
					AppointmentHistoryScreen(
						businessId: dest.businessId,
						clientId: dest.clientId,
						unresolvedOnly: dest.unresolvedOnly,
						from: dest.from,
						to: dest.to
					)
				}
				.navigationDestination(for: ClientsDestinations.EditClient.self) { dest in
					EditClientScreen(id: dest.id)
				}
				.navigationDestination(for: EmployeesDestinations.EditEmployee.self) { dest in
					EditEmployeeScreen(id: dest.id, name: dest.name)
				}
		}.environmentObject(navigationStack)
	}
}
