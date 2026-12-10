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
		ContentUnavailableView {
			Label(state.title.localized(), systemImage: "chart.bar.xaxis")
		} description: {
			Text(state.message.localized())
		}
		.safeAreaInset(edge: .bottom) {
			AnalyticsPeriodBar(state: state.period)
				.padding(.bottom, 8)
		}
	}
}
