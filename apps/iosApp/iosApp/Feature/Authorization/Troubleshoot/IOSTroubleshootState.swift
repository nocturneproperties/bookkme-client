//
//  IOSTroubleshootState.swift
//  iosApp
//
//  Created by BookkMe on 04.02.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import shared

@MainActor
@Observable
class IOSTroubleshootState: @MainActor TroubleshootState {
	var appBar: any AppBarState
	var subtitle: any StringDesc = RawStringDesc(string: "")
	var reasons: [TroubleshootReason] = []
	var contactSupportButton: any ButtonState
	var restoreAccessButton: any ButtonState
	var navigation: any NavigationState

	init() {
		appBar = IOSAppBarState()
		contactSupportButton = IOSButtonState()
		restoreAccessButton = IOSButtonState()
		navigation = IOSNavigationState()
	}
}
