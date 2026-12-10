package me.bookk.feature.analytics.presentation

import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewState

interface AnalyticsStateFactory {
    fun createAnalyticsOverviewState(): AnalyticsOverviewState
}
