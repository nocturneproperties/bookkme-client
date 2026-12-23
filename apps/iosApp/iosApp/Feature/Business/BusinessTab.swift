//
//  BusinessTab.swift
//  iosApp
//
//  Created by BookkMe on 09.05.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct BusinessTab: View {
	@ObservedObject var navigationStack: NavigationStackHolder
	let isEnabled: Bool

	var body: some View {
		NavigationStack(path: $navigationStack.path) {
			BusinessDashboardScreen()
				.navigationDestination(for: ClientsDestinations.ClientDetails.self) { type in
					ClientDetailsScreen(id: type.id, name: type.name)
				}
				.navigationDestination(for: AppointmentsDestination.Requests.self) { _ in
					AppointmentRequestScreen()
				}
				.navigationDestination(for: AppointmentsDestination.EditRequest.self) { dest in
					AppointmentRequestEditScreen(requestId: dest.requestId)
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
				.navigationDestination(for: ClientsDestinations.CreateClient.self) { type in
					CreateClientScreen(businessId: type.businessId)
				}
				.navigationDestination(for: ClientsDestinations.EditClient.self) { type in
					EditClientScreen(id: type.id)
				}
				.navigationDestination(for: EmployeesDestinations.InviteEmployee.self) { type in
					InviteEmployeeScreen(businessId: type.businessId)
				}
				.navigationDestination(for: EmployeesDestinations.EditEmployee.self) { type in
					EditEmployeeScreen(id: type.id, name: type.name)
				}
				.navigationDestination(for: ServicesDestination.AddService.self) { type in
					AddServiceScreen(businessId: type.businessId)
				}
				.navigationDestination(for: ServicesDestination.EditService.self) { type in
					EditServiceScreen(serviceId: type.serviceId)
				}
				.navigationDestination(for: ServicesDestination.ServiceGroupList.self) { _ in
					ServiceGroupListScreen()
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
				.navigationDestination(for: AnalyticsDestinations.Team.self) { dest in
					AnalyticsTeamScreen(businessId: dest.businessId)
				}
				.navigationDestination(for: AnalyticsDestinations.Employee.self) { dest in
					AnalyticsEmployeeScreen(destination: dest)
				}
				.navigationDestination(for: AnalyticsDestinations.Clients.self) { dest in
					AnalyticsClientsScreen(destination: dest)
				}
				.navigationDestination(for: AnalyticsDestinations.LostClients.self) { dest in
					AnalyticsLostClientsScreen(destination: dest)
				}
				.navigationDestination(for: DashboardNavigationDestination.self) { type in
					switch type {
					case is DashboardNavigationDestination.Settings:
						BusinessSettingsScreen()
					case let type as DashboardNavigationDestination.Analytics:
						AnalyticsOverviewScreen(businessId: type.businessId)
					case is DashboardNavigationDestination.Clients:
						ClientsListScreen()
					case is DashboardNavigationDestination.Employees:
						EmployeeListScreen()
					case is DashboardNavigationDestination.Services:
						ServiceListScreen()
					case let type as DashboardNavigationDestination.Plugins:
						BusinessPluginsScreen(businessId: type.id)
					case let type as DashboardNavigationDestination.DataExport:
						BusinessDataExportScreen(businessId: type.businessId)
					case let type as DashboardNavigationDestination.BusinessLink:
						BusinessLinkScreen(businessId: type.businessId)
					case let type as DashboardNavigationDestination.AppointmentSettings:
						AppointmentSettingsScreen(businessId: type.businessId)
					case let type as DashboardNavigationDestination.History:
						AppointmentHistoryScreen(businessId: type.businessId)
					case is DashboardNavigationDestination.Privacy:
						PrivacySettingsScreen()
					default:
						ProgressView()
					}
				}
		}
		.onChange(of: isEnabled) { _, enabled in
			if !enabled { navigationStack.resetPath() }
		}
		.environmentObject(navigationStack)
	}
}
