import SwiftUI

extension View {
	func screenBackground() -> some View {
		scrollContentBackground(.hidden)
			.background(AppColors.background)
	}
}
