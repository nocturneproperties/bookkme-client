//
//  TroubleshootScreen.swift
//  iosApp
//
//  Created by BookkMe on 04.02.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import shared
import SwiftUI

struct TroubleshootScreen: View {
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var troubleshootVM: TroubleshootViewModel = IOSAuthDiKt.troubleshootVM()

	var body: some View {
		let uiState = troubleshootVM.uiState
		List {
			Section {} header: {
				Text(uiState.subtitle.localized())
					.font(.body)
					.foregroundStyle(AppColors.primary)
					.textCase(nil)
					.listRowInsets(EdgeInsets())
			}
			ForEach(uiState.reasons, id: \.id) { reason in
				Section {
					TroubleshootReasonRow(reason: reason)
				}
			}
		}
		.listSectionSpacing(12)
		.safeAreaInset(edge: .bottom) {
			VStack(spacing: 20) {
				StateButton(uiState.contactSupportButton)
				TextButton(uiState.restoreAccessButton)
			}
			.padding(.horizontal)
			.padding(.vertical, 8)
			.background(AppColors.background)
		}
		.screenBackground()
		.sendLifecycleEventsTo(troubleshootVM)
		.handleNavigation(uiState.navigation) { destination in
			switch destination {
			case is TroubleshootNavigationDestination.Back:
				navigationStack.popLast()

			case let restoreAccess as TroubleshootNavigationDestination.RestoreAccess:
				navigationStack.push(restoreAccess)

			default:
				break
			}
		}
		.navigationTitle(uiState.appBar.title.localized())
		.navigationBarTitleDisplayMode(.large)
	}
}

private struct TroubleshootReasonRow: View {
	let reason: TroubleshootReason

	var body: some View {
		HStack(alignment: .top, spacing: 16) {
			Image(desc: reason.icon)
				.font(.title3)
				.foregroundStyle(AppColors.actionText)
				.frame(width: 40, height: 40)
				.background(AppColors.actionText.opacity(0.14), in: Circle())
			VStack(alignment: .leading, spacing: 4) {
				Text(reason.title.localized())
					.font(.headline)
				Text(reason.explanation.localized())
					.font(.subheadline)
					.foregroundStyle(AppColors.secondary)
					.fixedSize(horizontal: false, vertical: true)
			}
		}
		.padding(.vertical, 4)
	}
}

#Preview {
	TroubleshootScreen()
}
