import shared
import SwiftUI

struct AnalyticsLostClientsScreen: View {

	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: AnalyticsLostClientsViewModel

	init(destination: AnalyticsDestinations.LostClients) {
		self._viewModel = StateViewModel(
			wrappedValue: IosAnalyticsPresentationDiKt.analyticsLostClientsVM(destination: destination)
		)
	}

	var body: some View {
		AnalyticsLostClientsContent(state: viewModel.uiState)
			.withNavigationBar(viewModel.uiState.appBar)
			.sendLifecycleEventsTo(viewModel)
			.handleNotifications(viewModel.uiState.notifications)
			.handleNavigation(viewModel.uiState.navigation) { dest in
				switch dest {
				case is AnalyticsLostClientsDestinations.Back:
					navigationStack.popLast()
				case let dest as AnalyticsLostClientsDestinations.Client:
					navigationStack.push(ClientsDestinations.ClientDetails(id: dest.id, name: dest.name))
				default:
					break
				}
			}
	}
}

struct AnalyticsLostClientsContent: View {

	let state: IOSAnalyticsLostClientsState

	init(state: any AnalyticsLostClientsState) {
		self.state = IOSAnalyticsLostClientsState.cast(state)
	}

	var body: some View {
		ListGroup(
			listState: IOSListState<UIAnalyticsClientRow>.cast(state.clients),
			listStyle: .insetGrouped
		) { client in
			AnalyticsClientRowView(client: client)
		}
		.refreshable { await state.refresh.impl().awaitRefresh() }
	}
}

extension UIAnalyticsClientRow: @retroactive Identifiable {}
