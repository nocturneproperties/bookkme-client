package me.bookk.feature.analytics.presentation.screen.team

import androidx.compose.runtime.Composable
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsScreenFrame

@Composable
internal fun AnalyticsTeamScreen(state: AnalyticsTeamState) {
    AnalyticsScreenFrame(
        appBar = state.appBar,
        period = state.period,
        refresh = state.refresh,
        sections = state.sections,
    )
}
