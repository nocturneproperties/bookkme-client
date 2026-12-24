import shared
import SwiftUI

struct DemoBanner: View {
	var state: any DemoBannerState
	@ObservedObject var homeNavigationStack: NavigationStackHolder
	@ObservedObject var onboardingNavigationStack: NavigationStackHolder

	private var isShown: Bool {
		state.isVisible && homeNavigationStack.path.isEmpty && onboardingNavigationStack.path.isEmpty
	}

	var body: some View {
		VStack(spacing: 0) {
			if isShown {
				AlertStrip(
					text: state.message,
					action: state.keepButton,
					icon: state.icon,
					tone: .warning
				)
				.transition(.move(edge: .bottom).combined(with: .opacity))
			}
		}
		.animation(.default, value: isShown)
	}
}

private struct DemoBannerEvents: ViewModifier {
	var viewModel: DemoBannerViewModel
	var onKeepDemo: () -> Void

	@Environment(\.scenePhase) private var scenePhase

	func body(content: Content) -> some View {
		content
			.onChange(of: scenePhase) { _, phase in
				if phase == .active { viewModel.onAppResumed() }
			}
			.handleNavigation(viewModel.uiState.navigation) { destination in
				if destination is DemoBannerDestinations.KeepDemo { onKeepDemo() }
			}
	}
}

extension View {
	func handleDemoBannerEvents(_ viewModel: DemoBannerViewModel, onKeepDemo: @escaping () -> Void) -> some View {
		modifier(DemoBannerEvents(viewModel: viewModel, onKeepDemo: onKeepDemo))
	}
}
