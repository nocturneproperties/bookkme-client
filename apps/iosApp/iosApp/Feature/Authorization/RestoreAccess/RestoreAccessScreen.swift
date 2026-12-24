import shared
import SwiftUI

struct RestoreAccessScreen: View {
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: RestoreAccessViewModel = IOSAuthDiKt.restoreAccessVM()

	var body: some View {
		let uiState = IOSRestoreAccessState.cast(viewModel.uiState)
		List {
			Section {
				InfoNote(text: uiState.explanation.localized())
					.listRowInsets(EdgeInsets())
					.listRowBackground(Color.clear)
			}
			SectionTextField(uiState.email, textContentType: .emailAddress)
				.textFieldStyle(.inList)
		}
		.listSectionSpacing(.compact)
		.scrollDismissesKeyboard(.immediately)
		.withNavigationBar(uiState.appBar)
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(uiState.notifications)
		.handleNavigation(uiState.navigation) { destination in
			switch destination {
			case is RestoreAccessDestinations.Back:
				navigationStack.popLast()

			case let enterCode as RestoreAccessDestinations.EnterCode:
				navigationStack.push(enterCode)

			default:
				break
			}
		}
	}
}
