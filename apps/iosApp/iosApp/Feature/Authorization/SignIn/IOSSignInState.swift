//
//  IOSSignInState.swift
//  iosApp
//
//  Created by Antiufieiev Michael on 18.01.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import shared

@MainActor
@Observable
class IOSSignInState: @MainActor SignInState, NativeStateRepresentation {
	typealias SwiftType = IOSSignInState
	
	typealias KotlinType = SignInState
	
   
    let appBar: any AppBarState
    let signInButton: any ButtonState
    let signUpButton: any ButtonState
    let troubleshootButton: any ButtonState
    let notification: any PresentationNotificationState
    let navigation: any NavigationState

    init() {
        appBar = IOSAppBarState()
        signInButton = IOSButtonState()
        signUpButton = IOSButtonState()
        troubleshootButton = IOSButtonState()
        notification = IOSNotificationState()
        navigation = IOSNavigationState()
    }
}
