import shared
import SwiftUI

struct PrivacySettingsScreen: View {
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: PrivacySettingsViewModel = IOSSettingsDiKt.privacySettingsVM()

	var body: some View {
		let state = IOSPrivacySettingsState.cast(viewModel.uiState)
		List {
			Section {
				StateSwitch(state: state.crashReporting)
			} header: {
				Text(state.diagnosticsTitle.localized())
			} footer: {
				Text(state.crashReportingDescription.localized())
			}
			.listRowBackground(AppColors.elevated)
			LegalDocumentsView(state: state.legal)
			Section {
				OpenSourceLicensesRow(state: state.openSourceLicenses)
			}
			.listRowBackground(AppColors.elevated)
		}
		.withNavigationBar(state.appBar)
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(state.notifications)
		.handleNavigation(state.navigation) { destination in
			switch destination {
			case is PrivacySettingsDestinations.Back:
				navigationStack.popLast()
			default:
				break
			}
		}
	}
}

private struct OpenSourceLicensesRow: View {
	let state: any ButtonState

	var body: some View {
		Button {
			state.onClick?()
		} label: {
			HStack(spacing: 16) {
				Text(state.text.localized())
					.font(.body)
					.foregroundStyle(AppColors.primary)
					.frame(maxWidth: .infinity, alignment: .leading)
				Image(systemName: "arrow.up.right")
					.font(.footnote.weight(.semibold))
					.foregroundStyle(.secondary)
					.accessibilityHidden(true)
			}
			.frame(minHeight: 32)
			.padding(.vertical, 4)
			.contentShape(Rectangle())
		}
		.buttonStyle(.plain)
	}
}
