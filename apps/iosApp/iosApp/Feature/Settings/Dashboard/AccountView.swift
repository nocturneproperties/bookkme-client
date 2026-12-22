//
//  AccountView.swift
//  iosApp
//
//  Created by BookkMe on 09.02.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct AccountView: View {
	
	let state: IOSAccountSection
	
	var logoutClick: () -> Void
	
	@ScaledMetric(relativeTo: .subheadline)
	private var logoutIconOffset: CGFloat = 3
	
	
	init(state: AccountSection, logoutClick: @escaping () -> Void) {
		self.state = state.impl()
		self.logoutClick = logoutClick
	}
	
	var body: some View {
		if state.keepDemo.isVisible {
			KeepDemoRow(state: state)
		}
		NavigationLink(value: SettingsDestination.Notifications()) {
			IconLabel(state.notifications.text, icon: state.notifications.icon)
		}
		NavigationLink(value: SettingsDestination.ChangeEmail()) {
			IconLabel(state.changeEmail.text, icon: state.changeEmail.icon)
		}
		NavigationLink(value: SettingsDestination.Passkey()) {
			IconLabel(state.passkey.text, icon: state.passkey.icon)
		}
		NavigationLink(value: SettingsDestination.Privacy()) {
			IconLabel(icon: state.privacy.icon) {
				HStack {
					Text(state.privacy.text.localized())
					Spacer()
					if let status = state.privacyStatus {
						Text(status.localized())
							.font(.subheadline)
							.foregroundStyle(AppColors.actionText)
					}
				}
			}
		}
		NavigationLink(value: SettingsDestination.PersonalDataExport()) {
			IconLabel(state.dataExport.text, icon: state.dataExport.icon)
		}
		Button {
			logoutClick()
		} label: {
			IconLabel(state.logout.text, icon: state.logout.icon, iconColor: nil, iconOffset: logoutIconOffset)
		}
		NavigationLink(value: SettingsDestination.DeleteAccount()) {
			IconLabel(state.deleteAccount.text, icon: state.deleteAccount.icon, iconColor: AppColors.error)
		}.foregroundStyle(AppColors.error)
	}
}

private struct KeepDemoRow: View {

	let state: IOSAccountSection

	var body: some View {
		Button {
			state.keepDemo.onClick?()
		} label: {
			HStack {
				IconLabel(icon: state.keepDemo.icon, iconColor: AppColors.actionText) {
					VStack(alignment: .leading, spacing: 2) {
						Text(state.keepDemo.text.localized())
						Text(state.keepDemoStatus.localized())
							.font(.subheadline)
							.foregroundStyle(AppColors.secondary)
					}
				}
				Spacer()
				Image(systemName: "chevron.right")
					.font(.footnote.weight(.semibold))
					.foregroundStyle(.tertiary)
			}
			.contentShape(Rectangle())
		}
		.buttonStyle(.plain)
	}
}
