package me.bookk.feature.analytics.presentation.screen.lost

import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.RefreshState
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsClientRow

interface AnalyticsLostClientsState {
    val appBar: AppBarState
    val refresh: RefreshState
    val clients: ListState<UIAnalyticsClientRow>
    val notifications: PresentationNotificationState
    val navigation: NavigationState<AnalyticsLostClientsDestinations>
}
