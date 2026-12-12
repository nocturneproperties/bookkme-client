package me.bookk.feature.analytics.presentation

import me.bookk.designsystem.uistate.ListState
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsClientsSummary
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsHeadline
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsHeadlines
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsOnline
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsOutcomes
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsRevenue
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsSection
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsServices
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsTeamMember
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsTeamSummary
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsTeamTotal
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsWorkingTime

internal inline fun <reified T : UIAnalyticsSection> ListState<UIAnalyticsSection>.section(): T? {
    return items.filterIsInstance<T>().singleOrNull()
}

internal val ListState<UIAnalyticsSection>.ids: List<String>
    get() {
        return items.map { it.id }
    }

internal val ListState<UIAnalyticsSection>.headlines: List<UIAnalyticsHeadline>
    get() {
        return section<UIAnalyticsHeadlines>()?.items.orEmpty()
    }

internal val ListState<UIAnalyticsSection>.revenue: UIAnalyticsRevenue?
    get() {
        return section()
    }

internal val ListState<UIAnalyticsSection>.outcomes: UIAnalyticsOutcomes?
    get() {
        return section()
    }

internal val ListState<UIAnalyticsSection>.online: UIAnalyticsOnline?
    get() {
        return section()
    }

internal val ListState<UIAnalyticsSection>.teamSummary: UIAnalyticsTeamSummary?
    get() {
        return section()
    }

internal val ListState<UIAnalyticsSection>.services: UIAnalyticsServices?
    get() {
        return section()
    }

internal val ListState<UIAnalyticsSection>.workingTime: UIAnalyticsWorkingTime?
    get() {
        return section()
    }

internal val ListState<UIAnalyticsSection>.teamTotal: UIAnalyticsTeamTotal?
    get() {
        return section()
    }

internal val ListState<UIAnalyticsSection>.members: List<UIAnalyticsTeamMember>
    get() {
        return items.filterIsInstance<UIAnalyticsTeamMember>()
    }

internal val ListState<UIAnalyticsSection>.clientsSummary: UIAnalyticsClientsSummary?
    get() {
        return section()
    }
