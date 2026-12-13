//
//  SignInScreen.swift
//  iosApp
//
//  Created by Antiufieiev Michael on 19.01.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//
import shared
import SwiftUI

struct SignInScreen: View {
    
    @EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var signInVM: SignInViewModel = IOSAuthDiKt.signInVM()
	
    var body: some View {
        let uiState = signInVM.uiState
        VStack {
            Spacer()
            StateButton(uiState.signInButton.impl()) {
                signInVM.onSignInClick()
            }
			HStack(spacing: 8) {
				TextButton(uiState.troubleshootButton.impl()) {
					navigationStack.path.append(AuthDestination.Troubleshoot())
				}
				.buttonStyle(.textStandalone)
				.frame(maxWidth: .infinity)
				TextButton(uiState.signUpButton.impl()) {
					navigationStack.path.append(AuthDestination.SignUp())
				}
				.buttonStyle(.textStandalone)
				.frame(maxWidth: .infinity)
			}
        }
        .padding()
		.withNavigationBar(signInVM.uiState.appBar)
		.handleNotifications(uiState.notification)
        .handleNavigation(uiState.navigation) { navigation in
            switch navigation {
            case is SignInNavigationDestination.Main:
                break
            default: break
            }
        }
        .sendLifecycleEventsTo(signInVM)
    }
}

#Preview {
    SignInScreen()
}


