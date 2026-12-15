//
//  IOSBusinessSettingsState.swift
//  iosApp
//
//  Created by BookkMe on 06.09.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import shared
import SwiftUI

@Observable
@MainActor
class IOSBusinessSettingsState: @MainActor BusinessSettingsState, NativeStateRepresentation {

	typealias SwiftType = IOSBusinessSettingsState

	typealias KotlinType = BusinessSettingsState

	let appBar: any AppBarState
	var logo: (any ImageDesc)?
	var logoInitials: String
	var logoHint: any StringDesc
	let changeLogo: any ButtonState
	var isLogoPickerVisible: Bool
	var onLogoPicked: (String) -> Void
	let name: any TextFieldState
	let description_: any TextFieldState
	let address: any TextFieldState
	let location: any TextFieldState
	let testLocation: any ButtonState
	let phone: any TextFieldState
	let telegram: any TextFieldState
	let instagram: any TextFieldState
	let viber: any TextFieldState
	let schedule: any ScheduleState
	let currency: any SingleSelectFieldState
	let clientDataRetentionMonths: any TextFieldState
	let notifications: any PresentationNotificationState
	let navigation: any NavigationState

	init() {
		appBar = IOSAppBarState()
		logo = nil
		logoInitials = ""
		logoHint = RawStringDesc(string: "")
		changeLogo = IOSButtonState()
		isLogoPickerVisible = false
		onLogoPicked = { _ in }
		name = IOSTextFieldState()
		description_ = IOSTextFieldState()
		address = IOSTextFieldState()
		location = IOSTextFieldState()
		testLocation = IOSButtonState()
		phone = IOSTextFieldState()
		telegram = IOSTextFieldState()
		instagram = IOSTextFieldState()
		viber = IOSTextFieldState()
		schedule = IOSScheduleState()
		currency = IOSSingleSelectFieldState()
		clientDataRetentionMonths = IOSTextFieldState()
		notifications = IOSNotificationState()
		navigation = IOSNavigationState()
	}
}
