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
	
   
    var demoHeadline: any StringDesc
    let demoButton: any ButtonState
    var demoLength: any StringDesc
    var demoDescription: any StringDesc
    let signInButton: any ButtonState
    let signUpButton: any ButtonState
    let troubleshootButton: any ButtonState
    let notification: any PresentationNotificationState
    let navigation: any NavigationState

    init() {
        demoHeadline = RawStringDesc(string: "")
        demoButton = IOSButtonState()
        demoLength = RawStringDesc(string: "")
        demoDescription = RawStringDesc(string: "")
        signInButton = IOSButtonState()
        signUpButton = IOSButtonState()
        troubleshootButton = IOSButtonState()
        notification = IOSNotificationState()
        navigation = IOSNavigationState()
    }
}
