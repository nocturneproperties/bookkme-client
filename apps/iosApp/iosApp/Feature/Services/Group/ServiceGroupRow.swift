import SwiftUI
import shared

struct ServiceGroupRow: View {

	let item: ServiceGroupItem

	var body: some View {
		VStack(alignment: .leading, spacing: 2) {
			Text(item.name)
				.font(.body)
			Text(item.serviceCount.localized())
				.font(.subheadline)
				.foregroundStyle(AppColors.secondary)
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.contentShape(Rectangle())
		.onTapGesture { item.onItemClick() }
		.swipeActions(edge: .trailing, allowsFullSwipe: false) {
			if let onDeleteClick = item.onDeleteClick {
				Button(DesignSystem.strings().action_delete.desc().localized()) {
					onDeleteClick()
				}
				.tint(.red)
			}
		}
		.contextMenu {
			if let onDeleteClick = item.onDeleteClick {
				Button(DesignSystem.strings().action_delete.desc().localized(), role: .destructive) {
					onDeleteClick()
				}
			}
		}
	}
}

extension ServiceGroupItem: @retroactive Identifiable {}
