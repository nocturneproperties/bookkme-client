import shared
import SwiftUI

struct KeepDemoScreen: View {
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@EnvironmentObject var keepDemo: KeepDemoPresenter
	@StateViewModel var viewModel: KeepDemoViewModel = IOSAuthDiKt.keepDemoVM()

	var body: some View {
		let uiState = IOSKeepDemoState.cast(viewModel.uiState)
		List {
			Section {
				InfoNote(text: uiState.explanation.localized())
					.listRowInsets(EdgeInsets())
					.listRowBackground(Color.clear)
			}
			KeepDemoFields(state: uiState)
		}
		.safeAreaInset(edge: .bottom) {
			StateButton(uiState.confirmButton)
				.padding(.horizontal)
				.padding(.bottom, 8)
				.background(AppColors.background)
		}
		.listSectionSpacing(.compact)
		.scrollDismissesKeyboard(.immediately)
		.withNavigationBar(uiState.appBar)
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(uiState.notifications)
		.handleNavigation(uiState.navigation) { destination in
			switch destination {
			case is KeepDemoDestinations.Back:
				keepDemo.close()

			case let verifyEmail as KeepDemoDestinations.VerifyEmail:
				navigationStack.push(verifyEmail)

			default:
				break
			}
		}
	}
}

private struct KeepDemoFields: View {
	private enum FocusField {
		case name
		case email
	}

	@FocusState private var focusedField: FocusField?
	let state: IOSKeepDemoState

	var body: some View {
		SectionTextField(state.name)
			.focused($focusedField, equals: .name)
			.textContentType(.name)
			.submitLabel(.next)
			.onSubmit {
				focusedField = .email
			}
			.textFieldStyle(.inList)

		SectionTextField(state.email)
			.autocapitalization(.none)
			.focused($focusedField, equals: .email)
			.textContentType(.emailAddress)
			.keyboardType(.emailAddress)
			.submitLabel(.done)
			.textFieldStyle(.inList)
	}
}

#Preview {
	KeepDemoScreen()
}
