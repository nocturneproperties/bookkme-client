package me.bookk.feature.analytics.presentation.screen.employee

import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.RefreshState
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsSection
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodState

interface AnalyticsEmployeeState {
    val appBar: AppBarState
    val period: AnalyticsPeriodState
    val refresh: RefreshState
    val sections: ListState<UIAnalyticsSection>
    val notifications: PresentationNotificationState
    val navigation: NavigationState<AnalyticsEmployeeDestinations>
}
