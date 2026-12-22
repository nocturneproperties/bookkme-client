//
//  DashboardScreen.swift
//  iosApp
//
//  Created by BookkMe on 05.02.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct DashboardScreen: View {

	@StateViewModel
	var dashboardVM = IOSDashboardDiKt.dashboardVM()

	var body: some View {
		DashboardTabs(state: dashboardVM.uiState.impl())
	}
}

struct DashboardTabs: View {

	@Bindable
	var state: IOSDashboardState

	@StateObject private var onboardingNavigationStack = NavigationStackHolder()
	@StateObject private var tabNavigationStacks = DashboardTabNavigationStacks()

	@StateViewModel
	private var accountDeletionVM = IOSSettingsDiKt.accountDeletionBannerVM()

	@StateViewModel
	private var demoBannerVM = IOSSettingsDiKt.demoBannerVM()

	var body: some View {
		tabView
			.handleNavigation(state.navigation, handler: handleNavigation)
			.handleNotifications(state.notifications)
			.sendAccountDeletionEventsTo(accountDeletionVM)
			.handleDemoBannerEvents(demoBannerVM) { selectedNavigationStack.push(KeepDemoRoute()) }
	}

	private func handleNavigation(_ destination: NavigationDestination) {
		switch destination {
		case let destination as DashboardHomeNavigationDestination.EnablePlugins:
			onboardingNavigationStack.push(destination)
		case let destination as DashboardHomeNavigationDestination.AddService:
			onboardingNavigationStack.push(destination)
		case is DashboardHomeNavigationDestination.SetWorkHours:
			onboardingNavigationStack.push(DashboardHomeNavigationDestination.SetWorkHours.shared)
		case let destination as DashboardHomeNavigationDestination.ChooseBookingLink:
			onboardingNavigationStack.push(destination)
		case is DashboardHomeNavigationDestination.AppointmentRequests:
			selectedNavigationStack.push(AppointmentsDestination.Requests.shared)
		case is DashboardHomeNavigationDestination.Schedule:
			tabNavigationStacks.home.resetPath()
		case let destination as DashboardHomeNavigationDestination.AppointmentDetails:
			tabNavigationStacks.home.push(AppointmentsDestination.Details(
				appointmentId: destination.appointmentId,
				reference: nil,
				canEdit: false
			))
		case let destination as DashboardHomeNavigationDestination.EmployeeDetails:
			tabNavigationStacks.business.push(EmployeesDestinations.EditEmployee(id: destination.employeeId, name: ""))
		case let destination as DashboardHomeNavigationDestination.BusinessDataExport:
			tabNavigationStacks.business.push(DashboardNavigationDestination.DataExport(businessId: destination.businessId))
		case is DashboardHomeNavigationDestination.PersonalDataExport:
			tabNavigationStacks.settings.push(SettingsDestination.PersonalDataExport())
		case is DashboardHomeNavigationDestination.DeleteAccount:
			tabNavigationStacks.settings.push(SettingsDestination.DeleteAccount())
		case is DashboardHomeNavigationDestination.Privacy:
			tabNavigationStacks.settings.push(SettingsDestination.Privacy())
		default:
			break
		}
	}

	private var selectedNavigationStack: NavigationStackHolder {
		switch state.tabItems.selectedItemId {
		case .business:
			tabNavigationStacks.business
		case .settings:
			tabNavigationStacks.settings
		default:
			showsOnboarding ? onboardingNavigationStack : tabNavigationStacks.home
		}
	}

	private var showsOnboarding: Bool {
		HomeOnboardingKt.showsOnboarding(
			content: state.home.content,
			openOnboardingScreens: Int32(onboardingNavigationStack.path.count)
		)
	}

	private var tabView: some View {
		TabView(selection: Binding(
			get: { state.tabItems.selectedItemId },
			set: { state.tabItems.selectedItemId = $0 }
		)) {
			ForEach(state.tabItems.items, id: \.id) { tabItem in
				let item = tabItem.impl()
				Tab(value: item.id) {
					DashboardTabContent(
						id: item.id,
						dashboardState: state,
						onboardingNavigationStack: onboardingNavigationStack,
						tabNavigationStacks: tabNavigationStacks
					)
						.safeAreaInset(edge: .bottom, spacing: 0) {
							VStack(spacing: 0) {
								AccountDeletionBanner(state: accountDeletionVM.uiState)
								if item.id == .home {
									DemoBanner(
										state: demoBannerVM.uiState,
										homeNavigationStack: tabNavigationStacks.home,
										onboardingNavigationStack: onboardingNavigationStack
									)
								}
							}
						}
				} label: {
					Label(item.text.localized(), systemImage: iconFrom(id: item.id))
				}
				.badge(item.badgeText.map { Text($0.localized()) })
				.disabled(!item.isEnabled)
			}
		}
		.id(state.tabItems.items.map(\.isEnabled))
	}
}

struct DashboardTabContent: View {

	var id: TabItemId
	var dashboardState: IOSDashboardState
	var onboardingNavigationStack: NavigationStackHolder
	var tabNavigationStacks: DashboardTabNavigationStacks

	var body: some View {
		switch id {
		case .home:
			DashboardHomeTab(
				homeState: dashboardState.home.impl(),
				onboardingNavigationStack: onboardingNavigationStack,
				homeNavigationStack: tabNavigationStacks.home
			)
		case .business:
			BusinessTab(
				navigationStack: tabNavigationStacks.business,
				isEnabled: dashboardState.tabItems.items.first { $0.id == .business }?.isEnabled ?? false
			)
		case .settings:
			SettingsTab(navigationStack: tabNavigationStacks.settings)
		default:
			fatalError("Unsupported tab \(id)")
		}
	}
}

@MainActor
final class DashboardTabNavigationStacks: ObservableObject {
	let home = NavigationStackHolder()
	let business = NavigationStackHolder()
	let settings = NavigationStackHolder()
}

private func iconFrom(id: TabItemId) -> String {
	return switch id {
	case TabItemId.home:
		"house.fill"
	case TabItemId.business:
		"point.3.connected.trianglepath.dotted"
	case TabItemId.settings:
		"gear"
	default:
		"ellipsis.curlybraces"
	}
}

#Preview {
	DashboardScreen()
}
