package me.bookk.feature.analytics.presentation.screen.overview

import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidListState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AndroidRefreshState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.RefreshState
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsSection
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodState
import me.bookk.feature.analytics.presentation.screen.period.AndroidAnalyticsPeriodState

internal class AndroidAnalyticsOverviewState : AnalyticsOverviewState {
    override val appBar: AppBarState = AndroidAppBarState()
    override val period: AnalyticsPeriodState = AndroidAnalyticsPeriodState()
    override val refresh: RefreshState = AndroidRefreshState()
    override val sections: ListState<UIAnalyticsSection> = AndroidListState()
    override val notifications: PresentationNotificationState = AndroidNotificationState()
    override val navigation: NavigationState<AnalyticsOverviewDestinations> =
        AndroidNavigationState()
}
