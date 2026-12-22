//
//  DemoScreen.swift
//  iosApp
//
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct DemoScreen: View {
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: DemoViewModel = IOSAuthDiKt.demoVM()

	var body: some View {
		let uiState = IOSDemoState.cast(viewModel.uiState)
		List {
			Section {
				SingleSelectField(uiState.businessKind)
					.textFieldStyle(.inList)
			}
			LegalAcceptanceSection(state: uiState)
		}
		.safeAreaInset(edge: .bottom) {
			StateButton(uiState.startButton)
				.padding(.horizontal)
				.padding(.bottom, 8)
				.background(AppColors.background)
		}
		.listSectionSpacing(.compact)
		.withNavigationBar(uiState.appBar)
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(uiState.notifications)
		.handleNavigation(uiState.navigation) { destination in
			switch destination {
			case is DemoDestinations.Back: navigationStack.popLast()
			default: break
			}
		}
	}
}

#Preview {
	DemoScreen()
}
