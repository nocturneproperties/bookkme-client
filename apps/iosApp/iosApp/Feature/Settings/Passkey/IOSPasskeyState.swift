//
//  IOSPasskeyState.swift
//  iosApp
//
//  Created by BookkMe on 29.03.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import shared
import SwiftUI

@MainActor
@Observable
class IOSPasskeyState: @MainActor PasskeyState {
	
	var appBar: any AppBarState
	
	var notification: any PresentationNotificationState
	
	var refresh: any RefreshState
	
	let navigation: any NavigationState
	
	var passkeys: [PasskeyStatePasskeyItem]
	
	init(initData: PasskeyStateInitData) {
		appBar = IOSAppBarState(title: initData.title)
		notification = IOSNotificationState()
		passkeys = []
		refresh = IOSRefreshState()
		navigation = IOSNavigationState()
	}
	
	func replacePasskeyList(items: [PasskeyStatePasskeyItem]) {
		passkeys = items
	}
}

extension PasskeyState {
	func impl() -> IOSPasskeyState {
		return self as! IOSPasskeyState
	}
}
