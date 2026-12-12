import shared
import SwiftUI

struct AnalyticsTeamScreen: View {

	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: AnalyticsTeamViewModel

	init(businessId: KotlinUuid) {
		self._viewModel = StateViewModel(
			wrappedValue: IosAnalyticsPresentationDiKt.analyticsTeamVM(businessId: businessId)
		)
	}

	var body: some View {
		AnalyticsTeamContent(state: viewModel.uiState)
			.withNavigationBar(viewModel.uiState.appBar)
			.sendLifecycleEventsTo(viewModel)
			.handleNotifications(viewModel.uiState.notifications)
			.handleNavigation(viewModel.uiState.navigation) { dest in
				switch dest {
				case is AnalyticsTeamDestinations.Back:
					navigationStack.popLast()
				case let dest as AnalyticsTeamDestinations.Employee:
					navigationStack.push(dest.destination)
				default:
					break
				}
			}
	}
}

struct AnalyticsTeamContent: View {

	let state: IOSAnalyticsTeamState

	init(state: any AnalyticsTeamState) {
		self.state = IOSAnalyticsTeamState.cast(state)
	}

	var body: some View {
		AnalyticsList(period: state.period, refresh: state.refresh, sections: state.sections)
	}
}
