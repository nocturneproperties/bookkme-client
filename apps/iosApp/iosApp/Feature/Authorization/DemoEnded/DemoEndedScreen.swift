import shared
import SwiftUI

struct DemoEndedRoot: View {
	@StateObject private var navigationStack = NavigationStackHolder()

	var body: some View {
		NavigationStack(path: $navigationStack.path) {
			DemoEndedScreen()
				.keepDemoDestinations()
		}
		.environmentObject(navigationStack)
	}
}

struct DemoEndedScreen: View {
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: DemoEndedViewModel = IOSAuthDiKt.demoEndedVM()

	var body: some View {
		let uiState = IOSDemoEndedState.cast(viewModel.uiState)
		GeometryReader { geometry in
			ScrollView {
				DemoEndedText(state: uiState)
					.frame(maxWidth: .infinity, minHeight: geometry.size.height, alignment: .leading)
			}
			.scrollBounceBehavior(.basedOnSize)
		}
		.safeAreaInset(edge: .bottom) {
			DemoEndedChoices(state: uiState)
		}
		.screenBackground()
		.toolbar(.hidden, for: .navigationBar)
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(uiState.notifications)
		.handleNavigation(uiState.navigation) { destination in
			switch destination {
			case is DemoEndedDestinations.KeepDemo:
				navigationStack.push(KeepDemoRoute())
			default:
				break
			}
		}
	}
}

private struct DemoEndedText: View {
	let state: IOSDemoEndedState

	var body: some View {
		VStack(alignment: .leading, spacing: 16) {
			Text(state.headline.localized())
				.font(.largeTitle.weight(.bold))
				.foregroundStyle(AppColors.primary)
			Text(state.message.localized())
				.foregroundStyle(AppColors.secondary)
		}
		.padding(.horizontal, 24)
	}
}

private struct DemoEndedChoices: View {
	let state: IOSDemoEndedState

	var body: some View {
		VStack(spacing: 8) {
			if state.keepButton.isVisible {
				StateButton(state.keepButton)
			}
			if state.logOutButton.isVisible {
				TextButton(state.logOutButton)
					.buttonStyle(.textStandalone)
			}
			if state.signInButton.isVisible {
				StateButton(state.signInButton)
			}
		}
		.padding(.horizontal)
		.padding(.bottom, 8)
	}
}

#Preview {
	DemoEndedRoot()
}
