package me.bookk.feature.analytics.presentation.screen.employee

import androidx.compose.runtime.Composable
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsScreenFrame

@Composable
internal fun AnalyticsEmployeeScreen(state: AnalyticsEmployeeState) {
    AnalyticsScreenFrame(
        appBar = state.appBar,
        period = state.period,
        refresh = state.refresh,
        sections = state.sections,
    )
}
