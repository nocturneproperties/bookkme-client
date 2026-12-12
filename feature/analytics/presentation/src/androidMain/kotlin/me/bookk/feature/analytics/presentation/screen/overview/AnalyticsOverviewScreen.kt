package me.bookk.feature.analytics.presentation.screen.overview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodBar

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
        title = AnalyticsRes.strings.analytics_coming_soon_title.desc()
        message = AnalyticsRes.strings.analytics_coming_soon_message.desc()
    }
}
