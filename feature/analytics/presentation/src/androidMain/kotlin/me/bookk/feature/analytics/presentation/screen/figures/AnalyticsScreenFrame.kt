package me.bookk.feature.analytics.presentation.screen.figures

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.HidingAppBarScaffold
import me.bookk.designsystem.components.List
import me.bookk.designsystem.components.PullToRefresh
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.RefreshState
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodBar
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodState

private const val PERIOD_BAR_SPACE = 88
private const val SECTION_SPACING = 16
private const val MEMBER_SPACING = 10
private const val FIRST_SECTION_TOP = 8

@Composable
internal fun AnalyticsScreenFrame(
    appBar: AppBarState,
    period: AnalyticsPeriodState,
    refresh: RefreshState,
    sections: ListState<UIAnalyticsSection>,
) {
    HidingAppBarScaffold(
        modifier = Modifier
            .systemBarsPadding()
            .imePadding(),
        topBar = { AppTopBar(state = appBar) },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
        ) {
            PullToRefresh(state = refresh, modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(
                    visible = rememberIsEntryTransitionFinished(),
                    enter = fadeIn(analyticsMotion()),
                ) {
                    AnalyticsSectionList(sections)
                }
            }
            AnalyticsPeriodBar(
                state = period,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp),
            )
        }
    }
}

@Composable
private fun AnalyticsSectionList(sections: ListState<UIAnalyticsSection>) {
    List(
        state = sections,
        modifier = Modifier.fillMaxSize(),
        idProvider = { it.id },
        contentType = { it::class },
        contentPadding = PaddingValues(bottom = (PERIOD_BAR_SPACE - SECTION_SPACING).dp),
    ) { section ->
        val index = sections.items.indexOf(section)
        AnalyticsSectionItem(
            top = if (index == 0) FIRST_SECTION_TOP.dp else 0.dp,
            bottom = sectionSpacing(section, sections.items.getOrNull(index + 1)),
        ) {
            AnalyticsSectionContent(section)
        }
    }
}

private fun sectionSpacing(section: UIAnalyticsSection, next: UIAnalyticsSection?): Dp {
    val isBetweenMembers = section is UIAnalyticsTeamMember && next is UIAnalyticsTeamMember
    return if (isBetweenMembers) MEMBER_SPACING.dp else SECTION_SPACING.dp
}

@Composable
private fun LazyItemScope.AnalyticsSectionItem(
    top: Dp,
    bottom: Dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .animateItem(
                fadeInSpec = analyticsMotion(),
                placementSpec = null,
                fadeOutSpec = null,
            )
            .padding(start = 16.dp, end = 16.dp, top = top, bottom = bottom),
    ) {
        content()
    }
}

@Composable
private fun AnalyticsSectionContent(section: UIAnalyticsSection) {
    when (section) {
        is UIAnalyticsHeadlines -> HeadlineGrid(section.items)
        is UIAnalyticsRevenue -> RevenueSection(section)
        is UIAnalyticsOutcomes -> OutcomesSection(section)
        is UIAnalyticsOnline -> OnlineSection(section)
        is UIAnalyticsTeamSummary -> TeamSummarySection(section)
        is UIAnalyticsClientsSummary -> ClientsSummarySection(section)
        is UIAnalyticsServices -> ServicesSection(section)
        is UIAnalyticsWorkingTime -> WorkingTimeSection(section)
        is UIAnalyticsTeamTotal -> TeamTotalSection(section)
        is UIAnalyticsTeamMember -> TeamMemberSection(section)
        is UIAnalyticsFootnote -> Footnote(section.text)
        is UIAnalyticsNewClients -> NewClientsSection(section)
        is UIAnalyticsComingBack -> ComingBackSection(section)
        is UIAnalyticsLostClients -> LostClientsSection(section)
        is UIAnalyticsAccounts -> AccountsSection(section)
        is UIAnalyticsClientList -> ClientListSection(section)
        is UIAnalyticsHeatmap -> HeatmapSection(section)
        is UIAnalyticsLeadTime -> LeadTimeSection(section)
    }
}
