import SwiftUI
import shared

struct ServiceGroupListScreen: View {
	
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: ServiceGroupListViewModel

	init() {
		_viewModel = StateViewModel(wrappedValue: IosServicesPresentationDiKt.serviceGroupListVM(isPicker: false))
	}
	
	var body: some View {
		let uiState = IOSServiceGroupListState.cast(viewModel.uiState)
		let listState = IOSListState<ServiceGroupItem>.cast(uiState.groups)
		ListGroup(listState: listState, listStyle: .automatic) { group in
			ServiceGroupRow(item: group)
				.transition(.opacity)
				.animation(.easeInOut, value: listState.items.count)
				.id(group.id)
		}
		.contentMargins(.top, 8, for: .scrollContent)
		.refreshable { await uiState.refreshState.impl().awaitRefresh() }
		.searchable(
			text: uiState.search.binding(),
			placement: .navigationBarDrawer(displayMode: .always),
			prompt: uiState.search.placeholder.localized()
		)
		.withNavigationBar(uiState.appBar)
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(uiState.notifications)
		.handleNavigation(uiState.navigation) { destination in
			switch destination {
			case is ServiceGroupListDestination.Back:
				navigationStack.popLast()
			default:
				break
			}
		}
	}
}
