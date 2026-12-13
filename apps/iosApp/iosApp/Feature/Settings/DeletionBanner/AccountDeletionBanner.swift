//
//  AccountDeletionBanner.swift
//  iosApp
//
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct AccountDeletionBanner: View {

	var state: any AccountDeletionBannerState

	var body: some View {
		VStack(spacing: 0) {
			if state.isVisible {
				AlertStrip(
					text: state.message,
					action: state.cancelButton,
					icon: state.icon
				)
				.transition(.move(edge: .bottom).combined(with: .opacity))
			}
		}
		.animation(.default, value: state.isVisible)
	}
}

private struct AccountDeletionBannerEvents: ViewModifier {

	var viewModel: AccountDeletionBannerViewModel

	@Environment(\.scenePhase)
	private var scenePhase

	@State
	private var wasInBackground = false

	func body(content: Content) -> some View {
		content
			.onAppear { viewModel.onAppResumed() }
			.onChange(of: scenePhase) { _, phase in
				switch phase {
				case .background:
					wasInBackground = true
				case .active where wasInBackground:
					wasInBackground = false
					viewModel.onAppResumed()
				default:
					break
				}
			}
			.handleNotifications(viewModel.uiState.notifications)
	}
}

extension View {
	func sendAccountDeletionEventsTo(_ viewModel: AccountDeletionBannerViewModel) -> some View {
		modifier(AccountDeletionBannerEvents(viewModel: viewModel))
	}
}
