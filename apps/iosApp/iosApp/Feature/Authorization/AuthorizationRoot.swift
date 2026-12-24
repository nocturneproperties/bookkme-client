//
//  AuthorizationStack.swift
//  iosApp
//
//  Created by Antiufieiev Michael on 29.01.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct AuthorizationRoot: View {
    
    @StateObject var navigationStack = NavigationStackHolder()
    
    var body: some View {
        NavigationStack(path: $navigationStack.path) {
            SignInScreen()
				.navigationDestination(for: AuthDestination.SignUp.self) { value in
                    SignUpScreen()
                }
				.navigationDestination(for: AuthDestination.SignIn.self) { value in
                    SignInScreen()
                }
				.navigationDestination(for: SignInNavigationDestination.Demo.self) { _ in
                    DemoScreen()
                }
				.navigationDestination(for: AuthDestination.Troubleshoot.self) { value in
                    TroubleshootScreen()
                }
				.navigationDestination(for: TroubleshootNavigationDestination.RestoreAccess.self) { _ in
					RestoreAccessScreen()
				}
				.navigationDestination(for: RestoreAccessDestinations.EnterCode.self) { value in
					RestoreAccessCodeScreen(pendingRecovery: value.pendingRecovery)
				}
				.navigationDestination(for: SignUpNavigationDestination.VerifyEmail.self) { value in
					VerifyEmailScreen(pendingSignUp: value.pendingSignUp)
				}
        }.environmentObject(navigationStack)
    }
}
