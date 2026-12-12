import shared
import SwiftUI

struct AnalyticsEmployeeScreen: View {

	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: AnalyticsEmployeeViewModel

	init(destination: AnalyticsDestinations.Employee) {
		self._viewModel = StateViewModel(
			wrappedValue: IosAnalyticsPresentationDiKt.analyticsEmployeeVM(destination: destination)
		)
	}

	var body: some View {
		AnalyticsEmployeeContent(state: viewModel.uiState)
			.withNavigationBar(viewModel.uiState.appBar)
			.sendLifecycleEventsTo(viewModel)
			.handleNotifications(viewModel.uiState.notifications)
			.handleNavigation(viewModel.uiState.navigation) { dest in
				switch dest {
				case is AnalyticsEmployeeDestinations.Back:
					navigationStack.popLast()
				case let dest as AnalyticsEmployeeDestinations.Clients:
					navigationStack.push(dest.destination)
				default:
					break
				}
			}
	}
}

struct AnalyticsEmployeeContent: View {

	let state: IOSAnalyticsEmployeeState

	init(state: any AnalyticsEmployeeState) {
		self.state = IOSAnalyticsEmployeeState.cast(state)
	}

	var body: some View {
		AnalyticsList(period: state.period, refresh: state.refresh, sections: state.sections)
	}
}
