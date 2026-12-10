package me.bookk.feature.analytics.presentation

import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewState
import me.bookk.feature.analytics.presentation.screen.overview.AndroidAnalyticsOverviewState

class AndroidAnalyticsStateFactory : AnalyticsStateFactory {
    override fun createAnalyticsOverviewState(): AnalyticsOverviewState {
        return AndroidAnalyticsOverviewState()
    }
}
