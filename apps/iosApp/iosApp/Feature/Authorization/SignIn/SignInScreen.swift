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
			DemoOffer(state: IOSSignInState.cast(uiState))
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
		.screenBackground()
		.toolbar(.hidden, for: .navigationBar)
		.handleNotifications(uiState.notification)
        .handleNavigation(uiState.navigation) { navigation in
            switch navigation {
            case is SignInNavigationDestination.Main:
                break
            case let demo as SignInNavigationDestination.Demo:
                navigationStack.push(demo)
            default: break
            }
        }
        .sendLifecycleEventsTo(signInVM)
    }
}

private struct DemoOffer: View {
	let state: IOSSignInState

	var body: some View {
		GeometryReader { proxy in
			ScrollView {
				VStack(spacing: 0) {
					Image("SplashLogo")
						.resizable()
						.scaledToFit()
						.frame(width: 64, height: 62)
						.accessibilityHidden(true)
					Text(state.demoHeadline.localized())
						.font(.title.bold())
						.multilineTextAlignment(.center)
						.fixedSize(horizontal: false, vertical: true)
						.padding(.top, 24)
						.padding(.bottom, 32)
					DemoRow(
						button: state.demoButton.impl(),
						length: state.demoLength
					)
					Text(state.demoDescription.localized())
						.font(.footnote)
						.foregroundStyle(AppColors.secondary)
						.fixedSize(horizontal: false, vertical: true)
						.frame(maxWidth: .infinity, alignment: .leading)
						.padding(.horizontal, 20)
						.padding(.top, 8)
				}
				.frame(maxWidth: .infinity, minHeight: proxy.size.height)
			}
			.scrollBounceBehavior(.basedOnSize)
		}
	}
}

private struct DemoRow: View {
	let button: IOSButtonState
	let length: any StringDesc

	var body: some View {
		Button {
			button.onClick?()
		} label: {
			HStack(spacing: 14) {
				if let icon = button.icon {
					Image(desc: icon)
						.font(.title2)
						.foregroundStyle(AppColors.actionText)
				}
				Text(button.text.localized())
					.foregroundStyle(AppColors.primary)
					.frame(maxWidth: .infinity, alignment: .leading)
				Text(length.localized())
					.foregroundStyle(AppColors.secondary)
				Image(systemName: "chevron.right")
					.font(.subheadline)
					.bold()
					.foregroundStyle(.tertiary)
			}
			.padding(.horizontal, 20)
			.frame(maxWidth: .infinity, minHeight: 56)
			.background(AppColors.elevated, in: RoundedRectangle(cornerRadius: 26))
			.contentShape(RoundedRectangle(cornerRadius: 26))
		}
		.buttonStyle(.plain)
	}
}

#Preview {
    SignInScreen()
}


