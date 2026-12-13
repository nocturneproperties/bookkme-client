package me.bookk.feature.analytics.presentation.screen.overview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsScreenFrame

@Composable
internal fun AnalyticsOverviewScreen(state: AnalyticsOverviewState) {
    AnalyticsScreenFrame(
        appBar = state.appBar,
        period = state.period,
        refresh = state.refresh,
        sections = state.sections,
    )
}

@Preview
@Composable
private fun PreviewDark() {
    AppTheme(themeMode = ThemeMode.DARK) {
        AnalyticsOverviewScreen(state = previewState())
    }
}

@Preview
@Composable
private fun PreviewLight() {
    AppTheme(themeMode = ThemeMode.LIGHT) {
        AnalyticsOverviewScreen(state = previewState())
    }
}

private fun previewState(): AnalyticsOverviewState {
    return AndroidAnalyticsOverviewState().apply {
        appBar.title = AnalyticsRes.strings.analytics_title.desc()
        appBar.onBackClick = {}
        period.week.text = AnalyticsRes.strings.analytics_period_week.desc()
        period.month.text = AnalyticsRes.strings.analytics_period_month.desc()
        period.month.isSelected = true
        period.custom.text = AnalyticsRes.strings.analytics_period_custom.desc()
        period.title = AnalyticsRes.strings.analytics_period_month.desc()
        period.kind = AnalyticsRes.strings.analytics_period_month.desc()
        period.comparedWith = AnalyticsRes.strings.analytics_period_compared_month.desc()
    }
}
