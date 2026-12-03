//
//  AppBarHandler.swift
//  iosApp
//
//  Created by BookkMe on 01.06.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct AppBarHandler: ViewModifier {
	
	
	@Environment(\.dismiss) var dismiss
	let appBarState: IOSAppBarState
	
	var displayMode: NavigationBarItem.TitleDisplayMode {
		switch appBarState.size_ {
		case .large:
				.large
		case .small:
				.inline
		default : .large
		}
	}
	
	var actions: some View {
		ForEach(appBarState.actions.items(IOSAppBarActionState.self).filter(\.isVisible), id: \.id) { action in
			Button(role: action.type.buttonRole, action: action.onClick) {
				if action.isLoading {
					ProgressView()
						.tint(AppColors.actionText)
						.frame(width: 44, height: 44)
						.frame(maxHeight: .infinity)
				} else if let icon = action.icon {
					Label(title: {}, icon: {
						Image(resource: icon)
							.renderingMode(.template)
							.foregroundStyle(AppColors.actionText)
							.frame(width: 44, height: 44)
					})
					.frame(maxHeight: .infinity)
				} else {
					Label(title: {
						Text(action.contentDescription.localized())
					}, icon: {})
					.frame(maxHeight: .infinity)
				}
			}
			.disabled(!action.isEnabled)
			.opacity(action.isEnabled || action.isLoading ? 1 : 0.38)
			.accessibilityLabel(action.contentDescription.localized())
		}
	}
	
	func body(content: Content) -> some View {
		content
			.screenBackground()
			.navigationBarBackButtonHidden(true)
			.navigationTitle(appBarState.title.localized())
			.navigationBarTitleDisplayMode(displayMode)
			.toolbar {
				if let backClick = appBarState.onBackClick {
					ToolbarItem(placement: .navigation) {
						Button {
							backClick()
						} label: {
							Label("Back", systemImage: "chevron.left")
						}
					}
				}
				if (!appBarState.actions.items.isEmpty) {
					ToolbarItemGroup(placement: .topBarTrailing) {
						actions
					}
				}
			}
	}
}

extension View {
	func withNavigationBar(_ state: AppBarState) -> some View {
		return modifier(AppBarHandler(appBarState: state.impl()))
	}
}
