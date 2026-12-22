import shared
import SwiftUI

struct KeepDemoRoute: Hashable {}

extension View {
	func keepDemoDestinations() -> some View {
		navigationDestination(for: KeepDemoRoute.self) { _ in
			KeepDemoScreen()
		}
		.navigationDestination(for: KeepDemoDestinations.VerifyEmail.self) { value in
			VerifyEmailScreen(pendingDemoUpgrade: value.pendingDemoUpgrade)
		}
	}
}
