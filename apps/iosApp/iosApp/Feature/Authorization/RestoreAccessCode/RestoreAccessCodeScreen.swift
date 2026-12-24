import shared
import SwiftUI

struct RestoreAccessCodeScreen: View {
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: RestoreAccessCodeViewModel

	init(pendingRecovery: ApiStartAccountRecoveryPendingRecovery) {
		self._viewModel = StateViewModel(
			wrappedValue: IOSAuthDiKt.restoreAccessCodeVM(pendingRecovery: pendingRecovery)
		)
	}

	var body: some View {
		let uiState = IOSRestoreAccessCodeState.cast(viewModel.uiState)
		List {
			Section {
				InfoNote(text: uiState.explanation.localized())
					.listRowInsets(EdgeInsets())
					.listRowBackground(Color.clear)
			}
			SectionTextField(uiState.code, textContentType: .oneTimeCode)
				.textFieldStyle(.inList)
			Section {
				TextButton(uiState.resendButton)
					.listRowBackground(Color.clear)
					.listRowInsets(EdgeInsets())
			}
			.listRowSeparator(.hidden)
		}
		.listSectionSpacing(.compact)
		.scrollDismissesKeyboard(.immediately)
		.withNavigationBar(uiState.appBar)
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(uiState.notifications)
		.handleNavigation(uiState.navigation) { destination in
			switch destination {
			case is RestoreAccessCodeDestinations.Back:
				navigationStack.popLast()

			case is RestoreAccessCodeDestinations.SignIn:
				navigationStack.resetPath()

			default:
				break
			}
		}
	}
}
