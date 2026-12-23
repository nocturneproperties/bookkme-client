import shared
import SwiftUI

@MainActor
final class KeepDemoPresenter: ObservableObject {
	@Published var isPresented = false

	func open() {
		isPresented = true
	}

	func close() {
		isPresented = false
	}
}

struct KeepDemoFlow: View {
	@StateObject private var navigationStack = NavigationStackHolder()

	var body: some View {
		NavigationStack(path: $navigationStack.path) {
			KeepDemoScreen()
				.navigationDestination(for: KeepDemoDestinations.VerifyEmail.self) { value in
					VerifyEmailScreen(pendingDemoUpgrade: value.pendingDemoUpgrade)
				}
		}
		.environmentObject(navigationStack)
	}
}
