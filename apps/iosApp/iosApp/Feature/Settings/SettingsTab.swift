//
//  SettingsTab.swift
//  iosApp
//
//  Created by BookkMe on 14.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//
import SwiftUI
import shared

struct SettingsTab: View {
	@ObservedObject var navigationStack: NavigationStackHolder
	
	var body: some View {
		NavigationStack(path: $navigationStack.path) {
			SettingsDashboardScreen()
				.navigationDestination(for: SettingsDestination.PersonalDataExport.self) { _ in
					PersonalDataExportScreen()
				}
				.navigationDestination(for: SettingsDestination.EditProfile.self) { _ in
					EditProfileScreen()
				}
				.navigationDestination(for: SettingsDestination.ChangeEmail.self) { _ in
					ChangeEmailScreen()
				}
				.navigationDestination(for: ChangeEmailDestinations.VerifyEmail.self) { value in
					VerifyEmailScreen(pendingEmailChange: value.pendingEmailChange)
				}
				.navigationDestination(for: SettingsDestination.Passkey.self) { _ in
					PasskeyScreen()
				}
				.navigationDestination(for: SettingsDestination.DeleteAccount.self) { _ in
					DeleteAccountScreen()
				}
				.navigationDestination(for: SettingsDestination.Notifications.self) { _ in
					NotificationSettingsScreen()
				}
				.navigationDestination(for: SettingsDestination.Privacy.self) { _ in
					PrivacySettingsScreen()
				}
				.navigationDestination(for: AppointmentsDestination.Requests.self) { _ in
					AppointmentRequestScreen()
				}
				.navigationDestination(for: AppointmentsDestination.EditRequest.self) { dest in
					AppointmentRequestEditScreen(requestId: dest.requestId)
				}
				.navigationDestination(for: ClientsDestinations.ClientDetails.self) { dest in
					ClientDetailsScreen(id: dest.id, name: dest.name)
				}
				.navigationDestination(for: ClientsDestinations.EditClient.self) { dest in
					EditClientScreen(id: dest.id)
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
				.navigationDestination(for: EmployeesDestinations.EditEmployee.self) { dest in
					EditEmployeeScreen(id: dest.id, name: dest.name)
				}
		}.environmentObject(navigationStack)
	}
}
