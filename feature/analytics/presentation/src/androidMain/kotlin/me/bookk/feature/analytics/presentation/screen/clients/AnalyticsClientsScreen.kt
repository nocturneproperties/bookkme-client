package me.bookk.feature.analytics.presentation.screen.clients

import androidx.compose.runtime.Composable
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsScreenFrame

@Composable
internal fun AnalyticsClientsScreen(state: AnalyticsClientsState) {
    AnalyticsScreenFrame(
        appBar = state.appBar,
        period = state.period,
        refresh = state.refresh,
        sections = state.sections,
    )
}
