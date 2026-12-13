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
			if let onRenameClick = item.onRenameClick {
				Button(ServicesRes.strings().services_group_rename.desc().localized()) {
					onRenameClick()
				}
				.tint(.gray)
			}
		}
		.contextMenu {
			if let onRenameClick = item.onRenameClick {
				Button(ServicesRes.strings().services_group_rename.desc().localized()) {
					onRenameClick()
				}
			}
			if let onDeleteClick = item.onDeleteClick {
				Button(DesignSystem.strings().action_delete.desc().localized(), role: .destructive) {
					onDeleteClick()
				}
			}
		}
	}
}

extension ServiceGroupItem: @retroactive Identifiable {}
