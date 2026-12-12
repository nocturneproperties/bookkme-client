package me.bookk.feature.analytics.presentation

import me.bookk.feature.analytics.presentation.screen.employee.AnalyticsEmployeeState
import me.bookk.feature.analytics.presentation.screen.employee.AndroidAnalyticsEmployeeState
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewState
import me.bookk.feature.analytics.presentation.screen.overview.AndroidAnalyticsOverviewState
import me.bookk.feature.analytics.presentation.screen.team.AnalyticsTeamState
import me.bookk.feature.analytics.presentation.screen.team.AndroidAnalyticsTeamState

class AndroidAnalyticsStateFactory : AnalyticsStateFactory {
    override fun createAnalyticsOverviewState(): AnalyticsOverviewState {
        return AndroidAnalyticsOverviewState()
    }

    override fun createAnalyticsTeamState(): AnalyticsTeamState {
        return AndroidAnalyticsTeamState()
    }

    override fun createAnalyticsEmployeeState(): AnalyticsEmployeeState {
        return AndroidAnalyticsEmployeeState()
    }
}
