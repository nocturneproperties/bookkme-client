import SwiftUI
import shared

struct PickerSheet<Content: View>: View {

	let onCancel: () -> Void
	let onSelect: () -> Void
	@ViewBuilder let content: Content

	@State private var headerHeight: CGFloat = 0
	@State private var contentHeight: CGFloat = 0

	private var detents: Set<PresentationDetent> {
		contentHeight > 0 ? [.height(headerHeight + contentHeight)] : [.medium]
	}

	var body: some View {
		VStack(spacing: 0) {
			header
				.onGeometryChange(for: CGFloat.self) { $0.size.height } action: { headerHeight = $0 }
			ScrollView {
				content
					.onGeometryChange(for: CGFloat.self) { $0.size.height } action: { contentHeight = $0 }
			}
			.scrollBounceBehavior(.basedOnSize)
		}
		.presentationBackground(AppColors.elevated)
		.presentationDetents(detents)
	}

	private var header: some View {
		HStack(alignment: .firstTextBaseline) {
			Button(action: onCancel) {
				Text(DesignSystem.strings.shared.action_cancel.desc().localized())
					.font(.body)
                    .fontWeight(.bold)
					.foregroundStyle(AppColors.actionText)
			}
			Spacer()
			Button(action: onSelect) {
				Text(DesignSystem.strings.shared.action_select.desc().localized())
					.font(.body)
                    .fontWeight(.bold)
					.foregroundStyle(AppColors.actionText)
			}
		}
		.padding(.horizontal, 16)
		.padding(.bottom, 12)
        .padding(.top, 24)
	}
}
