import SwiftUI
import shared

struct RowHint: View {

	let text: any StringDesc

	var body: some View {
		Text(text.localized())
			.font(.footnote)
			.foregroundStyle(AppColors.secondary)
			.fixedSize(horizontal: false, vertical: true)
	}
}
