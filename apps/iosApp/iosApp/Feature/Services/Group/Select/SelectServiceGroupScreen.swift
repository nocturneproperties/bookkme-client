import SwiftUI
import shared

struct SelectServiceGroupScreen: View {

	@StateViewModel var viewModel: ServiceGroupListViewModel
	let onSelected: (ApiServiceGroup) -> Void
	let onDismiss: () -> Void

	init(onSelected: @escaping (ApiServiceGroup) -> Void, onDismiss: @escaping () -> Void) {
		_viewModel = StateViewModel(wrappedValue: IosServicesPresentationDiKt.serviceGroupListVM(isPicker: true))
		self.onSelected = onSelected
		self.onDismiss = onDismiss
	}

	var body: some View {
		let uiState = IOSServiceGroupListState.cast(viewModel.uiState)
		let listState = IOSListState<ServiceGroupItem>.cast(uiState.groups)
		NavigationStack {
			ListGroup(listState: listState, listStyle: .automatic) { group in
				ServiceGroupRow(item: group)
					.id(group.id)
			}
			.refreshable { await uiState.refreshState.impl().awaitRefresh() }
			.searchable(
				text: uiState.search.binding(),
				placement: .navigationBarDrawer(displayMode: .always),
				prompt: uiState.search.placeholder.localized()
			)
			.withNavigationBar(uiState.appBar)
		}
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(uiState.notifications)
		.handleNavigation(uiState.navigation) { destination in
			switch destination {
			case let destination as ServiceGroupListDestination.Selected:
				onSelected(destination.group)
			case is ServiceGroupListDestination.Back:
				onDismiss()
			default:
				break
			}
		}
	}
}
