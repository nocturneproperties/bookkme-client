import shared
import SwiftUI

struct AnalyticsOverviewScreen: View {

	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: AnalyticsOverviewViewModel

	init(businessId: KotlinUuid) {
		self._viewModel = StateViewModel(
			wrappedValue: IosAnalyticsPresentationDiKt.analyticsOverviewVM(businessId: businessId)
		)
	}

	var body: some View {
		AnalyticsOverviewContent(state: viewModel.uiState)
			.withNavigationBar(viewModel.uiState.appBar)
			.sendLifecycleEventsTo(viewModel)
			.handleNotifications(viewModel.uiState.notifications)
			.handleNavigation(viewModel.uiState.navigation) { dest in
				switch dest {
				case is AnalyticsOverviewDestinations.Back:
					navigationStack.popLast()
				case let dest as AnalyticsOverviewDestinations.Team:
					navigationStack.push(AnalyticsDestinations.Team(businessId: dest.businessId))
				case let dest as AnalyticsOverviewDestinations.Clients:
					navigationStack.push(dest.destination)
				case let dest as AnalyticsOverviewDestinations.UnresolvedAppointments:
					navigationStack.push(
						AppointmentsDestination.History(
							businessId: dest.businessId,
							clientId: nil,
							unresolvedOnly: true,
							from: dest.from,
							to: dest.to
						)
					)
				default:
					break
				}
			}
	}
}

struct AnalyticsOverviewContent: View {

	let state: IOSAnalyticsOverviewState

	init(state: any AnalyticsOverviewState) {
		self.state = IOSAnalyticsOverviewState.cast(state)
	}

	var body: some View {
		AnalyticsList(period: state.period, refresh: state.refresh, sections: state.sections)
	}
}
