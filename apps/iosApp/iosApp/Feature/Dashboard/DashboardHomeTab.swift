//
//  DashboardHomeTab.swift
//  iosApp
//
//  Created by BookkMe on 06.08.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct DashboardHomeTab: View {

	var homeState: IOSDashboardHomeState
	@ObservedObject var onboardingNavigationStack: NavigationStackHolder
	var homeNavigationStack: NavigationStackHolder

    private var showsOnboarding: Bool {
        HomeOnboardingKt.showsOnboarding(
            content: homeState.content,
            openOnboardingScreens: Int32(onboardingNavigationStack.path.count)
        )
    }

	var body: some View {
		if showsOnboarding {
			DashboardSetupRequiredHost(state: homeState.onboarding, navigationStack: onboardingNavigationStack)
		} else if let content = homeState.content {
			switch content {
			case is HomeContent.NoBusiness:
				DashboardOnboardingScreen(state: homeState.onboarding)
			case is HomeContent.BusinessNotSelected:
				DashboardBusinessSelectionScreen(state: homeState.onboarding)
			case is HomeContent.AwaitingSetup:
				DashboardAwaitingSetupScreen(state: homeState.onboarding)
			default:
				AppointmentsTab(navigationStack: homeNavigationStack)
			}
		} else {
			ProgressView()
				.frame(maxWidth: .infinity, maxHeight: .infinity)
		}
	}
}

private struct DashboardSetupRequiredHost: View {

	var state: any OnboardingState
	@ObservedObject var navigationStack: NavigationStackHolder

	var body: some View {
		NavigationStack(path: $navigationStack.path) {
			DashboardSetupRequiredScreen(state: state)
				.navigationDestination(for: DashboardHomeNavigationDestination.EnablePlugins.self) { dest in
					BusinessPluginsScreen(businessId: dest.businessId, closesWhenEnabled: true)
				}
				.navigationDestination(for: DashboardHomeNavigationDestination.AddService.self) { dest in
					AddServiceScreen(businessId: dest.businessId)
				}
				.navigationDestination(for: DashboardHomeNavigationDestination.SetWorkHours.self) { _ in
					WorkHoursScreen()
				}
				.navigationDestination(for: DashboardHomeNavigationDestination.ChooseBookingLink.self) { dest in
					BusinessLinkScreen(businessId: dest.businessId, closesWhenSaved: true)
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
				.navigationDestination(for: EmployeesDestinations.EditEmployee.self) { dest in
					EditEmployeeScreen(id: dest.id, name: dest.name)
				}
				.navigationDestination(for: ClientsDestinations.EditClient.self) { dest in
					EditClientScreen(id: dest.id)
				}
		}
		.environmentObject(navigationStack)
	}
}
