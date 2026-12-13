//
//  NotificationSettingsScreen.swift
//  iosApp
//
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct NotificationSettingsScreen: View {

	@EnvironmentObject var navigationStack: NavigationStackHolder

	@StateViewModel
	var viewModel: NotificationSettingsViewModel = IOSSettingsDiKt.notificationSettingsVM()

	var body: some View {
		let state = viewModel.uiState
		List {
			ListBannerErrorSection(state: state.bannerError)
			Section {
				if state.emailEnabled.isVisible {
					StateSwitch(state: state.emailEnabled)
				}
				if state.pushNotificationsEnabled.isVisible {
					StateSwitch(state: state.pushNotificationsEnabled)
				}
				if state.telegramEnabled.isVisible {
					StateSwitch(state: state.telegramEnabled)
				}
			} header: {
				Text(SettingsRes.strings().settings_notifications_channels_header.desc().localized())
			} footer: {
				Text(SettingsRes.strings().settings_notifications_channels_footer.desc().localized())
			}
			Section {
				StateSwitch(state: state.personalAppointments)
				StateSwitch(state: state.personalReminders)
			} header: {
				Text(SettingsRes.strings().settings_notifications_personal_header.desc().localized())
			}
			if state.isBusinessSectionVisible {
				Section {
					StateSwitch(state: state.businessAppointments)
					StateSwitch(state: state.businessReminders)
					StateSwitch(state: state.businessSchedule)
				} header: {
					Text(SettingsRes.strings().settings_notifications_business_header.desc().localized())
				} footer: {
					Text(SettingsRes.strings().settings_notifications_business_footer.desc().localized())
				}
			}
		}
		.animation(.easeInOut(duration: 0.25), value: state.bannerError != nil)
		.scrollDismissesKeyboard(.immediately)
		.withNavigationBar(state.appBar)
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(state.notifications)
		.handleNavigation(state.navigation) { dest in
			switch dest {
			case is NotificationSettingsDestinations.Back:
				navigationStack.popLast()
			default:
				break
			}
		}
	}
}

#Preview {
	NotificationSettingsScreen()
}
