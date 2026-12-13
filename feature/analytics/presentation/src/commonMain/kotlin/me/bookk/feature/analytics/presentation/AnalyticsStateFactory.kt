package me.bookk.feature.analytics.presentation

import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsState
import me.bookk.feature.analytics.presentation.screen.employee.AnalyticsEmployeeState
import me.bookk.feature.analytics.presentation.screen.lost.AnalyticsLostClientsState
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewState
import me.bookk.feature.analytics.presentation.screen.team.AnalyticsTeamState

interface AnalyticsStateFactory {
    fun createAnalyticsOverviewState(): AnalyticsOverviewState
    fun createAnalyticsTeamState(): AnalyticsTeamState
    fun createAnalyticsEmployeeState(): AnalyticsEmployeeState
    fun createAnalyticsClientsState(): AnalyticsClientsState

    fun createAnalyticsLostClientsState(): AnalyticsLostClientsState
}
