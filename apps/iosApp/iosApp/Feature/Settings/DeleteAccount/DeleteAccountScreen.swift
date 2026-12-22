//
//  DeleteAccountScreen.swift
//  iosApp
//
//  Created by BookkMe on 19.03.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import shared
import SwiftUI

struct DeleteAccountScreen: View {
	
	@StateViewModel
	var viewModel = IOSSettingsDiKt.deleteAccVM()
	
	@EnvironmentObject
	var navigationStack: NavigationStackHolder
	@EnvironmentObject
	var keepDemo: KeepDemoPresenter
	
	var body: some View {
		let uiState = viewModel.uiState
		content(uiState)
			.screenBackground()
			.navigationBarTitle(uiState.appBar.title.localized())
			.navigationBarTitleDisplayMode(.large)
			.sendLifecycleEventsTo(viewModel)
			.handleNotifications(uiState.notifications)
			.handleNavigation(uiState.navigation) { destination in
				switch destination {
				case is DeleteAccountNavigationDestination.Back:
					navigationStack.popLast()
				case is DeleteAccountNavigationDestination.KeepDemo:
					keepDemo.open()
				default:
					break
				}
			}
	}
	
	private func content(_ uiState: any DeleteAccountState) -> some View {
		ScrollView {
			VStack {
				if let demoNotice = uiState.demoNotice {
					InfoNote(text: demoNotice.message.localized(), title: demoNotice.title.localized())
				}
				if let pendingDeletion = uiState.pendingDeletion {
					InfoNote(text: pendingDeletion.localized())
				}
				if uiState.confirmation.isVisible {
					Text(uiState.confirmationMessage.localized())
						.font(.callout)
					
					StateSwitch(state: uiState.confirmation)
						.padding(.horizontal, 16)
						.padding(.vertical, 8)
						.background(AppColors.elevated)
						.clipShape(RoundedRectangle(cornerRadius: 10))
				}
			}
			.padding()
		}
		.scrollBounceBehavior(.basedOnSize)
		.safeAreaInset(edge: .bottom) {
			VStack(spacing: 8) {
				actions(uiState)
			}
			.padding(.horizontal)
			.padding(.bottom, 16)
		}
	}
	
	@ViewBuilder
	private func actions(_ uiState: any DeleteAccountState) -> some View {
		if uiState.logOutButton.isVisible {
			NegativeStateButton(uiState.logOutButton)
		}
		if uiState.keepDemoButton.isVisible {
			TextButton(uiState.keepDemoButton)
				.buttonStyle(.textStandalone)
		}
		if uiState.deleteButton.isVisible {
			StateButton(uiState.deleteButton)
		}
	}
}

#Preview {
	DeleteAccountScreen()
}
