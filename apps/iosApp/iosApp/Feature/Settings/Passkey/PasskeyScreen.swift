//
//  PasskeyScreen.swift
//  iosApp
//
//  Created by BookkMe on 29.03.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct PasskeyScreen: View {
	
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@EnvironmentObject var keepDemo: KeepDemoPresenter
	@StateViewModel
	var viewModel: PasskeyViewModel = IOSSettingsDiKt.passkeyVM()
	
	var body: some View {
		PasskeyContent(state: viewModel.uiState, viewModel: viewModel)
			.sendLifecycleEventsTo(viewModel)
			.handleNotifications(viewModel.uiState.notification)
			.handleNavigation(viewModel.uiState.navigation) { destination in
				switch destination {
				case is PasskeyNavigationDestination.Back:
					navigationStack.popLast()
				case is PasskeyNavigationDestination.KeepDemo:
					keepDemo.open()
				default:
					break
				}
			}
			.withNavigationBar(viewModel.uiState.appBar)
	}
}

private struct PasskeyContent: View {
	
	let state: IOSPasskeyState
	
	let viewModel: PasskeyViewModel
	
	init(state: PasskeyState, viewModel: PasskeyViewModel) {
		self.state = state.impl()
		self.viewModel = viewModel
	}
	
	var body: some View {
		List(state.passkeys, id: \.id) { passkey in
			PasskeyView(item: passkey)
				.swipeActions {
					if (passkey.isDeletable) {
						Button(DesignSystem.strings().action_delete.desc().localized()) {
							viewModel.onDeletePasskeyClick(passkeyItem: passkey)
						}
						.tint(AppColors.error)
					}
				}
		}
		.refreshable {
			viewModel.getPasskeyList()
			await state.refresh.impl().awaitRefresh()
		}
		.contentMargins(.top, 0)
		.animation(.default, value: state.passkeys)
		.scrollDismissesKeyboard(.immediately)
	}
}

private struct PasskeyView: View {
	
	@State
	var item: PasskeyStatePasskeyItem
	
	var body: some View {
		HStack {
			Image(systemName: "key.fill")
			VStack(alignment: .leading) {
				Text(item.title)
					.font(.headline)
				Text(item.addedOn.localized())
					.font(.caption)
					.foregroundStyle(AppColors.secondary)
			}
		}
	}
}

#Preview {
	NavigationStack {
		PasskeyScreen()
	}
}

#Preview {
	PasskeyView(item: PasskeyStatePasskeyItem(
		id: KotlinUuid.companion.random(),
		title: "Title",
		isDeletable: true,
		isBackedUp: true,
		addedOn: RawStringDesc(string: "Added on")
	))
}
