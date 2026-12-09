import SwiftUI
import shared

struct SelectServicesScreen: View {

	@StateViewModel var viewModel: SelectServicesViewModel
	let onSelected: ([KotlinUuid]) -> Void
	let onDismiss: () -> Void

	init(
		selectedIds: [KotlinUuid],
		onSelected: @escaping ([KotlinUuid]) -> Void,
		onDismiss: @escaping () -> Void
	) {
		_viewModel = StateViewModel(
			wrappedValue: IosServicesPresentationDiKt.selectServicesVM(selectedIds: selectedIds)
		)
		self.onSelected = onSelected
		self.onDismiss = onDismiss
	}

	var body: some View {
		let uiState = IOSSelectServicesState.cast(viewModel.uiState)
		let listState = IOSListState<SelectServicesSection>.cast(uiState.sections)
		NavigationStack {
			ListGroup(listState: listState, listStyle: .automatic) { section in
				SelectServicesSectionView(section: section)
					.id(section.id)
			}
			.refreshable { await uiState.refreshState.impl().awaitRefresh() }
			.searchable(
				text: uiState.searchField.binding(),
				placement: .navigationBarDrawer(displayMode: .always),
				prompt: uiState.searchField.placeholder.localized()
			)
			.withNavigationBar(uiState.appBar)
		}
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(uiState.notifications)
		.handleNavigation(uiState.navigation) { destination in
			switch destination {
			case let destination as SelectServicesDestination.Selected:
				onSelected(destination.serviceIds)
			case is SelectServicesDestination.Back:
				onDismiss()
			default:
				break
			}
		}
	}
}

private struct SelectServicesSectionView: View {

	let section: SelectServicesSection

	var body: some View {
		Section(section.name) {
			ForEach(section.items, id: \.id) { service in
				Button(action: service.onClick) {
					HStack {
						Text(service.title)
							.font(.body)
							.frame(maxWidth: .infinity, alignment: .leading)
						if service.isSelected {
							Image(systemName: "checkmark")
								.foregroundStyle(AppColors.actionText)
						}
					}
					.contentShape(Rectangle())
				}
				.buttonStyle(.plain)
			}
		}
	}
}
