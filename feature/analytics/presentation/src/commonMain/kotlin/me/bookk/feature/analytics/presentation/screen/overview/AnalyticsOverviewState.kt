package me.bookk.feature.analytics.presentation.screen.overview

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodState

interface AnalyticsOverviewState {
    val appBar: AppBarState
    val period: AnalyticsPeriodState
    var title: StringDesc
    var message: StringDesc
    val notifications: PresentationNotificationState
    val navigation: NavigationState<AnalyticsOverviewDestinations>
}
