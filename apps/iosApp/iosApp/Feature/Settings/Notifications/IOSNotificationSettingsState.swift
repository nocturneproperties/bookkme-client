//
//  IOSNotificationSettingsState.swift
//  iosApp
//
//  Copyright © 2026 BookkMe. All rights reserved.
//

import shared

@MainActor
@Observable
class IOSNotificationSettingsState: @MainActor NotificationSettingsState {

	var appBar: any AppBarState

	var personalAppointments: any BooleanState
	var personalReminders: any BooleanState
	var businessAppointments: any BooleanState
	var businessReminders: any BooleanState
	var businessSchedule: any BooleanState
	var isBusinessSectionVisible: Bool = false
	var emailEnabled: any BooleanState
	var pushNotificationsEnabled: any BooleanState
	var telegramEnabled: any BooleanState

	var notifications: any PresentationNotificationState
	var bannerError: BannerErrorState? = nil
	var navigation: any NavigationState

	init() {
		appBar = IOSAppBarState()
		personalAppointments = IOSBooleanState()
		personalReminders = IOSBooleanState()
		businessAppointments = IOSBooleanState()
		businessReminders = IOSBooleanState()
		businessSchedule = IOSBooleanState()
		emailEnabled = IOSBooleanState()
		pushNotificationsEnabled = IOSBooleanState()
		telegramEnabled = IOSBooleanState()
		notifications = IOSNotificationState()
		navigation = IOSNavigationState()
	}
}
