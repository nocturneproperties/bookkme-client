package me.bookk.feature.analytics.presentation.screen.overview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodState
import me.bookk.feature.analytics.presentation.screen.period.AndroidAnalyticsPeriodState

internal class AndroidAnalyticsOverviewState : AnalyticsOverviewState {
    override val appBar: AppBarState = AndroidAppBarState()
    override val period: AnalyticsPeriodState = AndroidAnalyticsPeriodState()
    override var title: StringDesc by mutableStateOf("".desc())
    override var message: StringDesc by mutableStateOf("".desc())
    override val notifications: PresentationNotificationState = AndroidNotificationState()
    override val navigation: NavigationState<AnalyticsOverviewDestinations> =
        AndroidNavigationState()
}
