import shared
import SwiftUI

struct AnalyticsClientsScreen: View {

	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: AnalyticsClientsViewModel

	init(destination: AnalyticsDestinations.Clients) {
		self._viewModel = StateViewModel(
			wrappedValue: IosAnalyticsPresentationDiKt.analyticsClientsVM(destination: destination)
		)
	}

	var body: some View {
		AnalyticsClientsContent(state: viewModel.uiState)
			.withNavigationBar(viewModel.uiState.appBar)
			.sendLifecycleEventsTo(viewModel)
			.handleNotifications(viewModel.uiState.notifications)
			.handleNavigation(viewModel.uiState.navigation) { dest in
				switch dest {
				case is AnalyticsClientsDestinations.Back:
					navigationStack.popLast()
				case let dest as AnalyticsClientsDestinations.LostClients:
					navigationStack.push(dest.destination)
				case let dest as AnalyticsClientsDestinations.Client:
					navigationStack.push(ClientsDestinations.ClientDetails(id: dest.id, name: dest.name))
				default:
					break
				}
			}
	}
}

struct AnalyticsClientsContent: View {

	let state: IOSAnalyticsClientsState

	init(state: any AnalyticsClientsState) {
		self.state = IOSAnalyticsClientsState.cast(state)
	}

	var body: some View {
		AnalyticsList(period: state.period, refresh: state.refresh, sections: state.sections)
	}
}
