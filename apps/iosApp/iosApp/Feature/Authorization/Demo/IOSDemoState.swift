//
//  IOSDemoState.swift
//  iosApp
//
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

@Observable
@MainActor
class IOSDemoState: @MainActor DemoState, NativeStateRepresentation {
	typealias SwiftType = IOSDemoState
	typealias KotlinType = DemoState

	let appBar: any AppBarState
	let businessKind: any SingleSelectFieldState
	let legalAcceptance: any BooleanState
	var legalDocuments: SignUpLegalDocumentsState? = nil
	let reloadLegalDocuments: any ButtonState
	let startButton: any ButtonState
	let notifications: any PresentationNotificationState
	let navigation: any NavigationState

	init() {
		appBar = IOSAppBarState()
		businessKind = IOSSingleSelectFieldState()
		legalAcceptance = IOSBooleanState()
		reloadLegalDocuments = IOSButtonState()
		startButton = IOSButtonState(isEnabled: false)
		notifications = IOSNotificationState()
		navigation = IOSNavigationState()
	}
}
