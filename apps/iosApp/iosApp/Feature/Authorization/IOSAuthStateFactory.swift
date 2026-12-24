//
//  IOSAuthStateFactory.swift
//  iosApp
//
//  Created by Antiufieiev Michael on 26.12.2024.
//  Copyright © 2024 BookkMe. All rights reserved.
//
import shared

@MainActor
class IOSAuthStateFactory: @MainActor AuthStateFactory {
    
    func createBootstrapState() -> any BootstrapState {
        return IOSBootstrapState()
    }
    
    func createSignInState() -> any SignInState {
        return IOSSignInState()
    }
    
    func createSignUpState() -> any SignUpState {
        return IOSSignUpState()
    }

    func createSignUpLegalDocumentState() -> any SignUpLegalDocumentState {
        return IOSSignUpLegalDocumentState()
    }
    
    func createDemoState() -> any DemoState {
        return IOSDemoState()
    }

    func createKeepDemoState() -> any KeepDemoState {
        return IOSKeepDemoState()
    }

    func createDemoEndedState() -> any DemoEndedState {
        return IOSDemoEndedState()
    }

    func createTroubleshootState() -> any TroubleshootState {
        return IOSTroubleshootState()
    }

    func createRestoreAccessState() -> any RestoreAccessState {
        return IOSRestoreAccessState()
    }

    func createRestoreAccessCodeState() -> any RestoreAccessCodeState {
        return IOSRestoreAccessCodeState()
    }

    func createVerifyEmailState() -> any VerifyEmailState {
        return IOSVerifyEmailState()
    }

    func createChangeEmailState() -> any ChangeEmailState {
        return IOSChangeEmailState()
    }
    
}
