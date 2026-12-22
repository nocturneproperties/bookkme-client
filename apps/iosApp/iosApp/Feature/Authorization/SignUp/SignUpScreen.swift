//
//  SignUpScreen.swift
//  iosApp
//
//  Created by Antiufieiev Michael on 25.12.2024.
//  Copyright © 2024 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct SignUpScreen: View {
	@EnvironmentObject var navigationStack: NavigationStackHolder
    @StateViewModel var signUpVM: SignUpViewModel = IOSAuthDiKt.signUpVM()
    
    var body: some View {
        let uiState = IOSSignUpState.cast(signUpVM.uiState)
		List {
			SignUpScreenContent(state: uiState)
		}
		.safeAreaInset(edge: .bottom) {
			VStack(spacing: 8) {
				TextButton(uiState.whyNoPasswordButton)
					.buttonStyle(.textStandalone)
				StateButton(uiState.confirmButton)
			}
			.padding(.horizontal)
			.padding(.bottom, 8)
			.background(AppColors.background)
		}
		.listSectionSpacing(.compact)
		.scrollDismissesKeyboard(.immediately)
		.withNavigationBar(uiState.appBar)
		.sendLifecycleEventsTo(signUpVM)
		.handleNotifications(uiState.notification)
		.handleNavigation(uiState.navigation) { dest in
			switch dest {
			case is SignUpNavigationDestination.Back:
				navigationStack.popLast()

			case let verifyEmail as SignUpNavigationDestination.VerifyEmail:
				navigationStack.push(verifyEmail)
				
			default:
				break
			}
		}
    }
}

struct SignUpScreenContent: View {
	private enum FocusField {
		case name
		case email
	}
	@FocusState private var focusedField: FocusField?
	var state: IOSSignUpState
	
	var body: some View {
		let uiState = state

		SectionTextField(uiState.name)
		.focused($focusedField, equals: .name)
		.textContentType(.name)
		.submitLabel(.next)
		.onSubmit {
			focusedField = .email
		}
		.textFieldStyle(.inList)
		
		SectionTextField(uiState.email)
		.autocapitalization(.none)
		.focused($focusedField, equals: .email)
		.textContentType(.emailAddress)
		.keyboardType(.emailAddress)
		.submitLabel(.done)
		.textFieldStyle(.inList)
		
		LegalAcceptanceSection(state: uiState)
	}
}

#Preview {
    SignUpScreen()
}
