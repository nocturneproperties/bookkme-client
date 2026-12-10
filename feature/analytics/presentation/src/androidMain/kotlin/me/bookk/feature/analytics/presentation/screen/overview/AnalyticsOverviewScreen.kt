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
    Scaffold(
        modifier = Modifier
            .systemBarsPadding()
            .imePadding(),
        topBar = { AppTopBar(state = state.appBar) },
        content = { pv ->
            Box(
                modifier = Modifier
                    .padding(pv)
                    .fillMaxSize(),
            ) {
                ComingSoon(
                    state = state,
                    modifier = Modifier.fillMaxSize(),
                )
                AnalyticsPeriodBar(
                    state = state.period,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                )
            }
        },
    )
}

@Composable
private fun ComingSoon(state: AnalyticsOverviewState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            modifier = Modifier
                .background(
                    LocalColors.current.actionText.copy(alpha = 0.1f),
                    MaterialTheme.shapes.large,
                )
                .size(72.dp)
                .padding(16.dp),
            imageVector = Icons.Outlined.Insights,
            contentDescription = null,
            tint = LocalColors.current.actionText,
        )
        Text(
            modifier = Modifier.padding(top = 24.dp),
            text = state.title.localized(),
            style = MaterialTheme.typography.titleLarge.primary(),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
        Text(
            modifier = Modifier.padding(top = 8.dp),
            text = state.message.localized(),
            style = MaterialTheme.typography.bodyMedium.secondary(),
            textAlign = TextAlign.Center,
        )
    }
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
