import SwiftUI
import shared

struct PickerSheet<Content: View>: View {

	let onCancel: () -> Void
	let onSelect: () -> Void
	@ViewBuilder let content: Content

	@State private var barHeight: CGFloat = 0
	@State private var contentHeight: CGFloat = 0

	private var detents: Set<PresentationDetent> {
		contentHeight > 0 ? [.height(barHeight + contentHeight)] : [.medium]
	}

	var body: some View {
		NavigationStack {
			ScrollView {
				content
					.onGeometryChange(for: CGFloat.self) { $0.size.height } action: { contentHeight = $0 }
			}
			.scrollBounceBehavior(.basedOnSize)
			.onGeometryChange(for: CGFloat.self) { $0.safeAreaInsets.top } action: { barHeight = $0 }
			.navigationBarTitleDisplayMode(.inline)
			.sheetActions(
				confirmLabel: DesignSystem.strings.shared.action_select.desc().localized(),
				onCancel: onCancel,
				onConfirm: onSelect
			)
		}
		.presentationBackground(AppColors.elevated)
		.presentationDetents(detents)
	}
}
